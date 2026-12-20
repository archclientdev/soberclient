/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.class_1011$class_1012
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2902
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_3486
 *  net.minecraft.class_3612
 *  net.minecraft.class_638
 *  org.jspecify.annotations.Nullable
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.air;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.class_1011;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2902;
import net.minecraft.class_3486;
import net.minecraft.class_3612;
import net.minecraft.class_638;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;

final class TerrainMap {
    static final int SIZE = 1024;
    private static final int SLOTS = 64;
    private static final int REACH = 31;
    private static final int SLOT_BYTES = 1024;
    private static final int BIAS = 2048;
    private static final float READS_PER_SECOND = 2400.0f;
    private static final float NEAR_PER_SECOND = 15.0f;
    private static final int FILL_PER_FRAME = 160;
    private static final int KNOWN = 128;
    private static final int WATER = 64;
    private static final int LEAVES = 32;
    private static final int OTHER_FLUID = 16;
    private final long[] held = new long[4096];
    private final byte[][] texels = new byte[4096][];
    private final int[] visits = new int[4096];
    private final long[] heights = new long[4096];
    private final boolean[] dirty = new boolean[4096];
    private final int[] queue = new int[4096];
    private int queued;
    private final byte[] scratch = new byte[1024];
    private int[] spiral = new int[0];
    private int spiralReach = -1;
    private int cursor;
    private float reads;
    private float nearReads;
    private int lastChunkX;
    private int lastChunkZ;
    private int knownColumns;
    private @Nullable GpuTexture texture;
    private @Nullable GpuTextureView view;
    private @Nullable ByteBuffer upload;

    TerrainMap() {
        Arrays.fill(this.held, Long.MIN_VALUE);
    }

    @Nullable GpuTextureView view() {
        return this.view;
    }

    int knownColumns() {
        return this.knownColumns;
    }

    void clear() {
        Arrays.fill(this.held, Long.MIN_VALUE);
        Arrays.fill(this.visits, 0);
        Arrays.fill(this.dirty, false);
        this.queued = 0;
        this.cursor = 0;
        this.knownColumns = 0;
        if (this.texture != null) {
            this.texture.close();
            this.view.close();
            this.texture = null;
            this.view = null;
        }
    }

    void scan(class_638 class_6382, int n, int n2, int n3, float f) {
        int n4;
        int n5;
        int n6 = Math.min(n3 + 1, 31);
        if (n6 != this.spiralReach) {
            this.spiral(n6);
        }
        if (Math.abs(n - this.lastChunkX) > 2 || Math.abs(n2 - this.lastChunkZ) > 2) {
            this.cursor = 0;
        }
        this.lastChunkX = n;
        this.lastChunkZ = n2;
        this.nearReads = Math.min(this.nearReads + f * 15.0f, 1.0f);
        if (this.nearReads >= 1.0f) {
            this.nearReads = 0.0f;
            for (n5 = -1; n5 <= 1; ++n5) {
                for (n4 = -1; n4 <= 1; ++n4) {
                    this.read(class_6382, n + n4, n2 + n5);
                }
            }
        }
        if (this.knownColumns < 20736) {
            n5 = 160;
        } else {
            this.reads = Math.min(this.reads + f * 2400.0f, 160.0f);
            n5 = (int)this.reads;
            this.reads -= (float)n5;
        }
        for (n4 = 0; n4 < n5 && this.spiral.length > 0; ++n4) {
            int n7 = this.spiral[this.cursor];
            this.cursor = (this.cursor + 1) % this.spiral.length;
            this.read(class_6382, n + (short)(n7 >> 16), n2 + (short)n7);
        }
    }

    void upload(GpuDevice gpuDevice, CommandEncoder commandEncoder) {
        int n;
        if (this.texture == null) {
            this.texture = gpuDevice.createTexture(() -> "Sober rain map", 13, TextureFormat.RGBA8, 1024, 1024, 1, 1);
            this.view = gpuDevice.createTextureView(this.texture);
            commandEncoder.clearColorTexture(this.texture, 0);
            this.upload = this.upload == null ? MemoryUtil.memAlloc((int)1024) : this.upload;
            this.queued = 0;
            for (n = 0; n < this.held.length; ++n) {
                boolean bl = this.dirty[n] = this.held[n] != Long.MIN_VALUE;
                if (!this.dirty[n]) continue;
                this.queue[this.queued++] = n;
            }
        }
        for (n = 0; n < this.queued; ++n) {
            int n2 = this.queue[n];
            this.dirty[n2] = false;
            ByteBuffer byteBuffer = this.upload.clear();
            if (this.held[n2] == Long.MIN_VALUE || this.texels[n2] == null) {
                MemoryUtil.memSet((long)MemoryUtil.memAddress0((Buffer)byteBuffer), (int)0, (long)1024L);
            } else {
                byteBuffer.put(this.texels[n2]).flip();
            }
            commandEncoder.writeToTexture(this.texture, byteBuffer, class_1011.class_1012.field_4997, 0, 0, n2 % 64 * 16, n2 / 64 * 16, 16, 16);
        }
        this.queued = 0;
    }

    void close() {
        this.clear();
        if (this.upload != null) {
            MemoryUtil.memFree((Buffer)this.upload);
            this.upload = null;
        }
    }

