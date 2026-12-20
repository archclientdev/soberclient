/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  net.minecraft.class_4184
 *  net.minecraft.class_761
 *  net.minecraft.class_9779
 *  net.minecraft.class_9909
 *  net.minecraft.class_9922
 *  net.minecraft.class_9960
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dusk.airhooks;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import dusk.air.WeatherAtmosphere;
import dusk.air.WeatherParticles;
import dusk.air.WeatherSurface;
import net.minecraft.class_4184;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_761.class})
public abstract class M1788 {
    @Shadow
    @Final
    private class_9960 field_53081;

    @Inject(method={"method_22710"}, at={@At(value="HEAD")})
    private void soberAir$weatherView(class_9922 class_99222, class_9779 class_97792, boolean bl, class_4184 class_41842, Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3, GpuBufferSlice gpuBufferSlice, Vector4f vector4f, boolean bl2, CallbackInfo callbackInfo) {
        WeatherAtmosphere.capture(matrix4f, matrix4f2);
        WeatherSurface.capture((Matrix4fc)matrix4f, (Matrix4fc)matrix4f2);
        WeatherParticles.capture((Matrix4fc)matrix4f, (Matrix4fc)matrix4f2);
    }

    @Inject(method={"method_62201"}, at={@At(value="HEAD")})
    private void soberAir$surfaces(class_9909 class_99092, GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
        WeatherAtmosphere.addPass(class_99092, this.field_53081, gpuBufferSlice);
        WeatherSurface.addPass(class_99092, this.field_53081, gpuBufferSlice);
    }

    @Inject(method={"method_62201"}, at={@At(value="TAIL")})
    private void soberAir$weather(class_9909 class_99092, GpuBufferSlice gpuBufferSlice, CallbackInfo callbackInfo) {
        WeatherParticles.addPass(class_99092, this.field_53081, gpuBufferSlice);
    }
}

