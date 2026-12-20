/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11245
 *  net.minecraft.class_11540
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 */
package dusk;

import dusk.Dusk;
import java.util.List;
import net.minecraft.class_11245;
import net.minecraft.class_11540;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

public final class LiveGlint {
    private static final Object KEY = new Object();
    private static class_1799 sword;
    private static boolean building;
    private static boolean drawing;

    public static int mode(int n) {
        return drawing && n == 0 ? 0 : Dusk.mode(n);
    }

    public static boolean sample(Object object) {
        return building && object == sword;
    }

    public static void tag(class_11245 class_112452) {
        if (building) {
            class_112452.method_72121().method_70946(KEY);
        }
    }

    public static void start(class_11540 class_115402) {
        List list;
        Object object = class_115402.method_72239();
        drawing = object instanceof List && !(list = (List)object).isEmpty() && list.getLast() == KEY;
    }

    public static void stop() {
        drawing = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(class_332 class_3322, int n, int n2, int n3) {
        if (sword == null) {
            sword = new class_1799((class_1935)class_1802.field_22022);
        }
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        try {
            matrix3x2fStack.translate((float)n, (float)n2);
            matrix3x2fStack.scale((float)n3 / 16.0f, (float)n3 / 16.0f);
            building = true;
            class_3322.method_51427(sword, 0, 0);
        }
        finally {
            building = false;
            matrix3x2fStack.popMatrix();
        }
    }
}

