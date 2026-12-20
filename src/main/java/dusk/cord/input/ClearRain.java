/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12077
 *  net.minecraft.class_243
 *  net.minecraft.class_4597
 *  net.minecraft.class_9976
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.class_12077;
import net.minecraft.class_243;
import net.minecraft.class_4597;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_9976.class})
abstract class ClearRain {
    ClearRain() {
    }

    @Inject(method={"method_62320"}, at={@At(value="HEAD")})
    private void soberRain(class_4597 out, class_243 pos, class_12077 state, CallbackInfo ci) {
        if (ClearView.rain()) {
            state.field_63101.clear();
        }
    }

    @Inject(method={"method_62319"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberDrops(CallbackInfo ci) {
        if (ClearView.rain()) {
            ci.cancel();
        }
    }
}

