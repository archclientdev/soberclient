/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.class_1011
 *  net.minecraft.class_1044
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  org.jspecify.annotations.Nullable
 */
package dusk.feather;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import dusk.Wardrobe;
import dusk.feather.WingAtlas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.OptionalDouble;
import java.util.concurrent.CompletableFuture;
import net.minecraft.class_1011;
import net.minecraft.class_1044;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.jspecify.annotations.Nullable;

public final class WingTextures {
    public static final class_2960 ALBEDO = Wardrobe.id("wings/feathers");
    public static final class_2960 GLOW = Wardrobe.id("wings/glow");
    private static final int LEVELS = 5;
    private static @Nullable CompletableFuture<OwnedMips> painting;
    private static long paintedFrom;
    private static volatile long paintMillis;
    private static @Nullable WingTextureArray albedo;
    private static @Nullable WingTextureArray glow;
    private static @Nullable class_12137 sampler;
    private static boolean broken;

    private WingTextures() {
    }

    public static void prepare() {
        if (painting == null && albedo == null && !broken) {
            paintedFrom = System.nanoTime();
            painting = CompletableFuture.supplyAsync(() -> {
                long l = System.nanoTime();
                int[][] nArray = WingAtlas.paint();
                OwnedMips ownedMips = new OwnedMips(WingTextures.levels(nArray[0], 2048, 1024), WingTextures.levels(nArray[1], 1024, 512));
                paintMillis = (System.nanoTime() - l) / 1000000L;
                return ownedMips;
            });
        }
    }

    public static boolean ready() {
        if (albedo != null) {
            return true;
        }
        if (broken) {
            return false;
        }
        WingTextures.prepare();
        if (painting == null || !painting.isDone()) {
            return false;
        }
        try {
            OwnedMips ownedMips = painting.join();
            painting = null;
            GpuDevice gpuDevice = RenderSystem.getDevice();
            if (sampler == null) {
                int n = Math.max(1, Math.min(8, gpuDevice.getMaxSupportedAnisotropy()));
                sampler = gpuDevice.createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, n, OptionalDouble.empty());
            }
            try {
                albedo = new WingTextureArray("Sober wing feathers", ownedMips.albedo, sampler);
                glow = new WingTextureArray("Sober wing glow", ownedMips.glow, sampler);
            }
            finally {
                ownedMips.close();
            }
            class_310 class_3102 = class_310.method_1551();
            class_3102.method_1531().method_4616(ALBEDO, (class_1044)albedo);
            class_3102.method_1531().method_4616(GLOW, (class_1044)glow);
            Wardrobe.LOGGER.info("Sober wings: feathers painted in {} ms, on the GPU {} ms after they were asked for", (Object)paintMillis, (Object)((System.nanoTime() - paintedFrom) / 1000000L));
            return true;
        }
        catch (Exception exception) {
            Wardrobe.LOGGER.error("Sober wings: the feathers could not be made", (Throwable)exception);
            broken = true;
            return false;
        }
    }

    static @Nullable GpuTextureView albedoView() {
        return albedo == null ? null : albedo.method_71659();
    }

    static @Nullable GpuTextureView glowView() {
        return glow == null ? null : glow.method_71659();
    }

    static @Nullable class_12137 sampler() {
        return sampler;
    }

    static void dump(Path path) throws IOException {
        int[][] nArray = WingAtlas.paint();
        Files.createDirectories(path, new FileAttribute[0]);
        WingTextures.save(nArray[0], 2048, 1024, path.resolve("feathers.png"));
        WingTextures.save(nArray[1], 1024, 512, path.resolve("glow.png"));
    }

    private static void save(int[] nArray, int n, int n2, Path path) throws IOException {
        try (class_1011 class_10112 = new class_1011(n, n2, false);){
            for (int i = 0; i < n2; ++i) {
                for (int j = 0; j < n; ++j) {
                    class_10112.method_61941(j, i, nArray[i * n + j]);
                }
            }
            class_10112.method_4314(path);
        }
    }

    private static class_1011[] levels(int[] nArray, int n, int n2) {
        class_1011[] class_1011Array = new class_1011[5];
        int n3 = n;
        int n4 = n2;
        int[] nArray2 = nArray;
        for (int i = 0; i < 5; ++i) {
            class_1011 class_10112 = new class_1011(n3, n4, false);
            for (int j = 0; j < n4; ++j) {
                for (int k = 0; k < n3; ++k) {
                    class_10112.method_61941(k, j, nArray2[j * n3 + k]);
                }
            }
            class_1011Array[i] = class_10112;
            if (i + 1 >= 5) continue;
            nArray2 = WingAtlas.halve(nArray2, n3, n4);
            n3 = Math.max(1, n3 / 2);
            n4 = Math.max(1, n4 / 2);
        }
        return class_1011Array;
    }

    private static final class WingTextureArray
    extends class_1044 {
        WingTextureArray(String string, class_1011[] class_1011Array, class_12137 class_121372) {
            GpuDevice gpuDevice = RenderSystem.getDevice();
            this.field_56974 = gpuDevice.createTexture(() -> string, 5, TextureFormat.RGBA8, class_1011Array[0].method_4307(), class_1011Array[0].method_4323(), 1, class_1011Array.length);
            this.field_60597 = gpuDevice.createTextureView(this.field_56974);
            this.field_63613 = class_121372;
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            for (int i = 0; i < class_1011Array.length; ++i) {
                class_1011 class_10112 = class_1011Array[i];
                commandEncoder.writeToTexture(this.field_56974, class_10112, i, 0, 0, 0, class_10112.method_4307(), class_10112.method_4323(), 0, 0);
            }
        }
    }

    private record OwnedMips(class_1011[] albedo, class_1011[] glow) {
        void close() {
            for (class_1011 class_10112 : this.albedo) {
                class_10112.close();
            }
            for (class_1011 class_10112 : this.glow) {
                class_10112.close();
            }
        }
    }
}

