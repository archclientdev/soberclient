/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.gui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Base64;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

final class Profiles {
    static final String PREFIX = "SOBER-1-";
    final Path file;
    final String[] labels = new String[]{"", "", "", "", ""};
    final Slot[] slots = new Slot[5];
    Slot before;
    int active = -1;

    static boolean valid(String string) {
        return string.matches("[a-zA-Z0-9 _.-]{1,26}") && !string.isBlank();
    }

    static Slot parse(String string) {
        if (!string.startsWith(PREFIX) || string.length() > 32000) {
            throw new IllegalArgumentException();
        }
        String string2 = new String(Base64.getUrlDecoder().decode(string.substring(PREFIX.length())), StandardCharsets.UTF_8);
        String[] stringArray = string2.split("\n", -1);
        if (stringArray.length < 2 || stringArray.length > 513 || !Profiles.valid(stringArray[0])) {
            throw new IllegalArgumentException();
        }
        TreeSet<String> treeSet = new TreeSet<String>();
        for (int i = 1; i < stringArray.length; ++i) {
            String string3 = stringArray[i];
            if (string3.isEmpty() && stringArray.length == 2 || !string3.isBlank() && string3.length() <= 160 && !string3.chars().anyMatch(Character::isISOControl) && treeSet.add(string3)) continue;
            throw new IllegalArgumentException();
        }
        return new Slot(stringArray[0], treeSet);
    }

    Profiles(Path path) throws IOException {
        this.file = path;
        if (Files.exists(path, new LinkOption[0])) {
            int n;
            Properties properties = new Properties();
            try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
                properties.load(inputStream);
            }
            for (n = 0; n < 5; ++n) {
                if (!properties.containsKey("" + n)) continue;
                this.slots[n] = Profiles.parse(properties.getProperty("" + n));
            }
            for (n = 0; n < 5; ++n) {
                this.labels[n] = properties.getProperty("label" + n, "");
            }
            this.active = Integer.parseInt(properties.getProperty("active", "-1"));
            if (this.active >= 0) {
                this.before = Profiles.parse(properties.getProperty("before"));
                if (this.active >= 5 || this.slots[this.active] == null) {
                    throw new IOException();
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void write() throws IOException {
        int n;
        Properties properties = new Properties();
        for (n = 0; n < 5; ++n) {
            if (this.slots[n] == null) continue;
            properties.setProperty("" + n, this.slots[n].code());
        }
        for (n = 0; n < 5; ++n) {
            properties.setProperty("label" + n, this.labels[n]);
        }
        if (this.active >= 0) {
            properties.setProperty("active", "" + this.active);
            properties.setProperty("before", this.before.code());
        }
        Files.createDirectories(this.file.getParent(), new FileAttribute[0]);
        Path path = Files.createTempFile(this.file.getParent(), "sober-slots", ".tmp", new FileAttribute[0]);
        try {
            try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
                properties.store(outputStream, "Sober module profiles");
            }
            try {
                Files.move(path, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path, this.file, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path);
        }
    }

    void store(int n, Slot slot) throws IOException {
        Slot slot2 = this.slots[n];
        this.slots[n] = slot;
        try {
            this.write();
        }
        catch (IOException iOException) {
            this.slots[n] = slot2;
            throw iOException;
        }
    }

    Set<String> toggle(int n, Set<String> set) throws IOException {
        Slot slot;
        Slot slot2 = Objects.requireNonNull(this.slots[n]);
        int n2 = this.active;
        Slot slot3 = this.before;
        Slot slot4 = slot = n2 < 0 ? null : this.slots[n2];
        if (n2 < 0) {
            this.before = new Slot("Previous", set);
        } else {
            this.slots[n2] = new Slot(this.slots[n2].name, set);
        }
        int n3 = this.active = n2 == n ? -1 : n;
        if (this.active < 0) {
            slot2 = this.before;
            this.before = null;
        }
        try {
            this.write();
        }
        catch (IOException iOException) {
            this.before = slot3;
            this.active = n2;
            if (n2 >= 0) {
                this.slots[n2] = slot;
            }
            throw iOException;
        }
        return slot2.on;
    }

    record Slot(String name, Set<String> on) {
        Slot {
            set = Set.copyOf(set);
        }

        String code() {
            String string = this.name + "\n" + String.join((CharSequence)"\n", new TreeSet<String>(this.on));
            return Profiles.PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(string.getBytes(StandardCharsets.UTF_8));
        }
    }
}

