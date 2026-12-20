/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_2664
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.airhooks;

import dusk.air.Powder;
import dusk.optics.VisualTrio;
import net.minecraft.class_243;
import net.minecraft.class_2664;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class SnowBlast {
    SnowBlast() {
    }

    @Inject(method={"method_11124(Lnet/minecraft/class_2664;)V"}, at={@At(value="TAIL")}, remap=false)
    private void sober$powder(class_2664 class_26642, CallbackInfo callbackInfo) {
        if (VisualTrio.clear()) {
            return;
        }
        class_243 class_2432 = class_26642.comp_2883();
        Powder.blast(class_2432.field_1352, class_2432.field_1351, class_2432.field_1350, class_26642.comp_4594());
    }
}

