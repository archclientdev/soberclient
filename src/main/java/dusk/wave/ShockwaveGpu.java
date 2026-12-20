/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.GpuQuery
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_1011$class_1012
 *  net.minecraft.class_10789
 *  net.minecraft.class_12137
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_310
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  org.jspecify.annotations.Nullable
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.wave;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Wave;
import dusk.wave.Shockwaves;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.OptionalLong;
import net.minecraft.class_1011;
import net.minecraft.class_10789;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_310;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

final class ShockwaveGpu {
    private static final int UBO_SIZE = 240;
    private static final int TEXELS = 3;
    private static final int GROUND_BYTES = 49152;
    private static final RenderPipeline PIPELINE = ShockwaveGpu.pipeline("shockwave", false);
    private static final RenderPipeline PIPELINE_MASKED = ShockwaveGpu.pipeline("shockwave_masked", true);
    private static @Nullable GpuBuffer uniforms;
    private static @Nullable ByteBuffer staging;
    private static @Nullable ByteBuffer groundBytes;
    private static @Nullable GpuTexture ground;
    private static @Nullable GpuTextureView groundView;
    private static @Nullable GpuTexture scene;
    private static @Nullable GpuTextureView sceneView;
    private static int sceneWidth;
    private static int sceneHeight;
    private static final boolean[] motion;
    private static final Vector4f corner;
    private static final float[] rect;
    private static boolean timing;
    private static @Nullable GpuQuery pendingQuery;
    private static double timingMillis;
    private static int timingFrames;

    private ShockwaveGpu() {
    }

