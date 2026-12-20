/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_742
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.mix;

import dusk.Username;
import net.minecraft.class_310;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_742.class})
abstract class Outfit {
    Outfit() {
    }

    @Inject(method={"method_52814"}, at={@At(value="RETURN")}, cancellable=true)
    private void sober$wear(CallbackInfoReturnable<class_8685> callbackInfoReturnable) {
        if (this == class_310.method_1551().field_1724) {
            Username.equip(callbackInfoReturnable);
        }
    }
}

