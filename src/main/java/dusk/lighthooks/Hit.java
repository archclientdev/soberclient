/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_8143
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.lighthooks;

import dusk.ItemGlow;
import dusk.light.ItemGlowRenderer;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_8143;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class Hit {
    Hit() {
    }

    @Inject(method={"method_49034"}, at={@At(value="TAIL")})
    private void sober$lightHit(class_8143 class_81432, CallbackInfo callbackInfo) {
        class_638 class_6382 = class_310.method_1551().field_1687;
        if (class_6382 != null && ItemGlow.RADIANCE.enabled()) {
            ItemGlowRenderer.onDamage(class_6382.method_8469(class_81432.comp_1267()), class_81432.comp_1269(), class_81432.comp_1270());
        }
    }
}

