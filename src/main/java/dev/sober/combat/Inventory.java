/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1735
 *  net.minecraft.class_1792
 *  net.minecraft.class_310
 *  net.minecraft.class_465
 */
package dev.sober.combat;

import dev.sober.combat.InventoryUtils;
import dev.sober.combat.mix.SlotAccess;
import net.minecraft.class_1735;
import net.minecraft.class_1792;
import net.minecraft.class_310;
import net.minecraft.class_465;

public final class Inventory {
    private Inventory() {
    }

    public static boolean selectHotbarItem(class_310 client, class_1792 item) {
        return InventoryUtils.selectHotbarItem(item);
    }

    public static class_1735 focusedSlot(class_465<?> screen) {
        return ((SlotAccess)screen).sober$focusedSlot();
    }
}

