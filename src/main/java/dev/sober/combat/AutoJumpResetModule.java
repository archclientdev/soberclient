/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_465
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_465;

public final class AutoJumpResetModule
extends SoberModule {
    public AutoJumpResetModule() {
        super("Auto Jump Reset", "Time jumps after combat hits");
    }

    @Override
    public void tick(Action event) {
        if (AutoJumpResetModule.mc.field_1724 == null || AutoJumpResetModule.mc.field_1755 instanceof class_465 || AutoJumpResetModule.mc.field_1724.method_6039() || AutoJumpResetModule.mc.field_1724.method_6115() || AutoJumpResetModule.mc.field_1724.method_5799()) {
            return;
        }
        class_1309 attacker = AutoJumpResetModule.mc.field_1724.method_6065();
        if (!(attacker instanceof class_1657) || !attacker.method_24828() || attacker.field_6235 <= 0 || attacker.field_6235 >= 10 || attacker.field_6235 != attacker.field_6254 - 1 || attacker.method_5809()) {
            return;
        }
        AutoJumpResetModule.mc.field_1724.method_6043();
    }
}

