/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.minecraft.class_1923
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_638
 */
package dev.sober.util;

import dev.sober.util.LightLeak;
import dev.sober.util.SeedGeodes;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_638;

public final class GeodeClock {
    public static final double STEPS_PER_HOUR = 1.7578125;
    private static final double[] HOURS = new double[140];

    private GeodeClock() {
    }

    public static Measure measure(SeedGeodes.Geode g, class_638 w) {
        return GeodeClock.measure(g, w, Long.MIN_VALUE);
    }

    public static Long2ObjectOpenHashMap<Measure> byChunk(SeedGeodes.Geode g, class_638 w) {
        LongOpenHashSet chunks = new LongOpenHashSet();
        for (long b : g.buddingBlocks()) {
            chunks.add(class_1923.method_8331((int)(class_2338.method_10061((long)b) >> 4), (int)(class_2338.method_10083((long)b) >> 4)));
        }
        Long2ObjectOpenHashMap out = new Long2ObjectOpenHashMap();
        if (chunks.size() < 2) {
            return out;
        }
        LongIterator longIterator = chunks.iterator();
        while (longIterator.hasNext()) {
            long c = (Long)longIterator.next();
            out.put(c, (Object)GeodeClock.measure(g, w, c));
        }
        return out;
    }

    private static long parentChunk(SeedGeodes.Geode g, LongOpenHashSet budding, class_2680 s, int x, int y, int z) {
        class_2350 d;
        long b;
        if (s.method_28498((class_2769)class_2741.field_12525) && budding.contains(b = class_2338.method_10064((int)(x - (d = (class_2350)s.method_11654((class_2769)class_2741.field_12525)).method_10148()), (int)(y - d.method_10164()), (int)(z - d.method_10165())))) {
            return class_1923.method_8331((int)(class_2338.method_10061((long)b) >> 4), (int)(class_2338.method_10083((long)b) >> 4));
        }
        for (class_2350 d2 : class_2350.values()) {
            long b2 = class_2338.method_10064((int)(x + d2.method_10148()), (int)(y + d2.method_10164()), (int)(z + d2.method_10165()));
            if (!budding.contains(b2)) continue;
            return class_1923.method_8331((int)(class_2338.method_10061((long)b2) >> 4), (int)(class_2338.method_10083((long)b2) >> 4));
        }
        return -9223372036854775807L;
    }

    public static Measure measure(SeedGeodes.Geode g, class_638 w, long only) {
        int hi;
        int lo;
        class_2338.class_2339 m = new class_2338.class_2339();
        int confirmed = 0;
        int mined = 0;
        LongOpenHashSet buddingSet = only == Long.MIN_VALUE ? null : new LongOpenHashSet(g.buddingBlocks());
        for (long b : g.buddingBlocks()) {
            int x = class_2338.method_10061((long)b);
            int y = class_2338.method_10071((long)b);
            int z = class_2338.method_10083((long)b);
            if (!w.method_2935().method_12123(x >> 4, z >> 4) || only != Long.MIN_VALUE && class_1923.method_8331((int)(x >> 4), (int)(z >> 4)) != only) continue;
            class_2680 s = w.method_8320((class_2338)m.method_10103(x, y, z));
            if (s.method_27852(class_2246.field_27160)) {
                ++confirmed;
                continue;
            }
            if (!s.method_26215() || y < 16 && !GeodeClock.neighbourShown(w, m)) continue;
            ++mined;
        }
        int n = g.faceBlocks().length;
        int grew = 0;
        int empty = 0;
        int lit = 0;
        int[] from = new int[n];
        int[] to = new int[n];
        int[] sides = new int[n];
        int k = 0;
        int seen = 0;
        int full = 0;
        int wrong = 0;
        for (int i = 0; i < n; ++i) {
            long f = g.faceBlocks()[i];
            int x = class_2338.method_10061((long)f);
            int y = class_2338.method_10071((long)f);
            int z = class_2338.method_10083((long)f);
            if (!w.method_2935().method_12123(x >> 4, z >> 4)) continue;
            class_2680 s = w.method_8320((class_2338)m.method_10103(x, y, z));
            if (buddingSet != null && GeodeClock.parentChunk(g, buddingSet, s, x, y, z) != only) continue;
            int now = SeedGeodes.stage(s);
            if (y < 16 && now <= 0 && !GeodeClock.buddingNext(w, m)) {
                int fromLight = GeodeClock.lightStage(x, y, z);
                if (fromLight == -2) continue;
                now = fromLight;
                ++lit;
            }
            if (now < 0) {
                if (y < 16) continue;
                ++wrong;
                ++seen;
                continue;
            }
            ++seen;
            int start = g.faceStart()[i];
            if (now == 4) {
                ++full;
            }
            if (now < start) {
                if (now != 0) continue;
                ++mined;
                continue;
            }
            if (start >= 4) continue;
            if (start == 0 && now == 0) {
                ++empty;
                continue;
            }
            if (now > start) {
                ++grew;
            }
            from[k] = start;
            to[k] = now;
            sides[k] = Math.max(1, g.faceSides()[i]);
            ++k;
        }
        if (lit >= 3) {
            confirmed = Math.max(confirmed, 2);
        }
        if (k == 0) {
            return new Measure(seen, 0, full, mined, confirmed, wrong, 0.0, 0.0, Double.POSITIVE_INFINITY, grew, empty);
        }
        double[] ll = new double[HOURS.length];
        double best = Double.NEGATIVE_INFINITY;
        int bi = 0;
        for (int h = 0; h < HOURS.length; ++h) {
            double sum = 0.0;
            for (int i = 0; i < k; ++i) {
                double p;
                double mu = 1.7578125 * HOURS[h] * (from[i] == 0 ? 1.0 + (double)(sides[i] - 1) * 0.25 : 1.0);
                int steps = to[i] - from[i];
                double d = p = to[i] == 4 ? GeodeClock.atLeast(steps, mu) : GeodeClock.exactly(steps, mu);
                if (from[i] == 0) {
                    p /= Math.max(1.0E-12, 1.0 - GeodeClock.exactly(0, mu));
                }
                sum += Math.log(Math.max(p, 1.0E-300));
            }
            ll[h] = sum;
            if (!(sum > best)) continue;
            best = sum;
            bi = h;
        }
        for (lo = bi; lo > 0 && ll[lo - 1] >= best - 1.35; --lo) {
        }
        for (hi = bi; hi < HOURS.length - 1 && ll[hi + 1] >= best - 1.35; ++hi) {
        }
        double high = hi == HOURS.length - 1 ? Double.POSITIVE_INFINITY : HOURS[hi];
        return new Measure(seen, k, full, mined, confirmed, wrong, HOURS[bi], HOURS[lo], high, grew, empty);
    }

