/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1921
 *  net.minecraft.class_4588
 *  net.minecraft.class_4618
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.lighthooks;

import dusk.light.ItemGlowRenderer;
import net.minecraft.class_1921;
import net.minecraft.class_4588;
import net.minecraft.class_4618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4618.class})
public abstract class M1674 {
    @Shadow
    private int field_61740;

    @Inject(method={"method_73477"}, at={@At(value="HEAD")}, cancellable=true)
    private void soberGlow$radianceMask(class_1921 class_19212, CallbackInfoReturnable<class_4588> callbackInfoReturnable) {
        class_4588 class_45882 = ItemGlowRenderer.maskBuffer(this.field_61740, class_19212);
        if (class_45882 != null) {
            callbackInfoReturnable.setReturnValue((Object)class_45882);
        }
    }
}

