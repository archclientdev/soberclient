/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1684
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.impact;

import dusk.Landing;
import net.minecraft.class_1684;
import net.minecraft.class_239;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1684.class})
abstract class PearlHit {
    PearlHit() {
    }

    @Inject(method={"method_7488"}, at={@At(value="HEAD")})
    private void sober$hit(class_239 class_2392, CallbackInfo callbackInfo) {
        class_243 class_2432 = class_2392.method_17784();
        Landing.hit((class_1684)this, class_2432.method_10216(), class_2432.method_10214(), class_2432.method_10215(), false);
    }
}

