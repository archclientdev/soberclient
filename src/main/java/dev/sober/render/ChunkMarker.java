/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 */
package dev.sober.render;

import dev.sober.render.Glow;
import dev.sober.render.Render3D;
import net.minecraft.class_2902;
import net.minecraft.class_310;

public final class ChunkMarker {
    private ChunkMarker() {
    }

    public static double top(int cx, int cz) {
        class_310 mc = class_310.method_1551();
        int max = mc.field_1687.method_31607();
        for (int i = 0; i <= 16; i += 4) {
            for (int j = 0; j <= 16; j += 4) {
                max = Math.max(max, mc.field_1687.method_8624(class_2902.class_2903.field_13203, cx * 16 + Math.min(15, i), cz * 16 + Math.min(15, j)));
            }
        }
        return (double)max + 0.25;
    }

    public static void draw(Render3D r, int cx, int cz, double y, int rgb, float fill, float edge) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 == null || !mc.field_1687.method_2935().method_12123(cx, cz)) {
            return;
        }
        float x1 = (float)cx * 16.0f;
        float z1 = (float)cz * 16.0f;
        float x2 = x1 + 16.0f;
        float z2 = z1 + 16.0f;
        float fy = (float)y;
        if (fill > 0.003f) {
            float[] v = new float[]{x1, fy, z1, x2, fy, z1, x2, fy, z2, x1, fy, z2};
            int[] q = new int[]{0, 1, 2, 3};
            int c = Glow.argb(rgb, Math.min(1.0f, fill));
            int[] cols = new int[]{c, c, c, c};
            Glow.body = 1.0f;
            float keep = Glow.lightScale;
            Glow.lightScale = 0.35f;
            Glow.mesh(r, v, q, 1, cols, true);
            Glow.lightScale = keep;
            Glow.body = 0.5f;
        }
        if (edge > 0.003f) {
            float[] seg = new float[]{x1, fy, z1, x2, fy, z1, x2, fy, z1, x2, fy, z2, x2, fy, z2, x1, fy, z2, x1, fy, z2, x1, fy, z1};
            float[] al = new float[]{edge, edge, edge, edge};
            Glow.segments(r, seg, al, 4, rgb, 0.22f, 0.012f, true);
        }
    }
}

