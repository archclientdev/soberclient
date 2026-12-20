/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_243
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_5636
 *  net.minecraft.class_638
 *  net.minecraft.class_9909
 *  net.minecraft.class_9916
 *  net.minecraft.class_9925
 *  net.minecraft.class_9960
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.air;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Atmosphere;
import dusk.air.WeatherParticles;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.class_10789;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_5636;
import net.minecraft.class_638;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9925;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

public final class WeatherAtmosphere {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/air")).withVertexShader(Atmosphere.id("core/weather_atmosphere")).withFragmentShader(Atmosphere.id("core/weather_atmosphere")).withUniform("Fog", class_10789.field_60031).withUniform("WeatherAtmosphere", class_10789.field_60031).withSampler("DepthSampler").withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final Matrix4f inverse = new Matrix4f();
    private static GpuBuffer uniforms;
    private static ByteBuffer staging;
    private static long lastNanos;
    private static float time;
    private static float rain;
    private static float snow;
    private static float fire;
    private static float storm;
    private static class_638 level;
    private static String error;

    private WeatherAtmosphere() {
    }

    public static void capture(Matrix4f matrix4f, Matrix4f matrix4f2) {
        inverse.set((Matrix4fc)matrix4f2).mul((Matrix4fc)matrix4f).invert();
    }

    public static void addPass(class_9909 class_99092, class_9960 class_99602, GpuBufferSlice gpuBufferSlice) {
        if (false || false) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        long l = System.nanoTime();
        float f = lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(l - lastNanos) * 1.0E-9f);
        lastNanos = l;
        if (level != class_3102.field_1687) {
            storm = 0.0f;
            fire = 0.0f;
            snow = 0.0f;
            rain = 0.0f;
            level = class_3102.field_1687;
        }
        if (level == null) {
            return;
        }
        if (class_3102.method_1493()) {
            f = 0.0f;
        }
        time += f;
        Atmosphere atmosphere = Atmosphere.WEATHER;
        boolean bl = atmosphere.enabled() && class_3102.field_1773.method_19418().method_19334() == class_5636.field_27888;
        float f2 = 1.0f - (float)Math.exp((double)(-f) * 1.6);
        rain += ((float)(bl && atmosphere.mode.is("Rain") ? 1 : 0) - rain) * f2;
        snow += ((float)(bl && atmosphere.mode.is("Snow") ? 1 : 0) - snow) * f2;
        fire += ((float)(bl && atmosphere.mode.is("Fire") ? 1 : 0) - fire) * f2;
        storm += ((float)(bl && atmosphere.mode.is("Rain") && atmosphere.storm.enabled() ? 1 : 0) - storm) * f2;
        if ((double)(rain + snow + fire) < 0.001) {
            return;
        }
        class_9916 class_99162 = class_99092.method_61911("soberair_weather_atmosphere");
        class_9925 class_99252 = class_99602.field_53091 = class_99162.method_61933(class_99602.field_53091);
        class_99162.method_61929(() -> {
            try {
                class_276 class_2762 = (class_276)class_99252.get();
                GpuTextureView gpuTextureView = class_2762.method_71639();
                GpuTextureView gpuTextureView2 = class_2762.method_71640();
                if (gpuTextureView == null || gpuTextureView2 == null) {
                    return;
                }
                GpuDevice gpuDevice = RenderSystem.getDevice();
                if (!gpuDevice.precompilePipeline(PIPELINE).isValid()) {
                    error = "Atmosphere shader compilation failed";
                    return;
                }
                if (uniforms == null) {
                    uniforms = gpuDevice.createBuffer(() -> "Sober weather sky", 136, 128L);
                    staging = MemoryUtil.memAlloc((int)128);
                }
                class_243 class_2432 = class_3102.field_1773.method_19418().method_71156();
                ByteBuffer byteBuffer = Std140Builder.intoBuffer((ByteBuffer)staging.clear()).putMat4f((Matrix4fc)inverse).putVec4((float)gpuTextureView.getWidth(0), (float)gpuTextureView.getHeight(0), time, WeatherParticles.flash()).putVec4(rain, snow, fire, storm).putVec4((float)(class_2432.field_1352 % 4096.0), (float)class_2432.field_1351, (float)(class_2432.field_1350 % 4096.0), Math.max(196.0f, (float)class_2432.field_1351 + 45.0f)).putVec4(Math.max(0.18f, 1.0f - (float)level.method_8594() / 15.0f), atmosphere.intensity.floatValue(), 0.0f, 0.0f).get();
                CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
                commandEncoder.writeToBuffer(uniforms.slice(), byteBuffer);
                try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober weather atmosphere", gpuTextureView, OptionalInt.empty());){
                    renderPass.setPipeline(PIPELINE);
                    renderPass.setUniform("Fog", gpuBufferSlice);
                    renderPass.setUniform("WeatherAtmosphere", uniforms);
                    renderPass.bindTexture("DepthSampler", gpuTextureView2, RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
                    renderPass.draw(0, 3);
                }
            }
            catch (Exception exception) {
                if (!exception.toString().equals(error)) {
                    Atmosphere.LOGGER.error("Weather atmosphere rendering failed", (Throwable)exception);
                }
                error = exception.toString();
            }
        });
    }

    public static String lastError() {
        return error;
    }

    public static float storminess() {
        return storm * (1.0f - 0.0f);
    }

    public static boolean hideVanillaClouds() {
        return WeatherAtmosphere.storminess() > 0.02f && error == null;
    }

    public static void close() {
        if (uniforms != null) {
            uniforms.close();
            uniforms = null;
        }
        if (staging != null) {
            MemoryUtil.memFree((Buffer)staging);
            staging = null;
        }
        level = null;
        storm = 0.0f;
        fire = 0.0f;
        snow = 0.0f;
        rain = 0.0f;
        lastNanos = 0L;
    }
}

