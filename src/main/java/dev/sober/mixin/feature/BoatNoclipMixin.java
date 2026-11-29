/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyReturnValue
 *  net.minecraft.class_10255
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package dev.sober.mixin.feature;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sober.modules.BoatNoclip;
import net.minecraft.class_10255;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_10255.class})
public abstract class BoatNoclipMixin {
    @ModifyReturnValue(method={"method_30949"}, at={@At(value="RETURN")})
    private boolean sober$boatNoclipCollide(boolean original) {
        if (original && BoatNoclip.active != null) {
            class_10255 boat = (class_10255)(Object)this;
            return !boat.method_73183().method_8608() || boat.method_5642() != class_310.method_1551().field_1724;
        }
        return original;
    }
}