    /*
     * Unable to fully structure code
     */
    private void read(class_638 var1_1, int var2_2, int var3_3) {
        var4_4 = (var2_2 & 63) + (var3_3 & 63) * 64;
        var5_5 = (long)var2_2 << 32 | (long)var3_3 & 0xFFFFFFFFL;
        var7_6 = var1_1.method_2935().method_2857(var2_2, var3_3, class_2806.field_12803, false);
        if (var7_6 == null || var7_6.method_12223()) {
            if (this.held[var4_4] == var5_5) {
                this.held[var4_4] = -9223372036854775808L;
                this.knownColumns -= 256;
                this.mark(var4_4);
            }
            return;
        }
        var8_7 = this.held[var4_4] != var5_5;
        v0 = var9_8 = var8_7 != false ? null : this.texels[var4_4];
        if (var8_7) ** GOTO lbl-1000
        v1 = var4_4;
        v2 = this.visits[v1];
        this.visits[v1] = v2 + 1;
        if ((v2 & 15) == 0) lbl-1000:
        // 2 sources

        {
            v3 = true;
        } else {
            v3 = false;
        }
        var10_9 = v3;
        var11_10 = TerrainMap.heightmap(var7_6, class_2902.class_2903.field_13197);
        var12_11 = TerrainMap.heightmap(var7_6, class_2902.class_2903.field_13203);
        var13_12 = TerrainMap.hash(var11_10.method_12598(), var12_11.method_12598());
        if (!var10_9 && this.heights[var4_4] == var13_12) {
            return;
        }
        this.heights[var4_4] = var13_12;
        var15_13 = var2_2 >> 6 & 3 | (var3_3 >> 6 & 3) << 2;
        var16_14 = this.scratch;
        var17_15 = var8_7;
        for (var18_16 = 0; var18_16 < 16; ++var18_16) {
            for (var19_17 = 0; var19_17 < 16; ++var19_17) {
                var20_18 = (var18_16 * 16 + var19_17) * 4;
                var21_19 = var11_10.method_12603(var19_17, var18_16);
                var22_20 = var12_11.method_12603(var19_17, var18_16);
                var23_21 = Math.clamp((long)(var21_19 + 2048), 0, 4095);
                var24_22 = Math.clamp((long)(var22_20 + 2048), 0, 4095);
                if (!var10_9 && var9_8 != null && (var9_8[var20_18] & 255 | (var9_8[var20_18 + 1] & 15) << 8) == var23_21 && (var9_8[var20_18 + 2] & 255 | (var9_8[var20_18 + 3] & 15) << 8) == var24_22) {
                    var25_23 = var9_8[var20_18 + 1] & 240;
                } else {
                    var25_23 = 128;
                    v4 = var26_24 = var21_19 > var1_1.method_31607() ? var7_6.method_12234(var19_17, var21_19 - 1, var18_16) : class_3612.field_15906.method_15785();
                    if (!var26_24.method_15769()) {
                        var25_23 |= var26_24.method_15767(class_3486.field_15517) != false ? 64 : 16;
                    }
                    if (var22_20 < var21_19) {
                        var25_23 |= 32;
                    }
                }
                var16_14[var20_18] = (byte)var23_21;
                var16_14[var20_18 + 1] = (byte)(var23_21 >> 8 | var25_23);
                var16_14[var20_18 + 2] = (byte)var24_22;
                var16_14[var20_18 + 3] = (byte)(var24_22 >> 8 | var15_13 << 4);
                if (var17_15 || var9_8[var20_18] == var16_14[var20_18] && var9_8[var20_18 + 1] == var16_14[var20_18 + 1] && var9_8[var20_18 + 2] == var16_14[var20_18 + 2] && var9_8[var20_18 + 3] == var16_14[var20_18 + 3]) continue;
                var17_15 = true;
            }
        }
        if (!var17_15) {
            return;
        }
        if (this.texels[var4_4] == null) {
            this.texels[var4_4] = new byte[1024];
        }
        System.arraycopy(var16_14, 0, this.texels[var4_4], 0, 1024);
        if (this.held[var4_4] == -9223372036854775808L) {
            this.knownColumns += 256;
        }
        this.held[var4_4] = var5_5;
        this.mark(var4_4);
    }

    private static class_2902 heightmap(class_2818 class_28182, class_2902.class_2903 class_29032) {
        if (!class_28182.method_39295(class_29032)) {
            class_28182.method_12005(class_29032, 0, 0);
        }
        return class_28182.method_12032(class_29032);
    }

    private static long hash(long[] lArray, long[] lArray2) {
        long l = -3750763034362895579L;
        for (long l2 : lArray) {
            l = (l ^ l2) * 1099511628211L;
        }
        for (long l2 : lArray2) {
            l = (l ^ l2) * 1099511628211L;
        }
        return l;
    }

    private void mark(int n) {
        if (!this.dirty[n]) {
            this.dirty[n] = true;
            this.queue[this.queued++] = n;
        }
    }

    private void spiral(int n3) {
        int n4;
        int n5 = n3 * 2 + 1;
        Integer[] integerArray = new Integer[n5 * n5];
        int n6 = 0;
        for (n4 = -n3; n4 <= n3; ++n4) {
            for (int i = -n3; i <= n3; ++i) {
                if (i * i + n4 * n4 > (n3 + 1) * (n3 + 1)) continue;
                integerArray[n6++] = i << 16 | n4 & 0xFFFF;
            }
        }
        Arrays.sort(integerArray, 0, n6, (n, n2) -> Integer.compare(TerrainMap.distance(n), TerrainMap.distance(n2)));
        this.spiral = new int[n6];
        for (n4 = 0; n4 < n6; ++n4) {
            this.spiral[n4] = integerArray[n4];
        }
        this.spiralReach = n3;
        this.cursor = 0;
    }

    private static int distance(int n) {
        short s = (short)(n >> 16);
        short s2 = (short)n;
        return s * s + s2 * s2;
    }
}

