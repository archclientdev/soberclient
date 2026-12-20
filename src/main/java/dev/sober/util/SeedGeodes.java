/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2IntMap$Entry
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap$Entry
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongArrayList
 *  it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator
 *  net.minecraft.class_1923
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_2791
 *  net.minecraft.class_2794
 *  net.minecraft.class_2893$class_2895
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_2919
 *  net.minecraft.class_3754
 *  net.minecraft.class_4966
 *  net.minecraft.class_5281
 *  net.minecraft.class_5539
 *  net.minecraft.class_5742
 *  net.minecraft.class_5819
 *  net.minecraft.class_6673
 *  net.minecraft.class_6677
 *  net.minecraft.class_6796
 *  net.minecraft.class_6812
 *  net.minecraft.class_6880
 *  net.minecraft.class_6880$class_6883
 *  net.minecraft.class_7138
 *  net.minecraft.class_7510$class_6827
 *  net.minecraft.class_7924
 */
package dev.sober.util;

import dev.sober.SoberClient;
import dev.sober.mixin.ChunkGeneratorAccessor;
import dev.sober.util.SeedWorld;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2791;
import net.minecraft.class_2794;
import net.minecraft.class_2893;
import net.minecraft.class_2902;
import net.minecraft.class_2919;
import net.minecraft.class_3754;
import net.minecraft.class_4966;
import net.minecraft.class_5281;
import net.minecraft.class_5539;
import net.minecraft.class_5742;
import net.minecraft.class_5819;
import net.minecraft.class_6673;
import net.minecraft.class_6677;
import net.minecraft.class_6796;
import net.minecraft.class_6812;
import net.minecraft.class_6880;
import net.minecraft.class_7138;
import net.minecraft.class_7510;
import net.minecraft.class_7924;

public final class SeedGeodes {
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(Math.max(1, Math.min(2, Runtime.getRuntime().availableProcessors() / 4)), r -> {
        Thread t = new Thread(r, "Sober seed geodes");
        t.setDaemon(true);
        t.setPriority(1);
        return t;
    });
    private static final Long2ObjectOpenHashMap<Optional<Geode>> CHUNKS = new Long2ObjectOpenHashMap();
    private static final Set<Long> PENDING = ConcurrentHashMap.newKeySet();
    private static long forSeed = Long.MIN_VALUE;
    private static volatile class_6880<class_6796> feature;
    private static volatile int index;
    private static final Map<String, String> ALIAS;
    private static final class_5539 OVERWORLD;

    public static int stage(class_2680 s) {
        if (s.method_27852(class_2246.field_27164)) {
            return 1;
        }
        if (s.method_27852(class_2246.field_27163)) {
            return 2;
        }
        if (s.method_27852(class_2246.field_27162)) {
            return 3;
        }
        if (s.method_27852(class_2246.field_27161)) {
            return 4;
        }
        if (s.method_26215() || s.method_27852(class_2246.field_10382) && s.method_26227().method_15771()) {
            return 0;
        }
        return -1;
    }

