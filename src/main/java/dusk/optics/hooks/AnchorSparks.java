/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.v2.WrapWithCondition
 *  net.minecraft.class_1937
 *  net.minecraft.class_2394
 *  net.minecraft.class_4969
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dusk.optics.VisualTrio;
import net.minecraft.class_1937;
import net.minecraft.class_2394;
import net.minecraft.class_4969;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_4969.class})
abstract class AnchorSparks {
    AnchorSparks() {
    }

    @WrapWithCondition(method={"method_9496"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_1937;method_8406(Lnet/minecraft/class_2394;DDDDDD)V")}, remap=false)
    private boolean sober$anchor(class_1937 class_19372, class_2394 class_23942, double d, double d2, double d3, double d4, double d5, double d6) {
        return !VisualTrio.clear();
    }
}

