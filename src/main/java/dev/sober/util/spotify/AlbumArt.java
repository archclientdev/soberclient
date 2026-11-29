/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.stb.STBImage
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.system.MemoryUtil
 */
package dev.sober.util.spotify;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

public final class AlbumArt {
    private static final int MAX_SOURCE_SIDE = 4096;
    private final int size;
    private final byte[] rgba;

    private AlbumArt(int size, byte[] rgba) {
        this.size = size;
        this.rgba = rgba;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static AlbumArt decode(byte[] encoded, int maxSide) {
        if (encoded != null && encoded.length != 0 && maxSide > 0) {
            AlbumArt albumArt;
            AlbumArt var18;
            MemoryStack stack;
            ByteBuffer pixels;
            ByteBuffer file;
            block20: {
                block25: {
                    AlbumArt var182;
                    block21: {
                        block24: {
                            AlbumArt var183;
                            block22: {
                                block23: {
                                    AlbumArt var184;
                                    file = MemoryUtil.memAlloc((int)encoded.length);
                                    pixels = null;
                                    stack = MemoryStack.stackPush();
                                    try {
                                        file.put(encoded).flip();
                                        IntBuffer w = stack.mallocInt(1);
                                        IntBuffer h = stack.mallocInt(1);
                                        IntBuffer channels = stack.mallocInt(1);
                                        if (!STBImage.stbi_info_from_memory((ByteBuffer)file, (IntBuffer)w, (IntBuffer)h, (IntBuffer)channels)) {
                                            var18 = null;
                                            break block20;
                                        }
                                        if (w.get(0) > 0 && h.get(0) > 0 && w.get(0) <= 4096 && h.get(0) <= 4096) {
                                            pixels = STBImage.stbi_load_from_memory((ByteBuffer)file, (IntBuffer)w, (IntBuffer)h, (IntBuffer)channels, (int)4);
                                            if (pixels == null) {
                                                var182 = null;
                                                break block21;
                                            }
                                            var183 = AlbumArt.crop(pixels, w.get(0), h.get(0), maxSide);
                                            break block22;
                                        }
                                        var184 = null;
                                    }
                                    catch (Throwable var14) {
                                        if (stack != null) {
                                            try {
                                                stack.close();
                                            }
                                            catch (Throwable var13) {
                                                var14.addSuppressed(var13);
                                            }
                                        }
                                        throw var14;
                                    }
                                    if (stack != null) {
                                        stack.close();
                                    }
                                    albumArt = var184;
                                    if (pixels == null) break block23;
                                    STBImage.stbi_image_free(pixels);
                                }
                                MemoryUtil.memFree((Buffer)file);
                                return albumArt;
                            }
                            if (stack != null) {
                                stack.close();
                            }
                            albumArt = var183;
                            if (pixels == null) break block24;
                            STBImage.stbi_image_free((ByteBuffer)pixels);
                        }
                        MemoryUtil.memFree((Buffer)file);
                        return albumArt;
                    }
                    if (stack != null) {
                        stack.close();
                    }
                    albumArt = var182;
                    if (pixels == null) break block25;
                    STBImage.stbi_image_free((ByteBuffer)pixels);
                }
                MemoryUtil.memFree((Buffer)file);
                return albumArt;
            }
            try {
                if (stack != null) {
                    stack.close();
                }
                albumArt = var18;
                return albumArt;
            }
            finally {
                if (pixels != null) {
                    STBImage.stbi_image_free(pixels);
                }
                MemoryUtil.memFree((Buffer)file);
            }
        }
        return null;
    }

    static AlbumArt crop(ByteBuffer pixels, int width, int height, int maxSide) {
        int side = Math.min(width, height);
        int left = (width - side) / 2;
        int top = (height - side) / 2;
        int size = Math.min(side, maxSide);
        byte[] out = new byte[size * size * 4];
        int o = 0;
        for (int oy = 0; oy < size; ++oy) {
            int y0 = top + (int)((long)oy * (long)side / (long)size);
            int y1 = Math.max(y0 + 1, top + (int)((long)(oy + 1) * (long)side / (long)size));
            for (int ox = 0; ox < size; ++ox) {
                int x0 = left + (int)((long)ox * (long)side / (long)size);
                int x1 = Math.max(x0 + 1, left + (int)((long)(ox + 1) * (long)side / (long)size));
                long r = 0L;
                long g = 0L;
                long b = 0L;
                long a = 0L;
                for (int y = y0; y < y1; ++y) {
                    int row = (y * width + x0) * 4;
                    int x = x0;
                    while (x < x1) {
                        r += (long)(pixels.get(row) & 0xFF);
                        g += (long)(pixels.get(row + 1) & 0xFF);
                        b += (long)(pixels.get(row + 2) & 0xFF);
                        a += (long)(pixels.get(row + 3) & 0xFF);
                        ++x;
                        row += 4;
                    }
                }
                long count = (long)(y1 - y0) * (long)(x1 - x0);
                out[o++] = (byte)((r + count / 2L) / count);
                out[o++] = (byte)((g + count / 2L) / count);
                out[o++] = (byte)((b + count / 2L) / count);
                out[o++] = (byte)((a + count / 2L) / count);
            }
        }
        return new AlbumArt(size, out);
    }

    public int size() {
        return this.size;
    }

    public int byteSize() {
        return this.rgba.length;
    }

    public void copyTo(ByteBuffer target) {
        target.put(this.rgba);
    }
}

