/*
 * Decompiled with CFR 0.152.
 */
package dusk.toys;

public final class Toys {
    private static final int INK = 2432820;
    private static final int CREAM = 16772555;
    private static final int GOLD = 16759877;
    private static final int RED = 14829894;
    private static final int ICE = 8975855;
    private static final int[] MAIN = new int[]{12349509, 16771308, 12286288, 16774884, 15234871, 3556456};
    private static final int[] TRIM = new int[]{8929830, 14981548, 7750445, 3617091, 7484717, 16755778};
    private static final int[] ACCENT = new int[]{16171659, 16756423, 16770238, 10478781, 16772046, 16315369};
    private static final int[] SIDES = new int[]{-1, 1};

    private static float sin(float a) {
        return (float)Math.sin(a);
    }

    public static void draw(Mesh m, int id, float t, float phase, float speed, float jump) {
        if (id >= 6) {
            Toys.holiday(m, id == 7, t, phase, speed, jump);
            return;
        }
        int base = MAIN[id];
        int dark = TRIM[id];
        int accent = ACCENT[id];
        float step = Toys.sin(phase) * speed * (1.0f - jump);
        float breath = Toys.sin(t * 2.7f + (float)id);
        float stride = step * (id == 3 ? 0.88f : (id == 4 ? 0.66f : (id == 5 ? 0.96f : 0.78f)));
        float lift = (float)(8.0 * Math.cos(stride) + 4.56 * Math.abs(Math.sin(stride)) - 8.0) * (1.0f - jump) + jump * 1.36f;
        m.pivot(0.0f, lift, 0.0f, 0.0f, 0.0f, 0.0f);
        for (int s : SIDES) {
            m.pivot((float)s * 2.85f, 8.0f, 0.0f, (float)s * stride + (s == 1 ? -0.86f : 0.48f) * jump, 0.0f, (float)s * jump * 0.18f);
            m.box(0.0f, -3.0f, 0.0f, 4.6f, 6.0f, 4.8f, id == 0 ? base : dark);
            m.box(0.0f, -6.35f, 1.0f, 5.0f, 3.3f, 7.0f, base);
            m.box(0.0f, -7.45f, 1.0f, 5.15f, 1.1f, 7.12f, dark);
            m.box(0.0f, -6.0f, 4.55f, 3.4f, 1.45f, 0.5f, accent);
            m.end();
        }
        m.pivot(0.0f, 8.0f + 0.18f * breath, 0.0f, 0.0f, step * 0.13f, step * (id == 5 ? 0.2f : 0.05f));
        m.box(0.0f, 4.0f, 0.0f, 11.0f, 10.0f, 8.0f, base);
        m.box(0.0f, 3.0f, 4.0f, 7.0f, 6.0f, 1.0f, accent);
        if (id == 0) {
            m.box(0.0f, 2.0f, -4.5f, 4.0f, 4.0f, 3.0f, accent);
        } else {
            m.pivot(0.0f, 2.0f, -4.0f, 0.45f + 0.2f * breath + 0.3f * jump, 0.5f * Toys.sin(t * 3.0f) + 0.4f * step, 0.0f);
            if (id == 4) {
                m.box(0.0f, 0.0f, -4.0f, 5.0f, 5.0f, 9.0f, base);
                m.box(0.0f, 1.0f, -10.0f, 4.0f, 4.0f, 4.0f, 16772555);
            } else {
                m.box(0.0f, 0.0f, -1.0f, 4.0f, 4.0f, 4.0f, id == 3 ? dark : 16772555);
            }
            m.end();
        }
        for (int s : SIDES) {
            m.pivot((float)s * 7.3f, 7.0f, 0.0f, (float)(-s) * stride - 0.28f * jump, 0.0f, (float)s * (0.1f + jump * (id == 5 ? 1.55f : 1.03f) + breath * (id == 5 ? 0.25f : 0.05f)));
            m.box(0.0f, -3.0f, 0.0f, id == 5 ? 3.0f : 4.0f, 8.0f, 5.0f, id == 3 ? dark : base);
            m.box(0.0f, -6.0f, 0.0f, 4.4f, 3.7f, 5.4f, id == 3 ? dark : base);
            m.box(0.0f, -6.0f, 2.75f, 2.5f, 2.2f, 0.5f, accent);
            m.end();
        }
        m.pivot(0.0f, 9.0f, 0.0f, 0.045f * breath - 0.13f * jump, 0.115f * Toys.sin(t * 1.7f), -0.08f * step);
        m.box(0.0f, 6.0f, 0.0f, 15.0f, 11.0f, 12.0f, base);
        m.box(0.0f, 11.0f, 0.0f, 13.0f, 2.0f, 10.0f, base);
        for (int s : SIDES) {
            m.pivot(s * 5, 11.0f, 0.0f, 0.15f * step, 0.0f, (float)(-s) * (0.18f + 0.09f * breath + 0.29f * jump));
            if (id == 1) {
                m.box(0.0f, 4.0f, 0.0f, 4.0f, 10.0f, 3.0f, base);
                m.box(0.0f, 4.0f, 1.55f, 2.0f, 7.0f, 1.0f, accent);
                m.box(0.0f, 9.0f, 0.0f, 3.0f, 1.0f, 3.0f, base);
            } else if (id == 2) {
                m.box(0.0f, 3.0f, 0.0f, 1.8f, 7.0f, 2.0f, dark);
                m.box((float)s * 1.5f, 3.0f, 0.0f, 4.0f, 1.7f, 2.0f, dark);
                m.box(s * 3, 4.0f, 0.0f, 1.5f, 3.0f, 2.0f, dark);
                m.box(s * 3, -2.0f, 0.0f, 5.0f, 3.0f, 3.0f, base);
                m.box(s * 3, -2.0f, 1.5f, 3.0f, 1.0f, 1.0f, accent);
            } else if (id == 4) {
                for (int i = 0; i < 3; ++i) {
                    m.box(0.0f, 2 * i, 0.0f, 6 - i * 2, 2.0f, 4.0f, i == 2 ? dark : base);
                }
                m.box(0.0f, 1.0f, 2.0f, 3.0f, 2.0f, 1.0f, 16772555);
            } else if (id != 5) {
                m.box(s, 0.0f, 0.0f, 5.0f, 5.0f, 4.0f, id == 3 ? dark : base);
                m.box(s, 0.0f, 2.0f, 3.0f, 3.0f, 1.0f, id == 3 ? 2432820 : 15901571);
            }
            m.end();
            if (id == 3 || id == 5) {
                m.box((float)s * 3.45f, 5.0f, 6.0f, 6.0f, 7.0f, 1.0f, id == 3 ? dark : 16772555);
            }
            if (id == 4) {
                m.box(s * 4, 3.0f, 6.0f, 6.0f, 4.0f, 1.0f, 16772555);
            }
            m.box(s * 5, 4.0f, 6.7f, 2.0f, 1.0f, 1.0f, 15962515);
            float eye = Toys.sin(t * 3.0f + (float)id) > 0.991f ? 0.55f : 2.7f;
            m.box((float)s * 3.65f, 6.5f, 7.0f, 2.25f, eye, 1.0f, 2432820);
            if (!(eye > 1.0f)) continue;
            m.box((float)s * 3.65f - 0.4f, 7.1f, 7.55f, 0.85f, 0.85f, 0.4f, 0xFFFFFF);
        }
        if (id == 5) {
            m.box(0.0f, 5.0f, 7.6f, 4.0f, 2.0f, 3.0f, 16759877);
            m.box(0.0f, 4.0f, 8.0f, 3.0f, 1.0f, 2.0f, dark);
        } else {
            m.box(0.0f, 3.6f, 7.0f, 6.0f, 4.0f, 3.0f, id == 0 ? accent : 16772555);
            m.box(0.0f, 4.8f, 8.7f, 3.0f, 2.0f, id == 2 ? 2.0f : 1.0f, id == 2 ? 14829894 : (id == 1 ? dark : 2432820));
            m.box(0.0f, 3.5f, 8.6f, 0.6f, 1.4f, 0.45f, 2432820);
            for (int s : SIDES) {
                m.box((float)s * 0.8f, 2.9f, 8.6f, 1.4f, 0.5f, 0.45f, 2432820);
            }
            if (id == 1) {
                m.box(0.0f, 2.1f, 8.6f, 1.6f, 1.1f, 0.7f, 0xFFFFFF);
            }
        }
        m.end();
        m.end();
        m.end();
    }

