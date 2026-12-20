/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_7923
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.mix;

import dusk.Dusk;
import dusk.GlintFilter;
import dusk.LiveGlint;
import net.minecraft.class_1799;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1799.class})
abstract class Shine {
    Shine() {
    }

    @Inject(method={"method_7958"}, at={@At(value="HEAD")}, cancellable=true)
    private void shine(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (LiveGlint.sample(this)) {
            callbackInfoReturnable.setReturnValue((Object)Boolean.TRUE);
            return;
        }
        int n = Dusk.mode(0);
        if (n < 0) {
            return;
        }
        callbackInfoReturnable.setReturnValue((Object)GlintFilter.allow(n == 0 || n == 1 && class_7923.field_41178.method_10221((Object)((class_1799)this).method_7909()).method_12832().endsWith("_sword"), (class_1799)this));
    }
}

