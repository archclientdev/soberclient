/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4603
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package dusk.playerhooks;

import dusk.PlayerTools;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={class_4603.class})
abstract class FireOverlay {
    FireOverlay() {
    }

    @ModifyArg(method={"method_23070"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_46416(FFF)V"), index=1)
    private static float sober$lowerFlames(float f) {
        return PlayerTools.offset(f);
    }
}