    private static RenderPipeline pipeline(String string, boolean bl) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Wave.id("pipeline/" + string)).withVertexShader(Wave.id("core/shockwave")).withFragmentShader(Wave.id("core/shockwave")).withUniform("Fog", class_10789.field_60031).withUniform("SoberShockwave", class_10789.field_60031).withSampler("DepthSampler").withSampler("SceneSampler").withSampler("GroundSampler");
        if (bl) {
            builder.withShaderDefine("MASKED").withSampler("HandMaskSampler");
        }
        return builder.withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    }

    static void setTiming(boolean bl) {
        timing = bl;
        timingMillis = 0.0;
        timingFrames = 0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void draw(class_310 class_3102) {
        class_276 class_2762 = class_3102.method_1522();
        GpuTextureView gpuTextureView = class_2762.method_71639();
        GpuTexture gpuTexture = class_2762.method_30277();
        GpuTextureView gpuTextureView2 = class_2762.method_71640();
        if (gpuTextureView == null || gpuTexture == null || gpuTextureView2 == null || Shockwaves.fog == null) {
            return;
        }
        GpuDevice gpuDevice = RenderSystem.getDevice();
        if (!gpuDevice.precompilePipeline(PIPELINE).isValid()) {
            return;
        }
        if (!ShockwaveGpu.rectangle()) {
            return;
        }
        ShockwaveGpu.ensure(gpuDevice, class_2762.field_1482, class_2762.field_1481);
        CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
        ShockwaveGpu.pack();
        commandEncoder.writeToTexture(ground, groundBytes.clear(), class_1011.class_1012.field_4997, 0, 0, 0, 0, 192, 64);
        commandEncoder.copyTextureToTexture(gpuTexture, scene, 0, 0, 0, 0, 0, class_2762.field_1482, class_2762.field_1481);
        GpuTextureView gpuTextureView3 = Shockwaves.shaders ? null : null;
        RenderPipeline renderPipeline = gpuTextureView3 != null && gpuDevice.precompilePipeline(PIPELINE_MASKED).isValid() ? PIPELINE_MASKED : PIPELINE;
        Wave wave = Wave.SHOCKWAVE;
        Wave.Palette palette = Wave.Palette.resolve((String)wave.palette.get(), wave.color.argb());
        Std140Builder std140Builder = Std140Builder.intoBuffer((ByteBuffer)staging.clear()).putMat4f((Matrix4fc)Shockwaves.viewProj).putMat4f((Matrix4fc)Shockwaves.inverse).putVec4((float)class_2762.field_1482, (float)class_2762.field_1481, wave.glow.floatValue(), 0.0f).putVec4((float)((double)Shockwaves.originX - Shockwaves.camX), (float)((double)Shockwaves.originZ - Shockwaves.camZ), (float)((double)Shockwaves.baseY - Shockwaves.camY), 64.0f).putVec4(Shockwaves.highest + 0.01f, Shockwaves.deepest + 0.01f, Shockwaves.focal * (float)class_2762.field_1481 * 0.5f, 0.0f).putVec4(ShockwaveGpu.channel(palette.first, 16), ShockwaveGpu.channel(palette.first, 8), ShockwaveGpu.channel(palette.first, 0), 0.0f).putVec4(ShockwaveGpu.channel(palette.second, 16), ShockwaveGpu.channel(palette.second, 8), ShockwaveGpu.channel(palette.second, 0), 0.0f).putVec4(ShockwaveGpu.channel(palette.accent, 16), ShockwaveGpu.channel(palette.accent, 8), ShockwaveGpu.channel(palette.accent, 0), 0.0f).putVec4(rect[0], rect[1], rect[2], rect[3]);
        commandEncoder.writeToBuffer(uniforms.slice(), std140Builder.get());
        class_12137 class_121372 = RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST);
        GpuQuery gpuQuery = timing ? ShockwaveGpu.beginTiming(commandEncoder) : null;
        try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober shockwave", gpuTextureView, OptionalInt.empty());){
            renderPass.setPipeline(renderPipeline);
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("Fog", Shockwaves.fog);
            renderPass.setUniform("SoberShockwave", uniforms);
            renderPass.bindTexture("DepthSampler", gpuTextureView2, class_121372);
            renderPass.bindTexture("SceneSampler", sceneView, class_121372);
            renderPass.bindTexture("GroundSampler", groundView, class_121372);
            if (renderPipeline == PIPELINE_MASKED) {
                renderPass.bindTexture("HandMaskSampler", gpuTextureView3, class_121372);
            }
            renderPass.draw(0, 6);
        }
        finally {
            if (gpuQuery != null) {
                commandEncoder.timerQueryEnd(gpuQuery);
                pendingQuery = gpuQuery;
            }
        }
    }

    private static void pack() {
        int n;
        int n2;
        int n3;
        int n4 = 64;
        ByteBuffer byteBuffer = groundBytes;
        MemoryUtil.memSet((long)MemoryUtil.memAddress0((Buffer)byteBuffer), (int)0, (long)49152L);
        int n5 = Shockwaves.boxX0;
        int n6 = Shockwaves.boxX1;
        int n7 = Shockwaves.boxZ0;
        int n8 = Shockwaves.boxZ1;
        for (n3 = n7; n3 <= n8; ++n3) {
            for (n2 = n5; n2 <= n6; ++n2) {
                n = n3 * n4 + n2;
                ShockwaveGpu.motion[n] = !Float.isNaN(Shockwaves.tops[n]) && (Math.abs(Shockwaves.sinks[n]) > 8.0E-4f || Shockwaves.shines[n] > 0.004f);
            }
        }
        for (n3 = n7; n3 <= n8; ++n3) {
            for (n2 = n5; n2 <= n6; ++n2) {
                n = n3 * n4 + n2;
                float f = Shockwaves.tops[n];
                if (Float.isNaN(f)) continue;
                int n9 = ShockwaveGpu.moves(n2, n3, 1, n5, n6, n7, n8) ? 1 : 0;
                int n10 = n9 == 1 || ShockwaveGpu.moves(n2, n3, 2, n5, n6, n7, n8) ? 2 : 0;
                int n11 = Math.clamp((long)(Math.round((f - (float)Shockwaves.baseY) * 256.0f) + 8192), 1, 16383);
                float f2 = Shockwaves.sinks[n];
                int n12 = Math.clamp((long)(Math.round(f2 * 16384.0f) + 32768), 0, 65535);
                int n13 = (n3 * n4 + n2) * 3 * 4;
                byteBuffer.put(n13, (byte)(n11 >> 6));
                byteBuffer.put(n13 + 1, (byte)((n11 & 0x3F) << 2 | n9 | n10));
                byteBuffer.put(n13 + 2, (byte)(n12 >> 8));
                byteBuffer.put(n13 + 3, (byte)n12);
                byteBuffer.put(n13 + 4, (byte)Math.round(Math.clamp(Shockwaves.shines[n], 0.0f, 1.0f) * 255.0f));
                byteBuffer.put(n13 + 5, (byte)Math.round(Shockwaves.hues[n] * 255.0f));
                byteBuffer.put(n13 + 7, (byte)-1);
                byteBuffer.put(n13 + 8, ShockwaveGpu.edge(f, f2, n2 - 1, n3, n5, n6, n7, n8));
                byteBuffer.put(n13 + 9, ShockwaveGpu.edge(f, f2, n2 + 1, n3, n5, n6, n7, n8));
                byteBuffer.put(n13 + 10, ShockwaveGpu.edge(f, f2, n2, n3 - 1, n5, n6, n7, n8));
                byteBuffer.put(n13 + 11, ShockwaveGpu.edge(f, f2, n2, n3 + 1, n5, n6, n7, n8));
            }
        }
    }

    private static byte edge(float f, float f2, int n, int n2, int n3, int n4, int n5, int n6) {
        int n7;
        float f3 = f;
        float f4 = 0.0f;
        if (n >= n3 && n <= n4 && n2 >= n5 && n2 <= n6 && !Float.isNaN(Shockwaves.tops[n7 = n2 * 64 + n])) {
            f3 = Shockwaves.tops[n7];
            f4 = Shockwaves.sinks[n7];
        }
        float f5 = f3 - f4 - (f - f2);
        float f6 = f2 - f4;
        float f7 = Math.max(Math.min(f5, f6), 0.0f);
        float f8 = Math.max(Math.min(-f5, -f6), 0.0f);
        return (byte)Math.clamp((long)(Math.round((f7 - f8) * 512.0f) + 128), 0, 255);
    }

    private static boolean moves(int n, int n2, int n3, int n4, int n5, int n6, int n7) {
        int n8 = 64;
        for (int i = Math.max(n2 - n3, n6); i <= Math.min(n2 + n3, n7); ++i) {
            for (int j = Math.max(n - n3, n4); j <= Math.min(n + n3, n5); ++j) {
                if (!motion[i * n8 + j]) continue;
                return true;
            }
        }
        return false;
    }

    private static boolean rectangle() {
        float f;
        float f2 = Float.MAX_VALUE;
        float f3 = -3.4028235E38f;
        int n = 64;
        for (int i = Shockwaves.boxZ0; i <= Shockwaves.boxZ1; ++i) {
            for (int j = Shockwaves.boxX0; j <= Shockwaves.boxX1; ++j) {
                f = Shockwaves.tops[i * n + j];
                if (Float.isNaN(f)) continue;
                f2 = Math.min(f2, f);
                f3 = Math.max(f3, f);
            }
        }
        if (f2 > f3) {
            return false;
        }
        float f4 = (float)((double)(Shockwaves.originX + Shockwaves.boxX0) - Shockwaves.camX);
        float f5 = (float)((double)(Shockwaves.originX + Shockwaves.boxX1 + 1) - Shockwaves.camX);
        f = (float)((double)(Shockwaves.originZ + Shockwaves.boxZ0) - Shockwaves.camZ);
        float f6 = (float)((double)(Shockwaves.originZ + Shockwaves.boxZ1 + 1) - Shockwaves.camZ);
        float f7 = (float)((double)(f2 - Shockwaves.deepest - 0.05f) - Shockwaves.camY);
        float f8 = (float)((double)(f3 + Shockwaves.highest + 0.05f) - Shockwaves.camY);
        float f9 = Float.MAX_VALUE;
        float f10 = Float.MAX_VALUE;
        float f11 = -3.4028235E38f;
        float f12 = -3.4028235E38f;
        boolean bl = false;
        for (int i = 0; i < 8; ++i) {
            corner.set((i & 1) == 0 ? f4 : f5, (i & 2) == 0 ? f7 : f8, (i & 4) == 0 ? f : f6, 1.0f);
            Shockwaves.viewProj.transform(corner);
            if (ShockwaveGpu.corner.w < 0.05f) {
                bl = true;
                break;
            }
            float f13 = ShockwaveGpu.corner.x / ShockwaveGpu.corner.w;
            float f14 = ShockwaveGpu.corner.y / ShockwaveGpu.corner.w;
            f9 = Math.min(f9, f13);
            f10 = Math.min(f10, f14);
            f11 = Math.max(f11, f13);
            f12 = Math.max(f12, f14);
        }
        if (bl) {
            f10 = -1.0f;
            f9 = -1.0f;
            f12 = 1.0f;
            f11 = 1.0f;
        }
        ShockwaveGpu.rect[0] = Math.max(f9, -1.0f);
        ShockwaveGpu.rect[1] = Math.max(f10, -1.0f);
        ShockwaveGpu.rect[2] = Math.min(f11, 1.0f);
        ShockwaveGpu.rect[3] = Math.min(f12, 1.0f);
        return rect[0] < rect[2] && rect[1] < rect[3];
    }

    private static void ensure(GpuDevice gpuDevice, int n, int n2) {
        if (uniforms == null) {
            uniforms = gpuDevice.createBuffer(() -> "Sober shockwave", 136, 240L);
            staging = MemoryUtil.memAlloc((int)240);
            groundBytes = MemoryUtil.memAlloc((int)49152);
            ground = gpuDevice.createTexture(() -> "Sober shockwave ground", 5, TextureFormat.RGBA8, 192, 64, 1, 1);
            groundView = gpuDevice.createTextureView(ground);
        }
        if (scene != null && sceneWidth == n && sceneHeight == n2) {
            return;
        }
        if (scene != null) {
            sceneView.close();
            scene.close();
        }
        scene = gpuDevice.createTexture(() -> "Sober shockwave scene", 5, TextureFormat.RGBA8, n, n2, 1, 1);
        sceneView = gpuDevice.createTextureView(scene);
        sceneWidth = n;
        sceneHeight = n2;
    }

    private static float channel(int n, int n2) {
        return (float)(n >>> n2 & 0xFF) / 255.0f;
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
                Wave.LOGGER.info("Sober shockwave: {} ms GPU per frame ({} waves)", (Object)String.format(Locale.ROOT, "%.3f", timingMillis / (double)timingFrames), (Object)Shockwaves.waves.size());
                timingMillis = 0.0;
                timingFrames = 0;
            }
        }
        return commandEncoder.timerQueryBegin();
    }

    static {
        motion = new boolean[4096];
        corner = new Vector4f();
        rect = new float[4];
    }
}

