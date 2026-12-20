/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_10789
 */
package dusk.air;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Atmosphere;
import dusk.air.Format;
import net.minecraft.class_10789;

final class WeatherPipelines {
    static final RenderPipeline PARTICLES = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/drops")).withVertexShader(Atmosphere.id("core/weather_particles")).withFragmentShader(Atmosphere.id("core/weather_particles")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withUniform("Fog", class_10789.field_60031).withUniform("SoberWeatherParticles", class_10789.field_60031).withSampler("DepthSampler").withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(Format.AMBIENCE, VertexFormat.class_5596.field_27382).build();
    static final RenderPipeline PARTICLES_MASKED = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Atmosphere.id("pipeline/drops_masked")).withVertexShader(Atmosphere.id("core/weather_particles")).withFragmentShader(Atmosphere.id("core/weather_particles")).withShaderDefine("MASKED").withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withUniform("Fog", class_10789.field_60031).withUniform("SoberWeatherParticles", class_10789.field_60031).withSampler("DepthSampler").withSampler("HandMaskSampler").withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA).withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(Format.AMBIENCE, VertexFormat.class_5596.field_27382).build();

    private WeatherPipelines() {
    }
}

