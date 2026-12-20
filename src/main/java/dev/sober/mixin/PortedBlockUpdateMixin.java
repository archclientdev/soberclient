/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.sober.mixin;

import dusk.bridge.BaseFindingPort;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
public abstract class PortedBlockUpdateMixin {
    @Inject(method={"method_41928"}, at={@At(value="HEAD")})
    private void sober$onBlockUpdate(class_2338 class_23382, class_2680 class_26802, int n, CallbackInfo callbackInfo) {
        class_2680 class_26803 = ((class_638)this).method_8320(class_23382);
        if (class_26803 != class_26802) {
            BaseFindingPort.onBlockUpdate(class_23382.method_10062(), class_26803, class_26802);
        }
    }
}

