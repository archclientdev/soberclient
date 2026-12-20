/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyReturnValue
 *  net.minecraft.class_1087
 *  net.minecraft.class_2680
 *  net.minecraft.class_773
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package dusk.optics.hooks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dusk.optics.VisualTrio;
import net.minecraft.class_1087;
import net.minecraft.class_2680;
import net.minecraft.class_773;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_773.class})
abstract class FlameModel {
    FlameModel() {
    }

    @ModifyReturnValue(method={"method_3335"}, at={@At(value="RETURN")}, remap=false)
    private class_1087 sober$flames(class_1087 class_10872, class_2680 class_26802) {
        return VisualTrio.fireModel(class_10872, class_26802);
    }
}

