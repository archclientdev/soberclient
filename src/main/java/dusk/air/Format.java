/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  com.mojang.blaze3d.vertex.VertexFormatElement$Type
 *  com.mojang.blaze3d.vertex.VertexFormatElement$Usage
 */
package dusk.air;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;

public final class Format {
    public static final VertexFormatElement POS_LOCAL = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement UV_SIZE = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement RADII = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement PARAMS = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement CLIP = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement EXTRA = Format.allocate(VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.GENERIC, 4);
    public static final VertexFormatElement COLOR2 = Format.allocate(VertexFormatElement.Type.UBYTE, VertexFormatElement.Usage.COLOR, 4);
    public static final VertexFormat UI = VertexFormat.builder().add("PosLocal", POS_LOCAL).add("UvSize", UV_SIZE).add("Radii", RADII).add("Params", PARAMS).add("Clip", CLIP).add("Extra", EXTRA).add("Color", VertexFormatElement.COLOR).add("Color2", COLOR2).build();
    public static final int VERTEX_SIZE = UI.getVertexSize();
    public static final int QUAD_SIZE = VERTEX_SIZE * 4;
    public static final VertexFormat AMBIENCE = VertexFormat.builder().add("Center", POS_LOCAL).add("Shape", UV_SIZE).add("Orient", RADII).add("Color", VertexFormatElement.COLOR).add("Color2", COLOR2).build();
    public static final int AMBIENCE_VERTEX_SIZE = AMBIENCE.getVertexSize();
    public static final int OFF_POS_LOCAL = 0;
    public static final int OFF_UV_SIZE = 16;
    public static final int OFF_RADII = 32;
    public static final int OFF_PARAMS = 48;
    public static final int OFF_CLIP = 64;
    public static final int OFF_EXTRA = 80;
    public static final int OFF_COLOR = 96;
    public static final int OFF_COLOR2 = 100;

    private Format() {
    }

    private static VertexFormatElement allocate(VertexFormatElement.Type type, VertexFormatElement.Usage usage, int n) {
        for (int i = 31; i > 6; --i) {
            if (VertexFormatElement.byId((int)i) != null) continue;
            return VertexFormatElement.register((int)i, (int)0, (VertexFormatElement.Type)type, (VertexFormatElement.Usage)usage, (int)n);
        }
        throw new IllegalStateException("Sober: no free vertex format element ids left");
    }

    static {
        if (VERTEX_SIZE != 104) {
            throw new IllegalStateException("Unexpected Sober vertex size " + VERTEX_SIZE);
        }
        if (AMBIENCE_VERTEX_SIZE != 56) {
            throw new IllegalStateException("Unexpected Sober ambience vertex size " + AMBIENCE_VERTEX_SIZE);
        }
    }
}

