/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 */
package dev.sober.module;

import net.minecraft.class_1799;
import net.minecraft.class_2960;

public interface Presets {
    public int presetCount();

    public String presetName(int var1);

    public int presetColor(int var1);

    public boolean presetActive(int var1);

    public void selectPreset(int var1);

    public String presetDescription();

    default public class_2960 presetImage(int n) {
        return null;
    }

    default public class_1799 presetIcon(int n) {
        return class_1799.field_8037;
    }
}