    private static void holiday(Mesh m, boolean elf, float t, float phase, float speed, float jump) {
        int coat = elf ? 0x258252 : 13118777;
        int fur = elf ? 14829894 : 16775146;
        int skin = 16760721;
        int boot = 3548728;
        float breath = Toys.sin(t * 3.0f);
        float step = Toys.sin(phase) * speed * (1.0f - jump);
        float stride = step * (elf ? 0.89f : 0.72f);
        float lift = (float)(8.0 * Math.cos(stride) + 4.56 * Math.abs(Math.sin(stride)) - 8.0) * (1.0f - jump) + jump * 1.36f;
        m.pivot(0.0f, lift, 0.0f, 0.0f, 0.0f, 0.0f);
        for (int s : SIDES) {
            m.pivot((float)s * 2.85f, 8.0f, 0.0f, (float)s * stride + (s == 1 ? -0.86f : 0.48f) * jump, 0.0f, (float)s * jump * 0.18f);
            m.box(0.0f, -3.0f, 0.0f, 4.6f, 6.0f, 5.0f, elf ? 16772555 : coat);
            if (elf) {
                for (int i = 1; i < 4; ++i) {
                    m.box(0.0f, (float)(-i) * 1.5f, 0.0f, 4.7f, 0.8f, 5.1f, 14829894);
                }
            }
            m.box(0.0f, -6.4f, 1.0f, 5.0f, 3.2f, 7.12f, boot);
            m.box(0.0f, -5.0f, 0.0f, 5.2f, 1.1f, 5.6f, elf ? coat : fur);
            if (elf) {
                m.box(0.0f, -5.8f, 4.3f, 1.6f, 1.6f, 1.6f, 16759877);
            }
            m.end();
        }
        m.pivot(0.0f, 8.0f + 0.16f * breath, 0.0f, 0.0f, step * 0.13f, step * 0.06f);
        float w = elf ? 10.0f : 13.0f;
        m.box(0.0f, 4.0f, 0.0f, w, 10.0f, 9.0f, coat);
        m.box(0.0f, 0.0f, 0.0f, w + 0.4f, 1.8f, 9.4f, fur);
        m.box(0.0f, 4.0f, 4.6f, 1.6f, 8.0f, 1.0f, fur);
        m.box(0.0f, 2.5f, 0.0f, w + 0.6f, 2.0f, 10.0f, boot);
        m.box(0.0f, 2.5f, 5.3f, 3.8f, 2.8f, 1.0f, 16759877);
        m.box(0.0f, 2.5f, 5.9f, 2.0f, 1.4f, 0.3f, boot);
        for (int s : SIDES) {
            m.pivot((float)s * (w / 2.0f + 1.6f), 7.0f, 0.0f, (float)(-s) * stride - 0.34f * jump, 0.0f, (float)s * (0.12f + 0.07f * breath + jump * (elf ? 1.48f : 1.1f)));
            m.box(0.0f, -2.0f, 0.0f, 4.0f, 7.0f, 5.0f, coat);
            m.box(0.0f, -5.0f, 0.0f, 4.5f, 2.0f, 5.5f, fur);
            m.box(0.0f, -7.0f, 0.0f, 4.0f, 3.0f, 4.0f, elf ? 14829894 : boot);
            m.end();
        }
        m.pivot(0.0f, 9.0f, 0.0f, 0.04f * breath - 0.13f * jump, 0.1f * Toys.sin(t * 2.0f), -0.09f * step);
        m.box(0.0f, 6.0f, 0.0f, 15.0f, 11.0f, 12.0f, skin);
        m.box(0.0f, 7.0f, -4.0f, 15.4f, 9.0f, 5.0f, elf ? 10242341 : fur);
        for (int s : SIDES) {
            if (elf) {
                m.pivot(s * 7, 6.0f, 0.0f, 0.0f, 0.0f, (float)s * (0.47f + breath * 0.08f));
                m.box((float)s * 1.5f, 0.0f, 0.0f, 4.0f, 3.0f, 2.0f, skin);
                m.box(s * 4, 0.0f, 0.0f, 2.0f, 1.6f, 2.0f, skin);
                m.end();
                m.box(s * 5, 9.0f, 6.0f, 4.0f, 2.0f, 1.0f, 10242341);
            } else {
                m.box(s * 6, 3.0f, 6.0f, 3.0f, 5.0f, 2.0f, fur);
                m.box((float)s * 3.6f, 8.0f, 6.0f, 3.5f, 1.0f, 1.0f, fur);
            }
            m.box((float)s * 3.6f, 6.4f, 6.5f, 2.0f, 2.2f, 1.0f, 2432820);
            m.box((float)s * 3.6f - 0.4f, 7.0f, 7.1f, 0.8f, 0.8f, 0.4f, 0xFFFFFF);
            m.box((float)s * 4.8f, 4.6f, 7.0f, 2.0f, 1.0f, 1.0f, 15892856);
        }
        if (!elf) {
            for (int i = 0; i < 3; ++i) {
                m.box(0.0f, 2 - 2 * i, 6.0f, 13 - 3 * i, 2.4f, 3.0f, fur);
            }
            m.box(0.0f, 3.5f, 7.0f, 10.0f, 2.0f, 2.0f, 0xFFFFFF);
        }
        m.box(0.0f, 4.8f, 7.0f, 2.6f, 1.8f, 2.6f, 15566692);
        m.box(0.0f, 2.5f, elf ? 6.2f : 7.7f, 2.8f, 0.7f, 0.6f, 8533043);
        m.box(0.0f, 10.8f, 0.0f, 16.0f, 2.6f, 13.0f, fur);
        m.box(0.0f, 13.0f, 0.0f, 13.0f, 3.0f, 11.0f, coat);
        m.pivot(0.0f, 14.0f, 0.0f, 0.2f * step, 0.0f, 0.1f * breath + 0.25f * jump);
        for (int i = 0; i < 4; ++i) {
            m.box((float)i * 1.7f, (float)i * 1.3f, 0.0f, 10 - i * 2, 2.0f, 9 - i * 2, coat);
        }
        m.box(8.0f, 3.0f, 0.0f, 3.5f, 3.5f, 3.5f, elf ? 16759877 : fur);
        m.end();
        m.end();
        m.end();
        m.end();
    }

    public static interface Mesh {
        public void pivot(float var1, float var2, float var3, float var4, float var5, float var6);

        public void end();

        public void box(float var1, float var2, float var3, float var4, float var5, float var6, int var7);
    }
}

