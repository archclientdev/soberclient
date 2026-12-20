/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_276
 *  net.minecraft.class_287
 *  net.minecraft.class_289
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_9801
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package dusk.cord;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.cord.Colors;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_10789;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class Gfx {
    public static final RenderPipeline GLOW = Gfx.pipeline("glow", BlendFunction.LIGHTNING, true);
    public static final RenderPipeline GLOW_NO_DEPTH = Gfx.pipeline("glow_no_depth", BlendFunction.LIGHTNING, false);
    public static final RenderPipeline BLEND = Gfx.pipeline("blend", BlendFunction.TRANSLUCENT, true);
    public static final RenderPipeline BLEND_NO_DEPTH = Gfx.pipeline("blend_no_depth", BlendFunction.TRANSLUCENT, false);
    private static final Matrix4f IDENTITY = new Matrix4f();
    private static final Vector4f WHITE = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
    private static final Vector3f ZERO = new Vector3f();

    private Gfx() {
    }

    private static RenderPipeline pipeline(String name, BlendFunction blend, boolean depthTest) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"sobercord", (String)("pipeline/" + name))).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withVertexShader("core/position_color").withFragmentShader("core/position_color").withBlend(blend).withDepthWrite(false).withCull(false).withVertexFormat(class_290.field_1576, VertexFormat.class_5596.field_27382);
        if (!depthTest) {
            builder = builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
        }
        return builder.build();
    }

    public static class_287 begin() {
        return class_289.method_1348().method_60827(VertexFormat.class_5596.field_27382, class_290.field_1576);
    }

    public static void draw(RenderPipeline pipeline, class_287 builder) {
        Gfx.draw(pipeline, builder, (Matrix4fc)RenderSystem.getModelViewMatrix());
    }

    public static void draw(RenderPipeline pipeline, class_287 builder, Matrix4fc modelView) {
        class_9801 mesh = builder.method_60794();
        if (mesh == null) {
            return;
        }
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().method_71106(modelView, (Vector4fc)WHITE, (Vector3fc)ZERO, (Matrix4fc)IDENTITY);
        try (class_9801 class_98012 = mesh;){
            GpuBuffer vertices = pipeline.getVertexFormat().uploadImmediateVertexBuffer(mesh.method_60818());
            RenderSystem.class_5590 indices = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)mesh.method_60822().comp_752());
            int indexCount = mesh.method_60822().comp_751();
            GpuBuffer indexBuffer = indices.method_68274(indexCount);
            class_276 target = class_310.method_1551().method_1522();
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "myclient immediate draw", target.method_71639(), OptionalInt.empty(), target.method_71640(), OptionalDouble.empty());){
                pass.setPipeline(pipeline);
                RenderSystem.bindDefaultUniforms((RenderPass)pass);
                pass.setUniform("DynamicTransforms", transforms);
                pass.setVertexBuffer(0, vertices);
                pass.setIndexBuffer(indexBuffer, indices.method_31924());
                pass.drawIndexed(0, 0, indexCount, 1);
            }
        }
    }

    public static void quad(class_287 b, float x1, float y1, float z1, int c1, float x2, float y2, float z2, int c2, float x3, float y3, float z3, int c3, float x4, float y4, float z4, int c4) {
        b.method_22912(x1, y1, z1).method_39415(c1);
        b.method_22912(x2, y2, z2).method_39415(c2);
        b.method_22912(x3, y3, z3).method_39415(c3);
        b.method_22912(x4, y4, z4).method_39415(c4);
    }

    public static void billboard(class_287 b, float x, float y, float z, float lx, float ly, float lz, float ux, float uy, float uz, int color) {
        b.method_22912(x + lx + ux, y + ly + uy, z + lz + uz).method_39415(color);
        b.method_22912(x - lx + ux, y - ly + uy, z - lz + uz).method_39415(color);
        b.method_22912(x - lx - ux, y - ly - uy, z - lz - uz).method_39415(color);
        b.method_22912(x + lx - ux, y + ly - uy, z + lz - uz).method_39415(color);
    }

    public static void softDisc(class_287 b, float x, float y, float z, float lx, float ly, float lz, float ux, float uy, float uz, int centre, int segments) {
        int rim = Colors.withAlpha(centre, 0);
        for (int i = 0; i < segments; ++i) {
            double a0 = Math.PI * 2 * (double)i / (double)segments;
            double a1 = Math.PI * 2 * (double)(i + 1) / (double)segments;
            float c0 = (float)Math.cos(a0);
            float s0 = (float)Math.sin(a0);
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            b.method_22912(x, y, z).method_39415(centre);
            b.method_22912(x, y, z).method_39415(centre);
            b.method_22912(x + lx * c0 + ux * s0, y + ly * c0 + uy * s0, z + lz * c0 + uz * s0).method_39415(rim);
            b.method_22912(x + lx * c1 + ux * s1, y + ly * c1 + uy * s1, z + lz * c1 + uz * s1).method_39415(rim);
        }
    }
}

