/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_4603
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package dusk.optics.hooks;

import dusk.optics.VisualTrio;
import net.minecraft.class_1799;
import net.minecraft.class_4603;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={class_4603.class})
abstract class TotemPop {
    @Shadow
    private class_1799 field_59972;

    TotemPop() {
    }

    @ModifyArgs(method={"method_70939"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_4587;method_22905(FFF)V")}, remap=false)
    private void sober$pop(Args args) {
        float f = VisualTrio.size(this.field_59972);
        if (f != 1.0f) {
            for (int i = 0; i < 3; ++i) {
                args.set(i, (Object)Float.valueOf(((Float)args.get(i)).floatValue() * f));
            }
        }
    }
}

