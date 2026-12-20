/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package dusk.mix;

import dusk.Dusk;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={class_757.class})
abstract class Strength {
    Strength() {
    }

    @ModifyArg(method={"method_3192"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11284;method_71116(IIDJLnet/minecraft/class_9779;ILnet/minecraft/class_4184;Z)V"), index=2)
    private double amount(double d) {
        return Dusk.mode(0) < 0 ? d : (Dusk.mode(0) == 2 ? 0.0 : (double)Dusk.strength / 100.0);
    }
}

