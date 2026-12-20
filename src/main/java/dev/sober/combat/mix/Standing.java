/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_4048
 *  net.minecraft.class_4050
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.sober.combat.mix;

import dev.sober.combat.Combat;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_1309.class})
abstract class Standing {
    Standing() {
    }

    @Inject(method={"method_55694"}, at={@At(value="HEAD")}, cancellable=true)
    private void sober$static(class_4050 pose, CallbackInfoReturnable<class_4048> ci) {
        class_1657 p;
        Standing standing = this;
        if (standing instanceof class_1657 && (p = (class_1657)standing).method_73183().method_8608() && !p.method_7340() && Combat.standing()) {
            ci.setReturnValue((Object)class_4048.method_18384((float)0.6f, (float)1.8f).method_55685(1.62f));
        }
    }
}

