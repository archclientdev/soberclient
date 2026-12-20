/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import dev.sober.gui.SettingsPane;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

final class NamedPresets {
    NamedPresets() {
    }

    static float width(String string, float f, boolean bl) {
        return Math.max(34.0f, (float)class_310.method_1551().field_1772.method_1727(string) * 0.9f + 2.0f);
    }

    static String fit(String string, float f, float f2, boolean bl) {
        return string;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void label(SettingsPane settingsPane, class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        class_327 class_3272 = class_310.method_1551().field_1772;
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        float f4 = NamedPresets.width(string, f3, bl);
        float f5 = (f4 - (float)class_3272.method_1727(string) * 0.9f) * 0.5f;
        matrix3x2fStack.pushMatrix();
        try {
            matrix3x2fStack.translate(f + f5, f2 - 0.25f);
            matrix3x2fStack.scale(0.9f, 0.9f);
            class_3322.method_25303(class_3272, string, 0, 0, n | 0xFF000000);
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
    }
}

