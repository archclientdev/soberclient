/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_6367
 */
package dusk;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.cord.input.GlassAccess;
import net.minecraft.class_10789;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_6367;

final class StreamGlass {
    private class_6367 copy;
    private boolean failed;
    private RenderPipeline pipe;

    StreamGlass() {
    }

    void release() {
        if (this.copy != null) {
            this.copy.method_1238();
            this.copy = null;
        }
    }

    void capture(boolean enabled) {
        if (!enabled || this.failed) {
            this.release();
            return;
        }
        try {
            GpuDevice gpu;
            if (this.pipe == null) {
                this.pipe = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"sobercord", (String)"liquid")).withVertexShader("core/position_tex_color").withFragmentShader(class_2960.method_60655((String)"sobercord", (String)"core/liquid")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withSampler("Sampler0").withBlend(BlendFunction.TRANSLUCENT).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).build();
            }
            if (!(gpu = RenderSystem.getDevice()).precompilePipeline(this.pipe).isValid()) {
                throw new IllegalStateException("Glass compilation failed");
            }
            class_276 target = class_310.method_1551().method_1522();
            if (this.copy == null) {
                this.copy = new class_6367("Spotify glass", target.field_1482, target.field_1481, false);
            } else if (this.copy.field_1482 != target.field_1482 || this.copy.field_1481 != target.field_1481) {
                this.copy.method_1234(target.field_1482, target.field_1481);
            }
            gpu.createCommandEncoder().copyTextureToTexture(target.method_30277(), this.copy.method_30277(), 0, 0, 0, 0, 0, target.field_1482, target.field_1481);
        }
        catch (RuntimeException e) {
            this.failed = true;
            this.release();
            e.printStackTrace();
        }
    }

    int draw(class_332 g, int y, int width, int height, int alpha) {
        if (this.copy == null || alpha == 0) {
            return alpha;
        }
        ((GlassAccess)g).sober$glass(this.pipe, this.copy.method_71639(), RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR), 0, y, width, y + height, 0.0f, 1.0f, 0.0f, 1.0f, alpha << 24 | width << 16 | height << 8 | 0xFF);
        return Math.round((float)alpha * 0.64f);
    }
}

