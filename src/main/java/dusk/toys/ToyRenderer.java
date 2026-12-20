/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_1068
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1299
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_746
 *  org.joml.Matrix3x2fStack
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package dusk.toys;

import dusk.toys.Stage;
import dusk.toys.Toys;
import dusk.toys.Wardrobe;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1068;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1299;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_746;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class ToyRenderer
implements Toys.Mesh {
    private static final class_2960 WHITE = class_2960.method_60655((String)"sobercord", (String)"textures/toys/white.png");
    private final class_4587 poses = new class_4587();
    private final class_4588 out;
    private final int light;
    private final boolean lobby;
    private static final int[][] FACES = new int[][]{{1, 3, 7, 5, 1, 0, 0}, {4, 6, 2, 0, -1, 0, 0}, {2, 6, 7, 3, 0, 1, 0}, {4, 0, 1, 5, 0, -1, 0}, {4, 5, 7, 6, 0, 0, 1}, {1, 0, 2, 3, 0, 0, -1}};

    public static void preview(class_332 g, int x, int y, int w, int h, int toy, float angle, int mode) {
        Matrix3x2fStack mat = g.method_51448();
        int left = Math.round(mat.m00() * (float)x + mat.m20());
        int top = Math.round(mat.m11() * (float)y + mat.m21());
        int width = Math.round(mat.m00() * (float)w);
        int height = Math.round(mat.m11() * (float)h);
        if (width < 3 || height < 3) {
            return;
        }
        Preview a = new Preview();
        a.field_58171 = class_1299.field_6097;
        a.field_53520 = class_1068.method_62620();
        a.toy = toy;
        a.field_53446 = 180.0f + angle;
        float t = (float)(System.nanoTime() % 3600000000000L) * 1.0E-9f;
        a.field_53328 = t * 20.0f;
        a.field_53450 = t * 10.0f;
        a.field_53451 = mode == 1 ? 0.86f : 0.0f;
        a.jump = mode == 2 ? Math.max(0.0f, (float)Math.sin(t * 4.2f)) : 0.0f;
        a.field_61820 = 0xF000F0;
        float scale = (float)Wardrobe.sizes[toy] * 0.01f;
        float zoom = Math.min((float)width * 0.225f, (float)height * (0.398f - 0.107f * scale)) * (toy == 1 ? 0.81f : (toy == 2 ? 0.9f : (toy == 5 ? 0.93f : (toy >= 6 ? 0.8f : 1.0f))));
        a.radiusScale = Math.min((float)width * 0.218f, (float)height * 0.5f) / zoom;
        Quaternionf tilt = new Quaternionf().rotateX(-0.17f);
        g.method_70856((class_10017)a, zoom, new Vector3f(0.0f, (float)height * 0.276f / zoom, 0.0f), new Quaternionf().rotateZ((float)Math.PI).mul((Quaternionfc)tilt), tilt, left, top, left + width, top + height);
    }

    public static boolean submit(class_10055 a, class_4587 stack, class_11659 nodes) {
        int toy;
        Preview p;
        Preview preview;
        class_746 player = class_310.method_1551().field_1724;
        Preview preview2 = preview = a instanceof Preview ? (p = (Preview)a) : null;
        if (preview == null && (player == null || player.method_5628() != a.field_53528 || a.field_58171 != class_1299.field_6097 || a.field_53333 || a.field_53542 || player.method_6113() || Wardrobe.worn < 0)) {
            return false;
        }
        int n = toy = preview != null ? preview.toy : Wardrobe.worn;
        float jump = preview != null ? preview.jump : (!player.method_24828() && !player.method_5799() && !player.method_5765() ? Math.min(1.0f, 0.55f + (float)Math.abs(player.method_18798().field_1351)) : 0.0f);
        float size = (float)Wardrobe.sizes[toy] * 0.01f;
        float unit = size / 18.0f;
        float time = a.field_53328 * 0.05f;
        float walk = Math.min(1.0f, a.field_53451);
        float phase = a.field_53450 * 0.6662f;
        int light = a.field_61820;
        stack.method_22903();
        if (preview != null) {
            stack.method_22903();
            float radius = preview.radiusScale;
            stack.method_22905(radius, 1.0f, radius);
            nodes.method_73483(stack, class_12249.method_75994((class_2960)WHITE), (pose, out) -> Stage.draw(pose, out, Wardrobe.colors[toy], jump, time, size / radius));
            nodes.method_73483(stack, class_12249.method_76002((class_2960)WHITE), (pose, out) -> Stage.glow(pose, out, time));
            stack.method_22909();
            stack.method_46416(0.0f, jump * 0.28f, 0.0f);
        }
        stack.method_22907((Quaternionfc)new Quaternionf().rotateY((float)Math.toRadians(-a.field_53446)));
        if (a.field_53411 || preview == null && player.method_5681()) {
            stack.method_46416(0.0f, 0.42f, -0.78f * size);
            stack.method_22907((Quaternionfc)new Quaternionf().rotateX(1.45f));
        }
        if (a.field_53410) {
            stack.method_46416(0.0f, 0.125f, 0.0f);
        }
        stack.method_22905(unit, a.field_53410 ? unit * 0.81f : unit, unit);
        nodes.method_73483(stack, class_12249.method_75994((class_2960)WHITE), (pose, out) -> Toys.draw(new ToyRenderer(pose, out, light, preview != null), toy, time, phase, walk, jump));
        stack.method_22909();
        return true;
    }

    private ToyRenderer(class_4587.class_4665 root, class_4588 out, int light, boolean lobby) {
        this.lobby = lobby;
        this.out = out;
        this.light = light;
        this.poses.method_23760().method_66521(root);
    }

    @Override
    public void pivot(float x, float y, float z, float pitch, float yaw, float roll) {
        this.poses.method_22903();
        this.poses.method_46416(x, y, z);
        this.poses.method_22907((Quaternionfc)new Quaternionf().rotationYXZ(yaw, pitch, roll));
    }

    @Override
    public void end() {
        this.poses.method_22909();
    }

    @Override
    public void box(float x, float y, float z, float w, float h, float d, int rgb) {
        if (this.lobby && y < -4.0f && x == 0.0f && z >= 1.0f) {
            float k = y < -7.0f ? 0.7f : 0.33f;
            rgb = (int)((float)(rgb >> 16) * (1.0f - k) + 64.0f * k) << 16 | (int)((float)(rgb >> 8 & 0xFF) * (1.0f - k) + 246.0f * k) << 8 | (int)((float)(rgb & 0xFF) * (1.0f - k) + 255.0f * k);
        }
        class_4587.class_4665 pose = this.poses.method_23760();
        for (int[] face : FACES) {
            for (int i = 0; i < 4; ++i) {
                int n = face[i];
                this.out.method_56824(pose, x + ((n & 1) == 0 ? -w : w) * 0.5f, y + ((n & 2) == 0 ? -h : h) * 0.5f, z + ((n & 4) == 0 ? -d : d) * 0.5f).method_39415(0xFF000000 | rgb).method_22913(0.5f, 0.5f).method_22922(class_4608.field_21444).method_60803(this.light).method_60831(pose, (float)face[4], (float)face[5], (float)face[6]);
            }
        }
    }

    private static final class Preview
    extends class_10055 {
        int toy;
        float jump;
        float radiusScale;

        private Preview() {
        }
    }
}

