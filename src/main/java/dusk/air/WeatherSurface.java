/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.GpuQuery
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_12137
 *  net.minecraft.class_12206
 *  net.minecraft.class_243
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4184
 *  net.minecraft.class_5636
 *  net.minecraft.class_638
 *  net.minecraft.class_9909
 *  net.minecraft.class_9916
 *  net.minecraft.class_9925
 *  net.minecraft.class_9960
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.jspecify.annotations.Nullable
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.air;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Atmosphere;
import dusk.air.Settling;
import dusk.air.TerrainMap;
import dusk.air.WeatherAtmosphere;
import dusk.air.WeatherParticles;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.OptionalLong;
import net.minecraft.class_10789;
import net.minecraft.class_12137;
import net.minecraft.class_12206;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_5636;
import net.minecraft.class_638;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9925;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

public final class WeatherSurface {
    private static final int UBO_SIZE = 4384;
    private static final int DOME_W = 32;
    private static final int DOME_H = 8;
    private static final RenderPipeline PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/surface")).withVertexShader(Atmosphere.id("core/weather_surface")).withFragmentShader(Atmosphere.id("core/weather_surface")).withUniform("Fog", class_10789.field_60031).withUniform("WeatherSurface", class_10789.field_60031).withSampler("SceneSampler").withSampler("DepthSampler").withSampler("RainSampler").withSampler("SkySampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final RenderPipeline SKY = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/dome")).withVertexShader(Atmosphere.id("core/weather_surface")).withFragmentShader(Atmosphere.id("core/weather_sky")).withUniform("WeatherSurface", class_10789.field_60031).withSampler("SceneSampler").withSampler("DepthSampler").withSampler("PreviousSampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final RenderPipeline PIPELINE_MASKED = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/surface_masked")).withVertexShader(Atmosphere.id("core/weather_surface")).withFragmentShader(Atmosphere.id("core/weather_surface")).withShaderDefine("MASKED").withUniform("Fog", class_10789.field_60031).withUniform("WeatherSurface", class_10789.field_60031).withSampler("SceneSampler").withSampler("DepthSampler").withSampler("RainSampler").withSampler("SkySampler").withSampler("HandMaskSampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final RenderPipeline SKY_MASKED = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/dome_masked")).withVertexShader(Atmosphere.id("core/weather_surface")).withFragmentShader(Atmosphere.id("core/weather_sky")).withShaderDefine("MASKED").withUniform("WeatherSurface", class_10789.field_60031).withSampler("SceneSampler").withSampler("DepthSampler").withSampler("PreviousSampler").withSampler("HandMaskSampler").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    private static final TerrainMap MAP = new TerrainMap();
    private static final Matrix4f viewProj = new Matrix4f();
    private static final Matrix4f inverse = new Matrix4f();
    private static float focal = 1.0f;
    private static boolean afterLevel;
    private static @Nullable GpuBufferSlice waitingFog;
    private static @Nullable class_243 waitingAt;
    private static @Nullable class_638 lastLevel;
    private static long lastNanos;
    private static float time;
    private static float frameTime;
    private static float rain;
    private static float snow;
    private static float fire;
    private static int drawn;
    private static final float[] zenith;
    private static final float[] horizon;
    private static final float[] sunColor;
    private static float sunX;
    private static float sunY;
    private static float sunZ;
    private static float sunStrength;
    private static float daylight;
    private static @Nullable GpuBuffer uniforms;
    private static @Nullable ByteBuffer staging;
    private static @Nullable GpuTexture scene;
    private static @Nullable GpuTextureView sceneView;
    private static final GpuTexture[] domes;
    private static final GpuTextureView[] domeViews;
    private static int dome;
    private static boolean domeFresh;
    private static @Nullable String error;
    private static boolean frozen;
    private static int debug;
    private static boolean timing;
    private static @Nullable GpuQuery pendingQuery;
    private static double timingMillis;
    private static int timingFrames;

    private WeatherSurface() {
    }

    public static void capture(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
        if (false) {
            return;
        }
        viewProj.set(matrix4fc2).mul(matrix4fc);
        viewProj.invert(inverse);
        focal = matrix4fc2.m11();
        afterLevel = false;
        waitingAt = null;
        Atmosphere atmosphere = Atmosphere.WEATHER;
        if (!afterLevel || !atmosphere.enabled() || atmosphere.ground.enabled()) {
            // empty if block
        }
    }

