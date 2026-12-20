/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.Freecam;
import dev.sober.modules.Freelook;
import dev.sober.setting.Setting;
import dusk.Dusk;
import java.util.Properties;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_3675;

public final class Cameras {
    static final Freelook look = new Freelook();
    static final Freecam fly = new Freecam();
    static final Module[] both = new Module[]{look, fly};
    static boolean loading;
    static final int[] previous;
    static final boolean[] down;

    public static Module lookup(ModuleManager moduleManager, Class<?> clazz) {
        return clazz == Freecam.class ? fly : look;
    }

    public static void exclusive(Module module) {
        if (module == fly) {
            look.onGameLeft();
        } else if (fly.isActive()) {
            fly.onGameLeft();
        }
    }

    static void register(ModuleManager moduleManager) {
        for (Module module : both) {
            moduleManager.add(module);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void load(Properties properties) {
        loading = true;
        try {
            for (Module module : both) {
                String string = "camera." + module.name + ".";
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
            }
        }
        finally {
            loading = false;
        }
    }

    static void save(Properties properties) {
        for (Module module : both) {
            String string = "camera." + module.name + ".";
            properties.setProperty(string + "key", "" + module.getKey());
            for (Setting<?> setting : module.getSettings()) {
                properties.setProperty(string + setting.name, setting.save().toString());
            }
        }
    }

    public static void tick(class_310 class_3102) {
        boolean bl = false;
        if (class_3102.field_1724 == null || class_3102.field_1687 == null) {
            if (fly.isActive()) {
                fly.onGameLeft();
            }
            if (look.isActive() || look.exiting()) {
                look.onGameLeft();
            }
            return;
        }
        for (int i = 0; i < 2; ++i) {
            boolean bl2;
            Module module = both[i];
            int n = module.getKey();
            boolean bl3 = bl2 = n >= 32 && n <= 348 && class_3675.method_15987((class_1041)class_3102.method_22683(), (int)n);
            if (previous[i] != n) {
                Cameras.previous[i] = n;
                bl = true;
            } else if (bl2 && !down[i] && class_3102.field_1755 == null && class_3102.method_1569()) {
                module.toggle();
            }
            Cameras.down[i] = bl2;
        }
        if (bl) {
            Dusk.save();
        }
    }

    static {
        previous = new int[]{-1, -1};
        down = new boolean[2];
        for (Module module : both) {
            for (Setting<?> setting : module.getSettings()) {
                setting.onChanged(object -> {
                    if (!loading) {
                        Dusk.save();
                    }
                });
            }
        }
    }
}

