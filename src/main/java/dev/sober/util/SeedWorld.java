/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1966
 *  net.minecraft.class_2680
 *  net.minecraft.class_3754
 *  net.minecraft.class_4766
 *  net.minecraft.class_4966
 *  net.minecraft.class_5284
 *  net.minecraft.class_5321
 *  net.minecraft.class_5539
 *  net.minecraft.class_6880
 *  net.minecraft.class_6880$class_6883
 *  net.minecraft.class_6910
 *  net.minecraft.class_6910$class_6912
 *  net.minecraft.class_6910$class_6914
 *  net.minecraft.class_6910$class_6915
 *  net.minecraft.class_7138
 *  net.minecraft.class_7225$class_7874
 *  net.minecraft.class_7871$class_7872
 *  net.minecraft.class_7887
 *  net.minecraft.class_7924
 *  net.minecraft.class_8198
 */
package dev.sober.util;

import dev.sober.SoberClient;
import dev.sober.util.ExactDensity;
import java.lang.reflect.Constructor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1966;
import net.minecraft.class_2680;
import net.minecraft.class_3754;
import net.minecraft.class_4766;
import net.minecraft.class_4966;
import net.minecraft.class_5284;
import net.minecraft.class_5321;
import net.minecraft.class_5539;
import net.minecraft.class_6880;
import net.minecraft.class_6910;
import net.minecraft.class_7138;
import net.minecraft.class_7225;
import net.minecraft.class_7871;
import net.minecraft.class_7887;
import net.minecraft.class_7924;
import net.minecraft.class_8198;

