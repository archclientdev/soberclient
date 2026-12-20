/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5529
 *  net.minecraft.class_1684
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.impact;

import dusk.Landing;
import net.minecraft.class_1297;
import net.minecraft.class_1684;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_638.class})
abstract class PearlGone {
    PearlGone() {
    }

    @Inject(method={"method_2945"}, at={@At(value="HEAD")})
    private void sober$removed(int n, class_1297.class_5529 class_55292, CallbackInfo callbackInfo) {
        class_1297 class_12972 = ((class_638)this).method_8469(n);
        if (class_12972 instanceof class_1684) {
            class_1684 class_16842 = (class_1684)class_12972;
            Landing.hit(class_16842, class_16842.method_23317(), class_16842.method_23318(), class_16842.method_23321(), true);
        }
    }
}

