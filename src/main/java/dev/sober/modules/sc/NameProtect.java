/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package dev.sober.modules.sc;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import java.util.Locale;
import net.minecraft.class_310;

public final class NameProtect
extends Module {
    private static NameProtect instance;
    private static String real;
    public final Setting<String> fakeName;

    public NameProtect() {
        super("Name Protect", "Hides your Minecraft username and shows the name you type below everywhere instead. Only changes what you see.", Category.CLIENT);
        this.group("Customize Your Name");
        this.fakeName = this.add(new StringSetting("Fake Name", "The name shown instead of your username.", "Player"));
        instance = this;
    }

    private static String realName() {
        if (real == null) {
            try {
                String string = class_310.method_1551().method_1548().method_1676();
                if (string != null && !string.isBlank()) {
                    real = string;
                }
            }
            catch (LinkageError | RuntimeException throwable) {
                // empty catch block
            }
        }
        return real;
    }

    public static String replace(String string) {
        NameProtect nameProtect = instance;
        if (nameProtect == null || string == null || string.isEmpty() || !nameProtect.isActive()) {
            return string;
        }
        String string2 = NameProtect.realName();
        if (string2 == null || string.length() < string2.length()) {
            return string;
        }
        String string3 = nameProtect.fakeName.get();
        if (string3 == null || string3.isEmpty()) {
            string3 = "Player";
        }
        String string4 = string2.toLowerCase(Locale.ROOT);
        if (string3.toLowerCase(Locale.ROOT).contains(string4)) {
            return string;
        }
        int n = NameProtect.indexOfIgnoreCase(string, string2, 0);
        if (n < 0) {
            return string;
        }
        StringBuilder stringBuilder = new StringBuilder(string.length() + 8);
        int n2 = 0;
        while (n >= 0) {
            stringBuilder.append(string, n2, n).append(string3);
            n2 = n + string2.length();
            n = NameProtect.indexOfIgnoreCase(string, string2, n2);
        }
        return stringBuilder.append(string, n2, string.length()).toString();
    }

    private static int indexOfIgnoreCase(String string, String string2, int n) {
        int n2 = string.length() - string2.length();
        for (int i = n; i <= n2; ++i) {
            if (!string.regionMatches(true, i, string2, 0, string2.length())) continue;
            return i;
        }
        return -1;
    }
}