    public static void renderAfterLevel() {
        class_243 class_2432 = waitingAt;
        GpuBufferSlice gpuBufferSlice = waitingFog;
        waitingAt = null;
        if (class_2432 == null || gpuBufferSlice == null || false) {
            return;
        }
        WeatherSurface.draw(class_310.method_1551().method_1522(), gpuBufferSlice, class_2432, null);
    }

    public static void addPass(class_9909 class_99092, class_9960 class_99602, GpuBufferSlice gpuBufferSlice) {
        class_638 class_6382;
        if (false) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        long l = System.nanoTime();
        float f = lastNanos == 0L || l - lastNanos > 500000000L ? 0.0f : Math.min(0.1f, (float)(l - lastNanos) * 1.0E-9f);
        lastNanos = l;
        if (class_3102.method_1493()) {
            f = 0.0f;
        }
        if (f > 0.0f) {
            frameTime = f;
        }
        if (lastLevel != (class_6382 = class_3102.field_1687)) {
            MAP.clear();
            fire = 0.0f;
            snow = 0.0f;
            rain = 0.0f;
            domeFresh = true;
            lastLevel = class_6382;
        }
        if (!frozen) {
            time += f;
        }
        Atmosphere atmosphere = Atmosphere.WEATHER;
        boolean bl = class_6382 != null && atmosphere.enabled() && atmosphere.ground.enabled();
        float f2 = atmosphere.coverage.floatValue();
        float f3 = Math.max(0.15f, atmosphere.intensity.floatValue());
        rain = WeatherSurface.ease(rain, bl && atmosphere.mode.is("Rain") ? 1.0f : 0.0f, f, bl ? 0.45f * f3 : 1.6f);
        snow = WeatherSurface.ease(snow, bl && atmosphere.mode.is("Snow") ? f2 : 0.0f, f, bl && atmosphere.mode.is("Snow") ? 0.15f * f3 : 1.8f);
        fire = WeatherSurface.ease(fire, bl && atmosphere.mode.is("Fire") ? f2 : 0.0f, f, bl ? 0.6f * f3 : 3.0f);
        drawn = 0;
        if (class_6382 == null || rain + snow + fire < 0.002f) {
            if (MAP.knownColumns() > 0) {
                MAP.clear();
            }
            return;
        }
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        class_243 class_2432 = class_41842.method_71156();
        MAP.scan(class_6382, class_3532.method_15357((double)class_2432.field_1352) >> 4, class_3532.method_15357((double)class_2432.field_1350) >> 4, class_3102.field_1690.method_38521(), f);
        if (class_41842.method_19334() != class_5636.field_27888) {
            return;
        }
        WeatherSurface.light(class_6382, class_41842);
        if (afterLevel) {
            waitingAt = class_2432;
            waitingFog = gpuBufferSlice;
            return;
        }
        class_9916 class_99162 = class_99092.method_61911("soberair_weather_surfaces");
        class_9925 class_99252 = class_99602.field_53091 = class_99162.method_61933(class_99602.field_53091);
        class_99162.method_61929(() -> WeatherSurface.draw((class_276)class_99252.get(), gpuBufferSlice, class_2432, null));
    }

