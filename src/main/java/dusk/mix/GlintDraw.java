/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11228
 *  net.minecraft.class_11540
 *  net.minecraft.class_4587
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.class_11228;
import net.minecraft.class_11540;
import net.minecraft.class_4587;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_11228.class})
abstract class GlintDraw {
    GlintDraw() {
    }

    @Inject(method={"method_70889"}, at={@At(value="HEAD")})
    private void soberBeginSword(class_11540 class_115402, class_4587 class_45872, int n, int n2, int n3, CallbackInfo callbackInfo) {
        LiveGlint.start(class_115402);
    }

    @Inject(method={"method_70889"}, at={@At(value="RETURN")})
    private void soberEndSword(CallbackInfo callbackInfo) {
        LiveGlint.stop();
    }
}

