/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap$Entry
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.minecraft.class_1923
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_332
 *  net.minecraft.class_3754
 *  net.minecraft.class_4076
 *  net.minecraft.class_5742
 *  net.minecraft.class_6880
 */
package dev.sober.modules;

import dev.sober.gui.CrispText;
import dev.sober.gui.Smooth;
import dev.sober.gui.WorldLabel;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.ChunkMarker;
import dev.sober.render.Color;
import dev.sober.render.Glow;
import dev.sober.render.Render3D;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import dev.sober.util.GeodeClock;
import dev.sober.util.LightLeak;
import dev.sober.util.SeedCarvers;
import dev.sober.util.SeedGeodes;
import dev.sober.util.SeedWorld;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_332;
import net.minecraft.class_3754;
import net.minecraft.class_4076;
import net.minecraft.class_5742;
import net.minecraft.class_6880;

public final class SusChunks
extends Module {
    private static SusChunks instance;
    private final Setting<String> seedText = this.add(new StringSetting("Seed", "World seed of the server.", "6608149111735331168"));
    private final Setting<Integer> sensitivity = this.add(new IntSetting("Sensitivity", "Higher marks spots where people spent less time. Amethyst is fully grown after about 3 to 6 hours, so 1 marks only geodes that are surely full; 10 marks half an hour.", 6, 1, 10));
    private final Setting<Boolean> mined = this.add(new BoolSetting("Mined Geodes", "Also count geodes someone broke amethyst out of (they were right there).", true));
    private final Setting<Integer> fill = this.add(new IntSetting("Fill Opacity", "How strong the marked ground is filled in, in percent.", 22, 0, 100));
    private final Setting<Integer> edge = this.add(new IntSetting("Edge Opacity", "How strong the glowing edge is, in percent.", 85, 0, 100));
    private final Setting<Color> color = this.add(new ColorSetting("Color", "Color of sus chunks.", new Color(255, 186, 72, 255)));
    private final Setting<Boolean> showGeodes = this.add(new BoolSetting("Show Geodes", "Show every geode in range with how long players have been near it.", false));
    private final Setting<Integer> markerY = this.add(new IntSetting("Marker Y", "The height the flat chunk markers sit at.", 64, -64, 320));
    private final Setting<Boolean> labels = this.add(new BoolSetting("Labels", "Floating text over the markers. Off: just the flat chunk markers.", false));
    private final Setting<Boolean> notify = this.add(new BoolSetting("Notifications", "Say in chat when a new sus area is found.", true));
    private final Long2ObjectOpenHashMap<Read> reads = new Long2ObjectOpenHashMap();
    private final Long2DoubleOpenHashMap own = new Long2DoubleOpenHashMap();
    private List<Area> areas = new ArrayList<Area>();
    private final LongOpenHashSet told = new LongOpenHashSet();
    private int ticks;
    private int[][] order;
    private int orderR = -1;
    private int working;
    private int total;
    private final Long2ObjectOpenHashMap<int[]> lightsIn = new Long2ObjectOpenHashMap();
    private long lightScan;
    private final Long2ObjectOpenHashMap<long[]> sectionFinds = new Long2ObjectOpenHashMap();
    private final Long2ObjectOpenHashMap<Flag> flags = new Long2ObjectOpenHashMap();
    private final Long2ObjectOpenHashMap<long[]> silent = new Long2ObjectOpenHashMap();

    public SusChunks() {
        super("Sus Chunks", "Finds where players spent hours from how far the amethyst geodes round them grew since the seed made them.", Category.BASE_FINDING);
        instance = this;
    }

    @Override
    public void onDisable() {
        this.areas = new ArrayList<Area>();
        this.reads.clear();
        this.flags.clear();
        this.silent.clear();
        this.sectionFinds.clear();
    }

    @Override
    public void onGameLeft() {
        this.onDisable();
        this.told.clear();
        this.own.clear();
    }

    private double needed() {
        double[] h = new double[]{4.0, 3.5, 3.0, 2.8, 2.6, 2.4, 2.0, 1.5, 1.0, 0.5};
        return h[Math.max(0, Math.min(9, this.sensitivity.get() - 1))];
    }

    private int sim() {
        return Math.max(2, Math.min(12, SusChunks.mc.field_1687.method_39024()));
    }

    private long seed() {
        String t = this.seedText.get().trim();
        try {
            return Long.parseLong(t);
        }
        catch (NumberFormatException e) {
            return t.hashCode();
        }
    }

    @Override
    public void onTick() {
        if (SusChunks.mc.field_1687 == null || SusChunks.mc.field_1724 == null) {
            return;
        }
        SeedWorld.use(this.seed());
        if (!SeedWorld.ready()) {
            return;
        }
        ++this.ticks;
        int s0 = this.sim();
        int mx = SusChunks.mc.field_1724.method_31477() >> 4;
        int mz = SusChunks.mc.field_1724.method_31479() >> 4;
        for (int dx = -s0; dx <= s0; ++dx) {
            for (int dz = -s0; dz <= s0; ++dz) {
                this.own.addTo(class_1923.method_8331((int)(mx + dx), (int)(mz + dz)), 1.388888888888889E-5);
            }
        }
        for (Flag f : this.flags.values()) {
            f.shown = Math.min(1.0f, f.shown + 0.06f);
        }
        if (this.ticks % 20 != 0) {
            return;
        }
        long now = System.currentTimeMillis();
        int pcx = SusChunks.mc.field_1724.method_31477() >> 4;
        int pcz = SusChunks.mc.field_1724.method_31479() >> 4;
        int r = Math.min(16, (Integer)SusChunks.mc.field_1690.method_42503().method_41753());
        ArrayList<Read> list = new ArrayList<Read>();
        if (this.order == null || this.orderR != r) {
            Iterator<Area> offs = new ArrayList<int[]>();
            for (int dx = -r; dx <= r; ++dx) {
                int dz = -r;
                while (dz <= r) {
                    offs.add((Area)new int[]{dx, dz++});
                }
            }
            offs.sort(Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
            this.order = (int[][])offs.toArray((T[])new int[0][]);
            this.orderR = r;
        }
        this.working = 0;
        this.total = 0;
        for (Object o2 : (Iterator<Area>)this.order) {
            Object dx = o2[0];
            Object dz = o2[1];
            Optional<SeedGeodes.Geode> og = SeedGeodes.in(pcx + dx, pcz + dz);
            if (og == null) {
                ++this.working;
                continue;
            }
            if (og.isEmpty()) continue;
            ++this.total;
            SeedGeodes.Geode g = og.get();
            long key = class_1923.method_8331((int)(pcx + dx), (int)(pcz + dz));
            Read rd = (Read)this.reads.get(key);
            if (rd == null || now - rd.time() > (Math.abs((int)dx) + Math.abs((int)dz) < 4 ? 2000L : 6000L)) {
                rd = new Read(g, GeodeClock.measure(g, SusChunks.mc.field_1687), now, GeodeClock.byChunk(g, SusChunks.mc.field_1687));
                this.reads.put(key, (Object)rd);
            }
            list.add(rd);
        }
        this.reads.long2ObjectEntrySet().removeIf(e -> Math.max(Math.abs(class_1923.method_8325((long)e.getLongKey()) - pcx), Math.abs(class_1923.method_8332((long)e.getLongKey()) - pcz)) > r + 2);
        this.areas = this.place(list);
        for (Area a : this.areas) {
            long mid = class_1923.method_8331((int)((int)Math.floor(a.cx) >> 4), (int)((int)Math.floor(a.cz) >> 4));
            String name = "Sus \u00b7 " + SusChunks.hours(a.hours, a.atLeast) + " here";
            String sub = a.geodes + (a.geodes == 1 ? " geode" : " geodes") + (String)(a.mined > 0 ? " \u00b7 " + a.mined + " mined" : "");
            boolean midIn = a.chunks.contains(mid);
            boolean first = true;
            LongIterator longIterator = a.chunks.iterator();
            while (longIterator.hasNext()) {
                long ch = (Long)longIterator.next();
                boolean tagged = midIn ? ch == mid : first;
                first = false;
                this.flag(ch, name, sub, tagged);
            }
        }
        this.addLights(this.areas);
        this.silentGeodes(list);
        long now2 = System.currentTimeMillis();
        int keepR = (Math.min(16, (Integer)SusChunks.mc.field_1690.method_42503().method_41753()) + 6) * 16;
        this.flags.long2ObjectEntrySet().removeIf(e -> now2 - ((Flag)e.getValue()).time > 1800000L || Math.max(Math.abs((double)(class_1923.method_8325((long)e.getLongKey()) * 16 + 8) - SusChunks.mc.field_1724.method_23317()), Math.abs((double)(class_1923.method_8332((long)e.getLongKey()) * 16 + 8) - SusChunks.mc.field_1724.method_23321())) > (double)keepR);
    }

    /*
     * WARNING - void declaration
     */
    private List<Area> place(List<Read> reads) {
        double need = this.needed();
        int s = this.sim();
        ArrayList<Obs> list = new ArrayList<Obs>();
        for (Read rd : reads) {
            if (rd.chunks() != null && !rd.chunks().isEmpty()) {
                for (Long2ObjectMap.Entry entry : rd.chunks().long2ObjectEntrySet()) {
                    list.add(new Obs(class_1923.method_8325((long)entry.getLongKey()), class_1923.method_8332((long)entry.getLongKey()), (GeodeClock.Measure)entry.getValue(), rd));
                }
                continue;
            }
            list.add(new Obs(rd.geode().x() >> 4, rd.geode().z() >> 4, rd.m(), rd));
        }
        ArrayList<Obs> grown = new ArrayList<Obs>();
        ArrayList<Obs> quiet = new ArrayList<Obs>();
        for (Obs obs : list) {
            boolean minedOne;
            GeodeClock.Measure measure = obs.m();
            double d = this.own.get(class_1923.method_8331((int)obs.cx(), (int)obs.cz())) * 1.5 + 0.1;
            boolean bl = minedOne = this.mined.get() != false && measure.mined() >= 3 && measure.confirmed() >= 2;
            if (measure.known() && measure.low() - d >= need || minedOne) {
                grown.add(obs);
                continue;
            }
            if (measure.confirmed() < 1 || measure.grew() != 0 || measure.mined() != 0 || measure.useful() < 3 || !(measure.high() < 0.5) || measure.wrong() * 4 > measure.seen()) continue;
            quiet.add(obs);
        }
        ArrayList groups = new ArrayList();
        for (Obs obs : grown) {
            int n = obs.cx();
            int gz = obs.cz();
            List<Obs> hit = null;
            for (List list2 : groups) {
                for (Obs o : list2) {
                    if (Math.abs(o.cx() - n) > 2 * s || Math.abs(o.cz() - gz) > 2 * s) continue;
                    hit = list2;
                    break;
                }
                if (hit == null) continue;
                break;
            }
            if (hit == null) {
                hit = new ArrayList<Obs>();
                groups.add(hit);
            }
            hit.add(obs);
        }
        ArrayList<Area> arrayList = new ArrayList<Area>();
        for (List list3 : groups) {
            void var11_21;
            int n;
            int minX = Integer.MIN_VALUE;
            int maxX = Integer.MAX_VALUE;
            int minZ = Integer.MIN_VALUE;
            int n2 = Integer.MAX_VALUE;
            for (Obs rd : list3) {
                minX = Math.max(minX, rd.cx() - s);
                maxX = Math.min(maxX, rd.cx() + s);
                minZ = Math.max(minZ, rd.cz() - s);
                n = Math.min(n, rd.cz() + s);
            }
            if (minX > maxX || minZ > n) {
                Obs top = (Obs)list3.get(0);
                for (Obs rd : list3) {
                    if (!(rd.m().low() > top.m().low())) continue;
                    top = rd;
                }
                minX = top.cx() - s;
                maxX = top.cx() + s;
                minZ = top.cz() - s;
                n = top.cz() + s;
                List<Obs> list4 = List.of(top);
            }
            Area a = new Area();
            for (int x = minX; x <= maxX; ++x) {
                for (int z = minZ; z <= n; ++z) {
                    boolean out2 = false;
                    for (Obs obs : quiet) {
                        if (Math.abs(obs.cx() - x) > s || Math.abs(obs.cz() - z) > s) continue;
                        out2 = true;
                        break;
                    }
                    if (out2) continue;
                    a.chunks.add(class_1923.method_8331((int)x, (int)z));
                }
            }
            if (a.chunks.isEmpty()) continue;
            double best = 0.0;
            boolean least = false;
            int minedN = 0;
            HashSet<Read> hashSet = new HashSet<Read>();
            for (Obs obs : var11_21) {
                double h;
                hashSet.add(obs.from());
                double d = h = obs.m().full() ? obs.m().low() : obs.m().hours();
                if (h > best) {
                    best = h;
                    least = obs.m().full();
                }
                minedN += obs.m().mined();
            }
            a.hours = best;
            a.atLeast = least;
            a.geodes = hashSet.size();
            minedN = 0;
            for (Read read : hashSet) {
                minedN += read.m().mined();
            }
            a.mined = minedN;
            double sx = 0.0;
            double sz = 0.0;
            LongIterator longIterator = a.chunks.iterator();
            while (longIterator.hasNext()) {
                long c = (Long)longIterator.next();
                sx += (double)(class_1923.method_8325((long)c) * 16 + 8);
                sz += (double)(class_1923.method_8332((long)c) * 16 + 8);
            }
            a.cx = sx / (double)a.chunks.size();
            a.cz = sz / (double)a.chunks.size();
            for (Area old : this.areas) {
                if (!old.chunks.equals((Object)a.chunks)) continue;
                a.shown = old.shown;
                a.verts = old.verts;
                a.quads = old.quads;
                a.colors = old.colors;
                a.quadCount = old.quadCount;
                a.edges = old.edges;
                a.edgeAlpha = old.edgeAlpha;
                a.edgeCount = old.edgeCount;
                a.builtFor = old.builtFor;
                break;
            }
            long id = class_1923.method_8331((int)((int)a.cx >> 4), (int)((int)a.cz >> 4));
            if (this.notify.get().booleanValue() && this.told.add(id)) {
                this.info("Sus area at %d %d: someone spent %s here (%d geode%s grew%s)", (int)a.cx, (int)a.cz, SusChunks.hours(a.hours, a.atLeast), a.geodes, a.geodes == 1 ? "" : "s", a.mined > 0 ? ", " + a.mined + " amethyst mined" : "");
            }
            arrayList.add(a);
        }
        return arrayList;
    }

    private static String biome(int x, int y, int z) {
        try {
            class_3754 gen = SeedWorld.generator();
            class_6880 e = gen.method_12098().method_38109(class_5742.method_33100((int)x), class_5742.method_33100((int)y), class_5742.method_33100((int)z), SeedWorld.noise().method_42371());
            return e.method_40230().map(k -> k.method_29177().method_12832()).orElse("");
        }
        catch (Throwable t) {
            return "";
        }
    }

    private long[] readSection(long key) {
        long when = LightLeak.when(key);
        long[] had = (long[])this.sectionFinds.get(key);
        if (had != null && had[0] == when) {
            return had;
        }
        long[] out = new long[6];
        out[0] = when;
        int cx = class_4076.method_18686((long)key);
        int sy = class_4076.method_18689((long)key);
        int cz = class_4076.method_18690((long)key);
        int[][] d = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
        class_2338.class_2339 m = new class_2338.class_2339();
        for (int y = 0; y < 16; ++y) {
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    int kind;
                    class_2680 shown;
                    int wx = cx * 16 + x;
                    int wy = sy * 16 + y;
                    int wz = cz * 16 + z;
                    int sky = LightLeak.sky(wx, wy, wz);
                    int l = LightLeak.block(wx, wy, wz);
                    if (sky <= 0 && l != 10 && l < 13 || !(shown = SusChunks.mc.field_1687.method_8320((class_2338)m.method_10103(wx, wy, wz))).method_26216() || shown.method_26213() > 0) continue;
                    if (sky > 0 && SeedWorld.density(wx, wy, wz) > 0.0 && !SeedCarvers.cut(wx, wy, wz)) {
                        out[5] = out[5] + 1L;
                    }
                    if (l != 10 && l < 13) continue;
                    boolean peak = true;
                    for (int[] o : d) {
                        if (LightLeak.block(wx + o[0], wy + o[1], wz + o[2]) < l) continue;
                        peak = false;
                        break;
                    }
                    if (!peak) continue;
                    String b = SusChunks.biome(wx, wy, wz);
                    int n = l == 13 ? 1 : (l == 15 ? 2 : (kind = l == 14 ? 3 : 4));
                    if (kind == 3 && b.contains("lush") || kind == 4 && b.contains("deep_dark")) continue;
                    int n2 = kind;
                    out[n2] = out[n2] + 1L;
                }
            }
        }
        this.sectionFinds.put(key, (Object)out);
        return out;
    }

    private void addLights(List<Area> out) {
        long now = System.currentTimeMillis();
        if (now - this.lightScan > 1000L) {
            this.lightScan = now;
            this.lightsIn.clear();
            int pcx = SusChunks.mc.field_1724.method_31477() >> 4;
            int pcz = SusChunks.mc.field_1724.method_31479() >> 4;
            int r = Math.min(16, (Integer)SusChunks.mc.field_1690.method_42503().method_41753());
            int budget = 12;
            for (long key : LightLeak.sections()) {
                long[] had;
                int cx = class_4076.method_18686((long)key);
                int cz = class_4076.method_18690((long)key);
                if (Math.max(Math.abs(cx - pcx), Math.abs(cz - pcz)) > r || ((had = (long[])this.sectionFinds.get(key)) == null || had[0] != LightLeak.when(key)) && budget-- <= 0) continue;
                long[] f = this.readSection(key);
                int[] c = (int[])this.lightsIn.computeIfAbsent(class_1923.method_8331((int)cx, (int)cz), k -> new int[5]);
                for (int i = 0; i < 5; ++i) {
                    int n = i;
                    c[n] = c[n] + (int)f[i + 1];
                }
            }
        }
        int need = Math.max(2, 12 - this.sensitivity.get());
        for (Long2ObjectMap.Entry e : this.lightsIn.long2ObjectEntrySet()) {
            int[] c = (int[])e.getValue();
            int score = c[0] * 6 + c[1] * 4 + c[2] * 2 + c[3] * 2;
            boolean dug = false;
            if (score < need && !dug) continue;
            ArrayList<Object> parts = new ArrayList<Object>();
            if (c[0] > 0) {
                parts.add(c[0] + (c[0] == 1 ? " furnace" : " furnaces"));
            }
            if (c[1] > 0) {
                parts.add(c[1] + (c[1] == 1 ? " lantern" : " lanterns"));
            }
            if (c[2] > 0) {
                parts.add(c[2] + (c[2] == 1 ? " torch" : " torches"));
            }
            if (c[3] > 0) {
                parts.add(c[3] + " soul light" + (c[3] == 1 ? "" : "s"));
            }
            if (dug) {
                parts.add("a dug way to the sky");
            }
            this.flag(e.getLongKey(), dug && score < need ? "Sus \u00b7 dug to the sky" : "Sus \u00b7 base lights", String.join((CharSequence)", ", parts) + " under the fake rock", true);
        }
    }

    private void flag(long chunk, String name, String sub, boolean tagged) {
        Flag f = (Flag)this.flags.get(chunk);
        if (f == null) {
            f = new Flag();
            this.flags.put(chunk, (Object)f);
            if (tagged && this.notify.get().booleanValue() && this.told.add(chunk ^ 0x5DEECE66DL)) {
                this.info("%s at %d %d: %s", name, class_1923.method_8325((long)chunk) * 16 + 8, class_1923.method_8332((long)chunk) * 16 + 8, sub);
            }
        }
        f.name = name;
        f.sub = sub;
        f.tagged = f.tagged || tagged;
        f.time = System.currentTimeMillis();
    }

    private void silentGeodes(List<Read> list) {
        long now = System.currentTimeMillis();
        int s = this.sim();
        int pcx = SusChunks.mc.field_1724.method_31477() >> 4;
        int pcz = SusChunks.mc.field_1724.method_31479() >> 4;
        int leaking = 0;
        for (Read rd : list) {
            boolean inReach;
            long last = 0L;
            for (long b : rd.geode().buddingBlocks()) {
                last = Math.max(last, LightLeak.when(class_4076.method_18685((int)(class_2338.method_10061((long)b) >> 4), (int)(class_2338.method_10071((long)b) >> 4), (int)(class_2338.method_10083((long)b) >> 4))));
            }
            if (now - last < 120000L) {
                ++leaking;
            }
            long key = class_2338.method_10064((int)rd.geode().x(), (int)rd.geode().y(), (int)rd.geode().z());
            long[] t = (long[])this.silent.computeIfAbsent(key, k -> new long[3]);
            t[2] = last;
            int gx = rd.geode().x() >> 4;
            int gz = rd.geode().z() >> 4;
            boolean bl = inReach = Math.max(Math.abs(gx - pcx), Math.abs(gz - pcz)) <= s - 1 && rd.geode().y() < 16;
            if (!inReach) {
                t[0] = 0L;
                t[1] = 0L;
                continue;
            }
            if (t[1] == 0L) {
                t[1] = now;
            }
            t[0] = now - t[1];
        }
        if (leaking < 2) {
            return;
        }
        for (Read rd : list) {
            GeodeClock.Measure m;
            long key = class_2338.method_10064((int)rd.geode().x(), (int)rd.geode().y(), (int)rd.geode().z());
            long[] t = (long[])this.silent.get(key);
            if (t == null || t[0] < 45000L || t[2] >= t[1] || (m = rd.m()).known() && m.high() < 1.0) continue;
            long chunk = class_1923.method_8331((int)(rd.geode().x() >> 4), (int)(rd.geode().z() >> 4));
            this.flag(chunk, "Sus \u00b7 geode fully grown", "silent for " + t[0] / 1000L + "s in your reach while " + leaking + " geodes round it grew", true);
        }
    }

    static String hours(double h, boolean atLeast) {
        String v = h >= 10.0 ? String.valueOf(Math.round(h)) : String.format(Locale.ROOT, "%.1f", h);
        return (atLeast ? v + "+" : "~" + v) + " h";
    }

    private void build(Area a, int rgb) {
        int i;
        int hash = a.chunks.hashCode() * 31 + rgb + this.fill.get() * 7 + this.edge.get();
        if (a.builtFor == hash) {
            return;
        }
        a.builtFor = hash;
        ArrayList<float[]> v = new ArrayList<float[]>();
        ArrayList<int[]> q = new ArrayList<int[]>();
        LongIterator longIterator = a.chunks.iterator();
        while (longIterator.hasNext()) {
            int i2;
            int j;
            long c = (Long)longIterator.next();
            int bx = class_1923.method_8325((long)c) * 16;
            int bz = class_1923.method_8332((long)c) * 16;
            int base = v.size();
            for (j = 0; j <= 4; ++j) {
                for (i2 = 0; i2 <= 4; ++i2) {
                    int x = bx + i2 * 4;
                    int z = bz + j * 4;
                    v.add(new float[]{x, SusChunks.top(x, z) + 0.06f, z});
                }
            }
            for (j = 0; j < 4; ++j) {
                for (i2 = 0; i2 < 4; ++i2) {
                    int o = base + j * 5 + i2;
                    q.add(new int[]{o, o + 1, o + 6, o + 5});
                }
            }
        }
        a.verts = new float[v.size() * 3];
        a.colors = new int[v.size()];
        for (i = 0; i < v.size(); ++i) {
            System.arraycopy(v.get(i), 0, a.verts, i * 3, 3);
        }
        a.quads = new int[q.size() * 4];
        for (i = 0; i < q.size(); ++i) {
            System.arraycopy(q.get(i), 0, a.quads, i * 4, 4);
        }
        a.quadCount = q.size();
        ArrayList<float[]> seg = new ArrayList<float[]>();
        LongIterator c = a.chunks.iterator();
        while (c.hasNext()) {
            int[][] sides;
            long c2 = (Long)c.next();
            int cx = class_1923.method_8325((long)c2);
            int cz = class_1923.method_8332((long)c2);
            for (int[] d : sides = new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
                if (a.chunks.contains(class_1923.method_8331((int)(cx + d[0]), (int)(cz + d[1])))) continue;
                for (int k = 0; k < 16; k += 2) {
                    int x2;
                    int x1;
                    int z1;
                    int z2;
                    if (d[1] != 0) {
                        z1 = z2 = cz * 16 + (d[1] > 0 ? 16 : 0);
                        x1 = cx * 16 + k;
                        x2 = x1 + 2;
                    } else {
                        x1 = x2 = cx * 16 + (d[0] > 0 ? 16 : 0);
                        z1 = cz * 16 + k;
                        z2 = z1 + 2;
                    }
                    seg.add(new float[]{x1, SusChunks.top(x1, z1) + 0.12f, z1, x2, SusChunks.top(x2, z2) + 0.12f, z2});
                }
            }
        }
        a.edges = new float[seg.size() * 6];
        a.edgeAlpha = new float[seg.size()];
        for (int i3 = 0; i3 < seg.size(); ++i3) {
            System.arraycopy(seg.get(i3), 0, a.edges, i3 * 6, 6);
            a.edgeAlpha[i3] = 1.0f;
        }
        a.edgeCount = seg.size();
    }

    private static float top(int x, int z) {
        return SusChunks.mc.field_1687.method_8624(class_2902.class_2903.field_13203, x, z);
    }

    @Override
    public void onRender(Render3D r) {
        if (SusChunks.mc.field_1724 == null) {
            return;
        }
        int rgb = this.color.get().packed() & 0xFFFFFF;
        float t = (float)(System.currentTimeMillis() % 100000L) / 1000.0f;
        float breathe = 0.85f + 0.15f * (float)Math.sin((double)t * 1.6);
        for (Long2ObjectMap.Entry e : this.flags.long2ObjectEntrySet()) {
            int cx = class_1923.method_8325((long)e.getLongKey());
            int cz = class_1923.method_8332((long)e.getLongKey());
            float al = ((Flag)e.getValue()).shown;
            ChunkMarker.draw(r, cx, cz, this.markerY.get().intValue(), rgb, (float)this.fill.get().intValue() / 100.0f * al * breathe, (float)this.edge.get().intValue() / 100.0f * al);
        }
        if (this.showGeodes.get().booleanValue()) {
            for (Read rd : this.reads.values()) {
                SeedGeodes.Geode g = rd.geode();
                GeodeClock.Measure m = rd.m();
                int c = !m.known() ? 10128560 : (m.low() >= this.needed() ? rgb : 11824383);
                double gg = Math.max(1.0, SusChunks.mc.field_1724.method_33571().method_1022(new class_243((double)g.x(), (double)g.y(), (double)g.z())) / 24.0);
                Glow.sprite(r, 0, (double)g.x() + 0.5, (double)g.y() + 0.5, (double)g.z() + 0.5, 3.0 * gg, 0.0, Glow.argb(c, 0.5f), true);
                Glow.sprite(r, 5, (double)g.x() + 0.5, (double)g.y() + 0.5, (double)g.z() + 0.5, 1.6 * gg, (double)t * 0.4, Glow.argb(0xFFFFFF, 0.8f), true);
            }
        }
    }

    public static void renderHud(class_332 c) {
        SusChunks m = instance;
        if (m == null || !m.isActive() || !m.labels.get().booleanValue() || SusChunks.mc.field_1724 == null || SusChunks.mc.field_1690.field_1842) {
            return;
        }
        float sw = c.method_51421();
        float sh = c.method_51443();
        class_243 eye = SusChunks.mc.field_1724.method_33571();
        int rgb = m.color.get().packed() & 0xFFFFFF;
        ArrayList<float[]> taken = new ArrayList<float[]>();
        for (Long2ObjectMap.Entry e : m.flags.long2ObjectEntrySet()) {
            Flag f = (Flag)e.getValue();
            if (!f.tagged) continue;
            double x = class_1923.method_8325((long)e.getLongKey()) * 16 + 8;
            double z = class_1923.method_8332((long)e.getLongKey()) * 16 + 8;
            double y = (double)m.markerY.get().intValue() + 3.0;
            long ago = (System.currentTimeMillis() - f.time) / 60000L;
            SusChunks.tag(c, sw, sh, new class_243(x, y, z), f.name, Math.round(eye.method_1022(new class_243(x, y, z))) + " m \u00b7 " + f.sub + (String)(ago > 0L ? " \u00b7 " + ago + " min ago" : ""), rgb, f.shown, taken);
        }
        if (m.showGeodes.get().booleanValue()) {
            for (Read rd : m.reads.values()) {
                SeedGeodes.Geode g = rd.geode();
                GeodeClock.Measure ms = rd.m();
                if (eye.method_1028((double)g.x(), (double)g.y(), (double)g.z()) > 14400.0) continue;
                String pct = Math.round(ms.grownShare() * 100.0) + "% grown";
                if (ms.seen() == 0) {
                    String under = "Geode \u00b7 under the fake layer";
                    SusChunks.tag(c, sw, sh, new class_243((double)g.x() + 0.5, (double)g.y() + 2.0, (double)g.z() + 0.5), under, "go below Y 16 near it to read it", 9208480, 0.75f, taken);
                    continue;
                }
                String name = !ms.known() ? "Geode \u00b7 " + pct + " \u00b7 only " + ms.seen() + " spots visible" : "Geode \u00b7 " + pct + " \u00b7 " + SusChunks.hours(ms.full() ? ms.low() : ms.hours(), ms.full());
                String sub = (ms.known() && !ms.full() ? String.format(Locale.ROOT, "%.1f\u2013%.1f h \u00b7 ", ms.low(), ms.high()) : "") + ms.seen() + " spots seen" + (String)(ms.grew() > 0 ? " \u00b7 " + ms.grew() + " grew" : "") + (String)(ms.mined() > 0 ? " \u00b7 " + ms.mined() + " picked" : "");
                SusChunks.tag(c, sw, sh, new class_243((double)g.x() + 0.5, (double)g.y() + 2.0, (double)g.z() + 0.5), name, sub, 11824383, 0.9f, taken);
            }
        }
    }

    private static void tag(class_332 c, float sw, float sh, class_243 at, String name, String sub, int rgb, float al, List<float[]> taken) {
        float[] p = WorldLabel.project(mc, at, sw, sh);
        if (p == null || al < 0.05f) {
            return;
        }
        float nameW = CrispText.width(name, "inter-bold.ttf", 6.2f, 0.0f);
        float subW = CrispText.width(sub, "inter-regular.ttf", 5.4f, 0.0f);
        float w = nameW + subW + 26.0f;
        float h = 14.0f;
        float x0 = p[0] - w / 2.0f;
        float y0 = p[1] - h / 2.0f;
        for (float[] q : taken) {
            if (!(x0 < q[0] + q[2] + 3.0f) || !(q[0] < x0 + w + 3.0f) || !(y0 < q[1] + q[3] + 2.0f) || !(q[1] < y0 + h + 2.0f)) continue;
            return;
        }
        taken.add(new float[]{x0, y0, w, h});
        Smooth.rect(c, Math.round(x0), Math.round(y0), Math.round(w), Math.round(h), 7, Math.round(al * 185.0f) << 24 | 0x101218);
        Smooth.outline(c, Math.round(x0), Math.round(y0), Math.round(w), Math.round(h), 7, Math.round(al * 130.0f) << 24 | rgb);
        Smooth.softDot(c, x0 + 8.0f, y0 + h / 2.0f, 4.5f, Math.round(al * 110.0f) << 24 | rgb);
        Smooth.softDot(c, x0 + 8.0f, y0 + h / 2.0f, 2.0f, Math.round(al * 255.0f) << 24 | rgb);
        CrispText.draw(c, name, "inter-bold.ttf", x0 + 14.0f, y0 + 9.4f, 6.2f, 0.0f, Math.round(al * 255.0f) << 24 | 0xF5F6FA);
        CrispText.draw(c, sub, "inter-regular.ttf", x0 + 20.0f + nameW, y0 + 9.2f, 5.4f, 0.0f, Math.round(al * 160.0f) << 24 | 0xFFFFFF);
    }

    @Override
    public String getInfoString() {
        if (!SeedWorld.ready()) {
            return "loading seed";
        }
        int read = 0;
        for (Read rd : this.reads.values()) {
            read += rd.m().known() ? 1 : 0;
        }
        String geodes = read + "/" + this.total + " geodes read" + (String)(this.working > 0 ? ", working out " + this.working : "");
        return this.flags.isEmpty() ? geodes : this.flags.size() + " sus \u00b7 " + geodes;
    }

    public String report() {
        StringBuilder b = new StringBuilder();
        for (Read rd : this.reads.values()) {
            GeodeClock.Measure m = rd.m();
            b.append(String.format(Locale.ROOT, " [geode %d %d %d seen %d useful %d full %d grew %d empty %d mined %d confirmed %d wrong %d hours %.2f (%.2f-%.2f)]", rd.geode().x(), rd.geode().y(), rd.geode().z(), m.seen(), m.useful(), m.grownSpots(), m.grew(), m.empty(), m.mined(), m.confirmed(), m.wrong(), m.hours(), m.low(), m.high()));
        }
        for (Area a : this.areas) {
            StringBuilder cs = new StringBuilder();
            LongIterator longIterator = a.chunks.iterator();
            while (longIterator.hasNext()) {
                long c = (Long)longIterator.next();
                cs.append(' ').append(class_1923.method_8325((long)c)).append(',').append(class_1923.method_8332((long)c));
            }
            b.append(String.format(Locale.ROOT, " {AREA %.0f %.0f chunks %d hours %.1f%s geodes %d:%s}", a.cx, a.cz, a.chunks.size(), a.hours, a.atLeast ? "+" : "", a.geodes, cs));
        }
        return b.toString();
    }

    static final class Flag {
        String name;
        String sub;
        boolean tagged;
        long time;
        float shown;

        Flag() {
        }
    }

    record Read(SeedGeodes.Geode geode, GeodeClock.Measure m, long time, Long2ObjectOpenHashMap<GeodeClock.Measure> chunks) {
    }

    static final class Area {
        LongOpenHashSet chunks = new LongOpenHashSet();
        double hours;
        boolean atLeast;
        int geodes;
        int mined;
        double cx;
        double cz;
        float shown;
        float[] verts = new float[0];
        int[] quads = new int[0];
        int[] colors = new int[0];
        int quadCount;
        float[] edges = new float[0];
        float[] edgeAlpha = new float[0];
        int edgeCount;
        int builtFor = -1;
        String lights;

        Area() {
        }
    }

    record Obs(int cx, int cz, GeodeClock.Measure m, Read from) {
    }
}

