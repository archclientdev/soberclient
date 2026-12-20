/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 */
package dusk.gifts;

import dev.sober.gui.GlassScreen;
import dev.sober.gui.MenuFace;
import dev.sober.module.Category;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class Custom {
    public static void tab(class_332 g, int x, int y) {
        int l = g.method_51421() / 2 - 27;
        int t = g.method_51443() - 25;
        MenuFace.dropdown(g, class_310.method_1551().field_1772, "Packs", l + 26, t + 6, -1);
    }

    public static boolean enter(class_437 screen, class_11909 e) {
        if (e.method_74245() != 0 || e.comp_4798() < (double)(screen.field_22789 / 2 - 27) || e.comp_4798() >= (double)(screen.field_22789 / 2 + 27) || e.comp_4799() < (double)(screen.field_22790 - 25) || e.comp_4799() >= (double)(screen.field_22790 - 6)) {
            return false;
        }
        Custom.showSidebar();
        return true;
    }

    private static void showSidebar() {
        class_310.method_1551().method_1507((class_437)GlassScreen.openCategory(Category.PACKS));
    }
}

