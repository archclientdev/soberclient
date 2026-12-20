/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.minecraft.class_11279
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 *  net.minecraft.class_757
 *  net.minecraft.class_759
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.lighthooks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.light.ItemGlowRenderer;
import net.minecraft.class_11279;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_757;
import net.minecraft.class_759;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_757.class})
public abstract class M1671 {
    private static final String HANDS = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V";
    private static final String HUD_PROJECTION = "Lnet/minecraft/client/renderer/CachedPerspectiveProjectionMatrixBuffer;getBuffer(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;";
    private static final String SCREEN_EFFECTS = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderScreenEffect(ZFLnet/minecraft/client/renderer/SubmitNodeCollector;)V";

    @WrapOperation(method={"method_3172"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_759;method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_746;I)V")})
    private void soberGlow$radianceHand(class_759 class_7592, float f, class_4587 class_45872, class_11659 class_116592, class_746 class_7462, int n, Operation<Void> operation) {
        operation.call(new Object[]{class_7592, Float.valueOf(f), class_45872, ItemGlowRenderer.handCollector(class_116592), class_7462, n});
        ItemGlowRenderer.drawHandMask();
    }

    @WrapOperation(method={"method_3188"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_11279;method_71095(IIF)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;")})
    private GpuBufferSlice soberGlow$radianceHudProjection(class_11279 class_112792, int n, int n2, float f, Operation<GpuBufferSlice> operation) {
        ItemGlowRenderer.hudProjection(n, n2, f);
        return (GpuBufferSlice)operation.call(new Object[]{class_112792, n, n2, Float.valueOf(f)});
    }

    @Inject(method={"method_3188"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_4603;method_23067(ZFLnet/minecraft/class_11659;)V")})
    private void soberGlow$radianceLight(class_9779 class_97792, CallbackInfo callbackInfo) {
        ItemGlowRenderer.composite();
    }
}

