/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10055
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_3883
 *  net.minecraft.class_3887
 *  net.minecraft.class_4587
 *  net.minecraft.class_591
 *  net.minecraft.class_922
 */
package dusk.feather;

import dusk.feather.WingGeometry;
import dusk.feather.WingTextures;
import dusk.feather.Wings;
import net.minecraft.class_10042;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_591;
import net.minecraft.class_922;

public final class WingsFeatureRenderer
extends class_3887<class_10055, class_591> {
    private static final class_1921 SURFACE = class_12249.method_75994((class_2960)WingTextures.ALBEDO);
    private static final class_1921 LIGHT = class_12249.method_76014((class_2960)WingTextures.GLOW);

    public WingsFeatureRenderer(class_3883<class_10055, class_591> class_38832) {
        super(class_38832);
    }

    public void submit(class_4587 class_45872, class_11659 class_116592, int n, class_10055 class_100552, float f, float f2) {
        if (!Wings.wears(class_100552) || !WingTextures.ready()) {
            return;
        }
        WingGeometry wingGeometry = Wings.update(class_100552, n);
        if (wingGeometry.quads() == 0) {
            return;
        }
        int n2 = class_922.method_23622((class_10042)class_100552, (float)0.0f);
        class_45872.method_22903();
        class_591 class_5912 = (class_591)this.method_17165();
        class_5912.method_63512().method_22703(class_45872);
        class_5912.field_3391.method_22703(class_45872);
        Wings.drawn(class_100552, class_45872.method_23760().method_23761(), wingGeometry);
        class_116592.method_73483(class_45872, SURFACE, (class_46652, class_45882) -> Wings.emitSurface(wingGeometry, class_46652, class_45882, n, n2));
        if (Wings.glows(wingGeometry)) {
            class_116592.method_73483(class_45872, LIGHT, (class_46652, class_45882) -> Wings.emitGlow(wingGeometry, class_46652, class_45882));
        }
        class_45872.method_22909();
    }
}

