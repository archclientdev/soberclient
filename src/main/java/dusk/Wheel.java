/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package dusk;

import dusk.Dance;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class Wheel
extends class_437 {
    static final Dance[] choices = new Dance[]{Dance.kick, Dance.bounce, Dance.wave, Dance.slide};
    static final String[] labels = new String[]{"L-Step", "Billy Bounce", "Sky Wave", "Side Glide"};
    int hover = -1;

    public Wheel() {
        super((class_2561)class_2561.method_43470((String)"Emotes"));
    }

    public static void key(long l, int n, int n2) {
    }

    void pick() {
        if (this.hover >= 0) {
            choices[this.hover].setEnabled(true);
        } else if (Dance.live != null) {
            Dance.live.setEnabled(false);
        }
        this.method_25419();
    }

    public boolean method_25421() {
        return false;
    }

    public boolean method_25402(class_11909 class_119092, boolean bl) {
        this.hover = Wheel.slot(class_119092.comp_4798() - (double)(this.field_22789 / 2), class_119092.comp_4799() - (double)(this.field_22790 / 2));
        this.pick();
        return true;
    }

    static int slot(double d, double d2) {
        if (d * d + d2 * d2 < 576.0) {
            return -1;
        }
        return Math.abs(d) > Math.abs(d2) ? (d > 0.0 ? 1 : 3) : (d2 > 0.0 ? 2 : 0);
    }

    static void box(class_332 class_3322, int n, int n2, int n3, int n4, int n5) {
        int n6 = n - n3 / 2;
        int n7 = n2 - n4 / 2;
        for (int i = 0; i < 5; ++i) {
            int n8 = (int)Math.round(5.0 - Math.sqrt(25.0 - (4.5 - (double)i) * (4.5 - (double)i)));
            class_3322.method_25294(n6 + n8, n7 + i, n6 + n3 - n8, n7 + i + 1, n5);
            class_3322.method_25294(n6 + n8, n7 + n4 - i - 1, n6 + n3 - n8, n7 + n4 - i, n5);
        }
        class_3322.method_25294(n6, n7 + 5, n6 + n3, n7 + n4 - 5, n5);
    }

    static void limb(class_332 class_3322, int n, int n2, int n3, int n4, int n5) {
        for (int i = 0; i <= 8; ++i) {
            int n6 = n + n3 * i / 8;
            int n7 = n2 + n4 * i / 8;
            class_3322.method_25294(n6 - 1, n7 - 1, n6 + 2, n7 + 2, n5);
        }
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        int n3 = this.field_22789 / 2;
        int n4 = this.field_22790 / 2;
        this.hover = Wheel.slot(n - n3, n2 - n4);
        int n5 = Math.min(100, n3 - 44);
        int n6 = Math.min(74, n4 - 31);
        class_3322.method_25294(0, 0, this.field_22789, this.field_22790, 1644497174);
        double d = (double)System.nanoTime() * 1.0E-9;
        for (int i = 0; i < 4; ++i) {
            boolean bl;
            int n7 = n3 + (i == 1 ? n5 : (i == 3 ? -n5 : 0));
            int n8 = n4 + (i == 0 ? -n6 : (i == 2 ? n6 : 0));
            boolean bl2 = bl = this.hover == i;
            int n9 = bl ? -1 : (choices[i].isActive() ? -9046577 : -4400897);
            Wheel.box(class_3322, n7, n8, 88, 50, bl ? -6893569 : -2141624191);
            Wheel.box(class_3322, n7, n8, 86, 48, bl ? -15569198 : -266657230);
            int n10 = (int)(6.0 * Math.sin(d * (double)(6 + i) + (double)i));
            int n11 = n8 - 6 + (i == 1 ? Math.abs(n10) - 3 : 0);
            int n12 = n7 + (i == 3 ? n10 : 0);
            class_3322.method_25294(n12 - 3, n11 - 11, n12 + 3, n11 - 5, n9);
            class_3322.method_25294(n12 - 2, n11 - 4, n12 + 2, n11 + 4, n9);
            Wheel.limb(class_3322, n12, n11 - 3, -7, i == 0 ? -7 : (i == 2 ? -5 + n10 : 4 + n10), n9);
            Wheel.limb(class_3322, n12, n11 - 3, 7, i == 2 ? -6 - n10 : 4 - n10, n9);
            Wheel.limb(class_3322, n12, n11 + 3, -5 - (i == 3 ? n10 : 0), i == 0 ? 6 + n10 : 6, n9);
            Wheel.limb(class_3322, n12, n11 + 3, 5 - (i == 3 ? n10 : 0), i == 0 ? 6 - n10 : 6, n9);
            class_3322.method_25300(this.field_22793, labels[i], n7, n8 + 11, -1);
        }
        Wheel.box(class_3322, n3, n4, 60, 32, this.hover < 0 ? -13216126 : -300408267);
        class_3322.method_25300(this.field_22793, "Emotes", n3, n4 - 10, -1);
        class_3322.method_25300(this.field_22793, Dance.live == null ? "Cancel" : "Stop", n3, n4 + 2, -4400897);
    }
}

