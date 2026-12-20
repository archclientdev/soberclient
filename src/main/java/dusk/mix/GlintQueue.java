/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11245
 *  net.minecraft.class_11246
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.mix;

import dusk.LiveGlint;
import net.minecraft.class_11245;
import net.minecraft.class_11246;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_11246.class})
abstract class GlintQueue {
    GlintQueue() {
    }

    @Inject(method={"method_70920"}, at={@At(value="HEAD")})
    private void soberTagSword(class_11245 class_112452, CallbackInfo callbackInfo) {
        LiveGlint.tag(class_112452);
    }
}

