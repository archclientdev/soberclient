/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.util;

import dev.sober.gui.Notifications;

public final class Chat {
    private Chat() {
    }

    public static void info(String string, String string2) {
        Notifications.push(string, string2, Notifications.Type.INFO);
    }

    public static void success(String string, String string2) {
        Notifications.push(string, string2, Notifications.Type.SUCCESS);
    }

    public static void warning(String string, String string2) {
        Notifications.push(string, string2, Notifications.Type.WARNING);
    }

    public static void error(String string, String string2) {
        Notifications.push(string, string2, Notifications.Type.ERROR);
    }
}

