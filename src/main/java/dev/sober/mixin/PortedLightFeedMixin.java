/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2676
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.sober.mixin;

import dev.sober.util.LightLeak;
import net.minecraft.class_2676;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
public abstract class PortedLightFeedMixin {
    @Inject(method={"method_11143"}, at={@At(value="HEAD")}, require=0)
    private void sober$onLight(class_2676 class_26762, CallbackInfo callbackInfo) {
        if (class_310.method_1551().method_18854() && class_310.method_1551().field_1687 != null) {
            LightLeak.update(class_26762.method_11558(), class_26762.method_11554(), class_26762.method_38600(), class_310.method_1551().field_1687.method_32891());
        }
    }
}

