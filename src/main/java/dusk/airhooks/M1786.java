/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12077
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_4066
 *  net.minecraft.class_4184
 *  net.minecraft.class_638
 *  net.minecraft.class_9976
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.airhooks;

import dusk.Atmosphere;
import net.minecraft.class_12077;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_4066;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_9976.class})
public abstract class M1786 {
    @Inject(method={"method_62315"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberAir$precipitation(class_1937 class_19372, int n, float f, class_243 class_2432, class_12077 class_120772, CallbackInfo callbackInfo) {
        if (Atmosphere.WEATHER.enabled() && !false) {
            class_120772.field_63103 = 0.0f;
            class_120772.field_63101.clear();
            class_120772.field_63102.clear();
            callbackInfo.cancel();
        }
    }

    @Inject(method={"method_62319"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberAir$rainSound(class_638 class_6382, class_4184 class_41842, int n, class_4066 class_40662, int n2, CallbackInfo callbackInfo) {
        if (Atmosphere.WEATHER.enabled()) {
            callbackInfo.cancel();
        }
    }
}

