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
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.sober.gui.GuiBatch;
import net.minecraft.class_10789;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class SdfText {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"sober", (String)"sdf_text")).withVertexShader(class_2960.method_60656((String)"core/position_tex_color")).withFragmentShader(class_2960.method_60655((String)"sober", (String)"sdf_text")).withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withSampler("Sampler0").withBlend(BlendFunction.TRANSLUCENT).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withVertexFormat(class_290.field_1575, VertexFormat.class_5596.field_27382).build();
    private static final class_2960 ATLAS = class_2960.method_60655((String)"sober", (String)"textures/font/xuong_regular_sdf.png");
    private static final GuiBatch BATCH = new GuiBatch();
    private static final int[] ADVANCES = new int[]{2, 2, 3, 7, 6, 6, 7, 2, 2, 2, 4, 4, 2, 4, 2, 3, 6, 4, 6, 5, 6, 5, 6, 5, 6, 6, 2, 2, 4, 4, 4, 5, 8, 6, 6, 6, 6, 6, 5, 6, 6, 2, 5, 6, 4, 7, 6, 6, 6, 6, 5, 6, 5, 6, 6, 9, 6, 5, 6, 2, 3, 2, 6, 4, 4, 6, 6, 6, 6, 6, 5, 6, 6, 2, 5, 6, 4, 7, 6, 6, 6, 6, 5, 6, 5, 6, 6, 9, 6, 5, 6, 3, 2, 3, 5};

    private SdfText() {
    }

    public static boolean supports(String string) {
        return string.codePoints().allMatch(n -> n >= 32 && n < 127);
    }

    public static int width(String string) {
        int n = 0;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            n += c >= ' ' && c < '\u007f' ? ADVANCES[c - 32] : 6;
        }
        return n;
    }

    public static void draw(class_332 class_3322, String string, int n, int n2, int n3) {
        if (n3 >>> 24 != 0) {
            GuiBatch guiBatch = BATCH.reset();
            int n4 = n;
            for (int i = 0; i < string.length(); ++i) {
                char c = string.charAt(i);
                if (c >= ' ' && c < '\u007f') {
                    int n5 = c - 32;
                    if (c != ' ') {
                        float f = (float)(n5 % 16) * 96.0f;
                        float f2 = (float)(n5 / 16) * 96.0f;
                        guiBatch.quad(n4 - 1, n2 - 5, n4 + 15, n2 + 11, (f + 0.0f) / 1536.0f, (f2 + 0.0f) / 576.0f, (f + 96.0f) / 1536.0f, (f2 + 96.0f) / 576.0f);
                    }
                    n4 += ADVANCES[n5];
                    continue;
                }
                n4 += 6;
            }
            guiBatch.submitTextured(class_3322, PIPELINE, ATLAS, n3);
        }
    }
}

