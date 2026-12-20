/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_1044
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;
import net.minecraft.class_1044;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

final class GuiQuads {
    private float[] xy = new float[128];
    private float[] uv = new float[128];
    private int[] colors = new int[64];
    private int count;
    private float minX;
    private float minY;
    private float maxX;
    private float maxY;

    GuiQuads() {
    }

    GuiQuads reset() {
        this.count = 0;
        this.minY = Float.MAX_VALUE;
        this.minX = Float.MAX_VALUE;
        this.maxY = -3.4028235E38f;
        this.maxX = -3.4028235E38f;
        return this;
    }

    void quad(float[] fArray, float[] fArray2, int[] nArray) {
        int[] nArray2;
        int n;
        if (this.count * 8 + 8 > this.xy.length) {
            this.xy = Arrays.copyOf(this.xy, this.xy.length * 2);
            this.uv = Arrays.copyOf(this.uv, this.uv.length * 2);
            this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
        }
        float f = 0.0f;
        for (int i = 0; i < 4; ++i) {
            n = (i + 1) % 4;
            f += fArray[i * 2] * fArray[n * 2 + 1] - fArray[n * 2] * fArray[i * 2 + 1];
        }
        if (f > 0.0f) {
            int[] nArray3 = new int[4];
            nArray3[0] = 0;
            nArray3[1] = 3;
            nArray3[2] = 2;
            nArray2 = nArray3;
            nArray3[3] = 1;
        } else {
            int[] nArray4 = new int[4];
            nArray4[0] = 0;
            nArray4[1] = 1;
            nArray4[2] = 2;
            nArray2 = nArray4;
            nArray4[3] = 3;
        }
        int[] nArray5 = nArray2;
        for (n = 0; n < 4; ++n) {
            int n2 = nArray5[n];
            int n3 = this.count * 8 + n * 2;
            this.xy[n3] = fArray[n2 * 2];
            this.xy[n3 + 1] = fArray[n2 * 2 + 1];
            this.uv[n3] = fArray2[n2 * 2];
            this.uv[n3 + 1] = fArray2[n2 * 2 + 1];
            this.colors[this.count * 4 + n] = nArray[n2];
            this.minX = Math.min(this.minX, this.xy[n3]);
            this.minY = Math.min(this.minY, this.xy[n3 + 1]);
            this.maxX = Math.max(this.maxX, this.xy[n3]);
            this.maxY = Math.max(this.maxY, this.xy[n3 + 1]);
        }
        ++this.count;
    }

    void submit(class_332 class_3322, RenderPipeline renderPipeline, class_2960 class_29602) {
        if (this.count != 0) {
            class_1044 class_10442 = class_310.method_1551().method_1531().method_4619(class_29602);
            Matrix3x2f matrix3x2f = new Matrix3x2f((Matrix3x2fc)class_3322.method_51448());
            class_8030 class_80302 = class_3322.field_44659.method_70863();
            int n = (int)Math.floor(this.minX);
            int n2 = (int)Math.floor(this.minY);
            class_8030 class_80303 = new class_8030(n, n2, Math.max(1, (int)Math.ceil(this.maxX) - n), Math.max(1, (int)Math.ceil(this.maxY) - n2)).method_71523((Matrix3x2fc)matrix3x2f);
            class_8030 class_80304 = class_80302 != null ? class_80302.method_49701(class_80303) : class_80303;
            class_3322.field_59826.method_70919((class_11244)new Element(renderPipeline, class_11231.method_70900((GpuTextureView)class_10442.method_71659(), (class_12137)class_10442.method_75484()), matrix3x2f, Arrays.copyOf(this.xy, this.count * 8), Arrays.copyOf(this.uv, this.count * 8), Arrays.copyOf(this.colors, this.count * 4), this.count, class_80302, class_80304));
            this.count = 0;
        }
    }

    private static final class Element
    extends Record
    implements class_11244 {
        private final RenderPipeline pipeline;
        private final class_11231 textureSetup;
        private final Matrix3x2f pose;
        private final float[] xy;
        private final float[] uv;
        private final int[] colors;
        private final int quads;
        private final class_8030 scissorArea;
        private final class_8030 bounds;

        private Element(RenderPipeline renderPipeline, class_11231 class_112312, Matrix3x2f matrix3x2f, float[] fArray, float[] fArray2, int[] nArray, int n, class_8030 class_80302, class_8030 class_80303) {
            this.pipeline = renderPipeline;
            this.textureSetup = class_112312;
            this.pose = matrix3x2f;
            this.xy = fArray;
            this.uv = fArray2;
            this.colors = nArray;
            this.quads = n;
            this.scissorArea = class_80302;
            this.bounds = class_80303;
        }

        public void method_70917(class_4588 class_45882) {
            for (int i = 0; i < this.quads; ++i) {
                for (int j = 0; j < 4; ++j) {
                    int n = i * 8 + j * 2;
                    class_45882.method_70815((Matrix3x2fc)this.pose, this.xy[n], this.xy[n + 1]).method_22913(this.uv[n], this.uv[n + 1]).method_39415(this.colors[i * 4 + j]);
                }
            }
        }

        @Override
        public final String toString() {
            return ObjectMethods.bootstrap("toString", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "scissorArea", "bounds"}, this);
        }

        @Override
        public final int hashCode() {
            return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "scissorArea", "bounds"}, this);
        }

        @Override
        public final boolean equals(Object object) {
            return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "scissorArea", "bounds"}, this, object);
        }

        public RenderPipeline comp_4055() {
            return this.pipeline;
        }

        public class_11231 comp_4056() {
            return this.textureSetup;
        }

        public Matrix3x2f pose() {
            return this.pose;
        }

        public float[] xy() {
            return this.xy;
        }

        public float[] uv() {
            return this.uv;
        }

        public int[] colors() {
            return this.colors;
        }

        public int quads() {
            return this.quads;
        }

        public class_8030 comp_4069() {
            return this.scissorArea;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

