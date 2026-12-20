/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 */
package dusk.toys;

import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;

final class Stage {
    private final class_4587.class_4665 pose;
    private final class_4588 out;
    private final int tint;
    private static final float TAU = (float)Math.PI * 2;

    private Stage(class_4587.class_4665 p, class_4588 out, int tint) {
        this.pose = p;
        this.out = out;
        this.tint = tint;
    }

    private static int blend(int a, int b, float f) {
        int rgb = 0;
        for (int i = 0; i <= 16; i += 8) {
            rgb |= Math.round((float)(a >> i & 0xFF) * (1.0f - f) + (float)(b >> i & 0xFF) * f) << i;
        }
        return rgb;
    }

    private void point(float angle, float radius, float y, int color) {
        this.out.method_56824(this.pose, radius * (float)Math.cos(angle), y, radius * (float)Math.sin(angle)).method_39415(0xFF000000 | color).method_22913(0.5f, 0.5f).method_22922(class_4608.field_21444).method_60803(0xF000F0).method_60831(this.pose, 0.0f, 1.0f, 0.0f);
    }

    private void band(float r, float h, float R, float H, int a, int b, float start, float span, int n) {
        for (int i = 0; i < n; ++i) {
            float u = start + span * (float)i / (float)n;
            float v = start + span * (float)(i + 1) / (float)n;
            this.point(u, r, h, a);
            this.point(v, r, h, a);
            this.point(v, R, H, b);
            this.point(u, R, H, b);
        }
    }

    private void ring(float r, float R, int a, int b) {
        this.band(r, 0.0f, R, 0.0f, a, b, 0.0f, (float)Math.PI * 2, 96);
    }

    static void draw(class_4587.class_4665 p, class_4588 v, int tint, float jump, float t, float scale) {
        new Stage(p, v, tint).draw(jump, t, scale);
    }

    private void draw(float jump, float t, float scale) {
        int core = 0xFAFFFF;
        int cyan = 1698559;
        int steel = 6321557;
        int shadow = Stage.blend(3579840, core, jump * 0.9f);
        float foot = 0.28f * scale;
        this.ring(0.0f, foot, shadow, Stage.blend(shadow, core, 0.38f));
        this.ring(foot, 0.59f * scale, Stage.blend(shadow, core, 0.38f), core);
        this.ring(0.59f * scale, 1.14f, core, 0xDDFFFF);
        this.ring(1.14f, 1.24f, 0xDDFFFF, cyan);
        this.ring(1.24f, 1.28f, cyan, 1994650);
        this.band(1.28f, 0.0f, 1.36f, 0.06f, 2307408, steel, 0.0f, (float)Math.PI * 2, 96);
        this.band(1.36f, 0.06f, 1.42f, 0.065f, 0xFFFFFF, cyan, 0.0f, (float)Math.PI * 2, 96);
        this.band(1.42f, 0.065f, 1.68f, 0.05f, 3688809, 1582649, 0.0f, (float)Math.PI * 2, 96);
        this.band(1.68f, 0.05f, 1.71f, 0.0f, steel, 1648185, 0.0f, (float)Math.PI * 2, 96);
        this.band(1.71f, 0.0f, 1.68f, -0.19f, 3428197, 1056053, 0.0f, (float)Math.PI * 2, 96);
        this.band(1.68f, -0.19f, 1.55f, -0.22f, cyan, steel, 0.0f, (float)Math.PI * 2, 96);
        for (int i = 0; i < 20; ++i) {
            float a = (float)i * ((float)Math.PI * 2) / 20.0f;
            this.band(1.46f, 0.07f, 1.66f, 0.06f, 8623788, 4347249, a, 0.285f, 5);
            this.band(1.49f, 0.08f, 1.53f, 0.08f, 1652308, 1452354, a + 0.04f, 0.04f, 1);
            if (i % 2 != 0) continue;
            this.band(1.7f, -0.04f, 1.71f, -0.11f, core, cyan, a, 0.17f, 4);
        }
    }

    static void glow(class_4587.class_4665 p, class_4588 v, float t) {
        for (int i = 0; i < 24; ++i) {
            float x = (float)i / 12.0f - 1.0f;
            float z = x + 0.083333f;
            int a = (int)((double)(1.0f - x * x) * (125.0 + 18.0 * Math.sin(t * 3.0f + (float)i)));
            int b = (int)((double)(1.0f - z * z) * (125.0 + 18.0 * Math.sin(t * 3.0f + (float)i + 1.0f)));
            Stage.ray(p, v, x, 0.0f, a);
            Stage.ray(p, v, z, 0.0f, b);
            Stage.ray(p, v, z, 1.55f, 0);
            Stage.ray(p, v, x, 1.55f, 0);
        }
    }

    private static void ray(class_4587.class_4665 p, class_4588 v, float x, float y, int a) {
        v.method_56824(p, x * (1.16f - y * 0.15f), y, 0.28f).method_1336(14, 222, 255, a).method_22913(0.5f, 0.5f).method_22922(class_4608.field_21444).method_60803(0xF000F0).method_60831(p, 0.0f, 1.0f, 0.0f);
    }
}

