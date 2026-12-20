/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_2248
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_5348
 *  net.minecraft.class_7923
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.MenuKit;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.gui.UiSounds;
import dev.sober.setting.BlockListSetting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5348;
import net.minecraft.class_7923;
import org.joml.Matrix3x2fStack;

public class BlockPickerScreen
extends class_437 {
    private static final int CELL = 22;
    private static final int PAD = 12;
    private static final int HEADER = 54;
    private static final int FOOTER = 54;
    private static final int SWATCH = 14;
    private static final int[] PALETTE = new int[]{15022416, 16747069, 16765514, 10215773, 4183707, 4186342, 5219327, 5793266, 10975743, 16740277, 0xF4F4F8, 10133678, 11565642, 0x30333D};
    private static List<class_2248> allBlocks;
    private final class_437 parent;
    private final BlockListSetting setting;
    private final List<class_2248> shown = new ArrayList<class_2248>();
    private String search = "";
    private boolean onlySelected;
    private class_2248 focused;
    private float scroll;
    private float shownScroll;
    private long opened;
    private long lastFrame = this.opened = System.nanoTime();
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int columns;
    private int rows;

    public BlockPickerScreen(class_437 class_4372, BlockListSetting blockListSetting) {
        super((class_2561)class_2561.method_43470((String)"Select blocks"));
        this.parent = class_4372;
        this.setting = blockListSetting;
        if (allBlocks == null) {
            allBlocks = new ArrayList<class_2248>();
            for (class_2248 class_22483 : class_7923.field_41175) {
                if (class_22483.method_8389() == class_1802.field_8162) continue;
                allBlocks.add(class_22483);
            }
            allBlocks.sort(Comparator.comparing(class_22482 -> class_22482.method_9518().getString()));
        }
        this.filter();
    }

    public boolean method_25421() {
        return false;
    }

    private void filter() {
        this.shown.clear();
        String string = this.search.toLowerCase(Locale.ROOT);
        for (class_2248 class_22482 : allBlocks) {
            if (this.onlySelected && !this.setting.contains(class_22482)) continue;
            if (!string.isEmpty()) {
                String string2 = class_22482.method_9518().getString().toLowerCase(Locale.ROOT);
                String string3 = class_7923.field_41175.method_10221((Object)class_22482).method_12832();
                if (!string2.contains(string) && !string3.contains(string.replace(' ', '_'))) continue;
            }
            this.shown.add(class_22482);
        }
        this.scroll = Math.min(this.scroll, this.maxScroll());
    }

    private void layout() {
        this.pw = Math.min(this.field_22789 - 40, 376);
        this.ph = Math.min(this.field_22790 - 30, 420);
        this.px = (this.field_22789 - this.pw) / 2;
        this.py = (this.field_22790 - this.ph) / 2;
        this.columns = Math.max(1, (this.pw - 24) / 22);
        this.rows = Math.max(1, (this.ph - 54 - 54) / 22);
    }

    private float maxScroll() {
        int n = (this.shown.size() + Math.max(1, this.columns) - 1) / Math.max(1, this.columns);
        return Math.max(0, (n - this.rows) * 22);
    }

    public void method_25420(class_332 class_3322, int n, int n2, float f) {
        class_3322.method_25296(0, 0, this.field_22789, this.field_22790, 0x50000000, -1879048192);
    }

    public void method_25394(class_332 class_3322, int n, int n2, float f) {
        int n3;
        int n4;
        float f2;
        Integer n5;
        boolean bl;
        int n6;
        int n7;
        int n8;
        int n9;
        int n10;
        boolean bl2;
        int n11;
        int n12;
        this.layout();
        long l = System.nanoTime();
        float f3 = Math.min(0.1f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        float f4 = Math.min(1.0f, (float)(l - this.opened) / 2.6E8f);
        float f5 = 1.0f - (1.0f - f4) * (1.0f - f4) * (1.0f - f4) * (1.0f - f4);
        this.shownScroll = MenuKit.approach(this.shownScroll, this.scroll, 16.0f, f3);
        int n13 = Theme.accent();
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        float f6 = 0.96f + 0.04f * f5;
        matrix3x2fStack.translate((float)this.field_22789 / 2.0f, (float)this.field_22790 / 2.0f + (1.0f - f5) * 6.0f);
        matrix3x2fStack.scale(f6, f6);
        matrix3x2fStack.translate((float)(-this.field_22789) / 2.0f, (float)(-this.field_22790) / 2.0f);
        int n14 = Math.round(255.0f * f5);
        for (int i = 0; i < 4; ++i) {
            n12 = 7 - i * 2;
            Smooth.rect(class_3322, this.px - n12, this.py - n12 + 3, this.pw + n12 * 2, this.ph + n12 * 2, 12 + n12, (new int[]{12, 20, 30, 42})[i] * n14 / 255 << 24);
        }
        Smooth.rect(class_3322, this.px, this.py, this.pw, this.ph, 12, BlockPickerScreen.withAlpha(Theme.panelSolid(242), n14));
        Smooth.outline(class_3322, this.px, this.py, this.pw, this.ph, 12, BlockPickerScreen.withAlpha(0x14FFFFFF, n14));
        class_3322.method_51439(this.field_22793, Theme.bold(Theme.label(this.setting.name)), this.px + 12, this.py + 10, BlockPickerScreen.withAlpha(Theme.text(), n14), false);
        String string = ((Set)this.setting.get()).size() + " selected";
        class_3322.method_51439(this.field_22793, Theme.text(Theme.label(string)), this.px + this.pw - 12 - this.field_22793.method_27525((class_5348)Theme.text(Theme.label(string))), this.py + 10, BlockPickerScreen.withAlpha(BlockPickerScreen.lerp(-6383190, n13, 0.6f), n14), false);
        n12 = this.px + 12;
        int n15 = this.py + 26;
        int n16 = this.pw - 24 - 74;
        int n17 = 18;
        Smooth.rect(class_3322, n12, n15, n16, n17, 9, BlockPickerScreen.withAlpha(0x1AFFFFFF, n14));
        Smooth.outline(class_3322, n12, n15, n16, n17, 9, BlockPickerScreen.withAlpha(this.search.isEmpty() ? 0x12FFFFFF : n13 & 0xFFFFFF | 0xA0000000, n14));
        class_2561 class_25612 = this.search.isEmpty() ? Theme.text(Theme.label("Search blocks...")) : class_2561.method_43470((String)this.search).method_10862(Theme.style());
        class_3322.method_51439(this.field_22793, class_25612, n12 + 9, n15 + 5, BlockPickerScreen.withAlpha(this.search.isEmpty() ? -8618872 : Theme.text(), n14), false);
        if (!this.search.isEmpty() && System.currentTimeMillis() / 530L % 2L == 0L) {
            n11 = n12 + 10 + this.field_22793.method_27525((class_5348)class_25612);
            class_3322.method_25294(n11, n15 + 4, n11 + 1, n15 + 13, BlockPickerScreen.withAlpha(Theme.text(), n14));
        }
        n11 = n12 + n16 + 6;
        int n18 = 68;
        boolean bl3 = bl2 = n >= n11 && n < n11 + n18 && n2 >= n15 && n2 < n15 + n17;
        Smooth.rect(class_3322, n11, n15, n18, n17, 9, BlockPickerScreen.withAlpha(this.onlySelected ? n13 & 0xFFFFFF | 0x50000000 : (bl2 ? 0x24FFFFFF : 0x1AFFFFFF), n14));
        class_2561 class_25613 = Theme.text(Theme.label("Selected"));
        class_3322.method_51439(this.field_22793, class_25613, n11 + (n18 - this.field_22793.method_27525((class_5348)class_25613)) / 2, n15 + 5, BlockPickerScreen.withAlpha(this.onlySelected ? -1 : -4934466, n14), false);
        int n19 = this.px + 12 + (this.pw - 24 - this.columns * 22) / 2;
        int n20 = this.py + 54;
        int n21 = this.rows * 22;
        class_3322.method_44379(this.px + 2, n20 - 2, this.px + this.pw - 2, n20 + n21 + 2);
        class_2248 class_22482 = null;
        for (int i = n10 = Math.max(0, (int)(this.shownScroll / 22.0f) * this.columns); i < this.shown.size(); ++i) {
            n9 = i % this.columns;
            n8 = i / this.columns;
            n7 = n19 + n9 * 22;
            int n22 = n20 + n8 * 22 - Math.round(this.shownScroll);
            if (n22 > n20 + n21) break;
            class_2248 class_22483 = this.shown.get(i);
            n6 = this.setting.contains(class_22483);
            boolean bl4 = bl = n >= n7 && n < n7 + 22 && n2 >= n22 && n2 < n22 + 22 && n2 >= n20 && n2 < n20 + n21;
            if (bl) {
                class_22482 = class_22483;
            }
            if (n6 != 0) {
                Smooth.rect(class_3322, n7 + 1, n22 + 1, 20, 20, 6, BlockPickerScreen.withAlpha(n13 & 0xFFFFFF | 0x55000000, n14));
                Smooth.outline(class_3322, n7 + 1, n22 + 1, 20, 20, 6, BlockPickerScreen.withAlpha(n13 & 0xFFFFFF | 0xC0000000, n14));
            } else if (bl) {
                Smooth.rect(class_3322, n7 + 1, n22 + 1, 20, 20, 6, BlockPickerScreen.withAlpha(0x1CFFFFFF, n14));
            }
            if (n14 > 150) {
                class_3322.method_51427(new class_1799((class_1935)class_22483.method_8389()), n7 + 3, n22 + 3);
            }
            n5 = this.setting.color(class_22483);
            if (n6 != 0 && n5 != null) {
                Smooth.rect(class_3322, n7 + 22 - 8, n22 + 22 - 8, 6, 6, 3, BlockPickerScreen.withAlpha(0xFF000000 | n5, n14));
                Smooth.outline(class_3322, n7 + 22 - 8, n22 + 22 - 8, 6, 6, 3, BlockPickerScreen.withAlpha(-1056964609, n14));
            }
            if (class_22483 != this.focused) continue;
            Smooth.outline(class_3322, n7, n22, 22, 22, 7, BlockPickerScreen.withAlpha(-1, n14));
        }
        class_3322.method_44380();
        if (this.shown.isEmpty()) {
            class_2561 class_25614 = Theme.text(Theme.label(this.onlySelected ? "No blocks selected" : "Nothing found"));
            class_3322.method_51439(this.field_22793, class_25614, this.px + (this.pw - this.field_22793.method_27525((class_5348)class_25614)) / 2, n20 + n21 / 2 - 4, BlockPickerScreen.withAlpha(-8618872, n14), false);
        }
        if ((f2 = this.maxScroll()) > 0.0f) {
            n9 = n21;
            n8 = Math.max(18, Math.round((float)n9 * ((float)n21 / ((float)n21 + f2))));
            n7 = n20 + Math.round((float)(n9 - n8) * (this.shownScroll / f2));
            Smooth.rect(class_3322, this.px + this.pw - 7, n7, 3, n8, 1, BlockPickerScreen.withAlpha(0x40FFFFFF, n14));
        }
        n9 = this.py + this.ph - 54 + 4;
        if (this.focused != null && this.setting.contains(this.focused)) {
            var31_34 = this.focused.method_9518().getString();
            n7 = this.paletteX(-1) - this.px - 12 - 6;
            while (((String)var31_34).length() > 1 && this.field_22793.method_27525((class_5348)Theme.text((String)var31_34)) > n7) {
                var31_34 = ((String)var31_34).substring(0, ((String)var31_34).length() - 2) + "\u2026";
            }
            class_3322.method_51439(this.field_22793, Theme.text((String)var31_34), this.px + 12, n9 + 4, BlockPickerScreen.withAlpha(Theme.text(), n14), false);
            Integer n23 = this.setting.color(this.focused);
            int n24 = this.paletteX(-1);
            n6 = 30;
            boolean bl5 = bl = n >= n24 && n < n24 + n6 && n2 >= n9 && n2 < n9 + 14 + 2;
            Smooth.rect(class_3322, n24, n9, n6, 16, 7, BlockPickerScreen.withAlpha(n23 == null ? n13 & 0xFFFFFF | 0x70000000 : (bl ? 0x30FFFFFF : 0x1AFFFFFF), n14));
            n5 = Theme.text(Theme.label("Auto"));
            class_3322.method_51439(this.field_22793, (class_2561)n5, n24 + (n6 - this.field_22793.method_27525((class_5348)n5)) / 2, n9 + 4, BlockPickerScreen.withAlpha(-1, n14), false);
            for (n4 = 0; n4 < PALETTE.length; ++n4) {
                n3 = this.paletteX(n4);
                boolean bl6 = n23 != null && n23 == PALETTE[n4];
                boolean bl7 = n >= n3 && n < n3 + 14 && n2 >= n9 + 1 && n2 < n9 + 1 + 14;
                Smooth.rect(class_3322, n3, n9 + 1, 14, 14, 7, BlockPickerScreen.withAlpha(0xFF000000 | PALETTE[n4], n14));
                if (!bl6 && !bl7) continue;
                Smooth.outline(class_3322, n3 - 2, n9 - 1, 18, 18, 9, BlockPickerScreen.withAlpha(bl6 ? -1 : -1862270977, n14));
            }
        } else {
            var31_34 = Theme.text(Theme.label("Right click a block to give it its own color"));
            class_3322.method_51439(this.field_22793, (class_2561)var31_34, this.px + 12, n9 + 4, BlockPickerScreen.withAlpha(-8618872, n14), false);
        }
        int n25 = this.py + this.ph - 24;
        class_2561 class_25615 = class_22482 != null ? Theme.text(class_22482.method_9518().getString()) : Theme.text(Theme.label("Click to select"));
        class_3322.method_51439(this.field_22793, class_25615, this.px + 12, n25 + 5, BlockPickerScreen.withAlpha(class_22482 != null ? Theme.text() : -8618872, n14), false);
        int n26 = 54;
        int n27 = this.px + this.pw - 12 - n26;
        n6 = n >= n27 && n < n27 + n26 && n2 >= n25 && n2 < n25 + 18 ? 1 : 0;
        Smooth.rect(class_3322, n27, n25, n26, 18, 9, BlockPickerScreen.withAlpha(n13 & 0xFFFFFF | (n6 != 0 ? -805306368 : -1879048192), n14));
        class_2561 class_25616 = Theme.bold(Theme.label("Done"));
        class_3322.method_51439(this.field_22793, class_25616, n27 + (n26 - this.field_22793.method_27525((class_5348)class_25616)) / 2, n25 + 5, BlockPickerScreen.withAlpha(-1, n14), false);
        int n28 = 50;
        n4 = n27 - n28 - 6;
        n3 = n >= n4 && n < n4 + n28 && n2 >= n25 && n2 < n25 + 18 ? 1 : 0;
        Smooth.rect(class_3322, n4, n25, n28, 18, 9, BlockPickerScreen.withAlpha(n3 != 0 ? 0x30FFFFFF : 0x1AFFFFFF, n14));
        class_2561 class_25617 = Theme.text(Theme.label("Clear"));
        class_3322.method_51439(this.field_22793, class_25617, n4 + (n28 - this.field_22793.method_27525((class_5348)class_25617)) / 2, n25 + 5, BlockPickerScreen.withAlpha(-1775634, n14), false);
        matrix3x2fStack.popMatrix();
    }

    private int paletteX(int n) {
        int n2 = this.px + this.pw - 12;
        int n3 = n2 - PALETTE.length * 18 - 34;
        return n < 0 ? n3 : n3 + 34 + n * 18;
    }

    private static int withAlpha(int n, int n2) {
        int n3 = (n >>> 24) * Math.max(0, Math.min(255, n2)) / 255;
        return n3 << 24 | n & 0xFFFFFF;
    }

    private static int lerp(int n, int n2, float f) {
        int n3 = n >> 16 & 0xFF;
        int n4 = n >> 8 & 0xFF;
        int n5 = n & 0xFF;
        int n6 = n2 >> 16 & 0xFF;
        int n7 = n2 >> 8 & 0xFF;
        int n8 = n2 & 0xFF;
        return 0xFF000000 | (int)((float)n3 + (float)(n6 - n3) * f) << 16 | (int)((float)n4 + (float)(n7 - n4) * f) << 8 | (int)((float)n5 + (float)(n8 - n5) * f);
    }

    public boolean method_25402(class_11909 class_119092, boolean bl) {
        int n;
        int n2;
        int n3;
        this.layout();
        double d = class_119092.comp_4798();
        double d2 = class_119092.comp_4799();
        int n4 = this.py + 26;
        int n5 = this.pw - 24 - 74;
        int n6 = this.px + 12 + n5 + 6;
        if (d >= (double)n6 && d < (double)(n6 + 68) && d2 >= (double)n4 && d2 < (double)(n4 + 18)) {
            this.onlySelected = !this.onlySelected;
            this.scroll = 0.0f;
            this.filter();
            UiSounds.click();
            return true;
        }
        int n7 = this.py + this.ph - 24;
        int n8 = this.px + this.pw - 12 - 54;
        int n9 = n8 - 56;
        if (d >= (double)n8 && d < (double)(n8 + 54) && d2 >= (double)n7 && d2 < (double)(n7 + 18)) {
            this.method_25419();
            return true;
        }
        if (d >= (double)n9 && d < (double)(n9 + 50) && d2 >= (double)n7 && d2 < (double)(n7 + 18)) {
            this.setting.clear();
            this.focused = null;
            this.filter();
            UiSounds.click();
            return true;
        }
        int n10 = this.py + this.ph - 54 + 4;
        if (this.focused != null && this.setting.contains(this.focused) && d2 >= (double)(n10 - 1) && d2 < (double)(n10 + 14 + 3)) {
            n3 = this.paletteX(-1);
            if (d >= (double)n3 && d < (double)(n3 + 30)) {
                this.setting.setColor(this.focused, null);
                UiSounds.click();
                return true;
            }
            for (n2 = 0; n2 < PALETTE.length; ++n2) {
                n = this.paletteX(n2);
                if (!(d >= (double)(n - 1)) || !(d < (double)(n + 14 + 1))) continue;
                this.setting.setColor(this.focused, PALETTE[n2]);
                UiSounds.click();
                return true;
            }
        }
        n3 = this.px + 12 + (this.pw - 24 - this.columns * 22) / 2;
        n2 = this.py + 54;
        n = this.rows * 22;
        if (d2 >= (double)n2 && d2 < (double)(n2 + n) && d >= (double)n3 && d < (double)(n3 + this.columns * 22)) {
            int n11 = (int)((d2 - (double)n2 + (double)this.shownScroll) / 22.0);
            int n12 = (int)((d - (double)n3) / 22.0);
            int n13 = n11 * this.columns + n12;
            if (n13 >= 0 && n13 < this.shown.size()) {
                class_2248 class_22482 = this.shown.get(n13);
                if (class_119092.method_74245() == 1) {
                    if (!this.setting.contains(class_22482)) {
                        this.setting.toggle(class_22482);
                    }
                    this.focused = class_22482;
                    UiSounds.click();
                } else {
                    this.setting.toggle(class_22482);
                    this.focused = this.setting.contains(class_22482) ? class_22482 : null;
                    UiSounds.toggle(this.setting.contains(class_22482));
                    if (this.onlySelected) {
                        this.filter();
                    }
                }
            }
            return true;
        }
        if (!(d < (double)this.px || d > (double)(this.px + this.pw) || d2 < (double)this.py || d2 > (double)(this.py + this.ph))) {
            return super.method_25402(class_119092, bl);
        }
        this.method_25419();
        return true;
    }

    public boolean method_25401(double d, double d2, double d3, double d4) {
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll(), this.scroll - (float)d4 * 22.0f * 2.0f));
        return true;
    }

    public boolean method_25404(class_11908 class_119082) {
        int n = class_119082.comp_4795();
        if (n == 256) {
            if (!this.search.isEmpty()) {
                this.search = "";
                this.filter();
            } else {
                this.method_25419();
            }
            return true;
        }
        if (n == 259 && !this.search.isEmpty()) {
            this.search = this.search.substring(0, this.search.length() - 1);
            this.scroll = 0.0f;
            this.filter();
            return true;
        }
        return super.method_25404(class_119082);
    }

    public boolean method_25400(class_11905 class_119052) {
        if (class_119052.method_74227() && this.search.length() < 32) {
            this.search = this.search + class_119052.method_74226();
            this.scroll = 0.0f;
            this.filter();
            return true;
        }
        return true;
    }

    public void method_25419() {
        SoberClient.CONFIG.save();
        this.field_22787.method_1507(this.parent);
    }
}

