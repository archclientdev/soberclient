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
package dusk.airhooks;

import dusk.air.Settling;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
abstract class FreshBlock {
    FreshBlock() {
    }

    @Inject(method={"method_8413"}, at={@At(value="HEAD")}, remap=false)
    private void sober$fresh(class_2338 class_23382, class_2680 class_26802, class_2680 class_26803, int n, CallbackInfo callbackInfo) {
        if (class_26802.method_26204() != class_26803.method_26204() && !class_26803.method_26215()) {
            Settling.placed((class_638)this, class_23382.method_10263(), class_23382.method_10264(), class_23382.method_10260());
        }
    }
}

