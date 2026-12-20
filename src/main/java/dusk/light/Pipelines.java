/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 *  net.minecraft.class_290
 */
package dusk.light;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Wave;
import net.minecraft.class_10789;
import net.minecraft.class_290;

public final class Pipelines {
    public static final RenderPipeline RADIANCE_MASK = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Wave.id("pipeline/radiance_mask")).withVertexShader(Wave.id("core/radiance_mask")).withFragmentShader(Wave.id("core/radiance_mask")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withSampler("Sampler0").withoutBlend().withDepthWrite(false).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthBias(-1.0f, -10.0f).withCull(false).withVertexFormat(class_290.field_1585, VertexFormat.class_5596.field_27382).build();
    public static final RenderPipeline RADIANCE_SEED = Pipelines.radiance("radiance_seed", "MaskSampler");
    public static final RenderPipeline RADIANCE_FLOOD = Pipelines.radiance("radiance_flood", "FloodSampler");
    public static final RenderPipeline RADIANCE_REFINE = Pipelines.radiance("radiance_refine", "MaskSampler", "FloodSampler");
    public static final RenderPipeline RADIANCE = Pipelines.radiance("radiance", "MaskSampler", "FieldSampler");

    private static RenderPipeline radiance(String string, String ... stringArray) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Wave.id("pipeline/" + string)).withVertexShader(Wave.id("core/radiance_rect")).withFragmentShader(Wave.id("core/" + string)).withUniform("SoberRadiance", class_10789.field_60031).withUniform("SoberRadianceSlots", class_10789.field_60031);
        for (String string2 : stringArray) {
            builder.withSampler(string2);
        }
        if (string.equals("radiance_flood")) {
            builder.withUniform("RadianceStep", class_10789.field_60031);
        }
        if (string.equals("radiance")) {
            builder.withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA);
        } else {
            builder.withoutBlend();
        }
        return builder.withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    }
}

