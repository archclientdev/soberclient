/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package dusk.cord;

import dev.sober.gui.ScWidgets;
import dusk.cord.ClientWidgets;
import java.util.List;
import net.minecraft.class_332;

public final class ScHudInput {
    private ScHudInput() {
    }

    public static void editor(class_332 class_3322, int n, int n2) {
        try {
            ClientWidgets.editor(class_3322, n, n2);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        try {
            ScWidgets.editor(class_3322, n, n2);
        }
        catch (RuntimeException runtimeException) {
            System.err.println("[Sober] SC HUD editor: " + String.valueOf(runtimeException));
        }
    }

    public static boolean grab(int n, int n2) {
        try {
            if (ScWidgets.grab(n, n2)) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return ClientWidgets.grab(n, n2);
    }

    public static List<Object> soundsOnly(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return List.of(object6);
    }

    public static boolean scroll(int n, int n2, double d) {
        try {
            if (ScWidgets.scroll(n, n2, d)) {
                return true;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return ClientWidgets.scroll(n, n2, d);
    }
}

