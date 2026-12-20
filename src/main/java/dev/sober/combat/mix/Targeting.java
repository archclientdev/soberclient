/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1297.class})
abstract class Targeting {
    Targeting() {
    }

    @Inject(method={"method_5871"}, at={@At(value="HEAD")}, cancellable=true)
    private void sober$margin(CallbackInfoReturnable<Float> ci) {
        class_1657 p;
        Targeting targeting = this;
        if (targeting instanceof class_1657 && (p = (class_1657)targeting).method_73183().method_8608()) {
            Combat.margin((class_1297)p, ci);
        }
    }
}

