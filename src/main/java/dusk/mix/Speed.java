/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12250
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package dusk.mix;

import dusk.Dusk;
import dusk.LiveGlint;
import net.minecraft.class_12250;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_12250.class})
abstract class Speed {
    Speed() {
    }

    @Redirect(method={"method_76031"}, at=@At(value="INVOKE", target="Ljava/lang/Double;doubleValue()D"))
    private static double rate(Double d) {
        return LiveGlint.mode(0) < 0 ? d : (double)Dusk.speed / 100.0;
    }
}

