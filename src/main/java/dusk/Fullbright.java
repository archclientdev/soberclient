/*
 * Decompiled with CFR 0.152.
 */
package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.setting.IntSetting;
import dusk.Dusk;
import java.util.Properties;

public final class Fullbright
extends Module {
    public static final Fullbright instance = new Fullbright();
    final IntSetting strength = new IntSetting("Brightness", "Minimum light level in dark areas.", 100, 0, 100);
    private boolean restoring;

    private Fullbright() {
        super("Fullbright", "Brighten dark areas without changing video settings.", Category.VISUALS);
        this.strength.onChanged(n -> {
            if (!this.restoring) {
                Dusk.save();
            }
        });
        this.add(this.strength);
    }

    static void load(Properties properties) {
        Fullbright fullbright = instance;
        fullbright.restoring = true;
        try {
            fullbright.setEnabledSilently(Boolean.parseBoolean(properties.getProperty("fullbright.enabled", "false")));
            fullbright.strength.set(Integer.parseInt(properties.getProperty("fullbright.strength", "100")));
        }
        catch (NumberFormatException numberFormatException) {
        }
        finally {
            fullbright.restoring = false;
        }
    }

    static void save(Properties properties) {
        properties.setProperty("fullbright.enabled", "" + instance.isActive());
        properties.setProperty("fullbright.strength", String.valueOf(Fullbright.instance.strength.get()));
    }

    public static void register(ModuleManager moduleManager) {
        moduleManager.add(instance);
    }

    public static float lift(float f) {
        return instance.isActive() ? Math.max(f, (float)((Integer)Fullbright.instance.strength.get()).intValue() / 100.0f) : f;
    }

    @Override
    public void onEnable() {
        Dusk.save();
    }

    @Override
    public void onDisable() {
        Dusk.save();
    }

    @Override
    public boolean bindable() {
        return false;
    }
}

