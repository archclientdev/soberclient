/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;

public class AutoMine
extends Module {
    public AutoMine() {
        super("Auto Mine", "Keeps mining the block you look at, like holding left click, until you turn the module off. Pauses while a menu is open.", Category.DONUT);
    }

    @Override
    public void onTick() {
        if (AutoMine.mc.field_1724 != null) {
            AutoMine.mc.field_1690.field_1886.method_23481(AutoMine.mc.field_1755 == null);
        }
    }

    @Override
    public void onDisable() {
        if (AutoMine.mc.field_1690 != null) {
            AutoMine.mc.field_1690.field_1886.method_23481(false);
        }
    }
}

