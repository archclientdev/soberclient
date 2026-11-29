import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Applies a Fabric-style access widener (v1) to a Minecraft jar.
 * Usage: java AwApply <input.jar> <output.jar> <accesswidener-file>
 *
 * Entry syntax:
 *   accessible|extendable class   <internalName>
 *   accessible|extendable method  <owner> <name> <descriptor>
 *   accessible|extendable field   <owner> <name> <descriptor>
 */
public class AwApply {
    static Set<String> classTargets = new HashSet<>();
    static Map<String, Set<String>> methodTargets = new HashMap<>(); // owner -> "name desc"
    static Map<String, Set<String>> fieldTargets = new HashMap<>();
    static int patchedClasses = 0, patchedMembers = 0;

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.err.println("Usage: java AwApply <input.jar> <output.jar> <awfile>");
            System.exit(2);
        }
        parseAw(args[2]);
        System.out.println("AW targets: " + classTargets.size() + " classes, "
                + methodTargets.values().stream().mapToInt(Set::size).sum() + " methods, "
                + fieldTargets.values().stream().mapToInt(Set::size).sum() + " fields");

        Path in = Paths.get(args[0]);
        Path out = Paths.get(args[1]);
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(in.toFile()));
             ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(out.toFile()))) {
            ZipEntry e;
            byte[] buf = new byte[65536];
            while ((e = zin.getNextEntry()) != null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                int n;
                while ((n = zin.read(buf)) > 0) bos.write(buf, 0, n);
                byte[] data = bos.toByteArray();
                if (e.getName().endsWith(".class")) {
                    byte[] patched = tryPatch(e.getName(), data);
                    if (patched != null) data = patched;
                }
                ZipEntry oe = new ZipEntry(e.getName());
                zout.putNextEntry(oe);
                zout.write(data);
                zout.closeEntry();
            }
        }
        System.out.println("Patched classes: " + patchedClasses + ", members: " + patchedMembers);
        System.out.println("Written: " + out);
    }

    static void parseAw(String path) throws IOException {
        for (String line : Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8)) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("accessWidener")) continue;
            String[] parts = line.split("\\s+");
            if (parts.length < 2) continue;
            switch (parts[1]) {
                case "class" -> {
                    if (parts.length >= 3) classTargets.add(parts[2]);
                }
                case "method" -> {
                    if (parts.length >= 4)
                        methodTargets.computeIfAbsent(parts[2], k -> new HashSet<>())
                                .add(parts[3] + " " + parts[4]);
                }
                case "field" -> {
                    if (parts.length >= 4)
                        fieldTargets.computeIfAbsent(parts[2], k -> new HashSet<>())
                                .add(parts[3] + " " + parts[4]);
                }
            }
        }
    }

    static byte[] tryPatch(String entryName, byte[] data) {
        String clsName = entryName.substring(0, entryName.length() - ".class".length());
        Set<String> mTargets = methodTargets.getOrDefault(clsName, Set.of());
        Set<String> fTargets = fieldTargets.getOrDefault(clsName, Set.of());
        boolean isClassTarget = classTargets.contains(clsName);
        boolean hostsInnerTargets = false;
        for (String t : classTargets) {
            if (t.startsWith(clsName + "$")) { hostsInnerTargets = true; break; }
        }
        if (!isClassTarget && mTargets.isEmpty() && fTargets.isEmpty() && !hostsInnerTargets) return null;
        try {
            ClassReader cr = new ClassReader(data);
            ClassWriter cw = new ClassWriter(cr, 0);
            ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
                @Override
                public void visit(int version, int access, String name, String signature,
                                  String superName, String[] interfaces) {
                    int na = access;
                    if (isClassTarget) {
                        na &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                        na |= Opcodes.ACC_PUBLIC;
                        na &= ~Opcodes.ACC_FINAL; // extendable
                        patchedClasses++;
                    }
                    super.visit(version, na, name, signature, superName, interfaces);
                }

                @Override
                public FieldVisitor visitField(int access, String name, String desc,
                                               String signature, Object value) {
                    int na = access;
                    if (fTargets.contains(name + " " + desc)) {
                        na &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED | Opcodes.ACC_FINAL);
                        na |= Opcodes.ACC_PUBLIC;
                        patchedMembers++;
                    }
                    return super.visitField(na, name, desc, signature, value);
                }

                @Override
                public void visitInnerClass(String name, String outerName, String innerName, int access) {
                    int na = access;
                    if (classTargets.contains(name)) {
                        na &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                        na |= Opcodes.ACC_PUBLIC;
                        na &= ~Opcodes.ACC_FINAL;
                    }
                    super.visitInnerClass(name, outerName, innerName, na);
                }

                @Override
                public MethodVisitor visitMethod(int access, String name, String desc,
                                                 String signature, String[] exceptions) {
                    int na = access;
                    if (mTargets.contains(name + " " + desc)) {
                        na &= ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED);
                        na |= Opcodes.ACC_PUBLIC;
                        na &= ~Opcodes.ACC_FINAL;
                        patchedMembers++;
                    }
                    return super.visitMethod(na, name, desc, signature, exceptions);
                }
            };
            cr.accept(cv, 0);
            return cw.toByteArray();
        } catch (Exception ex) {
            System.err.println("WARN: failed to patch " + entryName + ": " + ex);
            return null;
        }
    }
}
