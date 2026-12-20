/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_5498
 *  net.minecraft.class_757
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package dusk.camhooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dusk.Cameras;
import net.minecraft.class_5498;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={class_757.class})
public abstract class GameRendererMixin {
    @WrapOperation(method={"method_3172"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_5498;method_31034()Z")}, require=0)
    private boolean sober$freecamHands(class_5498 class_54982, Operation<Boolean> operation) {
        if (((Boolean)operation.call(new Object[]{class_54982})).booleanValue()) {
            return true;
        }
        Freecam freecam = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
        return freecam != null && freecam.showsHands();
    }
}

