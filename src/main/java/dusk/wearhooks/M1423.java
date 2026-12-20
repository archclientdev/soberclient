/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_1007
 *  net.minecraft.class_3883
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_591
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wearhooks;

import dusk.festive.HatFeatureRenderer;
import dusk.wearhooks.M1439;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_3883;
import net.minecraft.class_5617;
import net.minecraft.class_591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1007.class})
public abstract class M1423 {
    @Inject(method={"<init>"}, at={@At(value="TAIL")})
    private void soberWear$christmasHatLayer(class_5617.class_5618 class_56182, boolean bl, CallbackInfo callbackInfo) {
        class_1007 class_10072 = (class_1007)this;
        ((M1439)class_10072).soberWear$addLayer(new HatFeatureRenderer((class_3883<class_10055, class_591>)class_10072));
    }
}

