/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_11909
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_437
 *  org.joml.Matrix3x2fStack
 */
package dusk.gifts;

import dev.sober.gui.MenuFace;
import dusk.cord.LobbyGlass;
import dusk.gifts.PackLoot;
import dusk.gifts.Reel;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.class_10799;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11909;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_437;
import org.joml.Matrix3x2fStack;

public final class Packs {
    private static final String[] names;
    private double soundAt;
    private final double[] tears = new double[16];
    private int previous = -1;
    private static final class_2960 glass;
    private static final class_2960[] box;
    private static final int[] color;
    private static final Packs pane;
    private static final class_2960[] lids;
    private static final class_2960[] open;
    private static class_437 owner;
    private static float left;
    private static float top;
    private static float right;
    private static float bottom;
    private final ArrayList<Scrap> scraps = new ArrayList();
    private final Random random = new Random();

    private static void sound(class_3414 e, float pitch, float gain) {
        class_310.method_1551().method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)e, (float)pitch, (float)gain));
    }

    public static void reset() {
        owner = null;
    }

    public static boolean press(class_437 s, class_11909 e) {
        if (s != owner || e.method_74245() != 0 || e.comp_4798() < (double)left || e.comp_4798() >= (double)right || e.comp_4799() < (double)top || e.comp_4799() >= (double)bottom) {
            return false;
        }
        if (PackLoot.reel.phase == 1 || PackLoot.reel.phase == 2) {
            return false;
        }
        PackLoot.reel.spin(Packs.clock());
        return true;
    }

    private static double clock() {
        return (double)System.nanoTime() * 1.0E-9;
    }

    private static boolean in(double x, double y, int a, int b, int w, int h) {
        return x >= (double)a && x < (double)(a + w) && y >= (double)b && y < (double)(b + h);
    }

    private static void label(class_332 class_3322, String string, int n, int n2, int n3) {
        MenuFace.centered(class_3322, string, n, n2, n3);
    }

    private static void card(class_332 g, int x, int y, int w, int h, boolean on) {
        if (h > 25) {
            g.method_51448().pushMatrix();
            g.method_51448().translate((float)x, (float)y);
            g.method_51448().scale((float)w / 240.0f, 1.0f);
            LobbyGlass.lens(g, 0, 0, 240, h);
            g.method_51448().popMatrix();
        }
        int r = Math.min(9, h / 2);
        for (int j = 0; j < 3; ++j) {
            for (int i = 0; i < 3; ++i) {
                int dh;
                int dx;
                int n = i == 0 ? 0 : (dx = i == 1 ? r : w - r);
                int dy = j == 0 ? 0 : (j == 1 ? r : h - r);
                int dw = i == 1 ? w - r * 2 : r;
                int n2 = dh = j == 1 ? h - r * 2 : r;
                if (dw <= 0 || dh <= 0) continue;
                g.method_25293(class_10799.field_56883, glass, x + dx, y + dy, (float)i * 40.0f, (float)j * 40.0f, dw, dh, 40, 40, 120, 120, on ? -1 : -813135736);
            }
        }
    }

    private static void chip(class_332 g, String text, int x, int y, int w, boolean on) {
        Packs.card(g, x, y, w, 19, on);
        Packs.label(g, text, x + w / 2, y + 6, on ? -1 : -2171170);
    }

    private void spray(double t, float x, float y, int n, int c) {
        for (int i = 0; i < n; ++i) {
            this.scraps.add(new Scrap(t, x, y, this.random.nextFloat(-100.0f, 100.0f), this.random.nextFloat(-148.0f, -32.0f), i % 5 == 0 ? -10121 : c));
        }
    }

    private void particles(class_332 g, double t) {
        this.scraps.removeIf(p -> t - p.time > 0.8);
        for (Scrap p2 : this.scraps) {
            float f = (float)(t - p2.time);
            g.method_51448().pushMatrix();
            g.method_51448().translate(p2.x + p2.vx * f, p2.y + p2.vy * f + 180.0f * f * f);
            g.method_51448().rotate(f * 12.0f + p2.vx);
            g.method_25294(-2, -1, 3, 2, p2.tint);
            g.method_25294(-2, -1, 2, 0, 0x77FFFFFF);
            g.method_51448().popMatrix();
        }
    }

    private void prize(class_332 g, int i, int x, int y, int w, int h) {
        int tw = Reel.foil(i) ? 128 : 2048;
        int th = tw == 128 ? 128 : 1024;
        g.method_25294(x - 1, y - 1, x + w + 1, y + h + 1, -1);
        g.method_25293(class_10799.field_56883, PackLoot.tex(i), x, y, 0.0f, 0.0f, w, h, tw, th, tw, th, -1);
    }

    private void present(class_332 g, int i, float x, float y, float size, int torn) {
        g.method_51448().pushMatrix();
        g.method_51448().translate(x, y);
        g.method_51448().scale(size / 96.0f, size / 96.0f);
        if (torn == 0) {
            g.method_25290(class_10799.field_56883, box[i], -48, -48, 0.0f, 0.0f, 96, 96, 96, 96);
            double phase = Packs.clock() * 2.9 + (double)(i * 2);
            for (int star = 0; star < 3; ++star) {
                int sx = star == 0 ? -23 : (star == 1 ? 21 : 0);
                int sy = star == 2 ? -24 : 9;
                int z = (int)(3.7 * Math.max(0.0, Math.sin(phase + (double)(star * 2))));
                if (z <= 0) continue;
                g.method_25294(sx - z, sy, sx + z + 1, sy + 1, -1);
                g.method_25294(sx, sy - z, sx + 1, sy + z + 1, -1);
            }
        } else {
            g.method_25290(class_10799.field_56883, open[i], -48, -48, 0.0f, 0.0f, 96, 96, 96, 96);
            for (int k = 0; k < 16; ++k) {
                int l = k * 6 - 48;
                if ((torn & 1 << k) == 0) {
                    g.method_25290(class_10799.field_56883, box[i], l, -48, (float)k * 6.0f, 0.0f, 6, 96, 96, 96);
                    continue;
                }
                if (k <= 0 || k >= 15) continue;
                int edge = 13 + k * 7 % 12;
                float f = (float)((Packs.clock() - this.tears[k]) / 0.19);
                if (f >= 0.0f && f < 1.0f) {
                    g.method_51448().pushMatrix();
                    g.method_51448().translate((float)l + 3.0f, -9.0f);
                    g.method_51448().translate((float)(k < 8 ? -1 : 1) * f * 13.0f, -f * 18.0f);
                    g.method_51448().rotate((float)(k < 8 ? -1 : 1) * f * 0.7f);
                    g.method_51448().scale(1.0f - f * 0.78f, 1.0f - f);
                    g.method_25290(class_10799.field_56883, box[i], -3, -39, (float)l + 48.0f, 0.0f, 6, edge + 48, 96, 96);
                    g.method_51448().popMatrix();
                }
                for (int j = 0; j < 3; ++j) {
                    int ox = l + j * 2;
                    int oy = edge + (j == 1 ? -2 : 1);
                    g.method_25294(ox, oy, ox + 2, oy + 3, -4129);
                    g.method_25290(class_10799.field_56883, box[i], ox, oy + 3, (float)ox + 48.0f, (float)oy + 51.0f, 2, 45 - oy, 96, 96);
                }
            }
        }
        g.method_51448().popMatrix();
    }

    public static void draw(class_437 s, class_332 g, int x, int y, int w, int h, int mx, int my) {
        if (w <= 0 || h <= 0) {
            return;
        }
        float scale = Math.min((float)w / 330.0f, (float)h / 180.0f);
        float x0 = (float)x + (float)w * 0.5f;
        float y0 = (float)y + (float)h * 0.5f;
        g.method_44379(x, y, x + w, y + h);
        g.method_51448().pushMatrix();
        g.method_51448().translate(x0, y0);
        g.method_51448().scale(scale, scale);
        g.method_51448().translate(-165.0f, -90.0f);
        Matrix3x2fStack mat = g.method_51448();
        left = mat.m20() + 110.0f * mat.m00();
        right = mat.m20() + 220.0f * mat.m00();
        top = mat.m21() + 153.0f * mat.m11();
        bottom = mat.m21() + 172.0f * mat.m11();
        owner = s;
        pane.paint(g, ((float)mx - x0) / scale + 165.0f, ((float)my - y0) / scale + 90.0f);
        g.method_51448().popMatrix();
        g.method_44380();
    }

    private void paint(class_332 g, double x, double y) {
        double t = Packs.clock();
        double pos = PackLoot.reel.offset(t);
        int win = PackLoot.reel.stop % 3;
        Packs.card(g, 1, 1, 328, 178, false);
        if (this.previous != PackLoot.reel.phase) {
            if (PackLoot.reel.phase == 2) {
                Packs.sound(class_3417.field_26980, 1.25f, 0.45f);
            }
            this.previous = PackLoot.reel.phase;
        }
        if (PackLoot.reel.phase == 2) {
            int before = PackLoot.reel.wrap.torn;
            int count = PackLoot.reel.tear(t, (x - 165.0) * 0.89, (y - 82.0) * 0.89);
            if (count > 0) {
                for (int k = 0; k < 16; ++k) {
                    if (((before ^ PackLoot.reel.wrap.torn) & 1 << k) == 0) continue;
                    this.tears[k] = t;
                }
                this.spray(t, (float)x, (float)y, count * 5, color[win]);
                if (t > this.soundAt) {
                    Packs.sound(class_3417.field_14983, 1.15f + (float)PackLoot.reel.wrap.progress() * 0.04f, 0.32f);
                    this.soundAt = t + 0.085;
                }
            }
            if (PackLoot.reel.phase == 3) {
                this.spray(t, 165.0f, 88.0f, 54, color[win]);
                this.spray(t, 165.0f, 80.0f, 17, -5458);
                Packs.sound(class_3417.field_34375, 1.3f, 0.6f);
                Packs.sound(class_3417.field_14627, 1.55f, 0.38f);
            }
        }
        double age = t - PackLoot.reel.start;
        Packs.label(g, PackLoot.reel.phase == 3 ? names[PackLoot.reel.won] : "Packs", 165, 10, -1);
        g.method_44379(6, 21, 324, 134);
        if (PackLoot.reel.phase < 3) {
            float focus = PackLoot.reel.phase == 2 ? (float)(1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.32), 3.0)) : 0.0f;
            for (int k = (int)Math.floor(pos) - 3; k <= (int)Math.floor(pos) + 3; ++k) {
                double d = (double)k - pos;
                double dist = Math.abs(d);
                if (dist > 3.1) continue;
                boolean center = focus > 0.0f && k == PackLoot.reel.stop;
                float u = 165.0f + (float)d * (65.0f + focus * 34.0f);
                float v = 79.0f + (float)(Math.sin(2.7 * t + (double)k) * 2.0 * (double)(1.0f - focus)) + 3.0f * focus;
                float size = 52.0f + (float)(25.0 * Math.exp(-3.0 * d * d)) + (float)(center ? 27 : -16) * focus;
                double elapsed = t - PackLoot.reel.lastTear;
                if (center) {
                    u += 5.0f * (float)(Math.sin(95.0 * elapsed) * Math.exp(-13.0 * elapsed));
                }
                g.method_51448().pushMatrix();
                g.method_51448().translate(u, v);
                g.method_51448().rotate((float)(0.07 * Math.sin(t * 3.0 + (double)k) * (double)(1.0f - focus) + (center ? 0.15 * Math.sin(90.0 * elapsed) * Math.exp(-12.0 * elapsed) : 0.0)));
                this.present(g, Math.floorMod(k, 3), 0.0f, 0.0f, size, center ? PackLoot.reel.wrap.torn : 0);
                g.method_51448().popMatrix();
            }
            if (PackLoot.reel.phase < 2) {
                int n;
                for (n = 0; n < 6; ++n) {
                    g.method_25294(159 + n, 25 + n, 172 - n, 26 + n, -328966);
                }
                for (n = 0; n < 6; ++n) {
                    g.method_25294(159 + n, 131 - n, 172 - n, 132 - n, -328966);
                }
            }
        } else {
            float rise = (float)(1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.68), 3.0));
            g.method_51448().pushMatrix();
            g.method_51448().translate(165.0f, 82.0f + 12.0f * rise);
            float z = 1.08f - 0.26f * rise;
            g.method_51448().scale(z, z);
            g.method_25290(class_10799.field_56883, open[win], -48, -48, 0.0f, 0.0f, 96, 96, 96, 96);
            g.method_51448().popMatrix();
            if (age < 0.8) {
                g.method_51448().pushMatrix();
                g.method_51448().translate(165.0f - 124.0f * rise, 82.0f - (float)(40.0 * Math.sin(age * 5.0)));
                g.method_51448().rotate((float)(-age * 6.0));
                float q = (float)(1.08 * (1.0 - age / 0.8));
                g.method_51448().scale(q, q);
                g.method_25290(class_10799.field_56883, lids[win], -48, -48, 0.0f, 0.0f, 96, 96, 96, 96);
                g.method_51448().popMatrix();
            }
            g.method_51448().pushMatrix();
            g.method_51448().translate(165.0f, 90.0f - 37.0f * rise + (float)Math.sin(age * 3.0) * 2.0f);
            float k = rise + 0.12f * (float)Math.sin(10.0 * age) * (float)Math.exp(-2.0 * age);
            g.method_51448().scale(k, k);
            if (Reel.foil(PackLoot.reel.won)) {
                g.method_51448().rotate(0.7854f + 0.07f * (float)Math.sin(age * 2.0));
                this.prize(g, PackLoot.reel.won, -18, -18, 36, 36);
            } else {
                this.prize(g, PackLoot.reel.won, -49, -24, 98, 48);
            }
            g.method_51448().popMatrix();
        }
        this.particles(g, t);
        g.method_44380();
        Packs.label(g, switch (PackLoot.reel.phase) {
            case 0 -> "Spin for a glint or sky";
            case 1 -> "Spinning...";
            case 2 -> "Sweep across the wrapping";
            default -> Reel.foil(PackLoot.reel.won) ? "Saved to Custom Glint" : "Saved to Custom Sky";
        }, 165, 138, -1);
        if (PackLoot.reel.phase == 2) {
            g.method_25294(110, 160, 220, 163, 0x50FFFFFF);
            g.method_25294(110, 160, 110 + PackLoot.reel.wrap.progress() * 110 / 14, 163, -1);
        } else if (PackLoot.reel.phase != 1) {
            Packs.chip(g, PackLoot.reel.phase == 3 ? "Spin again" : "Spin", 110, 153, 110, Packs.in(x, y, 110, 153, 110, 19));
        }
    }

    static {
        int i;
        names = PackLoot.names;
        glass = class_2960.method_60655((String)"sobercord", (String)"textures/toys/dark.png");
        box = new class_2960[3];
        for (i = 0; i < 3; ++i) {
            Packs.box[i] = class_2960.method_60655((String)"sobercord", (String)("textures/packs/box" + i + ".png"));
        }
        color = new int[]{-48056, -6497482, -11297793};
        pane = new Packs();
        lids = new class_2960[3];
        open = new class_2960[3];
        for (i = 0; i < 3; ++i) {
            Packs.lids[i] = class_2960.method_60655((String)"sobercord", (String)("textures/packs/lid" + i + ".png"));
            Packs.open[i] = class_2960.method_60655((String)"sobercord", (String)("textures/packs/open" + i + ".png"));
        }
    }

    private record Scrap(double time, float x, float y, float vx, float vy, int tint) {
    }
}

