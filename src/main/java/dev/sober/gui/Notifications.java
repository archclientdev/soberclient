/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_5481
 */
package dev.sober.gui;

import dev.sober.module.Module;
import java.util.List;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5481;

public final class Notifications {
    private static final int WIDTH = 228;
    private static final int MAX_VISIBLE = 3;
    private static final float OPEN = 0.55f;
    private static final float CLOSE = 0.38f;
    private static final String BOLD = "inter-bold.ttf";
    private static final String REG = "inter-regular.ttf";

    private Notifications() {
    }

    public static void push(String string, String string2, Type type) {
    }

    public static void toggled(Module module) {
    }

    private static void add(Entry entry) {
    }

    private static void sound(class_310 class_3102, Module module, Type type) {
    }

    private static float clamp(float f) {
        return 0.0f;
    }

    private static float easeOutCubic(float f) {
        return 0.0f;
    }

    private static float spring(float f) {
        return 0.0f;
    }

    private static int withAlpha(int n, float f) {
        return 0;
    }

    public static void render(class_332 class_3322) {
    }

    public static void render(class_332 class_3322, boolean bl) {
    }

    private static void drawToggle(class_332 class_3322, Entry entry, int n, int n2, int n3, float f) {
    }

    private static void drawMessage(class_332 class_3322, class_327 class_3272, Entry entry, List<class_5481> list, int n, int n2, int n3, float f) {
    }

    private static /* synthetic */ void lambda$toggled$1(Module module, boolean bl, Module module2) {
    }

    private static /* synthetic */ void lambda$push$0(String string, String string2, Type type, class_310 class_3102) {
    }

    public static enum Type {
        INFO(0),
        SUCCESS(-11746422),
        WARNING(-1525686),
        ERROR(-2075307);

        final int color;

        private Type(int n2) {
            this.color = n2;
        }
    }

    private static final class Entry {
        final String title;
        final String message;
        final Type type;
        final float duration;
        float age;
        float shownY = 6.0f;
        float flip = 1.0f;
        float bump;
        int count = 1;
        boolean toggle;
        boolean on;
        class_2960 icon;

        Entry(String string, String string2, Type type, float f) {
            this.title = string;
            this.message = string2;
            this.type = type;
            this.duration = f;
        }
    }
}

