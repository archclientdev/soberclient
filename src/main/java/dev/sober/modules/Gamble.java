/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_407
 *  net.minecraft.class_437
 */
package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import net.minecraft.class_407;
import net.minecraft.class_437;

public class Gamble
extends Module {
    public Gamble() {
        super("Gamble", "Ask to open DonutGlint in your browser.", Category.DONUT);
    }

    @Override
    public void onEnable() {
        this.setEnabledSilently(false);
        class_407.method_49623((class_437)Gamble.mc.field_1755, (String)"https://donutglint.com/");
    }

    @Override
    public boolean showInHud() {
        return false;
    }
}

