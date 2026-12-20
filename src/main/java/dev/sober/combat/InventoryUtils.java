/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1661
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 */
package dev.sober.combat;

import dev.sober.combat.mix.Sync;
import java.util.function.Predicate;
import net.minecraft.class_1661;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_310;

final class InventoryUtils {
    InventoryUtils() {
    }

    static void selectHotbarSlot(int i) {
        class_310 c = class_310.method_1551();
        if (i >= 0 && i < 9 && c.field_1724 != null) {
            c.field_1724.method_31548().method_61496(i);
            ((Sync)c.field_1761).sober$sync();
        }
    }

    static boolean selectHotbarItem(class_1792 item) {
        return InventoryUtils.choose(s -> s.method_31574(item));
    }

    static boolean selectItem(Object[] args) {
        return InventoryUtils.choose(s -> ((Predicate)args[0]).test(s.method_7909()));
    }

    static boolean selectStack(Object[] args) {
        return InventoryUtils.choose((Predicate)args[0]);
    }

    static boolean choose(Predicate<class_1799> filter) {
        class_1661 inv = class_310.method_1551().field_1724.method_31548();
        for (int i = 0; i < 9; ++i) {
            if (!filter.test(inv.method_5438(i))) continue;
            InventoryUtils.selectHotbarSlot(i);
            return true;
        }
        return false;
    }
}

