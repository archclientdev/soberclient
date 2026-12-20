/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_241
 *  net.minecraft.class_743
 *  net.minecraft.class_744
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.camhooks;

import dev.sober.SoberClient;
import dev.sober.modules.Freecam;
import dusk.Cameras;
import net.minecraft.class_241;
import net.minecraft.class_743;
import net.minecraft.class_744;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_743.class})
public abstract class KeyboardInputMixin
extends class_744 {
    @Inject(method={"method_3129"}, at={@At(value="TAIL")})
    private void sober$freezePlayer(CallbackInfo callbackInfo) {
        Freecam freecam = (Freecam)Cameras.lookup(SoberClient.MODULES, Freecam.class);
        if (freecam.isActive()) {
            this.field_54155 = freecam.frozenInput();
            this.field_55868 = class_241.field_1340;
        }
    }
}