    private SeedGeodes() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static synchronized boolean prepare() {
        if (!SeedWorld.ready()) {
            return false;
        }
        if (forSeed != SeedWorld.seed()) {
            forSeed = SeedWorld.seed();
            Long2ObjectOpenHashMap<Optional<Geode>> long2ObjectOpenHashMap = CHUNKS;
            synchronized (long2ObjectOpenHashMap) {
                CHUNKS.clear();
            }
            PENDING.clear();
            feature = null;
            index = -1;
        }
        if (feature == null) {
            try {
                class_6880.class_6883 f = SeedWorld.registries().method_46762(class_7924.field_41245).method_46747(class_6812.field_35996);
                List<class_7510.class_6827> lists = ((ChunkGeneratorAccessor)SeedWorld.generator()).sober$indexedFeatures().get();
                int step = class_2893.class_2895.field_13171.ordinal();
                index = lists.get(step).comp_304().applyAsInt((class_6796)f.comp_349());
                feature = f;
                SoberClient.LOG.info("Seed geodes: amethyst geode is feature {} of step {}", (Object)index, (Object)step);
            }
            catch (Throwable e) {
                SoberClient.LOG.error("Seed geodes could not find the geode feature", e);
                return false;
            }
        }
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Optional<Geode> in(int cx, int cz) {
        if (!SeedGeodes.prepare()) {
            return null;
        }
        long key = class_1923.method_8331((int)cx, (int)cz);
        Long2ObjectOpenHashMap<Optional<Geode>> long2ObjectOpenHashMap = CHUNKS;
        synchronized (long2ObjectOpenHashMap) {
            Optional g = (Optional)CHUNKS.get(key);
            if (g != null) {
                return g;
            }
        }
        if (PENDING.size() < 2000 && PENDING.add(key)) {
            WORKER.execute(() -> {
                Optional<Geode> g;
                try {
                    g = Optional.ofNullable(SeedGeodes.generate(cx, cz));
                }
                catch (Throwable e) {
                    SoberClient.LOG.warn("Seed geode failed at chunk {} {}: {}", new Object[]{cx, cz, e.toString()});
                    g = Optional.empty();
                }
                Long2ObjectOpenHashMap<Optional<Geode>> long2ObjectOpenHashMap = CHUNKS;
                synchronized (long2ObjectOpenHashMap) {
                    if (CHUNKS.size() > 50000) {
                        CHUNKS.clear();
                    }
                    CHUNKS.put(key, g);
                }
                PENDING.remove(key);
            });
        }
        return null;
    }

    public static Geode generateNow(int cx, int cz) {
        return SeedGeodes.prepare() ? SeedGeodes.generate(cx, cz) : null;
    }

    private static Geode generate(int cx, int cz) {
        Long2ObjectMap.Entry e2;
        long seed = SeedWorld.seed();
        class_3754 gen = SeedWorld.generator();
        class_7138 noise = SeedWorld.noise();
        class_2919 random = new class_2919((class_5819)new class_6677(class_6673.method_39001()));
        long population = random.method_12661(seed, cx * 16, cz * 16);
        random.method_12664(population, index, class_2893.class_2895.field_13171.ordinal());
        Stand world = new Stand(seed, gen, noise);
        class_5281 access = (class_5281)Proxy.newProxyInstance(class_5281.class.getClassLoader(), new Class[]{class_5281.class}, (InvocationHandler)world);
        boolean made = ((class_6796)feature.comp_349()).method_39650(access, (class_2794)gen, (class_5819)random, new class_2338(cx * 16, -64, cz * 16));
        if (!made || world.placed.isEmpty()) {
            return null;
        }
        LongArrayList budding = new LongArrayList();
        int buds = 0;
        int startClusters = 0;
        long sx = 0L;
        long sy = 0L;
        long sz = 0L;
        int n = 0;
        for (Long2ObjectMap.Entry e2 : world.placed.long2ObjectEntrySet()) {
            class_2680 s = (class_2680)e2.getValue();
            class_2338 p = class_2338.method_10092((long)e2.getLongKey());
            if (s.method_27852(class_2246.field_27160)) {
                budding.add(e2.getLongKey());
            } else if (s.method_27852(class_2246.field_27161)) {
                ++startClusters;
                ++buds;
            } else if (s.method_27852(class_2246.field_27164) || s.method_27852(class_2246.field_27163) || s.method_27852(class_2246.field_27162)) {
                ++buds;
            }
            if (!s.method_27852(class_2246.field_27159) && !s.method_27852(class_2246.field_27160)) continue;
            sx += (long)p.method_10263();
            sy += (long)p.method_10264();
            sz += (long)p.method_10260();
            ++n;
        }
        if (budding.isEmpty() || n == 0) {
            return null;
        }
        Long2IntLinkedOpenHashMap faceSides = new Long2IntLinkedOpenHashMap();
        e2 = budding.iterator();
        while (e2.hasNext()) {
            long b = (Long)e2.next();
            class_2338 p = class_2338.method_10092((long)b);
            for (ObjectBidirectionalIterator d : class_2350.values()) {
                class_2338 q = p.method_10093((class_2350)d);
                if (SeedGeodes.stage(world.state(q)) < 0) continue;
                faceSides.addTo(q.method_10063(), 1);
            }
        }
        long[] faces = new long[faceSides.size()];
        byte[] start = new byte[faces.length];
        byte[] sides = new byte[faces.length];
        int i = 0;
        for (Long2IntMap.Entry e3 : faceSides.long2IntEntrySet()) {
            faces[i] = e3.getLongKey();
            start[i] = (byte)SeedGeodes.stage(world.state(class_2338.method_10092((long)e3.getLongKey())));
            sides[i] = (byte)e3.getIntValue();
            ++i;
        }
        return new Geode((int)(sx / (long)n), (int)(sy / (long)n), (int)(sz / (long)n), budding.size(), faces.length, buds, startClusters, budding.toLongArray(), faces, start, sides);
    }

    static {
        index = -1;
        ALIAS = new HashMap<String, String>();
        ALIAS.put("method_10278", "getBlockState");
        ALIAS.put("method_10462", "getBlockState");
        ALIAS.put("method_10943", "getHeight");
        ALIAS.put("method_11371", "getSeed");
        ALIAS.put("method_11681", "getBlockState");
        ALIAS.put("method_11713", "getHeight");
        ALIAS.put("method_12010", "setBlockState");
        ALIAS.put("method_12234", "getFluidState");
        ALIAS.put("method_12254", "getBlockState");
        ALIAS.put("method_12255", "getFluidState");
        ALIAS.put("method_12256", "setBlockState");
        ALIAS.put("method_12497", "getSeed");
        ALIAS.put("method_12578", "getBlockState");
        ALIAS.put("method_13153", "setBlockState");
        ALIAS.put("method_13964", "getHeight");
        ALIAS.put("method_14286", "getBlockState");
        ALIAS.put("method_14326", "getBiome");
        ALIAS.put("method_15759", "getBlockState");
        ALIAS.put("method_15763", "getHeight");
        ALIAS.put("method_15788", "getHeight");
        ALIAS.put("method_16358", "testBlockState");
        ALIAS.put("method_16397", "getHeight");
        ALIAS.put("method_16675", "setBlockState");
        ALIAS.put("method_1669", "getHeight");
        ALIAS.put("method_17397", "getHeight");
        ALIAS.put("method_17413", "getSeed");
        ALIAS.put("method_17682", "getHeight");
        ALIAS.put("method_17686", "getHeight");
        ALIAS.put("method_1810", "getHeight");
        ALIAS.put("method_1818", "getHeight");
        ALIAS.put("method_2032", "getHeight");
        ALIAS.put("method_20784", "getHeight");
        ALIAS.put("method_20785", "getHeight");
        ALIAS.put("method_22347", "isAir");
        ALIAS.put("method_22352", "breakBlock");
        ALIAS.put("method_22393", "getBiome");
        ALIAS.put("method_23377", "getHeight");
        ALIAS.put("method_23753", "getBiome");
        ALIAS.put("method_25364", "getHeight");
        ALIAS.put("method_26215", "isAir");
        ALIAS.put("method_26227", "getFluidState");
        ALIAS.put("method_26993", "getHeight");
        ALIAS.put("method_28028", "getSeed");
        ALIAS.put("method_2899", "breakBlock");
        ALIAS.put("method_29050", "getHeight");
        ALIAS.put("method_30092", "setBlockState");
        ALIAS.put("method_30093", "breakBlock");
        ALIAS.put("method_30394", "getHeight");
        ALIAS.put("method_30458", "getHeight");
        ALIAS.put("method_30461", "getBlockState");
        ALIAS.put("method_30496", "getHeight");
        ALIAS.put("method_31597", "getTopSectionCoord");
        ALIAS.put("method_31600", "getTopYInclusive");
        ALIAS.put("method_31605", "getHeight");
        ALIAS.put("method_31607", "getBottomY");
        ALIAS.put("method_31687", "scheduleBlockTick");
        ALIAS.put("method_31928", "getHeight");
        ALIAS.put("method_31929", "getBottomY");
        ALIAS.put("method_32661", "getHeight");
        ALIAS.put("method_32891", "getBottomSectionCoord");
        ALIAS.put("method_32992", "getHeight");
        ALIAS.put("method_33004", "getHeight");
        ALIAS.put("method_3320", "getHeight");
        ALIAS.put("method_33868", "getBottomY");
        ALIAS.put("method_33946", "getBlockState");
        ALIAS.put("method_35237", "testFluidState");
        ALIAS.put("method_35303", "getHeight");
        ALIAS.put("method_35361", "getBottomY");
        ALIAS.put("method_35946", "setBlockState");
        ALIAS.put("method_35947", "setBlockState");
        ALIAS.put("method_35980", "getBlockState");
        ALIAS.put("method_35984", "setBlockState");
        ALIAS.put("method_35986", "setBlockState");
        ALIAS.put("method_36044", "removeBlock");
        ALIAS.put("method_36972", "setCurrentlyGeneratingStructureName");
        ALIAS.put("method_37368", "isValidForSetBlock");
        ALIAS.put("method_38109", "getBiome");
        ALIAS.put("method_38293", "getBiome");
        ALIAS.put("method_38318", "getBlockState");
        ALIAS.put("method_38323", "getBlockState");
        ALIAS.put("method_39001", "getSeed");
        ALIAS.put("method_39344", "getHeight");
        ALIAS.put("method_39963", "getBlockState");
        ALIAS.put("method_40371", "isAir");
        ALIAS.put("method_41945", "setBlockState");
        ALIAS.put("method_4323", "getHeight");
        ALIAS.put("method_43235", "getSeed");
        ALIAS.put("method_43236", "getSeed");
        ALIAS.put("method_43311", "getBlockState");
        ALIAS.put("method_43317", "isAir");
        ALIAS.put("method_4507", "getHeight");
        ALIAS.put("method_4555", "getHeight");
        ALIAS.put("method_45815", "getHeight");
        ALIAS.put("method_46422", "getHeight");
        ALIAS.put("method_46728", "getBiome");
        ALIAS.put("method_48725", "getSeed");
        ALIAS.put("method_48883", "setBlockState");
        ALIAS.put("method_48884", "getBlockState");
        ALIAS.put("method_49714", "getHeight");
        ALIAS.put("method_53475", "getHeight");
        ALIAS.put("method_54455", "setBlockState");
        ALIAS.put("method_54456", "getBlockState");
        ALIAS.put("method_57623", "getBlockState");
        ALIAS.put("method_57761", "getHeight");
        ALIAS.put("method_59992", "getHeight");
        ALIAS.put("method_59996", "getHeight");
        ALIAS.put("method_61630", "getHeight");
        ALIAS.put("method_61816", "getBlockState");
        ALIAS.put("method_61817", "getBlockState");
        ALIAS.put("method_61983", "getHeight");
        ALIAS.put("method_64310", "scheduleBlockTick");
        ALIAS.put("method_64311", "scheduleBlockTick");
        ALIAS.put("method_64312", "scheduleFluidTick");
        ALIAS.put("method_64313", "scheduleFluidTick");
        ALIAS.put("method_65370", "getBlockState");
        ALIAS.put("method_65582", "getSeed");
        ALIAS.put("method_66433", "getHeight");
        ALIAS.put("method_66475", "getBlockState");
        ALIAS.put("method_66480", "setBlockState");
        ALIAS.put("method_6962", "getBlockState");
        ALIAS.put("method_72095", "getHeight");
        ALIAS.put("method_75301", "getHeight");
        ALIAS.put("method_75823", "getHeight");
        ALIAS.put("method_76622", "getHeight");
        ALIAS.put("method_8158", "getHeight");
        ALIAS.put("method_8316", "getFluidState");
        ALIAS.put("method_8320", "getBlockState");
        ALIAS.put("method_8412", "getSeed");
        ALIAS.put("method_8501", "setBlockState");
        ALIAS.put("method_8650", "removeBlock");
        ALIAS.put("method_8651", "breakBlock");
        ALIAS.put("method_8652", "setBlockState");
        ALIAS.put("method_9494", "getBlockState");
        ALIAS.put("method_9495", "setBlockState");
        ALIAS.put("method_9545", "getFluidState");
        ALIAS.put("method_9655", "getBlockState");
        OVERWORLD = new class_5539(){

            public int method_31605() {
                return 384;
            }

            public int method_31607() {
                return -64;
            }
        };
    }

    public record Geode(int x, int y, int z, int budding, int faces, int buds, int startClusters, long[] buddingBlocks, long[] faceBlocks, byte[] faceStart, byte[] faceSides) {
    }

    static final class Stand
    implements InvocationHandler {
        Function<class_2338, class_2680> base;
        BiFunction<Integer, Integer, Object> chunks;
        final Long2ObjectOpenHashMap<class_2680> placed = new Long2ObjectOpenHashMap();
        private final Long2ObjectOpenHashMap<class_2680> terrain = new Long2ObjectOpenHashMap();
        private final long seed;
        private final class_3754 gen;
        private final class_7138 noise;
        private static final Set<String> WARNED = new HashSet<String>();
        private final Long2ObjectOpenHashMap<class_4966> columns = new Long2ObjectOpenHashMap();

        Stand(long seed, class_3754 gen, class_7138 noise) {
            this.seed = seed;
            this.gen = gen;
            this.noise = noise;
        }

        class_4966 column(int x, int z) {
            long k = (long)x << 32 | (long)z & 0xFFFFFFFFL;
            class_4966 c = (class_4966)this.columns.get(k);
            if (c == null) {
                c = this.gen.method_26261(x, z, OVERWORLD, this.noise);
                this.columns.put(k, (Object)c);
            }
            return c;
        }

        class_2680 state(class_2338 pos) {
            long k = pos.method_10063();
            class_2680 s = (class_2680)this.placed.get(k);
            if (s != null) {
                return s;
            }
            s = (class_2680)this.terrain.get(k);
            if (s == null && this.base != null && (s = this.base.apply(pos)) != null) {
                return s;
            }
            if (s == null) {
                class_2680 fluid;
                int y = pos.method_10264();
                s = y <= -64 ? class_2246.field_9987.method_9564() : (SeedWorld.solidNow(pos.method_10263(), y, pos.method_10260()) ? (y < 0 ? class_2246.field_28888.method_9564() : class_2246.field_10340.method_9564()) : ((fluid = this.column(pos.method_10263(), pos.method_10260()).method_32892(y)).method_27852(class_2246.field_10382) || fluid.method_27852(class_2246.field_10164) ? fluid : (y < -54 ? class_2246.field_10164.method_9564() : class_2246.field_10543.method_9564())));
                this.terrain.put(k, (Object)s);
            }
            return s;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object x;
            Object object;
            if (this.chunks != null && args != null && args.length >= 1 && class_2791.class.isAssignableFrom(method.getReturnType())) {
                Object z2;
                Object object2;
                if (args.length >= 2 && (object2 = args[0]) instanceof Integer) {
                    Integer x2 = (Integer)object2;
                    object2 = args[1];
                    if (object2 instanceof Integer) {
                        Integer z2 = (Integer)object2;
                        return this.chunks.apply(x2, z2);
                    }
                }
                if ((z2 = args[0]) instanceof class_2338) {
                    class_2338 p = (class_2338)z2;
                    return this.chunks.apply(p.method_10263() >> 4, p.method_10260() >> 4);
                }
            }
            if (this.chunks != null && args != null && args.length == 3 && method.getReturnType() == Integer.TYPE && (object = args[0]) instanceof class_2902.class_2903) {
                class_2902.class_2903 type = (class_2902.class_2903)object;
                object = args[1];
                if (object instanceof Integer) {
                    x = (Integer)object;
                    object = args[2];
                    if (object instanceof Integer) {
                        Integer z = (Integer)object;
                        Object c = this.chunks.apply((Integer)x >> 4, z >> 4);
                        if (c instanceof class_2791) {
                            class_2791 ch = (class_2791)c;
                            return ch.method_12005(type, (Integer)x & 0xF, z & 0xF) + 1;
                        }
                    }
                }
            }
            String name = ALIAS.getOrDefault(method.getName(), method.getName());
            switch (name) {
                case "getBlockState": {
                    return this.state((class_2338)args[0]);
                }
                case "getFluidState": {
                    return this.state((class_2338)args[0]).method_26227();
                }
                case "setBlockState": {
                    this.placed.put(((class_2338)args[0]).method_10063(), (Object)((class_2680)args[1]));
                    return true;
                }
                case "removeBlock": 
                case "breakBlock": {
                    this.placed.put(((class_2338)args[0]).method_10063(), (Object)class_2246.field_10124.method_9564());
                    return true;
                }
                case "testBlockState": {
                    return ((Predicate)args[1]).test(this.state((class_2338)args[0]));
                }
                case "testFluidState": {
                    return ((Predicate)args[1]).test(this.state((class_2338)args[0]).method_26227());
                }
                case "isAir": {
                    return this.state((class_2338)args[0]).method_26215();
                }
                case "getBottomY": {
                    return -64;
                }
                case "getHeight": {
                    return 384;
                }
                case "getTopYInclusive": {
                    return 319;
                }
                case "getBottomSectionCoord": {
                    return -4;
                }
                case "getTopSectionCoord": {
                    return 20;
                }
                case "getSeed": {
                    return this.seed;
                }
                case "isValidForSetBlock": {
                    return true;
                }
                case "getBiome": {
                    class_2338 p = (class_2338)args[0];
                    return this.gen.method_12098().method_38109(class_5742.method_33100((int)p.method_10263()), class_5742.method_33100((int)p.method_10264()), class_5742.method_33100((int)p.method_10260()), this.noise.method_42371());
                }
                case "scheduleBlockTick": 
                case "scheduleFluidTick": 
                case "setCurrentlyGeneratingStructureName": {
                    return null;
                }
                case "hashCode": {
                    return System.identityHashCode(proxy);
                }
                case "equals": {
                    return proxy == args[0];
                }
                case "toString": {
                    return "SeedGeodes.Stand";
                }
            }
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(proxy, method, args);
            }
            x = WARNED;
            synchronized (x) {
                if (WARNED.add(name)) {
                    SoberClient.LOG.info("Seed geodes: stand in world asked for {}", (Object)name);
                }
            }
            Class<?> r = method.getReturnType();
            if (r == Boolean.TYPE) {
                return false;
            }
            if (r == Integer.TYPE) {
                return 0;
            }
            if (r == Long.TYPE) {
                return 0L;
            }
            if (r == Float.TYPE) {
                return Float.valueOf(0.0f);
            }
            if (r == Double.TYPE) {
                return 0.0;
            }
            return null;
        }
    }
}

