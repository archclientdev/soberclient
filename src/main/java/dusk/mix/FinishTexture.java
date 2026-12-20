/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12247
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package dusk.mix;

import dusk.Dusk;
import dusk.gifts.Prizes;
import net.minecraft.class_12247;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={class_12247.class})
abstract class FinishTexture {
    FinishTexture() {
    }

    @ModifyArg(method={"method_75926"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1060;method_4619(Lnet/minecraft/class_2960;)Lnet/minecraft/class_1044;"), index=0)
    private class_2960 glint(class_2960 class_29602) {
        return Prizes.apply(Dusk.glintTexture(class_29602), class_29602);
    }
}

