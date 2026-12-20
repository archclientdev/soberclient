/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2664
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wavehooks;

import dusk.Wave;
import dusk.wave.Shockwaves;
import net.minecraft.class_2664;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
public abstract class M1696 {
    @Inject(method={"method_11124"}, at={@At(value="TAIL")})
    private void sober$shockwaveBlast(class_2664 class_26642, CallbackInfo callbackInfo) {
        if (!Wave.SHOCKWAVE.enabled()) {
            return;
        }
        Shockwaves.onBlast(class_26642.comp_2883(), class_26642.comp_4594());
    }
}

