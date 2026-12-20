/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wavehooks;

import dusk.Wave;
import dusk.wave.Shockwaves;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1297.class})
public abstract class M1692 {
    private static final String FALL_ON = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;D)V";

    @Inject(method={"method_5623"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_2248;method_9554(Lnet/minecraft/class_1937;Lnet/minecraft/class_2680;Lnet/minecraft/class_2338;Lnet/minecraft/class_1297;D)V")})
    private void sober$shockwaveLand(double d, boolean bl, class_2680 class_26802, class_2338 class_23382, CallbackInfo callbackInfo) {
        if (!Wave.SHOCKWAVE.enabled()) {
            return;
        }
        class_1297 class_12972 = (class_1297)this;
        Shockwaves.onLand(class_12972, class_12972.field_6017);
    }

    @Inject(method={"method_51297"}, at={@At(value="HEAD")})
    private void sober$shockwaveStep(class_2338 class_23382, class_2680 class_26802, CallbackInfo callbackInfo) {
        if (!Wave.SHOCKWAVE.enabled()) {
            return;
        }
        Shockwaves.onStep((class_1297)this);
    }
}

