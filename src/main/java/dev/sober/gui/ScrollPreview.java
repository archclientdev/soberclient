/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.ModulePreview;
import dev.sober.module.Module;
import dusk.Plates;
import net.minecraft.class_332;

public class ScrollPreview {
    public static void draw(class_332 class_3322, Module module, float f, float f2, float f3, float f4, float f5) {
        if (module instanceof Plates) {
            int n = Math.round(f);
            int n2 = Math.round(f2);
            int n3 = Math.round(f3);
            int n4 = Math.round(f4);
            class_3322.method_25294(n, n2, n + n3, n2 + n4, Math.round(f5 * 180.0f) << 24 | 0x151C2D);
            Plates.preview(class_3322, n, n2, n3, n4);
        } else {
            ModulePreview.draw(class_3322, module, f, f2, f3, f4, f5);
        }
    }
}

