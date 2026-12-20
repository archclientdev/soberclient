/*
 * Decompiled with CFR 0.152.
 */
package dusk.gifts;

public final class Wrap {
    public int torn;
    private double oldX;
    private double oldY;
    private boolean inside;

    public int progress() {
        return Integer.bitCount(this.torn);
    }

    public void move(double x, double y) {
        if (Math.abs(x) > 46.0 || Math.abs(y) > 39.0) {
            this.inside = false;
            return;
        }
        if (this.inside && Math.hypot(x - this.oldX, y - this.oldY) > 0.15) {
            int a = Math.clamp((long)((int)((this.oldX + 40.0) / 5.0)), 0, 15);
            int b = Math.clamp((long)((int)((x + 40.0) / 5.0)), 0, 15);
            for (int i = Math.min(a, b); i <= Math.max(a, b); ++i) {
                this.torn |= 1 << i;
            }
        }
        this.oldX = x;
        this.oldY = y;
        this.inside = true;
    }
}

