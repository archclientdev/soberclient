/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_9975
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.mix;

import dusk.Dusk;
import dusk.Panorama;
import dusk.SkyMotion;
import net.minecraft.class_9975;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_9975.class})
abstract class SkyHook {
    SkyHook() {
    }

    @ModifyVariable(method={"method_62302"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0)
    private int soberTint(int n) {
        int n2 = Dusk.mode(1);
        return n2 >= 0 && n2 < 3 ? SkyMotion.tint(n) : n;
    }

    @Inject(method={"method_62302"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberPanorama(int n, CallbackInfo callbackInfo) {
        if (Panorama.active()) {
            Panorama.render();
            callbackInfo.cancel();
        }
    }

    @Inject(method={"method_62306", "method_62307"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberLights(CallbackInfo callbackInfo) {
        if (Panorama.active()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"close"}, at={@At(value="HEAD")})
    private void soberRelease(CallbackInfo callbackInfo) {
        Panorama.release();
    }
}

