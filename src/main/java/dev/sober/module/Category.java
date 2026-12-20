/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.module;

public enum Category {
    BASE_FINDING("Base Finding"),
    DONUT("Donut"),
    COMBAT("Combat"),
    VISUALS("Visuals"),
    MOVEMENT("AC OFF"),
    CLIENT("Client"),
    CONFIG("Config"),
    EMODES("Emotes"),
    PLAYER("Player"),
    PACKS("Packs");

    public final String title;

    private Category(String string2) {
        this.title = string2;
    }
}

