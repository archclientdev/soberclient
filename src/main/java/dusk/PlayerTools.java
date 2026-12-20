/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1041
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.AutoTool;
import dev.sober.modules.FastUse;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Dusk;
import java.util.Properties;
import net.minecraft.class_1041;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_640;
import net.minecraft.class_746;

public final class PlayerTools {
    static final Fire fire = new Fire();
    static final Roles roles = new Roles();
    static final AutoTool tool = new AutoTool();
    static final FastUse fast = new FastUse();
    static final Module[] items;
    static boolean loading;
    static final int[] keys;
    static final boolean[] down;
    static final boolean[] active;
    static boolean joined;

    static void register(ModuleManager moduleManager) {
        for (Module module : items) {
            moduleManager.add(module);
        }
    }

    public static float offset(float f) {
        return fire.isActive() ? f - (float)(100 - (Integer)PlayerTools.fire.height.get()) * 0.0038f : f;
    }

    public static class_2561 label(class_640 class_6402, class_2561 class_25612) {
        if (!roles.isActive() || class_25612 == null) {
            return class_25612;
        }
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (class_7462 == null || !class_6402.method_2966().id().equals(class_7462.method_5667())) {
            return class_25612;
        }
        Rank rank = (Rank)((Object)PlayerTools.roles.rank.get());
        int n = switch (rank.ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> 0xFF6565;
            case 0 -> 13012223;
            case 2 -> 0x55DFFF;
            case 3 -> 16750683;
            case 4 -> 5890209;
            case 5 -> 7710719;
        };
        return class_2561.method_43470((String)"").method_10852((class_2561)class_2561.method_43470((String)("[Preview \u00b7 " + String.valueOf((Object)rank) + "] ")).method_54663(n)).method_10852(class_25612);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void load(Properties properties) {
        loading = true;
        try {
            for (Module module : items) {
                String string = "player." + module.name + ".";
                try {
                    module.setKey(Integer.parseInt(properties.getProperty(string + "key", "-1")));
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
                for (Setting<?> setting : module.getSettings()) {
                    String string2 = properties.getProperty(string + setting.name);
                    if (string2 == null) continue;
                    try {
                        setting.load(JsonParser.parseString((String)string2));
                    }
                    catch (RuntimeException runtimeException) {}
                }
                module.setEnabledSilently(Boolean.parseBoolean(properties.getProperty(string + "enabled", "false")));
            }
        }
        finally {
            loading = false;
        }
    }

    static void save(Properties properties) {
        for (int i = 0; i < items.length; ++i) {
            Module module = items[i];
            String string = "player." + module.name + ".";
            properties.setProperty(string + "key", "" + module.getKey());
            properties.setProperty(string + "enabled", "" + module.isActive());
            for (Setting<?> setting : module.getSettings()) {
                properties.setProperty(string + setting.name, setting.save().toString());
            }
        }
    }

    public static void tick(class_310 class_3102) {
        if (class_3102.field_1724 == null || class_3102.field_1687 == null) {
            if (joined) {
                tool.onGameLeft();
            }
            joined = false;
            return;
        }
        joined = true;
        boolean bl = false;
        for (int i = 0; i < items.length; ++i) {
            boolean bl2;
            Module module = items[i];
            int n = module.getKey();
            boolean bl3 = bl2 = n >= 32 && n <= 348 && class_3675.method_15987((class_1041)class_3102.method_22683(), (int)n);
            if (keys[i] != n) {
                PlayerTools.keys[i] = n;
                bl = true;
            } else if (bl2 && !down[i] && class_3102.field_1755 == null && class_3102.method_1569()) {
                module.toggle();
            }
            PlayerTools.down[i] = bl2;
            if (active[i] == module.isActive()) continue;
            PlayerTools.active[i] = module.isActive();
            bl = true;
        }
        if (bl) {
            Dusk.save();
        }
        if (class_3102.field_1755 == null && class_3102.method_1569()) {
            if (tool.isActive()) {
                tool.onTick();
            }
            if (fast.isActive()) {
                fast.onTick();
            }
        }
    }

    static {
        for (Module module : items = new Module[]{tool, fast, fire, roles}) {
            for (Setting<?> setting : module.getSettings()) {
                setting.onChanged(object -> {
                    if (!loading) {
                        Dusk.save();
                    }
                });
            }
        }
        keys = new int[4];
        down = new boolean[4];
        active = new boolean[4];
    }

    public static final class Fire
    extends Module {
        final IntSetting height = new IntSetting("Fire height (%)", "Height of the first-person flames. 100 is vanilla.", 30, 0, 100);

        Fire() {
            super("Low Fire", "Lower the fire overlay without changing fire in the world.", Category.VISUALS);
            this.add(this.height);
        }
    }

    public static final class Roles
    extends Module {
        final EnumSetting<Rank> rank = new EnumSetting<Rank>("Role", "Only your own Tab entry changes.", Rank.Developer);

        Roles() {
            super("Fake Roles", "Preview a local role beside your name in Tab.", Category.DONUT);
            this.add(this.rank);
        }
    }

    static enum Rank {
        Developer,
        Owner,
        Staff,
        Admin,
        Moderator,
        Helper;

    }
}

