/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_332
 *  net.minecraft.class_408
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.cord.input;

import dusk.cord.ScHudInput;
import net.minecraft.class_11909;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_408.class})
public abstract class ChatEditor {
    @Inject(method={"method_25394"}, at={@At(value="TAIL")})
    private void sober$editor(class_332 g, int x, int y, float t, CallbackInfo ci) {
        ScHudInput.editor(g, x, y);
    }

    @Inject(method={"method_25402"}, at={@At(value="HEAD")}, cancellable=true)
    private void sober$grab(class_11909 event, boolean twice, CallbackInfoReturnable<Boolean> ci) {
        if (event.method_74245() == 0 && ScHudInput.grab((int)event.comp_4798(), (int)event.comp_4799())) {
            ci.setReturnValue((Object)true);
        }
    }

    @Inject(method={"method_25401"}, at={@At(value="HEAD")}, cancellable=true)
    private void sober$resize(double x, double y, double horizontal, double vertical, CallbackInfoReturnable<Boolean> ci) {
        if (ScHudInput.scroll((int)x, (int)y, vertical)) {
            ci.setReturnValue((Object)true);
        }
    }
}

