/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_324
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_324;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_324.class})
abstract class FirePalette {
    FirePalette() {
    }

    @Inject(method={"method_1689"}, at={@At(value="RETURN")}, remap=false)
    private static void sober$registerFlames(CallbackInfoReturnable<class_324> callbackInfoReturnable) {
        ((class_324)callbackInfoReturnable.getReturnValue()).method_1690((class_26802, class_19202, class_23382, n) -> VisualTrio.color(), new class_2248[]{class_2246.field_10036, class_2246.field_22089});
    }
}

