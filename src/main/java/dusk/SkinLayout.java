/*
 * Decompiled with CFR 0.152.
 */
package dusk;

public final class SkinLayout {
    public static float trim(String string, float f, float f2, int n) {
        if (!"Custom Skins".equals(string) || f <= 0.0f) {
            return 0.0f;
        }
        return Math.min(Math.max(0.0f, f - 36.0f), Math.max(0.0f, f2 - (float)n + 2.0f));
    }
}

