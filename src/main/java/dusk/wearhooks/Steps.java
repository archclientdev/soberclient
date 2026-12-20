/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_591
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wearhooks;

import dusk.Dance;
import net.minecraft.class_10055;
import net.minecraft.class_591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_591.class})
abstract class Steps {
    Steps() {
    }

    @Inject(method={"method_62110(Lnet/minecraft/class_10055;)V"}, at={@At(value="TAIL")})
    private void sober$step(class_10055 class_100552, CallbackInfo callbackInfo) {
        Dance.pose((class_591)this, class_100552);
    }
}

