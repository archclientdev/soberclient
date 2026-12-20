/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 */
package dusk.light;

import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

final class GlowTargets {
    private GpuTexture mask;
    private GpuTexture coarseA;
    private GpuTexture coarseB;
    private GpuTexture field;
    GpuTextureView maskView;
    GpuTextureView coarseAView;
    GpuTextureView coarseBView;
    GpuTextureView fieldView;
    private int width;
    private int height;

    GlowTargets() {
    }

    void ensure(int n, int n2) {
        if (this.mask != null && this.width == n && this.height == n2) {
            return;
        }
        this.close();
        GpuDevice gpuDevice = RenderSystem.getDevice();
        int n3 = 13;
        int n4 = (n + 1) / 2;
        int n5 = (n2 + 1) / 2;
        this.mask = gpuDevice.createTexture(() -> "Sober Item Glow mask", n3, TextureFormat.RED8, n, n2, 1, 1);
        this.coarseA = gpuDevice.createTexture(() -> "Sober Item Glow coarse field A", n3, TextureFormat.RGBA8, n4, n5, 1, 1);
        this.coarseB = gpuDevice.createTexture(() -> "Sober Item Glow coarse field B", n3, TextureFormat.RGBA8, n4, n5, 1, 1);
        this.field = gpuDevice.createTexture(() -> "Sober Item Glow field", n3, TextureFormat.RGBA8, n, n2, 1, 1);
        this.maskView = gpuDevice.createTextureView(this.mask);
        this.coarseAView = gpuDevice.createTextureView(this.coarseA);
        this.coarseBView = gpuDevice.createTextureView(this.coarseB);
        this.fieldView = gpuDevice.createTextureView(this.field);
        this.width = n;
        this.height = n2;
    }

    boolean fits(int n, int n2) {
        return this.mask != null && this.width == n && this.height == n2;
    }

    void close() {
        if (this.mask == null) {
            return;
        }
        this.maskView.close();
        this.coarseAView.close();
        this.coarseBView.close();
        this.fieldView.close();
        this.mask.close();
        this.coarseA.close();
        this.coarseB.close();
        this.field.close();
        this.mask = null;
    }
}

