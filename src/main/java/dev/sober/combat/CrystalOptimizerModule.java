/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1511
 *  net.minecraft.class_239
 *  net.minecraft.class_3966
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_239;
import net.minecraft.class_3966;

public final class CrystalOptimizerModule
extends SoberModule {
    public CrystalOptimizerModule() {
        super("Crystal Optimizer", "Remove struck crystals locally");
    }

    @Override
    public void packet(Action event) {
        class_3966 hit;
        class_239 class_2392 = CrystalOptimizerModule.mc.field_1765;
        if (class_2392 instanceof class_3966 && (class_2392 = (hit = (class_3966)class_2392).method_17782()) instanceof class_1511) {
            class_1511 crystal = (class_1511)class_2392;
            crystal.method_5650(class_1297.class_5529.field_26998);
        }
    }
}

