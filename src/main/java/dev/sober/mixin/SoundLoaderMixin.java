/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_4231
 *  net.minecraft.class_4237
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.sober.mixin;

import dev.sober.gui.KeySynth;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_2960;
import net.minecraft.class_4231;
import net.minecraft.class_4237;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_4237.class})
public abstract class SoundLoaderMixin {
    @Shadow
    @Final
    private Map<class_2960, CompletableFuture<class_4231>> field_18944;

    @Inject(method={"method_19743(Lnet/minecraft/class_2960;)Ljava/util/concurrent/CompletableFuture;"}, at={@At(value="HEAD")}, cancellable=true)
    private void sober$keySounds(class_2960 id, CallbackInfoReturnable<CompletableFuture<class_4231>> cir) {
        if (KeySynth.handles(id)) {
            cir.setReturnValue(this.field_18944.computeIfAbsent(id, key -> CompletableFuture.completedFuture(KeySynth.create(key))));
        }
    }
}

