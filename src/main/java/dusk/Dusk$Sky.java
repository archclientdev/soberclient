/*
 * Decompiled with CFR 0.152.
 */
package dusk;

import dusk.Panorama;

public enum Dusk$Sky {
    WinterVeil,
    Andromeda,
    SolarParade,
    AuroraFjord,
    PeachSorbet,
    BloodEclipse,
    JadeTempest,
    SakuraMoon,
    OceanofStars,
    GoldenHour;

    private static final String[] TITLES;

    public String toString() {
        return TITLES[this.ordinal()];
    }

    static {
        TITLES = Panorama.labels();
    }
}

