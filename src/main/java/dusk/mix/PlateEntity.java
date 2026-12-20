/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_1297
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk.mix;

import dusk.Plates;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_897.class})
abstract class PlateEntity {
    PlateEntity() {
    }

    @Inject(method={"method_62425"}, at={@At(value="RETURN")})
    private void sober$names(class_1297 class_12972, float f, CallbackInfoReturnable<class_10017> callbackInfoReturnable) {
        if (!Plates.handles(class_12972)) {
            return;
        }
        class_10017 class_100172 = (class_10017)callbackInfoReturnable.getReturnValue();
        class_100172.field_53337 = null;
        if (class_100172 instanceof class_10055) {
            class_10055 class_100552 = (class_10055)class_100172;
            class_100552.field_53525 = null;
        }
    }
}

