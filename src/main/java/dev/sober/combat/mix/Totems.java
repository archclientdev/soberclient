/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_2663
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.class_1937;
import net.minecraft.class_2663;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class Totems {
    Totems() {
    }

    @Inject(method={"method_11148"}, at={@At(value="TAIL")})
    private void sober$totem(class_2663 packet, CallbackInfo ci) {
        class_310 c = class_310.method_1551();
        if (packet.method_11470() == 35 && c.field_1687 != null && c.field_1724 != null && packet.method_11469((class_1937)c.field_1687) == c.field_1724) {
            Combat.fire("pop");
        }
    }
}

