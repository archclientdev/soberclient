/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2394
 *  net.minecraft.class_2396
 *  net.minecraft.class_2398
 *  net.minecraft.class_702
 *  net.minecraft.class_703
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_702.class})
abstract class QuietParticles {
    QuietParticles() {
    }

    @Inject(method={"method_3056"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private void sober$skip(class_2394 class_23942, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<class_703> callbackInfoReturnable) {
        if (!VisualTrio.clear()) {
            return;
        }
        class_2396 class_23962 = class_23942.method_10295();
        if (class_23962 == class_2398.field_11221 || class_23962 == class_2398.field_11236 || class_23962 == class_2398.field_11240 || class_23962 == class_2398.field_22246 || class_23962 == class_2398.field_27783) {
            callbackInfoReturnable.setReturnValue(null);
        }
    }
}

