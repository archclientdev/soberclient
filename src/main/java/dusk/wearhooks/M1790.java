/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10034
 *  net.minecraft.class_10055
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_979
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wearhooks;

import dusk.feather.Wings;
import net.minecraft.class_10034;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_979;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_979.class})
public abstract class M1790 {
    @Inject(method={"method_17161(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;ILnet/minecraft/class_10034;FF)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberWear$wingsInstead(class_4587 class_45872, class_11659 class_116592, int n, class_10034 class_100342, float f, float f2, CallbackInfo callbackInfo) {
        class_10055 class_100552;
        if (class_100342 instanceof class_10055 && Wings.hidesElytra(class_100552 = (class_10055)class_100342)) {
            callbackInfo.cancel();
        }
    }
}

