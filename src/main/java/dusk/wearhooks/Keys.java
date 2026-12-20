/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11908
 *  net.minecraft.class_309
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.wearhooks;

import dusk.Wardrobe;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_309.class})
abstract class Keys {
    Keys() {
    }

    @Inject(method={"method_1466"}, at={@At(value="HEAD")})
    private void sober$press(long l, int n, class_11908 class_119082, CallbackInfo callbackInfo) {
        class_119082.comp_4795();
        Wardrobe.key(l, n, class_119082.comp_4795());
    }
}