public final class SeedWorld {
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Sober seed world");
        t.setDaemon(true);
        t.setPriority(1);
        return t;
    });
    private static final ExecutorService URGENT = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "Sober seed world (near)");
        t.setDaemon(true);
        return t;
    });
    private static long seed = Long.MIN_VALUE;
    private static volatile class_3754 generator;
    private static volatile class_7138 config;
    private static volatile boolean failed;
    private static volatile boolean building;
    private static volatile class_7225.class_7874 registries;
    private static final class_5539 OVERWORLD;
    private static final Map<Long, boolean[]> COLUMNS;
    private static final Set<Long> PENDING;
    private static final Set<Long> PENDING_NEAR;
    private static volatile class_6910 exact;
    private static class_7138 exactFor;
    private static volatile boolean exactWarned;
    private static final ExecutorService CAVE_WORKER;
    private static final Map<Long, boolean[]> CAVES;
    private static final Set<Long> CAVE_PENDING;
    private static long caveSeed;
    private static volatile boolean caveFailWarned;

    private SeedWorld() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static synchronized void use(long next) {
        if (next == seed && (generator != null || failed || building)) {
            return;
        }
        seed = next;
        generator = null;
        config = null;
        failed = false;
        Map<Long, boolean[]> map = COLUMNS;
        synchronized (map) {
            COLUMNS.clear();
        }
        PENDING.clear();
        PENDING_NEAR.clear();
        building = true;
        CompletableFuture.runAsync(() -> {
            try {
                class_7225.class_7874 lookup = class_7887.method_46817();
                class_6880.class_6883 settings = lookup.method_46762(class_7924.field_41243).method_46747(class_5284.field_26355);
                class_6880.class_6883 params = lookup.method_46762(class_7924.field_43089).method_46747(class_8198.field_42992);
                class_3754 gen = new class_3754((class_1966)class_4766.method_49503((class_6880)params), (class_6880)settings);
                class_7138 noise = class_7138.method_41557((class_7871.class_7872)lookup, (class_5321)class_5284.field_26355, (long)next);
                if (seed == next) {
                    registries = lookup;
                    config = noise;
                    generator = gen;
                    SoberClient.LOG.info("Seed world ready for seed {}", (Object)next);
                }
            }
            catch (Throwable e) {
                failed = true;
                SoberClient.LOG.error("Could not build the seed world", e);
            }
            finally {
                if (seed == next) {
                    building = false;
                }
            }
        }, WORKER);
    }

    public static long seed() {
        return seed;
    }

    public static class_3754 generator() {
        return generator;
    }

    public static class_7138 noise() {
        return config;
    }

    public static class_7225.class_7874 registries() {
        return registries;
    }

    private static class_6910 buildExact(class_7138 cfg) {
        try {
            class_5284 settings = (class_5284)generator.method_41541().comp_349();
            String name = FabricLoader.getInstance().getMappingResolver().mapClassName("intermediary", "net.minecraft.class_7138$class_7271");
            Constructor<?> ctor = Class.forName(name).getDeclaredConstructor(class_7138.class, Long.TYPE, Boolean.TYPE);
            ctor.setAccessible(true);
            class_6910.class_6915 wiring = (class_6910.class_6915)ctor.newInstance(cfg, seed, settings.comp_483());
            return ExactDensity.of(settings.comp_477().comp_487().method_40469(wiring));
        }
        catch (Throwable e) {
            if (!exactWarned) {
                exactWarned = true;
                SoberClient.LOG.warn("Exact terrain could not be built, using the plain terrain function", e);
            }
            try {
                return ExactDensity.of(cfg.method_42370().comp_487());
            }
            catch (Throwable e2) {
                return cfg.method_42370().comp_487();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static double density(int x, int y, int z) {
        class_7138 cfg = config;
        class_6910 f = exact;
        if (f != null && exactFor == cfg) return f.method_40464((class_6910.class_6912)new class_6910.class_6914(x, y, z));
        Class<SeedWorld> clazz = SeedWorld.class;
        synchronized (SeedWorld.class) {
            if (exact == null || exactFor != cfg) {
                exact = SeedWorld.buildExact(cfg);
                exactFor = cfg;
            }
            f = exact;
            // ** MonitorExit[var5_5] (shouldn't be in output)
            return f.method_40464((class_6910.class_6912)new class_6910.class_6914(x, y, z));
        }
    }

    public static boolean solidNow(int x, int y, int z) {
        if (y < -63) {
            return true;
        }
        return SeedWorld.density(x, y, z) > 0.0;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean[] caves(int x, int z) {
        if (!SeedWorld.ready()) {
            return null;
        }
        long k = SeedWorld.key(x, z);
        Map<Long, boolean[]> map = CAVES;
        synchronized (map) {
            boolean[] c;
            if (caveSeed != seed) {
                caveSeed = seed;
                CAVES.clear();
                CAVE_PENDING.clear();
            }
            if ((c = CAVES.get(k)) != null) {
                return c;
            }
        }
        if (CAVE_PENDING.size() < 30000 && CAVE_PENDING.add(k)) {
            class_7138 cfg = config;
            long forSeed = seed;
            CAVE_WORKER.execute(() -> {
                try {
                    boolean[] out = new boolean[32];
                    for (int l = 0; l < 32; ++l) {
                        int y = -64 + l * 2;
                        out[l] = y > -60 && SeedWorld.density(x, y, z) <= 0.0;
                    }
                    Map<Long, boolean[]> map = CAVES;
                    synchronized (map) {
                        if (forSeed == seed) {
                            CAVES.put(k, out);
                        }
                    }
                }
                catch (Throwable e) {
                    if (!caveFailWarned) {
                        caveFailWarned = true;
                        SoberClient.LOG.warn("Seed cave column failed", e);
                    }
                }
                finally {
                    CAVE_PENDING.remove(k);
                }
            });
        }
        return null;
    }

    public static boolean ready() {
        return generator != null && config != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static int cached() {
        Map<Long, boolean[]> map = COLUMNS;
        synchronized (map) {
            return COLUMNS.size();
        }
    }

    public static int pending() {
        return PENDING.size();
    }

    public static boolean failed() {
        return failed;
    }

    private static long key(int x, int z) {
        return (long)x << 32 | (long)z & 0xFFFFFFFFL;
    }

    public static int solid(int x, int y, int z) {
        boolean[] col = SeedWorld.column(x, z, false);
        if (col == null) {
            return -1;
        }
        int i = y + 64;
        return i < 0 || i >= col.length ? -1 : (col[i] ? 1 : 0);
    }

    public static int solidNear(int x, int y, int z) {
        boolean[] col = SeedWorld.column(x, z, true);
        if (col == null) {
            return -1;
        }
        int i = y + 64;
        return i < 0 || i >= col.length ? -1 : (col[i] ? 1 : 0);
    }

    public static boolean[] column(int x, int z) {
        return SeedWorld.column(x, z, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean[] column(int x, int z, boolean near) {
        Set<Long> pending;
        boolean[] col;
        if (!SeedWorld.ready()) {
            return null;
        }
        long k = SeedWorld.key(x, z);
        Map<Long, boolean[]> map = COLUMNS;
        synchronized (map) {
            col = COLUMNS.get(k);
        }
        if (col != null) {
            return col;
        }
        Set<Long> set = pending = near ? PENDING_NEAR : PENDING;
        if (near && PENDING.contains(k)) {
            pending = PENDING_NEAR;
        }
        if (pending.size() < (near ? 4000 : 20000) && pending.add(k)) {
            Set<Long> mine = pending;
            class_3754 gen = generator;
            class_7138 cfg = config;
            CompletableFuture.runAsync(() -> {
                try {
                    int y;
                    class_4966 sample = gen.method_26261(x, z, OVERWORLD, cfg);
                    class_6910 density = cfg.method_42370().comp_487();
                    boolean[] out = new boolean[384];
                    for (y = -64; y < 40; ++y) {
                        out[y + 64] = y < -59 || SeedWorld.density(x, y, z) > 0.0;
                    }
                    for (y = 40; y < 320; ++y) {
                        class_2680 s = sample.method_32892(y);
                        out[y + 64] = !s.method_26215() && s.method_26227().method_15769();
                    }
                    Map<Long, boolean[]> map = COLUMNS;
                    synchronized (map) {
                        COLUMNS.put(k, out);
                    }
                }
                catch (Throwable throwable) {
                }
                finally {
                    mine.remove(k);
                }
            }, near ? URGENT : WORKER);
        }
        return null;
    }

    public static int surface(int x, int z) {
        boolean[] col = SeedWorld.column(x, z);
        if (col == null) {
            return Integer.MIN_VALUE;
        }
        for (int i = col.length - 1; i >= 0; --i) {
            if (!col[i]) continue;
            return i - 64;
        }
        return -64;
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
        COLUMNS = new LinkedHashMap<Long, boolean[]>(4096, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, boolean[]> eldest) {
                return this.size() > 60000;
            }
        };
        PENDING = ConcurrentHashMap.newKeySet();
        PENDING_NEAR = ConcurrentHashMap.newKeySet();
        CAVE_WORKER = Executors.newFixedThreadPool(3, r -> {
            Thread t = new Thread(r, "Sober seed caves");
            t.setDaemon(true);
            return t;
        });
        CAVES = new LinkedHashMap<Long, boolean[]>(4096, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, boolean[]> eldest) {
                return this.size() > 80000;
            }
        };
        CAVE_PENDING = ConcurrentHashMap.newKeySet();
        caveSeed = Long.MIN_VALUE;
    }
}

