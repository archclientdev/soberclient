/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
abstract class BlastDebris {
    BlastDebris() {
    }

    @Inject(method={"method_73228"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void sober$debris(CallbackInfo callbackInfo) {
        if (VisualTrio.clear()) {
            callbackInfo.cancel();
        }
    }
}

