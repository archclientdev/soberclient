/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.mix;

import dusk.Username;
import net.minecraft.class_310;
import net.minecraft.class_640;
import net.minecraft.class_746;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_640.class})
abstract class LocalProfile {
    LocalProfile() {
    }

    @Inject(method={"method_52810"}, at={@At(value="RETURN")}, cancellable=true)
    private void sober$profile(CallbackInfoReturnable<class_8685> callbackInfoReturnable) {
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (class_7462 != null && class_7462.method_7334().id().equals(((class_640)this).method_2966().id())) {
            Username.equip(callbackInfoReturnable);
        }
    }
}

