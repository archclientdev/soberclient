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

final class GuiBatch {
    private int[] xy = new int[64];
    private float[] uv = new float[64];
    private int[] colors = new int[16];
    private boolean tinted;
    private int count;
    private int minX;
    private int minY;
    private int maxX;
    private int maxY;

    GuiBatch() {
    }

    GuiBatch reset() {
        this.count = 0;
        this.tinted = false;
        this.minY = Integer.MAX_VALUE;
        this.minX = Integer.MAX_VALUE;
        this.maxY = Integer.MIN_VALUE;
        this.maxX = Integer.MIN_VALUE;
        return this;
    }

    void fill(int n, int n2, int n3, int n4) {
        this.quad(Math.min(n, n3), Math.min(n2, n4), Math.max(n, n3), Math.max(n2, n4), 0.0f, 0.0f, 0.0f, 0.0f);
    }

    void quad(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4) {
        this.quad(n, n2, n3, n4, f, f2, f3, f4, 0);
    }

    void quad(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4, int n5) {
        if (n3 > n && n4 > n2) {
            if (this.count * 4 + 4 > this.xy.length) {
                this.xy = Arrays.copyOf(this.xy, this.xy.length * 2);
                this.uv = Arrays.copyOf(this.uv, this.uv.length * 2);
            }
            if (this.count + 1 > this.colors.length) {
                this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
            }
            int n6 = this.count * 4;
            this.xy[n6] = n;
            this.xy[n6 + 1] = n2;
            this.xy[n6 + 2] = n3;
            this.xy[n6 + 3] = n4;
            this.uv[n6] = f;
            this.uv[n6 + 1] = f2;
            this.uv[n6 + 2] = f3;
            this.uv[n6 + 3] = f4;
            this.colors[this.count] = n5;
            if (n5 != 0) {
                this.tinted = true;
            }
            ++this.count;
            this.minX = Math.min(this.minX, n);
            this.minY = Math.min(this.minY, n2);
            this.maxX = Math.max(this.maxX, n3);
            this.maxY = Math.max(this.maxY, n4);
        }
    }

    void submitColored(class_332 class_3322, RenderPipeline renderPipeline, int n) {
        this.submit(class_3322, renderPipeline, class_11231.method_70899(), false, n);
    }

    void submitTextured(class_332 class_3322, RenderPipeline renderPipeline, class_2960 class_29602, int n) {
        if (this.count != 0) {
            class_1044 class_10442 = class_310.method_1551().method_1531().method_4619(class_29602);
            this.submit(class_3322, renderPipeline, class_11231.method_70900((GpuTextureView)class_10442.method_71659(), (class_12137)class_10442.method_75484()), true, n);
        }
    }

    private void submit(class_332 class_3322, RenderPipeline renderPipeline, class_11231 class_112312, boolean bl, int n) {
        if (this.count != 0) {
            Matrix3x2f matrix3x2f = new Matrix3x2f((Matrix3x2fc)class_3322.method_51448());
            class_8030 class_80302 = class_3322.field_44659.method_70863();
            class_8030 class_80303 = new class_8030(this.minX, this.minY, this.maxX - this.minX, this.maxY - this.minY).method_71523((Matrix3x2fc)matrix3x2f);
            class_8030 class_80304 = class_80302 != null ? class_80302.method_49701(class_80303) : class_80303;
            int[] nArray = null;
            if (this.tinted) {
                nArray = Arrays.copyOf(this.colors, this.count);
                for (int i = 0; i < this.count; ++i) {
                    if (nArray[i] != 0) continue;
                    nArray[i] = n;
                }
            }
            class_3322.field_59826.method_70919((class_11244)new Element(renderPipeline, class_112312, matrix3x2f, Arrays.copyOf(this.xy, this.count * 4), bl ? Arrays.copyOf(this.uv, this.count * 4) : null, nArray, this.count, n, class_80302, class_80304));
            this.count = 0;
        }
    }

    private static final class Element
    extends Record
    implements class_11244 {
        private final RenderPipeline pipeline;
        private final class_11231 textureSetup;
        private final Matrix3x2f pose;
        private final int[] xy;
        private final float[] uv;
        private final int[] colors;
        private final int quads;
        private final int color;
        private final class_8030 scissorArea;
        private final class_8030 bounds;

        private Element(RenderPipeline renderPipeline, class_11231 class_112312, Matrix3x2f matrix3x2f, int[] nArray, float[] fArray, int[] nArray2, int n, int n2, class_8030 class_80302, class_8030 class_80303) {
            this.pipeline = renderPipeline;
            this.textureSetup = class_112312;
            this.pose = matrix3x2f;
            this.xy = nArray;
            this.uv = fArray;
            this.colors = nArray2;
            this.quads = n;
            this.color = n2;
            this.scissorArea = class_80302;
            this.bounds = class_80303;
        }

        public void method_70917(class_4588 class_45882) {
            for (int i = 0; i < this.quads; ++i) {
                int n;
                int n2 = i * 4;
                float f = this.xy[n2];
                float f2 = this.xy[n2 + 1];
                float f3 = this.xy[n2 + 2];
                float f4 = this.xy[n2 + 3];
                int n3 = n = this.colors == null ? this.color : this.colors[i];
                if (this.uv == null) {
                    class_45882.method_70815((Matrix3x2fc)this.pose, f, f2).method_39415(n);
                    class_45882.method_70815((Matrix3x2fc)this.pose, f, f4).method_39415(n);
                    class_45882.method_70815((Matrix3x2fc)this.pose, f3, f4).method_39415(n);
                    class_45882.method_70815((Matrix3x2fc)this.pose, f3, f2).method_39415(n);
                    continue;
                }
                float f5 = this.uv[n2];
                float f6 = this.uv[n2 + 1];
                float f7 = this.uv[n2 + 2];
                float f8 = this.uv[n2 + 3];
                class_45882.method_70815((Matrix3x2fc)this.pose, f, f2).method_22913(f5, f6).method_39415(n);
                class_45882.method_70815((Matrix3x2fc)this.pose, f, f4).method_22913(f5, f8).method_39415(n);
                class_45882.method_70815((Matrix3x2fc)this.pose, f3, f4).method_22913(f7, f8).method_39415(n);
                class_45882.method_70815((Matrix3x2fc)this.pose, f3, f2).method_22913(f7, f6).method_39415(n);
            }
        }

        @Override
        public final String toString() {
            return ObjectMethods.bootstrap("toString", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;color;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "color", "scissorArea", "bounds"}, this);
        }

        @Override
        public final int hashCode() {
            return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;color;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "color", "scissorArea", "bounds"}, this);
        }

        @Override
        public final boolean equals(Object object) {
            return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{Element.class, "pipeline;textureSetup;pose;xy;uv;colors;quads;color;scissorArea;bounds", "pipeline", "textureSetup", "pose", "xy", "uv", "colors", "quads", "color", "scissorArea", "bounds"}, this, object);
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

        public int[] xy() {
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

        public int color() {
            return this.color;
        }

        public class_8030 comp_4069() {
            return this.scissorArea;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

