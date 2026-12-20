/*
 * Decompiled with CFR 0.152.
 */
package dusk.festive;

import java.util.Arrays;

public enum HatDesign {
    SANTA("Santa", false),
    ELF("Elf", false),
    FROST("Frost", true),
    REINDEER("Reindeer", false),
    BEANIE("Beanie", true);

    public final String label;
    public final boolean tinted;

    private HatDesign(String string2, boolean bl) {
        this.label = string2;
        this.tinted = bl;
    }

    public static String[] labels() {
        return (String[])Arrays.stream(HatDesign.values()).map(hatDesign -> hatDesign.label).toArray(String[]::new);
    }

    public static HatDesign byLabel(String string) {
        for (HatDesign hatDesign : HatDesign.values()) {
            if (!hatDesign.label.equals(string)) continue;
            return hatDesign;
        }
        return SANTA;
    }

    boolean cone() {
        return this == SANTA || this == ELF || this == FROST;
    }
}

