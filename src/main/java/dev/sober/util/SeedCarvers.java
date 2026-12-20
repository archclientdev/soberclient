/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  net.minecraft.class_11897
 *  net.minecraft.class_1923
 *  net.minecraft.class_1959
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2791
 *  net.minecraft.class_2826
 *  net.minecraft.class_2839
 *  net.minecraft.class_2843
 *  net.minecraft.class_2919
 *  net.minecraft.class_2922
 *  net.minecraft.class_310
 *  net.minecraft.class_3754
 *  net.minecraft.class_5455
 *  net.minecraft.class_5539
 *  net.minecraft.class_5742
 *  net.minecraft.class_5819
 *  net.minecraft.class_5820
 *  net.minecraft.class_5873
 *  net.minecraft.class_6350
 *  net.minecraft.class_6350$class_6351
 *  net.minecraft.class_6643
 *  net.minecraft.class_6673
 *  net.minecraft.class_6880
 *  net.minecraft.class_7138
 */
package dev.sober.util;

import dev.sober.SoberClient;
import dev.sober.util.SeedWorld;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import net.minecraft.class_11897;
import net.minecraft.class_1923;
import net.minecraft.class_1959;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2791;
import net.minecraft.class_2826;
import net.minecraft.class_2839;
import net.minecraft.class_2843;
import net.minecraft.class_2919;
import net.minecraft.class_2922;
import net.minecraft.class_310;
import net.minecraft.class_3754;
import net.minecraft.class_5455;
import net.minecraft.class_5539;
import net.minecraft.class_5742;
import net.minecraft.class_5819;
import net.minecraft.class_5820;
import net.minecraft.class_5873;
import net.minecraft.class_6350;
import net.minecraft.class_6643;
import net.minecraft.class_6673;
import net.minecraft.class_6880;
import net.minecraft.class_7138;

public final class SeedCarvers {
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Sober seed carvers");
        t.setDaemon(true);
        t.setPriority(1);
        return t;
    });
    private static final Long2ObjectOpenHashMap<class_6643> CHUNKS = new Long2ObjectOpenHashMap();
    private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
    private static long forSeed = Long.MIN_VALUE;
    private static volatile boolean warned;
    private static final class_5539 OVERWORLD;

    private SeedCarvers() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static class_6643 in(int cx, int cz) {
        if (!SeedWorld.ready() || class_310.method_1551().field_1687 == null) {
            return null;
        }
        long key = class_1923.method_8331((int)cx, (int)cz);
        Long2ObjectOpenHashMap<class_6643> long2ObjectOpenHashMap = CHUNKS;
        synchronized (long2ObjectOpenHashMap) {
            class_6643 m;
            if (forSeed != SeedWorld.seed()) {
                forSeed = SeedWorld.seed();
                CHUNKS.clear();
                PENDING.clear();
            }
            if ((m = (class_6643)CHUNKS.get(key)) != null) {
                return m;
            }
        }
        if (PENDING.size() < 4000 && PENDING.add(key)) {
            class_5455 registries = class_310.method_1551().field_1687.method_30349();
            long seed = SeedWorld.seed();
            WORKER.execute(() -> {
                try {
                    class_6643 m = SeedCarvers.carve(cx, cz, seed, registries);
                    Long2ObjectOpenHashMap<class_6643> long2ObjectOpenHashMap = CHUNKS;
                    synchronized (long2ObjectOpenHashMap) {
                        if (forSeed == seed) {
                            if (CHUNKS.size() > 6000) {
                                CHUNKS.clear();
                            }
                            CHUNKS.put(key, (Object)m);
                        }
                    }
                }
                catch (Throwable e) {
                    if (!warned) {
                        warned = true;
                        SoberClient.LOG.warn("Seed carvers failed", e);
                    }
                }
                finally {
                    PENDING.remove(key);
                }
            });
        }
        return null;
    }

    public static boolean cut(int x, int y, int z) {
        class_6643 m = SeedCarvers.in(x >> 4, z >> 4);
        return m != null && y >= -64 && y < 320 && m.method_38868(x & 0xF, y, z & 0xF);
    }

    public static class_6643 carve(int cx, int cz, long seed, class_5455 registries) {
        class_3754 gen = SeedWorld.generator();
        class_7138 noise = SeedWorld.noise();
        class_1923 pos = new class_1923(cx, cz);
        class_2839 chunk = new class_2839(pos, class_2843.field_12950, OVERWORLD, class_11897.method_74159((class_5455)registries), null);
        class_2826[] sections = chunk.method_12006();
        for (int s = 0; s < 13 && s < sections.length; ++s) {
            class_2826 sec = sections[s];
            for (int y2 = 0; y2 < 16; ++y2) {
                for (int z2 = 0; z2 < 16; ++z2) {
                    for (int x2 = 0; x2 < 16; ++x2) {
                        sec.method_12256(x2, y2, z2, s < 4 ? class_2246.field_28888.method_9564() : class_2246.field_10340.method_9564(), false);
                    }
                }
            }
        }
        class_6643 mask = chunk.method_28510();
        class_6350 aquifer = class_6350.method_36381((x, y, z) -> new class_6350.class_6351(Integer.MIN_VALUE, class_2246.field_10124.method_9564()));
        class_5873 context = new class_5873(gen, registries, OVERWORLD, null, noise, null);
        class_2919 random = new class_2919((class_5819)new class_5820(class_6673.method_39001()));
        Function<class_2338, class_6880> biomeAt = p -> gen.method_12098().method_38109(class_5742.method_33100((int)p.method_10263()), class_5742.method_33100((int)p.method_10264()), class_5742.method_33100((int)p.method_10260()), noise.method_42371());
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                class_1923 from = new class_1923(cx + dx, cz + dz);
                class_6880 biome = gen.method_12098().method_38109(class_5742.method_33100((int)from.method_8326()), 0, class_5742.method_33100((int)from.method_8328()), noise.method_42371());
                int index = 0;
                for (class_6880 entry : ((class_1959)biome.comp_349()).method_30970().method_30976()) {
                    class_2922 carver = (class_2922)entry.comp_349();
                    random.method_12663(seed + (long)index, from.field_9181, from.field_9180);
                    if (carver.method_12669((class_5819)random)) {
                        carver.method_12668(context, (class_2791)chunk, biomeAt, (class_5819)random, aquifer, from, mask);
                    }
                    ++index;
                }
            }
        }
        return mask;
    }

    static {
        OVERWORLD = new class_5539(){

            public int method_31605() {
                return 384;
            }

            public int method_31607() {
                return -64;
            }
        };
    }
}

