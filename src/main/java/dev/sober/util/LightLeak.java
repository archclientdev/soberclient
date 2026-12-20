/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongArrayList
 *  net.minecraft.class_2338
 *  net.minecraft.class_4076
 *  net.minecraft.class_6606
 */
package dev.sober.util;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_4076;
import net.minecraft.class_6606;

public final class LightLeak {
    private static final Long2ObjectLinkedOpenHashMap<byte[]> BLOCK = new Long2ObjectLinkedOpenHashMap();
    private static final Long2ObjectLinkedOpenHashMap<byte[]> SKY = new Long2ObjectLinkedOpenHashMap();
    private static final Long2LongOpenHashMap WHEN = new Long2LongOpenHashMap();
    private static final ArrayDeque<long[]> FRESH = new ArrayDeque();
    private static final Long2ObjectOpenHashMap<long[]> CHANGED = new Long2ObjectOpenHashMap();

    private LightLeak() {
    }

    public static synchronized void clear() {
        BLOCK.clear();
        SKY.clear();
        WHEN.clear();
        FRESH.clear();
    }

    public static synchronized void update(int cx, int cz, class_6606 data, int bottomSection) {
        int k;
        List bn = data.method_38610();
        BitSet bi = data.method_38608();
        long now = System.currentTimeMillis();
        int i = bi.nextSetBit(0);
        for (k = 0; i >= 0 && k < bn.size(); ++k) {
            int sy = bottomSection - 1 + i;
            if (sy * 16 < 16 && sy >= -4) {
                long key = class_4076.method_18685((int)cx, (int)sy, (int)cz);
                byte[] fresh = (byte[])((byte[])bn.get(k)).clone();
                byte[] old = (byte[])BLOCK.get(key);
                long[] changed = new long[]{};
                if (old != null) {
                    LongArrayList ch = new LongArrayList();
                    for (int idx = 0; idx < 4096 && ch.size() < 400; ++idx) {
                        if (LightLeak.nib(old, idx) == LightLeak.nib(fresh, idx)) continue;
                        ch.add(class_2338.method_10064((int)(cx * 16 + (idx & 0xF)), (int)(sy * 16 + (idx >> 8 & 0xF)), (int)(cz * 16 + (idx >> 4 & 0xF))));
                    }
                    changed = ch.toLongArray();
                }
                BLOCK.putAndMoveToLast(key, (Object)fresh);
                WHEN.put(key, now);
                FRESH.addLast(new long[]{key, now, old == null ? -1L : (long)changed.length});
                CHANGED.put(key, (Object)changed);
                while (BLOCK.size() > 6000) {
                    long oldest = BLOCK.firstLongKey();
                    BLOCK.removeFirst();
                    WHEN.remove(oldest);
                    CHANGED.remove(oldest);
                }
            }
            i = bi.nextSetBit(i + 1);
        }
        List sn = data.method_38606();
        BitSet si = data.method_38601();
        int i2 = si.nextSetBit(0);
        for (k = 0; i2 >= 0 && k < sn.size(); ++k) {
            int sy = bottomSection - 1 + i2;
            if (sy * 16 < 16 && sy >= -4) {
                SKY.putAndMoveToLast(class_4076.method_18685((int)cx, (int)sy, (int)cz), (Object)((byte[])((byte[])sn.get(k)).clone()));
                while (SKY.size() > 6000) {
                    SKY.removeFirst();
                }
            }
            i2 = si.nextSetBit(i2 + 1);
        }
        BitSet dark = data.method_38609();
        int i3 = dark.nextSetBit(0);
        while (i3 >= 0) {
            int sy = bottomSection - 1 + i3;
            if (sy * 16 < 16 && sy >= -4) {
                long key = class_4076.method_18685((int)cx, (int)sy, (int)cz);
                BLOCK.putAndMoveToLast(key, (Object)new byte[2048]);
                WHEN.put(key, now);
            }
            i3 = dark.nextSetBit(i3 + 1);
        }
    }

    private static int nib(byte[] a, int i) {
        byte b = a[i >> 1];
        return (i & 1) == 0 ? b & 0xF : b >> 4 & 0xF;
    }

    public static synchronized long[] changed(long sectionKey) {
        long[] c = (long[])CHANGED.get(sectionKey);
        return c == null ? new long[]{} : c;
    }

    public static synchronized int sky(int x, int y, int z) {
        byte[] a = (byte[])SKY.get(class_4076.method_18685((int)(x >> 4), (int)(y >> 4), (int)(z >> 4)));
        if (a == null) {
            return -1;
        }
        return LightLeak.nib(a, (y & 0xF) << 8 | (z & 0xF) << 4 | x & 0xF);
    }

    public static synchronized int block(int x, int y, int z) {
        byte[] a = (byte[])BLOCK.get(class_4076.method_18685((int)(x >> 4), (int)(y >> 4), (int)(z >> 4)));
        if (a == null) {
            return -1;
        }
        int i = (y & 0xF) << 8 | (z & 0xF) << 4 | x & 0xF;
        byte b = a[i >> 1];
        return (i & 1) == 0 ? b & 0xF : b >> 4 & 0xF;
    }

    public static synchronized List<long[]> fresh() {
        ArrayList<long[]> out = new ArrayList<long[]>(FRESH);
        FRESH.clear();
        return out;
    }

    public static synchronized long when(long sectionKey) {
        return WHEN.get(sectionKey);
    }

    public static synchronized long[] sections() {
        return BLOCK.keySet().toLongArray();
    }

    public static synchronized int size() {
        return BLOCK.size();
    }

    public static String what(int level) {
        return switch (level) {
            case 1, 2, 3, 4, 5, 6 -> "amethyst";
            case 7 -> "amethyst / glow lichen";
            case 10 -> "soul torch / soul lantern";
            case 13 -> "lit furnace";
            case 14 -> "torch";
            case 15 -> "lantern / glowstone / lava";
            default -> "light " + level;
        };
    }
}

