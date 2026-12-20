/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_4603
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.class_310;
import net.minecraft.class_4603;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4603.class})
abstract class ClearOverlay {
    ClearOverlay() {
    }

    @Inject(method={"method_23069"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private static void soberWater(CallbackInfo callbackInfo) {
        if (ClearView.on()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"method_23070"}, at={@At(value="HEAD")}, cancellable=true, remap=false)
    private static void soberFlames(CallbackInfo callbackInfo) {
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (class_7462 != null && class_7462.method_5771() ? ClearView.lava() : ClearView.flames()) {
            callbackInfo.cancel();
        }
    }
}

