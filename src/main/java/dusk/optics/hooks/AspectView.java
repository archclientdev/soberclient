/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dusk.optics.VisualTrio;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_757.class})
abstract class AspectView {
    AspectView() {
    }

    @ModifyExpressionValue(method={"method_3196"}, at={@At(value="INVOKE", target="Ljava/lang/Integer;intValue()I", remap=false)}, remap=false)
    private int sober$fov(int n) {
        return VisualTrio.baseFov(n);
    }
}

