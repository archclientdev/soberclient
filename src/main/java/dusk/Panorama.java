/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_276
 *  net.minecraft.class_287
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_9799
 *  net.minecraft.class_9801
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 */
package dusk;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Dusk;
import dusk.SkyMotion;
import dusk.gifts.PackLoot;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class Panorama {
    static final int X = 128;
    static final int Y = 64;
    static final int N = 49152;
    static GpuBuffer mesh;
    static GpuBuffer quad;
    static final class_2960[] ids;
    static final Map<String, class_2960> textures;

    public static String[] labels() {
        return new String[]{"Winter Veil", "Andromeda", "Solar Parade", "Aurora Fjord", "Peach Sorbet", "Blood Eclipse", "Jade Tempest", "Sakura Moon", "Ocean of Stars", "Golden Hour"};
    }

    public static int count(int n) {
        return n == 1 ? 10 : 3;
    }

    public static int decode(int n, int n2) {
        return n2 == 1 ? Math.max(0, n - 3) : n;
    }

    public static int encode(int n, int n2) {
        return n2 == 1 ? n + 3 : n;
    }

    public static boolean active() {
        return PackLoot.mode(Dusk.mode(1)) >= 0;
    }

    public static void release() {
        if (mesh != null) {
            mesh.close();
            mesh = null;
        }
        if (quad != null) {
            quad.close();
            quad = null;
        }
    }

    static void point(class_287 class_2872, int n, int n2) {
        double d = ((double)n * 2.0 / 128.0 - 1.0) * Math.PI;
        double d2 = (0.5 - (double)n2 / 64.0) * Math.PI;
        double d3 = 32.0 * Math.cos(d2);
        class_2872.method_22912((float)(d3 * Math.sin(d)), (float)(32.0 * Math.sin(d2)), (float)(-d3 * Math.cos(d))).method_22913((float)n / 128.0f, (float)n2 / 64.0f).method_39415(-1);
    }

    static GpuBuffer build() {
        VertexFormat vertexFormat = class_290.field_1575;
        try (class_9799 class_97992 = class_9799.method_72201((int)(32768 * vertexFormat.getVertexSize()));){
            GpuBuffer gpuBuffer;
            block14: {
                class_287 class_2872 = new class_287(class_97992, VertexFormat.class_5596.field_27382, vertexFormat);
                for (int i = 0; i < 64; ++i) {
                    for (int j = 0; j < 128; ++j) {
                        Panorama.point(class_2872, j, i);
                        Panorama.point(class_2872, j, i + 1);
                        Panorama.point(class_2872, j + 1, i + 1);
                        Panorama.point(class_2872, j + 1, i);
                    }
                }
                class_9801 class_98012 = class_2872.method_60800();
                try {
                    gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Sober sky", 40, class_98012.method_60818());
                    if (class_98012 == null) break block14;
                }
                catch (Throwable throwable) {
                    if (class_98012 != null) {
                        try {
                            class_98012.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                class_98012.close();
            }
            return gpuBuffer;
        }
    }

    static GpuBuffer sprite() {
        VertexFormat vertexFormat = class_290.field_1575;
        try (class_9799 class_97992 = class_9799.method_72201((int)(4 * vertexFormat.getVertexSize()));){
            GpuBuffer gpuBuffer;
            block12: {
                class_287 class_2872 = new class_287(class_97992, VertexFormat.class_5596.field_27382, vertexFormat);
                class_2872.method_22912(-1.0f, 1.0f, 0.0f).method_22913(0.0f, 0.0f).method_39415(-1);
                class_2872.method_22912(-1.0f, -1.0f, 0.0f).method_22913(0.0f, 1.0f).method_39415(-1);
                class_2872.method_22912(1.0f, -1.0f, 0.0f).method_22913(1.0f, 1.0f).method_39415(-1);
                class_2872.method_22912(1.0f, 1.0f, 0.0f).method_22913(1.0f, 0.0f).method_39415(-1);
                class_9801 class_98012 = class_2872.method_60800();
                try {
                    gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Sky disk", 40, class_98012.method_60818());
                    if (class_98012 == null) break block12;
                }
                catch (Throwable throwable) {
                    if (class_98012 != null) {
                        try {
                            class_98012.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                class_98012.close();
            }
            return gpuBuffer;
        }
    }

    static void layer(String string2, Matrix4f matrix4f, float f, boolean bl) {
        if (f < 0.005f) {
            return;
        }
        class_2960 class_29602 = textures.computeIfAbsent(string2, string -> class_2960.method_60655((String)"dusk", (String)("textures/world/" + string + ".png")));
        class_310 class_3102 = class_310.method_1551();
        class_276 class_2762 = class_3102.method_1522();
        class_1044 class_10442 = class_3102.method_1531().method_4619(class_29602);
        RenderSystem.class_5590 class_55902 = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)VertexFormat.class_5596.field_27382);
        int n = bl ? 6 : 49152;
        GpuBuffer gpuBuffer = class_55902.method_68274(n);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().method_71106((Matrix4fc)matrix4f, (Vector4fc)new Vector4f(SkyMotion.light(), SkyMotion.light(), SkyMotion.light(), f), (Vector3fc)new Vector3f(), (Matrix4fc)new Matrix4f());
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sober sky layer", class_2762.method_71639(), OptionalInt.empty(), class_2762.method_71640(), OptionalDouble.empty());){
            renderPass.setPipeline(class_10799.field_56875);
            RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.bindTexture("Sampler0", class_10442.method_71659(), class_10442.method_75484());
            renderPass.setVertexBuffer(0, bl ? quad : mesh);
            renderPass.setIndexBuffer(gpuBuffer, class_55902.method_31924());
            renderPass.drawIndexed(0, 0, n, 1);
        }
    }

    static Matrix4f view() {
        return new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix());
    }

    static void planet(String string, double d, double d2, double d3) {
        float f = (float)(80.0 * Math.tan(d3));
        Panorama.layer(string, Panorama.view().rotateY((float)(-d)).rotateX((float)d2).translate(0.0f, 0.0f, -20.0f).scale(f, f, 1.0f), 1.0f, true);
    }

    static void meteor(double d, int n) {
        double d2 = d + (double)n * 1.47 + 0.28;
        double d3 = Math.floor(d2 / 4.4);
        double d4 = (d2 - d3 * 4.4) / 1.18;
        if (d4 >= 1.0) {
            return;
        }
        double d5 = (double)n * 2.094395 + d3 * 2.4 + 0.15 * Math.sin(7.0 * d3 + (double)n);
        float f = (float)Math.min(1.0, Math.min(d4 * 6.0, (1.0 - d4) * 3.0));
        Matrix4f matrix4f = Panorama.view().rotateY((float)(-d5)).rotateX((float)(0.51 + 0.16 * Math.sin(d3 * 11.0 + (double)n))).rotateZ((float)(0.28 + 0.15 * Math.cos((double)n + d3))).rotateY((float)((d4 - 0.5) * 1.17)).translate(0.0f, 0.0f, -18.0f).scale(3.5f, 0.4375f, 1.0f);
        Panorama.layer("meteor", matrix4f, f, true);
    }

    public static void render() {
        int n = PackLoot.mode(Dusk.mode(1)) + 3;
        if (n < 3 || n > 12) {
            return;
        }
        if (mesh == null) {
            mesh = Panorama.build();
        }
        if (quad == null) {
            quad = Panorama.sprite();
        }
        double d = SkyMotion.tick(System.nanoTime());
        int n2 = n - 3;
        boolean bl = n2 == 1 || n2 == 2 || n2 == 8;
        boolean bl2 = n2 == 4 || n2 == 9;
        Panorama.layer(PackLoot.panorama("sky" + n), Panorama.view().rotateY((float)(d * (bl ? 0.0024 : 0.011))), 1.0f, false);
        Panorama.layer(PackLoot.veil(), PackLoot.drift(Panorama.view()), PackLoot.shimmer(), false);
        if (!bl2) {
            Panorama.layer("stars", Panorama.view().rotateY((float)(-0.0011 * d)), bl ? 1.0f : (n2 == 0 ? 0.74f : 0.41f), false);
        }
        if (n2 == 2) {
            Panorama.planet("sun", -1.83 + d * 0.002, 0.39, 0.19);
            Panorama.planet("ice", 1.65 + d * 0.004, 0.52 + 0.065 * Math.sin(d * 0.03), 0.24);
            Panorama.planet("saturn", 0.28 + d * 0.006, 0.34 + 0.044 * Math.sin(d * 0.04), 0.156);
            Panorama.planet("azure", -0.38 + d * 0.011, 0.26 + 0.056 * Math.sin(d * 0.06), 0.086);
            Panorama.planet("mars", -0.69 + d * 0.018, 0.48 + 0.067 * Math.sin(d * 0.078), 0.037);
        } else if (n2 == 5) {
            Panorama.planet("eclipse", 0.28 - d * 0.002, 0.34, 0.175);
        } else if (!bl && n2 != 3 && n2 != 6) {
            Panorama.planet("moon" + n2, 0.28 + d * 0.0018, (n2 == 9 ? 0.14 : (n2 == 4 ? 0.22 : 0.35)) + 0.03 * Math.sin(0.025 * d), n2 == 7 ? 0.15 : 0.092);
        }
        if (!bl) {
            Panorama.layer("veil", Panorama.view().rotateY((float)(d * 0.027)), bl2 ? 0.33f : (n2 == 0 ? 0.35f : 0.17f), false);
        }
        if (!bl2 && SkyMotion.meteors && SkyMotion.enabled && SkyMotion.speed > 0) {
            for (int i = 0; i < 3; ++i) {
                Panorama.meteor(d, i);
            }
        }
    }

    static {
        ids = new class_2960[13];
        textures = new HashMap<String, class_2960>();
    }
}

