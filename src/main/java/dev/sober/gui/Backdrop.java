/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_276
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_6367
 *  org.joml.Matrix3x2fStack
 *  org.joml.Vector2f
 */
package dev.sober.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.sober.SoberClient;
import dev.sober.gui.GuiBatch;
import dev.sober.gui.Theme;
import java.util.OptionalInt;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_6367;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class Backdrop {
    private static final class_2960 ID = class_2960.method_60655((String)"sober", (String)"dynamic/backdrop");
    private static final class_2960 ID_HEAVY = class_2960.method_60655((String)"sober", (String)"dynamic/backdrop_heavy");
    private static final class_6367[] heavy = new class_6367[4];
    private static Texture heavyTexture;
    private static final class_2960 ID_FROST;
    private static final class_6367[] frost;
    private static Texture frostTexture;
    private static class_2960 drawId;
    private static final float LENS = 0.94f;
    private static final int DOWN_STEPS = 2;
    private static final int UP_STEPS = 1;
    private static final RenderPipeline GLASS;
    private static final RenderPipeline GLASS_DENSE;
    private static int glassState;
    private static final class_6367[] down;
    private static final class_6367[] up;
    private static final GuiBatch BATCH;
    private static Texture texture;
    private static boolean ready;
    private static boolean wanted;
    private static boolean broken;
    private static boolean menuRequested;
    private static int menuMisses;

    private Backdrop() {
    }

    public static void capture(class_310 class_3102) {
        ready = false;
        wanted = !broken && Theme.liquidGlass() && class_3102.field_1687 != null && !class_3102.field_1690.field_1842;
    }

    private static boolean ensure() {
        if (!ready && wanted) {
            wanted = false;
            ready = Backdrop.chain(class_310.method_1551());
        }
        return ready;
    }

    public static boolean requestMenu(class_310 class_3102) {
        if (!broken && menuMisses <= 5 && class_3102.field_1687 == null && Theme.liquidGlass() && Backdrop.glassReady()) {
            if (menuRequested) {
                ++menuMisses;
            }
            if (texture == null && !Backdrop.chain(class_3102)) {
                return false;
            }
            menuRequested = true;
            return true;
        }
        return false;
    }

    public static boolean menuActive() {
        return menuRequested;
    }

    public static boolean captureMenu() {
        if (!menuRequested) {
            return false;
        }
        menuRequested = false;
        menuMisses = 0;
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1687 != null) {
            return false;
        }
        Backdrop.chain(class_3102);
        return true;
    }

    private static boolean chain(class_310 class_3102) {
        try {
            class_276 class_2762 = class_3102.method_1522();
            if (class_2762 != null && class_2762.method_71639() != null) {
                int n;
                GpuTextureView gpuTextureView = class_2762.method_71639();
                for (int i = 0; i < 2; ++i) {
                    n = i + 1;
                    Backdrop.down[i] = Backdrop.sized(down[i], "Sober backdrop down " + n, Math.max(1, class_2762.field_1482 >> n), Math.max(1, class_2762.field_1481 >> n));
                    Backdrop.blit(gpuTextureView, down[i].method_71639());
                    gpuTextureView = down[i].method_71639();
                }
                class_6367 class_63672 = down[1];
                for (n = 0; n < 1; ++n) {
                    int n2 = 1 - n;
                    Backdrop.up[n] = Backdrop.sized(up[n], "Sober backdrop up " + n2, Math.max(1, class_2762.field_1482 >> n2), Math.max(1, class_2762.field_1481 >> n2));
                    Backdrop.blit(gpuTextureView, up[n].method_71639());
                    gpuTextureView = up[n].method_71639();
                    class_63672 = up[n];
                }
                if (texture == null) {
                    texture = new Texture();
                    texture.use(class_63672.method_30277(), class_63672.method_71639());
                    class_3102.method_1531().method_4616(ID, (class_1044)texture);
                }
                texture.use(class_63672.method_30277(), class_63672.method_71639());
                GpuTextureView gpuTextureView2 = down[1].method_71639();
                int[] nArray = new int[]{3, 4, 3, 2};
                for (int i = 0; i < 4; ++i) {
                    Backdrop.heavy[i] = Backdrop.sized(heavy[i], "Sober backdrop heavy " + i, Math.max(1, class_2762.field_1482 >> nArray[i]), Math.max(1, class_2762.field_1481 >> nArray[i]));
                    Backdrop.blit(gpuTextureView2, heavy[i].method_71639());
                    gpuTextureView2 = heavy[i].method_71639();
                }
                if (heavyTexture == null) {
                    heavyTexture = new Texture();
                    heavyTexture.use(heavy[3].method_30277(), heavy[3].method_71639());
                    class_3102.method_1531().method_4616(ID_HEAVY, (class_1044)heavyTexture);
                }
                heavyTexture.use(heavy[3].method_30277(), heavy[3].method_71639());
                GpuTextureView gpuTextureView3 = down[1].method_71639();
                int[] nArray2 = new int[]{3, 4, 5, 6, 6, 5, 4, 3, 2};
                for (int i = 0; i < nArray2.length; ++i) {
                    Backdrop.frost[i] = Backdrop.sized(frost[i], "Sober backdrop frost " + i, Math.max(1, class_2762.field_1482 >> nArray2[i]), Math.max(1, class_2762.field_1481 >> nArray2[i]));
                    Backdrop.blit(gpuTextureView3, frost[i].method_71639());
                    gpuTextureView3 = frost[i].method_71639();
                }
                class_6367 class_63673 = frost[nArray2.length - 1];
                if (frostTexture == null) {
                    frostTexture = new Texture();
                    frostTexture.use(class_63673.method_30277(), class_63673.method_71639());
                    class_3102.method_1531().method_4616(ID_FROST, (class_1044)frostTexture);
                }
                frostTexture.use(class_63673.method_30277(), class_63673.method_71639());
                return true;
            }
            return false;
        }
        catch (RuntimeException runtimeException) {
            broken = true;
            SoberClient.LOG.warn("Liquid Glass backdrop is not available on this system, the glass stays plain", (Throwable)runtimeException);
            return false;
        }
    }

    private static class_6367 sized(class_6367 class_63672, String string, int n, int n2) {
        if (class_63672 == null) {
            return new class_6367(string, n, n2, false);
        }
        if (class_63672.field_1482 != n || class_63672.field_1481 != n2) {
            class_63672.method_1234(n, n2);
        }
        return class_63672;
    }

    private static void blit(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2) {
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sober backdrop", gpuTextureView2, OptionalInt.empty());){
            renderPass.setPipeline(class_10799.field_57928);
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.bindTexture("InSampler", gpuTextureView, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
            renderPass.draw(0, 3);
        }
    }

    private static boolean glassReady() {
        if (glassState == 0) {
            try {
                glassState = RenderSystem.getDevice().precompilePipeline(GLASS).isValid() && RenderSystem.getDevice().precompilePipeline(GLASS_DENSE).isValid() ? 1 : -1;
            }
            catch (RuntimeException runtimeException) {
                glassState = -1;
            }
            if (glassState < 0) {
                SoberClient.LOG.warn("Liquid Glass shader is not available, using the classic glass");
            }
        }
        return glassState > 0;
    }

    public static boolean glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2, int n6) {
        return Backdrop.glass(class_3322, n, n2, n3, n4, n5, f, f2, n6, false);
    }

    public static boolean glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2, int n6, boolean bl) {
        boolean bl2;
        boolean bl3 = bl2 = class_310.method_1551().field_1687 == null;
        if (n3 > 0 && n4 > 0 && (bl2 ? menuRequested : Backdrop.ensure()) && texture != null && Backdrop.glassReady()) {
            int n7 = Math.round(255.0f * Math.max(0.0f, Math.min(1.0f, f)));
            if (n7 <= 0) {
                return true;
            }
            class_310 class_3102 = class_310.method_1551();
            float f3 = (float)class_3102.method_22683().method_4489() / (float)Math.max(1, class_3322.method_51421());
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            Vector2f vector2f = matrix3x2fStack.transformPosition((float)n, (float)n2, new Vector2f());
            Vector2f vector2f2 = matrix3x2fStack.transformPosition((float)(n + n3), (float)n2, new Vector2f());
            float f4 = Math.abs(vector2f2.x - vector2f.x) * f3 / (float)n3;
            if (f4 <= 0.0f) {
                return true;
            }
            float f5 = (float)Math.floor(Math.min(1000.0f, (float)Math.max(0, n5) * f4 * 1.35f));
            float f6 = (float)Math.floor(Math.min(1000.0f, Math.max(1.0f, f2 * f4 * 2.5f)));
            GuiBatch guiBatch = BATCH.reset();
            guiBatch.quad(n, n2, n + n3, n2 + n4, f5 * 4.0f + 1.5f, f6 * 4.0f + 1.5f, f5 * 4.0f + 2.5f, f6 * 4.0f + 2.5f);
            guiBatch.submitTextured(class_3322, bl ? GLASS_DENSE : GLASS, ID, n7 << 24 | n6 & 0xFFFFFF);
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean drawFrost(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        if (!Backdrop.ensure() || frostTexture == null) {
            return Backdrop.drawHeavy(class_3322, n, n2, n3, n4, n5, f);
        }
        drawId = ID_FROST;
        try {
            boolean bl = Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, 0.0f);
            return bl;
        }
        finally {
            drawId = ID;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean drawHeavy(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        if (!Backdrop.ensure() || heavyTexture == null) {
            return Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, 0.0f);
        }
        drawId = ID_HEAVY;
        try {
            boolean bl = Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, 0.0f);
            return bl;
        }
        finally {
            drawId = ID;
        }
    }

    public static boolean draw(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        return Backdrop.draw(class_3322, n, n2, n3, n4, n5, f, 0.0f);
    }

    public static boolean draw(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2) {
        if (n3 > 0 && n4 > 0 && Backdrop.ensure() && texture != null) {
            class_310 class_3102 = class_310.method_1551();
            int n6 = class_3102.method_22683().method_4489();
            int n7 = class_3102.method_22683().method_4506();
            float f3 = (float)n6 / (float)Math.max(1, class_3322.method_51421());
            float f4 = (float)n7 / (float)Math.max(1, class_3322.method_51443());
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            Vector2f vector2f = matrix3x2fStack.transformPosition((float)n, (float)n2, new Vector2f());
            Vector2f vector2f2 = matrix3x2fStack.transformPosition((float)(n + n3), (float)(n2 + n4), new Vector2f());
            float f5 = vector2f.x * f3;
            float f6 = vector2f.y * f4;
            float f7 = (vector2f2.x - vector2f.x) * f3;
            float f8 = (vector2f2.y - vector2f.y) * f4;
            if (!(f7 < 1.0f) && !(f8 < 1.0f)) {
                int n8 = Math.max(1, Math.round(f7));
                int n9 = Math.max(1, Math.round(f8));
                float f9 = f5 + f7 * 0.060000002f / 2.0f;
                float f10 = f6 + f8 * 0.060000002f / 2.0f;
                float f11 = f7 * 0.94f / (float)n8;
                float f12 = f8 * 0.94f / (float)n9;
                int n10 = Math.round(255.0f * Math.max(0.0f, Math.min(1.0f, f)));
                if (n10 <= 0) {
                    return false;
                }
                int n11 = n10 << 24 | 0xC2C2C2;
                float f13 = Math.max(0.0f, Math.min((float)Math.max(0, n5) * f7 / (float)n3, (float)Math.min(n8, n9) / 2.0f));
                float f14 = Math.max(0.0f, Math.min(f2 * f7 / (float)n3, (float)Math.min(n8, n9) * 0.3f));
                Mapping mapping = new Mapping(f9, f10, f11, f12, n6, n7, n8, n9, f14, Math.max(1, Math.round(f14 / 6.0f)));
                GuiBatch guiBatch = BATCH.reset();
                float f15 = Math.max(f13, f14);
                int n12 = -1;
                for (int i = 0; i < n9; ++i) {
                    float f16;
                    float f17;
                    int n13;
                    float f18 = (float)i + 0.5f;
                    if (f18 >= f15 && f18 <= (float)n9 - f15) {
                        if (n12 >= 0) continue;
                        n12 = i;
                        continue;
                    }
                    if (n12 >= 0) {
                        mapping.span(guiBatch, 0, n8, n12, i, 0);
                        n12 = -1;
                    }
                    float f19 = f18 < f13 ? f13 - f18 : (f18 > (float)n9 - f13 ? f18 - ((float)n9 - f13) : 0.0f);
                    int n14 = (n8 + 1) / 2;
                    for (n13 = 0; f19 > 0.0f && n13 < n14 && !((f17 = Math.max(0.0f, Math.min(1.0f, f13 - (float)Math.sqrt((f16 = Math.max(0.0f, f13 - ((float)n13 + 0.5f))) * f16 + f19 * f19) + 0.5f))) >= 0.996f); ++n13) {
                        int n15 = Math.round((float)n10 * f17);
                        if (n15 <= 0) continue;
                        int n16 = n15 << 24 | 0xC2C2C2;
                        mapping.span(guiBatch, n13, n13 + 1, i, i + 1, n16);
                        if (n8 - 1 - n13 == n13) continue;
                        mapping.span(guiBatch, n8 - 1 - n13, n8 - n13, i, i + 1, n16);
                    }
                    if (n8 - n13 * 2 <= 0) continue;
                    mapping.span(guiBatch, n13, n8 - n13, i, i + 1, 0);
                }
                if (n12 >= 0) {
                    mapping.span(guiBatch, 0, n8, n12, n9, 0);
                }
                Matrix3x2fStack matrix3x2fStack2 = class_3322.method_51448();
                matrix3x2fStack2.pushMatrix();
                matrix3x2fStack2.translate((float)n, (float)n2);
                matrix3x2fStack2.scale((float)n3 / f7, (float)n4 / f8);
                guiBatch.submitTextured(class_3322, class_10799.field_56883, drawId, n11);
                matrix3x2fStack2.popMatrix();
                return true;
            }
            return false;
        }
        return false;
    }

    static {
        ID_FROST = class_2960.method_60655((String)"sober", (String)"dynamic/backdrop_frost");
        frost = new class_6367[9];
        drawId = ID;
        GLASS = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/liquid_glass")).withFragmentShader(class_2960.method_60655((String)"sober", (String)"core/liquid_glass")).build();
        GLASS_DENSE = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56864}).withLocation(class_2960.method_60655((String)"sober", (String)"pipeline/liquid_glass_dense")).withFragmentShader(class_2960.method_60655((String)"sober", (String)"core/liquid_glass")).withShaderDefine("YS_DENSE").build();
        down = new class_6367[2];
        up = new class_6367[1];
        BATCH = new GuiBatch();
    }

    private static final class Texture
    extends class_1044 {
        private Texture() {
        }

        void use(GpuTexture gpuTexture, GpuTextureView gpuTextureView) {
            this.field_56974 = gpuTexture;
            this.field_60597 = gpuTextureView;
            this.field_63613 = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        }

        public void close() {
        }
    }

    private record Mapping(float lensX, float lensY, float perX, float perY, int frameWidth, int frameHeight, int width, int height, float band, int step) {
        private static final float STRENGTH = 0.42f;

        private float bent(float f) {
            if (f >= this.band) {
                return f;
            }
            float f2 = 1.0f - f / this.band;
            return f + 0.42f * this.band * f2 * f2;
        }

        private float u(float f) {
            float f2 = this.band <= 0.5f ? f : (f < this.band ? this.bent(f) : (f > (float)this.width - this.band ? (float)this.width - this.bent((float)this.width - f) : f));
            return (this.lensX + f2 * this.perX) / (float)this.frameWidth;
        }

        private float v(float f) {
            float f2 = this.band <= 0.5f ? f : (f < this.band ? this.bent(f) : (f > (float)this.height - this.band ? (float)this.height - this.bent((float)this.height - f) : f));
            return ((float)this.frameHeight - (this.lensY + f2 * this.perY)) / (float)this.frameHeight;
        }

        void span(GuiBatch guiBatch, int n, int n2, int n3, int n4, int n5) {
            float f = this.v(n3);
            float f2 = this.v(n4);
            int n6 = n;
            int n7 = (int)Math.ceil(this.band);
            int n8 = (int)Math.floor((float)this.width - this.band);
            while (n6 < n2) {
                int n9 = this.band > 0.5f && n6 < n7 ? Math.min(Math.min(n2, n7), n6 + this.step) : (this.band > 0.5f && n6 >= n8 ? Math.min(n2, n6 + this.step) : (this.band > 0.5f ? Math.min(n2, Math.max(n6 + 1, n8)) : n2));
                guiBatch.quad(n6, n3, n9, n4, this.u(n6), f, this.u(n9), f2, n5);
                n6 = n9;
            }
        }
    }
}

