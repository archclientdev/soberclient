/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2622
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.cord.input;

import dusk.cord.FieldKit;
import net.minecraft.class_2622;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class FieldUpdates {
    FieldUpdates() {
    }

    @Inject(method={"method_11094"}, at={@At(value="RETURN")})
    private void sober$inspect(class_2622 packet, CallbackInfo ci) {
        FieldKit.update(packet);
    }
}