    private static void light(class_638 class_6382, class_4184 class_41842) {
        float f = class_41842.method_55437();
        float f2 = WeatherAtmosphere.storminess();
        float f3 = zenith[0] * 0.2126f + zenith[1] * 0.7152f + zenith[2] * 0.0722f;
        WeatherSurface.rgb((Integer)class_41842.method_75756().method_75689(class_12206.field_63742, f), horizon);
        if (!class_6382.method_8597().comp_642()) {
            System.arraycopy(horizon, 0, zenith, 0, 3);
            daylight = 0.0f;
            sunStrength = 0.0f;
            return;
        }
        WeatherSurface.rgb((Integer)class_41842.method_75756().method_75689(class_12206.field_63746, f), zenith);
        float f4 = 0.3f * (zenith[0] + zenith[1] + zenith[2]) / 3.0f + 0.04f;
        float f5 = 0.45f * (horizon[0] + horizon[1] + horizon[2]) / 3.0f + 0.04f;
        for (int i = 0; i < 3; ++i) {
            WeatherSurface.zenith[i] = class_3532.method_16439((float)f2, (float)zenith[i], (float)f4);
            WeatherSurface.horizon[i] = class_3532.method_16439((float)f2, (float)horizon[i], (float)f5);
        }
        float f6 = zenith[0] * 0.2126f + zenith[1] * 0.7152f + zenith[2] * 0.0722f;
        if (Math.abs(f6 - f3) > 0.3f * Math.max(f6, f3) + 0.01f) {
            domeFresh = true;
        }
        float f7 = ((Float)class_41842.method_75756().method_75689(class_12206.field_64340, f)).floatValue() * ((float)Math.PI / 180);
        daylight = class_3532.method_15363((float)((Float)class_41842.method_75756().method_75689(class_12206.field_64346, f)).floatValue(), (float)0.0f, (float)1.0f);
        float f8 = class_3532.method_15362((double)f7);
        float f9 = (1.0f - f2 * 0.9f) * (1.0f - class_6382.method_8430(f) * 0.85f);
        sunX = -class_3532.method_15374((double)f7);
        sunY = f8;
        sunZ = 0.0f;
        if (f8 > -0.08f) {
            float f10 = 1.0f - class_3532.method_15363((float)(f8 / 0.35f), (float)0.0f, (float)1.0f);
            sunStrength = class_3532.method_15363((float)((f8 + 0.08f) / 0.2f), (float)0.0f, (float)1.0f) * f9;
            WeatherSurface.sunColor[0] = 1.0f;
            WeatherSurface.sunColor[1] = 0.94f - 0.22f * f10;
            WeatherSurface.sunColor[2] = 0.86f - 0.4f * f10;
        } else {
            sunX = -sunX;
            sunY = -sunY;
            sunStrength = 0.35f * class_3532.method_15363((float)((-f8 - 0.08f) / 0.2f), (float)0.0f, (float)1.0f) * f9;
            WeatherSurface.sunColor[0] = 0.72f;
            WeatherSurface.sunColor[1] = 0.8f;
            WeatherSurface.sunColor[2] = 1.0f;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void draw(class_276 class_2762, GpuBufferSlice gpuBufferSlice, class_243 class_2432, @Nullable GpuTextureView gpuTextureView) {
        try {
            RenderPipeline renderPipeline;
            GpuTextureView gpuTextureView2 = class_2762.method_71639();
            GpuTextureView gpuTextureView3 = class_2762.method_71640();
            if (gpuTextureView2 == null || gpuTextureView3 == null) {
                return;
            }
            GpuDevice gpuDevice = RenderSystem.getDevice();
            RenderPipeline renderPipeline2 = gpuTextureView != null ? PIPELINE_MASKED : PIPELINE;
            RenderPipeline renderPipeline3 = renderPipeline = gpuTextureView != null ? SKY_MASKED : SKY;
            if (!gpuDevice.precompilePipeline(renderPipeline2).isValid() || !gpuDevice.precompilePipeline(renderPipeline).isValid()) {
                error = "Surface shader compilation failed";
                return;
            }
            int n = gpuTextureView2.getWidth(0);
            int n2 = gpuTextureView2.getHeight(0);
            WeatherSurface.ensure(gpuDevice, n, n2, gpuTextureView2.texture().getFormat());
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            MAP.upload(gpuDevice, commandEncoder);
            GpuTextureView gpuTextureView4 = MAP.view();
            if (gpuTextureView4 == null) {
                return;
            }
            commandEncoder.copyTextureToTexture(gpuTextureView2.texture(), scene, 0, 0, 0, 0, 0, n, n2);
            commandEncoder.writeToBuffer(uniforms.slice(), WeatherSurface.uniforms(n, n2, class_2432));
            class_12137 class_121372 = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
            class_12137 class_121373 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
            GpuQuery gpuQuery = timing ? WeatherSurface.beginTiming(commandEncoder) : null;
            try {
                try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober weather sky", domeViews[dome ^ 1], OptionalInt.empty());){
                    renderPass.setPipeline(renderPipeline);
                    renderPass.setUniform("WeatherSurface", uniforms);
                    renderPass.bindTexture("SceneSampler", sceneView, class_121373);
                    renderPass.bindTexture("DepthSampler", gpuTextureView3, class_121372);
                    renderPass.bindTexture("PreviousSampler", domeViews[dome], class_121372);
                    if (gpuTextureView != null) {
                        renderPass.bindTexture("HandMaskSampler", gpuTextureView, class_121372);
                    }
                    renderPass.draw(0, 3);
                }
                dome ^= 1;
                domeFresh = false;
                renderPass = commandEncoder.createRenderPass(() -> "Sober weather surfaces", gpuTextureView2, OptionalInt.empty());
                try {
                    renderPass.setPipeline(renderPipeline2);
                    renderPass.setUniform("Fog", gpuBufferSlice);
                    renderPass.setUniform("WeatherSurface", uniforms);
                    renderPass.bindTexture("SceneSampler", sceneView, class_121373);
                    renderPass.bindTexture("DepthSampler", gpuTextureView3, class_121372);
                    renderPass.bindTexture("RainSampler", gpuTextureView4, class_121372);
                    renderPass.bindTexture("SkySampler", domeViews[dome], RenderSystem.getSamplerCache().method_75293(AddressMode.REPEAT, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false));
                    if (gpuTextureView != null) {
                        renderPass.bindTexture("HandMaskSampler", gpuTextureView, class_121372);
                    }
                    renderPass.draw(0, 3);
                }
                finally {
                    if (renderPass != null) {
                        renderPass.close();
                    }
                }
            }
            finally {
                if (gpuQuery != null) {
                    commandEncoder.timerQueryEnd(gpuQuery);
                    pendingQuery = gpuQuery;
                }
            }
            drawn = Math.max(1, MAP.knownColumns());
        }
        catch (Exception exception) {
            if (!exception.toString().equals(error)) {
                Atmosphere.LOGGER.error("Weather surface rendering failed", (Throwable)exception);
            }
            error = exception.toString();
        }
    }

    private static ByteBuffer uniforms(int n, int n2, class_243 class_2432) {
        Atmosphere atmosphere = Atmosphere.WEATHER;
        int n3 = class_3532.method_15357((double)class_2432.field_1352);
        int n4 = class_3532.method_15357((double)class_2432.field_1351);
        int n5 = class_3532.method_15357((double)class_2432.field_1350);
        float f = frameTime;
        return Settling.uniforms(Std140Builder.intoBuffer((ByteBuffer)staging.clear()).putMat4f((Matrix4fc)inverse).putMat4f((Matrix4fc)viewProj).putVec4((float)n, (float)n2, 2.0f / (focal * (float)n2), time % 3600.0f).putVec4((float)(class_2432.field_1352 - (double)n3), (float)(class_2432.field_1351 - (double)n4), (float)(class_2432.field_1350 - (double)n5), (float)class_2432.field_1351).putIVec4(n3, n4, n5, debug).putVec4(rain, snow, fire, atmosphere.coverage.floatValue()).putVec4(atmosphere.reflections.enabled() ? 1.0f : 0.0f, WeatherParticles.flash(), atmosphere.wind.floatValue(), atmosphere.intensity.floatValue()).putVec4(sunX, sunY, sunZ, sunStrength).putVec4(sunColor[0], sunColor[1], sunColor[2], daylight).putVec4(zenith[0], zenith[1], zenith[2], 0.05f).putVec4(horizon[0], horizon[1], horizon[2], class_310.method_1551().field_1773.method_32796()).putVec4(1.0f - (float)Math.exp(-f * 6.0f), 1.0f - (float)Math.exp((double)(-f) * 0.8), domeFresh ? 1.0f : 0.0f, 0.0f).get(), class_2432, lastLevel);
    }

    private static void ensure(GpuDevice gpuDevice, int n, int n2, TextureFormat textureFormat) {
        if (uniforms == null) {
            uniforms = gpuDevice.createBuffer(() -> "Sober weather ground", 136, 4384L);
            staging = MemoryUtil.memAlloc((int)4384);
        }
        if (domes[0] == null) {
            for (int i = 0; i < 2; ++i) {
                WeatherSurface.domes[i] = gpuDevice.createTexture(() -> "Sober weather sky dome", 12, TextureFormat.RGBA8, 32, 8, 1, 1);
                WeatherSurface.domeViews[i] = gpuDevice.createTextureView(domes[i]);
            }
            domeFresh = true;
        }
        if (scene == null || scene.getWidth(0) != n || scene.getHeight(0) != n2 || scene.getFormat() != textureFormat) {
            WeatherSurface.closeScene();
            scene = gpuDevice.createTexture(() -> "Sober weather ground scene", 5, textureFormat, n, n2, 1, 1);
            sceneView = gpuDevice.createTextureView(scene);
        }
    }

    private static float ease(float f, float f2, float f3, float f4) {
        return f + (f2 - f) * (1.0f - (float)Math.exp(-f3 * f4));
    }

    private static void rgb(int n, float[] fArray) {
        fArray[0] = (float)(n >> 16 & 0xFF) / 255.0f;
        fArray[1] = (float)(n >> 8 & 0xFF) / 255.0f;
        fArray[2] = (float)(n & 0xFF) / 255.0f;
    }

    public static int surfaceCount() {
        return drawn;
    }

    public static float wetness() {
        return rain;
    }

    public static float snowCover() {
        return snow;
    }

    public static String lastError() {
        return error;
    }

    public static void dev(String string) {
        String[] stringArray = string.split(";");
        switch (stringArray[0]) {
            case "freeze": {
                frozen = true;
                if (stringArray.length <= 1) break;
                time = Float.parseFloat(stringArray[1]);
                break;
            }
            case "unfreeze": {
                frozen = false;
                break;
            }
            case "debug": {
                debug = stringArray.length > 1 ? Integer.parseInt(stringArray[1]) : 0;
                break;
            }
            case "timing": {
                timing = stringArray.length < 2 || Boolean.parseBoolean(stringArray[1]);
                timingMillis = 0.0;
                timingFrames = 0;
                break;
            }
            default: {
                Atmosphere.LOGGER.info("Weather ground: rain={} snow={} fire={} columns={} drawn={} error={}", new Object[]{Float.valueOf(rain), Float.valueOf(snow), Float.valueOf(fire), MAP.knownColumns(), drawn, error});
            }
        }
    }

    private static @Nullable GpuQuery beginTiming(CommandEncoder commandEncoder) {
        if (pendingQuery != null) {
            OptionalLong optionalLong = pendingQuery.getValue();
            if (optionalLong.isEmpty()) {
                return null;
            }
            pendingQuery.close();
            pendingQuery = null;
            timingMillis += (double)optionalLong.getAsLong() / 1000000.0;
            if (++timingFrames == 240) {
                Atmosphere.LOGGER.info("Sober weather ground: {} ms GPU per frame ({} columns)", (Object)String.format(Locale.ROOT, "%.3f", timingMillis / (double)timingFrames), (Object)MAP.knownColumns());
                timingMillis = 0.0;
                timingFrames = 0;
            }
        }
        return commandEncoder.timerQueryBegin();
    }

    private static void closeScene() {
        if (sceneView != null) {
            sceneView.close();
            sceneView = null;
        }
        if (scene != null) {
            scene.close();
            scene = null;
        }
    }

    public static void close() {
        WeatherSurface.closeScene();
        for (int i = 0; i < 2; ++i) {
            if (domeViews[i] != null) {
                domeViews[i].close();
                WeatherSurface.domeViews[i] = null;
            }
            if (domes[i] == null) continue;
            domes[i].close();
            WeatherSurface.domes[i] = null;
        }
        if (uniforms != null) {
            uniforms.close();
            uniforms = null;
        }
        if (staging != null) {
            MemoryUtil.memFree((Buffer)staging);
            staging = null;
        }
        if (pendingQuery != null) {
            pendingQuery.close();
            pendingQuery = null;
        }
        MAP.close();
        lastLevel = null;
        drawn = 0;
        fire = 0.0f;
        snow = 0.0f;
        rain = 0.0f;
        lastNanos = 0L;
    }

    static {
        frameTime = 0.016666668f;
        zenith = new float[3];
        horizon = new float[3];
        sunColor = new float[3];
        sunY = 1.0f;
        domes = new GpuTexture[2];
        domeViews = new GpuTextureView[2];
        domeFresh = true;
    }
}

