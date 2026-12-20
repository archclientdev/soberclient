/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  org.lwjgl.system.Checks
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.system.NativeType
 *  org.lwjgl.system.Struct
 *  org.lwjgl.system.Struct$Layout
 *  org.lwjgl.system.Struct$Member
 *  org.lwjgl.system.StructBuffer
 */
package org.lwjgl.nanovg;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import javax.annotation.Nullable;
import org.lwjgl.system.Checks;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.Struct;
import org.lwjgl.system.StructBuffer;

@NativeType(value="struct NSVGpath")
public class NSVGPath
extends Struct<NSVGPath> {
    public static final int SIZEOF;
    public static final int ALIGNOF;
    public static final int PTS;
    public static final int NPTS;
    public static final int CLOSED;
    public static final int BOUNDS;
    public static final int NEXT;

    protected NSVGPath(long address, @Nullable ByteBuffer container) {
        super(address, container);
    }

    protected NSVGPath create(long address, @Nullable ByteBuffer container) {
        return new NSVGPath(address, container);
    }

    public NSVGPath(ByteBuffer container) {
        super(MemoryUtil.memAddress((ByteBuffer)container), NSVGPath.__checkContainer((ByteBuffer)container, (int)SIZEOF));
    }

    public int sizeof() {
        return SIZEOF;
    }

    @NativeType(value="float *")
    public FloatBuffer pts() {
        return NSVGPath.npts(this.address());
    }

    public int npts() {
        return NSVGPath.nnpts(this.address());
    }

    @NativeType(value="char")
    public byte closed() {
        return NSVGPath.nclosed(this.address());
    }

    @NativeType(value="float[4]")
    public FloatBuffer bounds() {
        return NSVGPath.nbounds(this.address());
    }

    public float bounds(int index) {
        return NSVGPath.nbounds(this.address(), index);
    }

    @NativeType(value="NSVGpath *")
    public NSVGPath next() {
        return NSVGPath.nnext(this.address());
    }

    public static NSVGPath create(long address) {
        return new NSVGPath(address, null);
    }

    @Nullable
    public static NSVGPath createSafe(long address) {
        return address == 0L ? null : new NSVGPath(address, null);
    }

    public static Buffer create(long address, int capacity) {
        return new Buffer(address, capacity);
    }

    @Nullable
    public static Buffer createSafe(long address, int capacity) {
        return address == 0L ? null : new Buffer(address, capacity);
    }

    public static FloatBuffer npts(long struct) {
        return MemoryUtil.memFloatBuffer((long)MemoryUtil.memGetAddress((long)(struct + (long)PTS)), (int)(NSVGPath.nnpts(struct) << 1));
    }

    public static int nnpts(long struct) {
        return UNSAFE.getInt(null, struct + (long)NPTS);
    }

    public static byte nclosed(long struct) {
        return UNSAFE.getByte(null, struct + (long)CLOSED);
    }

    public static FloatBuffer nbounds(long struct) {
        return MemoryUtil.memFloatBuffer((long)(struct + (long)BOUNDS), (int)4);
    }

    public static float nbounds(long struct, int index) {
        return UNSAFE.getFloat(null, struct + (long)BOUNDS + Checks.check((int)index, (int)4) * 4L);
    }

    public static NSVGPath nnext(long struct) {
        return NSVGPath.create(MemoryUtil.memGetAddress((long)(struct + (long)NEXT)));
    }

    static {
        Struct.Layout layout = NSVGPath.__struct((Struct.Member[])new Struct.Member[]{NSVGPath.__member((int)POINTER_SIZE), NSVGPath.__member((int)4), NSVGPath.__member((int)1), NSVGPath.__array((int)4, (int)4), NSVGPath.__member((int)POINTER_SIZE)});
        SIZEOF = layout.getSize();
        ALIGNOF = layout.getAlignment();
        PTS = layout.offsetof(0);
        NPTS = layout.offsetof(1);
        CLOSED = layout.offsetof(2);
        BOUNDS = layout.offsetof(3);
        NEXT = layout.offsetof(4);
    }

    public static class Buffer
    extends StructBuffer<NSVGPath, Buffer> {
        private static final NSVGPath ELEMENT_FACTORY = NSVGPath.create(-1L);

        public Buffer(ByteBuffer container) {
            super(container, container.remaining() / SIZEOF);
        }

        public Buffer(long address, int cap) {
            super(address, null, -1, 0, cap, cap);
        }

        Buffer(long address, @Nullable ByteBuffer container, int mark, int pos, int lim, int cap) {
            super(address, container, mark, pos, lim, cap);
        }

        protected Buffer self() {
            return this;
        }

        protected NSVGPath getElementFactory() {
            return ELEMENT_FACTORY;
        }

        @NativeType(value="float *")
        public FloatBuffer pts() {
            return NSVGPath.npts(this.address());
        }

        public int npts() {
            return NSVGPath.nnpts(this.address());
        }

        @NativeType(value="char")
        public byte closed() {
            return NSVGPath.nclosed(this.address());
        }

        @NativeType(value="float[4]")
        public FloatBuffer bounds() {
            return NSVGPath.nbounds(this.address());
        }

        public float bounds(int index) {
            return NSVGPath.nbounds(this.address(), index);
        }

        @NativeType(value="NSVGpath *")
        public NSVGPath next() {
            return NSVGPath.nnext(this.address());
        }
    }
}