    static int lightStage(int x, int y, int z) {
        int[][] d;
        int l = LightLeak.block(x, y, z);
        if (l < 0) {
            return -2;
        }
        if (l == 0) {
            return 0;
        }
        int max = 0;
        for (int[] o : d = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
            max = Math.max(max, LightLeak.block(x + o[0], y + o[1], z + o[2]));
        }
        if (l < max) {
            return -2;
        }
        return l >= 7 ? 4 : (l >= 4 ? (l >= 5 ? 4 : 3) : (l >= 2 ? 2 : 1));
    }

    private static boolean buddingNext(class_638 w, class_2338.class_2339 p) {
        int x = p.method_10263();
        int y = p.method_10264();
        int z = p.method_10260();
        boolean yes = false;
        for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
            if (!w.method_8320((class_2338)p.method_10103(x + d[0], y + d[1], z + d[2])).method_27852(class_2246.field_27160)) continue;
            yes = true;
            break;
        }
        p.method_10103(x, y, z);
        return yes;
    }

    private static boolean neighbourShown(class_638 w, class_2338.class_2339 p) {
        int x = p.method_10263();
        int y = p.method_10264();
        int z = p.method_10260();
        boolean shown = false;
        for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
            class_2680 s = w.method_8320((class_2338)p.method_10103(x + d[0], y + d[1], z + d[2]));
            if (!s.method_27852(class_2246.field_27159) && !s.method_27852(class_2246.field_27160) && !s.method_27852(class_2246.field_27114) && SeedGeodes.stage(s) <= 0) continue;
            shown = true;
            break;
        }
        p.method_10103(x, y, z);
        return shown;
    }

    private static double exactly(int n, double mu) {
        if (mu <= 0.0) {
            return n == 0 ? 1.0 : 0.0;
        }
        double logp = -mu + (double)n * Math.log(mu);
        for (int i = 2; i <= n; ++i) {
            logp -= Math.log(i);
        }
        return Math.exp(logp);
    }

    private static double atLeast(int n, double mu) {
        if (n <= 0) {
            return 1.0;
        }
        double sum = 0.0;
        for (int i = 0; i < n; ++i) {
            sum += GeodeClock.exactly(i, mu);
        }
        return Math.max(0.0, 1.0 - sum);
    }

    static {
        GeodeClock.HOURS[0] = 0.0;
        double h = 0.02;
        for (int i = 1; i < HOURS.length; ++i) {
            GeodeClock.HOURS[i] = h;
            h *= 1.075;
        }
    }

    public record Measure(int seen, int useful, int grownSpots, int mined, int confirmed, int wrong, double hours, double low, double high, int grew, int empty) {
        public double grownShare() {
            return this.seen == 0 ? 0.0 : (double)this.grownSpots / (double)this.seen;
        }

        public boolean known() {
            return this.useful >= 3 && this.confirmed >= 1 && this.wrong * 4 <= this.seen;
        }

        public boolean full() {
            return Double.isInfinite(this.high);
        }
    }
}

