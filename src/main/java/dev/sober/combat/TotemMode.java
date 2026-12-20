/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.combat;

public enum TotemMode {
    ALWAYS("Always"),
    ON_POP("On Pop");

    private final String label;

    private TotemMode(String label) {
        this.label = label;
    }

    public String toString() {
        return this.label;
    }
}

