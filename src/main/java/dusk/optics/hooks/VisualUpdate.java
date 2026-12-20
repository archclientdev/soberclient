/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
abstract class VisualUpdate {
    VisualUpdate() {
    }

    @Inject(method={"method_1574"}, at={@At(value="TAIL")}, remap=false)
    private void sober$updateOptics(CallbackInfo callbackInfo) {
        VisualTrio.tick((class_310)this);
    }
}

