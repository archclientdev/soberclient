/*
 * Decompiled with CFR 0.152.
 */
package dusk.feather;

import java.util.Locale;

public enum WingDesign {
    SERAPH("Seraph", "Feathers", "Broad, soft angel feathers that glow at their edges", -790785, Kind.FEATHERS),
    RAVEN("Raven", "Feathers", "Dark, glossy feathers that shine in your colour", -12964516, Kind.FEATHERS),
    PHOENIX("Phoenix", "Fire", "Feathers of living flame that flicker and give off embers", -26035, Kind.FEATHERS),
    DRAGON("Dragon", "Scales", "Skin between long finger bones, with a claw and glowing veins", -7721147, Kind.MEMBRANE),
    BUTTERFLY("Fairy", "Fae", "Butterfly wings with an eye and white spots", -7359233, Kind.BUTTERFLY);

    private static final WingDesign[] ALL;
    public final String label;
    public final String family;
    public final String description;
    public final int accent;
    public final Kind kind;

    private WingDesign(String string2, String string3, String string4, int n2, Kind kind) {
        this.label = string2;
        this.family = string3;
        this.description = string4;
        this.accent = n2;
        this.kind = kind;
    }

    public boolean feathered() {
        return this.kind == Kind.FEATHERS;
    }

    public static String[] labels() {
        String[] stringArray = new String[ALL.length];
        for (int i = 0; i < ALL.length; ++i) {
            stringArray[i] = WingDesign.ALL[i].label;
        }
        return stringArray;
    }

    public static WingDesign byLabel(String string) {
        for (WingDesign wingDesign : ALL) {
            if (!wingDesign.label.equalsIgnoreCase(string)) continue;
            return wingDesign;
        }
        return switch (string == null ? "" : string.toLowerCase(Locale.ROOT)) {
            case "nocturne" -> RAVEN;
            case "butterfly" -> BUTTERFLY;
            default -> SERAPH;
        };
    }

    public int index() {
        return this.ordinal();
    }

    public static WingDesign at(int n) {
        return ALL[Math.floorMod(n, ALL.length)];
    }

    static {
        ALL = WingDesign.values();
    }

    public static enum Kind {
        FEATHERS,
        MEMBRANE,
        BUTTERFLY;

    }
}

