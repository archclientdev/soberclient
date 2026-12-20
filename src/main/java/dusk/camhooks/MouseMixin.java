/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.class_310
 *  net.minecraft.class_312
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.camhooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dusk.Cameras;
import net.minecraft.class_310;
import net.minecraft.class_312;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_312.class})
public abstract class MouseMixin {
    @WrapOperation(method={"method_1606"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_746;method_5872(DD)V")}, require=0)
    private void sober$look(class_746 class_7462, double d, double d2, Operation<Void> operation) {
        Freecam freecam = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
        if (freecam != null && freecam.isActive()) {
            freecam.turn(d, d2);
        } else {
            Freelook freelook = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
            if (freelook != null && freelook.isActive()) {
                freelook.turn(d, d2);
            } else {
                operation.call(new Object[]{class_7462, d, d2});
            }
        }
    }

    @Inject(method={"method_1598"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void sober$scroll(long l, double d, double d2, CallbackInfo callbackInfo) {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1755 == null && class_3102.field_1724 != null && d2 != 0.0) {
            Freecam freecam = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
            if (freecam != null && freecam.isActive()) {
                if (freecam.scroll(d2)) {
                    callbackInfo.cancel();
                }
            } else {
                Freelook freelook = (Freelook)Cameras.lookup(SoberClient.MODULES, Freelook.class);
                if (freelook != null && freelook.isActive()) {
                    freelook.scroll(d2);
                    callbackInfo.cancel();
                }
            }
        }
    }
}

