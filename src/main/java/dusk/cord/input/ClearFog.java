/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_5636
 *  net.minecraft.class_758
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.cord.input;

import dusk.cord.ClearView;
import net.minecraft.class_5636;
import net.minecraft.class_758;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_758.class})
abstract class ClearFog {
    ClearFog() {
    }

    @Inject(method={"method_71652"}, at={@At(value="RETURN")}, cancellable=true, remap=false)
    private void soberClear(CallbackInfoReturnable<class_5636> callbackInfoReturnable) {
        class_5636 class_56362 = (class_5636)callbackInfoReturnable.getReturnValue();
        if (class_56362 == class_5636.field_27886 && ClearView.on() || class_56362 == class_5636.field_27885 && ClearView.lava()) {
            callbackInfoReturnable.setReturnValue((Object)class_5636.field_60563);
        }
    }
}

