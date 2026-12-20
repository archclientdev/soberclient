/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1542
 *  net.minecraft.class_1799
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_4184
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 *  net.minecraft.class_7532
 *  net.minecraft.class_8685
 *  net.minecraft.class_9779
 *  org.joml.Matrix3x2fStack
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Dusk;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.WeakHashMap;
import net.minecraft.class_11719;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3959;
import net.minecraft.class_4184;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_7532;
import net.minecraft.class_8685;
import net.minecraft.class_9779;
import org.joml.Matrix3x2fStack;

public final class Plates
extends Module {
    static final Plates instance = new Plates();
    final Map<String, Setting<?>> opts = new LinkedHashMap();
    boolean loading;
    static final Map<class_1297, Sight> sight = new WeakHashMap<class_1297, Sight>();

    private Plates() {
        super("Custom Name Tags", "Style names, health and nearby item labels.", Category.VISUALS);
        this.put("style", new EnumSetting<Style>("Style", "Frosted glass, a solid pill or only the name", Style.Glass));
        this.put("faces", new BoolSetting("Faces", "Their face next to the name (mobs get an icon)", true));
        this.put("health", new EnumSetting<Health>("Health", "A line along the tag, or hearts as a number", Health.Bar));
        this.put("below_name", new BoolSetting("Below name", "The line a server shows under names, like a score", true));
        this.put("own", new BoolSetting("Your own tag", "See your own tag in third person", true));
        this.put("mobs", new BoolSetting("Named mobs", "Pets and every other mob with a name", true));
        this.put("items", new EnumSetting<Items>("Dropped items", "Name and amount above items on the ground", Items.Nearby));
        this.put("item_range", new IntSetting("Item range", "How far away loaded item tags show, including through walls", 12, 4, 128));
        this.put("piles", new BoolSetting("Group piles", "Items lying together share one card", true));
        this.put("size", new IntSetting("Size (%)", "", 100, 50, 200));
        this.put("shrink", new IntSetting("Shrink with distance (%)", "At 0% every tag keeps the same size", 60, 0, 100));
        this.put("opacity", new IntSetting("Background opacity (%)", "", 80, 0, 100));
        this.put("font", new EnumSetting<Font>("Font", "Sober or Minecraft lettering", Font.Sober));
        this.put("team_colours", new BoolSetting("Team colours", "Names in the colours the server gives them", true));
        this.put("walls", new EnumSetting<Walls>("Through walls", "Players, mobs and dropped items behind blocks; sneaking tags stay hidden", Walls.Dim));
        this.put("entity_range", new IntSetting("Player & mob range", "Maximum distance for player and mob tags", 128, 4, 512));
        this.opts.get("opacity").visible(() -> this.val("style") != Style.Minimal);
        for (String string : List.of("item_range", "piles")) {
            this.opts.get(string).visible(() -> this.val("items") != Items.Off);
        }
    }

    <T> void put(String string, Setting<T> setting) {
        this.opts.put(string, setting);
        this.add(setting);
        setting.onChanged(object -> {
            if (!this.loading) {
                Dusk.save();
            }
        });
    }

    Object val(String string) {
        return this.opts.get(string).get();
    }

    int num(String string) {
        return (Integer)this.val(string);
    }

    boolean yes(String string) {
        return (Boolean)this.val(string);
    }

    public static void add(ModuleManager moduleManager, int n, Enum<?>[] enumArray) {
        instance.setEnabledSilently(Dusk.enabled[4]);
        moduleManager.add(instance);
    }

    public static void load(Properties properties) {
        Plates plates = instance;
        plates.loading = true;
        try {
            plates.opts.forEach((string, setting) -> {
                String string2 = properties.getProperty("nametag." + string);
                setting.reset();
                if (string2 != null) {
                    try {
                        setting.load(JsonParser.parseString((String)string2));
                    }
                    catch (RuntimeException runtimeException) {
                        // empty catch block
                    }
                }
            });
        }
        finally {
            plates.loading = false;
        }
    }

    public static void save(Properties properties) {
        Plates.instance.opts.forEach((string, setting) -> properties.setProperty("nametag." + string, setting.save().toString()));
    }

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public void onEnable() {
        Dusk.enabled[4] = true;
        Dusk.save();
    }

    @Override
    public void onDisable() {
        Dusk.enabled[4] = false;
        Dusk.save();
        sight.clear();
    }

    public static boolean active() {
        return instance.isActive();
    }

    public static boolean handles(class_1297 class_12972) {
        if (!Plates.active() || !class_12972.method_5805() || class_12972.method_5767()) {
            return false;
        }
        if (class_12972 instanceof class_742) {
            return true;
        }
        if (class_12972 instanceof class_1542) {
            return instance.val("items") != Items.Off;
        }
        return class_12972 instanceof class_1309 && instance.yes("mobs") && class_12972.method_5797() != null;
    }

    public static void render(class_332 class_3322, class_9779 class_97792) {
        class_310 class_3102 = class_310.method_1551();
        if (!Plates.active() || class_3102.field_1724 == null || class_3102.field_1687 == null || class_3102.field_1690.field_1842) {
            return;
        }
        instance.frame(class_3322, class_97792.method_60637(false), class_3102);
    }

    void frame(class_332 class_3322, float f, class_310 class_3102) {
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        class_243 class_2432 = class_41842.method_71156();
        int n = class_3322.method_51421();
        int n2 = class_3322.method_51443();
        long l = System.nanoTime();
        ArrayList<Object> arrayList = new ArrayList<Object>();
        int n3 = 16;
        int n4 = 0;
        for (Object object : class_3102.field_1687.method_18112()) {
            Object object2;
            float f2;
            if (!Plates.handles((class_1297)object)) continue;
            boolean bl = object == class_3102.field_1724;
            boolean bl2 = object instanceof class_1542;
            if (bl && (!this.yes("own") || class_3102.field_1690.method_31044().method_31034()) || bl2 && n4 >= 96) continue;
            class_243 class_2433 = object.method_30950(f).method_1031(0.0, (double)object.method_17682() + (bl2 ? 0.1 : 0.25), 0.0);
            double d = class_2432.method_1022(class_2433);
            if (d > (double)this.num(bl2 ? "item_range" : "entity_range")) continue;
            class_243 class_2434 = class_3102.field_1773.method_70778(class_2433);
            double d2 = class_2434.method_10216();
            double d3 = class_2434.method_10214();
            double d4 = class_2434.method_10215();
            if (!(d4 >= -1.0) || !(d4 < 1.0) || !(Math.abs(d2) <= 1.0) || !(Math.abs(d3) <= 1.0) || bl2 && this.val("items") == Items.LookingAt && class_3102.field_1692 != object && Math.hypot(d2 * (double)n / (double)n2, d3) > 0.14) continue;
            float f3 = f2 = object.method_5715() ? 0.65f : 1.0f;
            if (!bl && (this.val("walls") != Walls.Show || object.method_5715())) {
                object2 = sight.get(object);
                if ((object2 == null || l - ((Sight)object2).time > 90000000L) && n3 > 0) {
                    --n3;
                    class_3959 class_39592 = new class_3959(class_2432, class_2433, class_3959.class_3960.field_23142, class_3959.class_242.field_1348, (class_1297)class_3102.field_1724);
                    object2 = new Sight(l, class_3102.field_1687.method_17742(class_39592).method_17783() == class_239.class_240.field_1333);
                    sight.put((class_1297)object, (Sight)object2);
                }
                if (object2 == null || !((Sight)object2).clear) {
                    if (this.val("walls") == Walls.Hide || object.method_5715()) continue;
                    f2 = 0.4f;
                }
            }
            if (bl2) {
                ++n4;
                if (this.yes("piles")) {
                    object2 = null;
                    for (Card card2 : arrayList) {
                        if (card2.pile.isEmpty() || !(card2.pos.method_1025(class_2433) < 1.6) || card2.alpha != f2) continue;
                        object2 = card2;
                        break;
                    }
                    if (object2 != null) {
                        ((Card)object2).append((class_1542)object);
                        continue;
                    }
                }
            }
            object2 = new Card((class_1297)object, class_2433, d, (float)((1.0 + d2) * (double)n / 2.0), (float)((1.0 - d3) * (double)n2 / 2.0), f2);
            if (bl2) {
                ((Card)object2).append((class_1542)object);
            }
            arrayList.add(object2);
        }
        arrayList.sort(Comparator.comparingDouble(card -> -card.dist));
        for (Object object : arrayList) {
            float f4 = (float)this.num("size") * 0.01f * (1.0f - (float)this.num("shrink") * 0.01f * (float)Math.min(1.0, ((Card)object).dist / 80.0));
            this.paint(class_3322, ((Card)object).entity, ((Card)object).name(), ((Card)object).x, ((Card)object).y, Math.max(0.32f, f4), ((Card)object).alpha, false);
        }
    }

    public static void preview(class_332 class_3322, int n, int n2, int n3, int n4) {
        class_746 class_7462;
        class_310 class_3102 = class_310.method_1551();
        instance.paint(class_3322, (class_1297)class_7462, (class_7462 = class_3102.field_1724) == null ? "Sober" : class_7462.method_5477().getString(), (float)n + (float)n3 / 2.0f, (float)n2 + (float)n4 / 2.0f, Math.min((float)n4 / 34.0f, (float)instance.num("size") * 0.014f), 1.0f, true);
    }

    static void pill(class_332 class_3322, int n, int n2, int n3, int n4, int n5) {
        if (n5 >>> 24 == 0) {
            return;
        }
        class_3322.method_25294(n + 3, n2, n + n3 - 3, n2 + 1, n5);
        class_3322.method_25294(n + 1, n2 + 1, n + n3 - 1, n2 + 3, n5);
        class_3322.method_25294(n, n2 + 3, n + n3, n2 + n4 - 3, n5);
        class_3322.method_25294(n + 1, n2 + n4 - 3, n + n3 - 1, n2 + n4 - 1, n5);
        class_3322.method_25294(n + 3, n2 + n4 - 1, n + n3 - 3, n2 + n4, n5);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void paint(class_332 class_3322, class_1297 class_12972, String object, float f, float f2, float f3, float f4, boolean bl) {
        String string;
        class_2561 class_25612;
        Object object2;
        boolean bl2;
        float f5;
        float f6;
        boolean bl3;
        class_327 class_3272 = class_310.method_1551().field_1772;
        boolean bl4 = class_12972 instanceof class_1309 || bl;
        boolean bl5 = bl3 = this.yes("faces") && bl4;
        if (class_12972 instanceof class_1309) {
            class_1309 class_13092 = (class_1309)class_12972;
            v1 = class_13092.method_6032();
        } else {
            v1 = f6 = 20.0f;
        }
        if (class_12972 instanceof class_1309) {
            class_1309 class_13093 = (class_1309)class_12972;
            f5 = class_13093.method_6063();
        } else {
            f5 = 20.0f;
        }
        float f7 = f5;
        boolean bl6 = bl4 && this.val("health") == Health.Bar;
        boolean bl7 = bl2 = this.val("style") == Style.Glass;
        if (this.yes("below_name") && class_12972 instanceof class_742) {
            object2 = (class_742)class_12972;
            class_25612 = object2.method_74193();
        } else {
            class_25612 = null;
        }
        class_2561 class_25613 = class_25612;
        object2 = class_25613 == null ? "" : class_25613.getString();
        String string2 = string = bl4 && this.val("health") == Health.Hearts ? "  " + (float)Math.round(f6 * 5.0f) / 10.0f + " \u2665" : "";
        if (((String)object).length() > 82) {
            object = ((String)object).substring(0, 79) + "...";
        }
        class_5250 class_52502 = class_2561.method_43470((String)object);
        if (this.val("font") == Font.Sober) {
            class_52502.method_10862(class_2583.field_24360.method_27704((class_11719)new class_11719.class_11721(class_2960.method_60655((String)"sober", (String)"inter_bold"))));
        }
        int n = class_3272.method_27525((class_5348)class_52502);
        int n2 = Math.max(n + class_3272.method_1727(string) + (bl3 ? 13 : 0), class_3272.method_1727((String)object2)) + 12;
        int n3 = 16 + (bl6 ? 3 : 0) + (((String)object2).isEmpty() ? 0 : 10);
        int n4 = (int)(255.0f * f4) << 24;
        f3 = Math.min(f3, ((float)class_3322.method_51421() - 6.0f) / (float)n2);
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        try {
            int n5;
            matrix3x2fStack.translate(f, f2).scale(f3, f3).translate((float)(-n2) / 2.0f, bl ? (float)(-n3) / 2.0f : (float)(-n3));
            if (this.val("style") != Style.Minimal) {
                n5 = Math.round(f4 * (float)this.num("opacity") * 2.55f);
                Plates.pill(class_3322, 0, 0, n2, n3, n5 << 24 | (bl2 ? 2700619 : 1053210));
                if (bl2) {
                    class_3322.method_25294(3, 0, n2 - 3, 1, n5 / 2 << 24 | 0xD9ECFF);
                }
            }
            if (bl3) {
                if (class_12972 instanceof class_742) {
                    class_742 class_7422 = (class_742)class_12972;
                    class_7532.method_44443((class_332)class_3322, (class_8685)class_7422.method_52814(), (int)5, (int)3, (int)10, (int)(n4 | 0xFFFFFF));
                } else {
                    class_3322.method_51433(class_3272, "\u25c6", 5, 4, n4 | 0x71D9FF, false);
                }
            }
            n5 = bl3 ? 18 : 6;
            int n6 = this.yes("team_colours") && class_12972 != null && class_12972.method_5781() != null ? class_12972.method_22861() : 0xFFFFFF;
            class_3322.method_51439(class_3272, (class_2561)class_52502, n5, 4, n4 | n6 & 0xFFFFFF, true);
            if (!string.isEmpty()) {
                class_3322.method_51433(class_3272, string, n5 + n, 4, n4 | 0xFF7185, true);
            }
            if (!((String)object2).isEmpty()) {
                class_3322.method_51433(class_3272, (String)object2, (n2 - class_3272.method_1727((String)object2)) / 2, 14, n4 | 0xDCE9FF, true);
            }
            if (bl6) {
                class_3322.method_25294(5, n3 - 4, n2 - 5, n3 - 2, n4 | 0x343B47);
                int n7 = 5 + Math.round((float)(n2 - 10) * Math.clamp(f6 / Math.max(1.0f, f7), 0.0f, 1.0f));
                if (n7 > 5) {
                    class_3322.method_25294(5, n3 - 4, n7, n3 - 2, n4 | ((double)f6 < (double)f7 * 0.3 ? 16732778 : 5368234));
                }
            }
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
    }

    static enum Style {
        Glass,
        Solid,
        Minimal;

    }

    static enum Health {
        Off,
        Bar,
        Hearts;

    }

    static enum Items {
        Off,
        LookingAt,
        Nearby;


        public String toString() {
            return this == LookingAt ? "Looking at" : this.name();
        }
    }

    static enum Font {
        Sober,
        Minecraft;

    }

    static enum Walls {
        Hide,
        Dim,
        Show;

    }

    record Sight(long time, boolean clear) {
    }

    static final class Card {
        class_1297 entity;
        class_243 pos;
        double dist;
        float x;
        float y;
        float alpha;
        final Map<String, Integer> pile = new LinkedHashMap<String, Integer>();

        Card(class_1297 class_12972, class_243 class_2432, double d, float f, float f2, float f3) {
            this.entity = class_12972;
            this.pos = class_2432;
            this.dist = d;
            this.x = f;
            this.y = f2;
            this.alpha = f3;
        }

        void append(class_1542 class_15422) {
            class_1799 class_17992 = class_15422.method_6983();
            this.pile.merge(class_17992.method_7964().getString(), class_17992.method_7947(), Integer::sum);
        }

        String name() {
            if (this.pile.isEmpty()) {
                return this.entity.method_5476().getString();
            }
            ArrayList<CallSite> arrayList = new ArrayList<CallSite>();
            int n = 0;
            for (Map.Entry<String, Integer> entry : this.pile.entrySet()) {
                if (arrayList.size() < 3) {
                    arrayList.add((CallSite)((Object)(entry.getKey() + " x" + String.valueOf(entry.getValue()))));
                    continue;
                }
                ++n;
            }
            return String.join((CharSequence)"  /  ", arrayList) + (String)(n > 0 ? "  +" + n : "");
        }
    }
}

