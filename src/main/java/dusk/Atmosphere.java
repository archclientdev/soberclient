/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_2960
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Dusk;
import dusk.Wave;
import dusk.cord.ClearView;
import java.util.Properties;
import net.minecraft.class_2960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Atmosphere
extends Module
implements Presets {
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober Atmosphere");
    public final Choice mode = new Choice(new EnumSetting<Type>("Precipitation", "Select a preset.", Type.Rain));
    public final Amount intensity;
    public final Amount wind;
    public final Amount size;
    public final Amount range;
    public final Amount coverage;
    public final Amount lightning;
    public final Amount volume;
    public final Wave.Option ground;
    public final Wave.Option reflections;
    public final Wave.Option storm;
    public final Wave.Option sound;
    static boolean loading;
    public static final Atmosphere WEATHER;

    public static class_2960 id(String string) {
        return class_2960.method_60655((String)"soberair", (String)string);
    }

    private Amount pct(String string, String string2, int n, int n2, int n3) {
        return new Amount((IntSetting)this.add(new IntSetting(string + " (%)", string2, n, n2, n3)), 0.01);
    }

    private Wave.Option flag(String string, String string2, boolean bl) {
        return new Wave.Option((BoolSetting)this.add(new BoolSetting(string, string2, bl)));
    }

    private Atmosphere() {
        super("Atmosphere", "Local rain or snowfall with wind and ground effects.", Category.VISUALS);
        this.add(this.mode.setting.visible(() -> false));
        this.group("Precipitation");
        this.intensity = this.pct("Intensity", "How much rain or snow falls.", 100, 10, 200);
        this.wind = this.pct("Wind", "Strength of passing gusts.", 45, 0, 200);
        this.size = this.pct("Particle size", "Size of drops and snowflakes.", 100, 50, 200);
        this.range = new Amount((IntSetting)this.add(new IntSetting("Range", "Distance in blocks.", 24, 8, 40)), 1.0);
        this.group("Surfaces");
        this.ground = this.flag("Ground effects", "Wet surfaces or snow cover.", true);
        this.coverage = this.pct("Coverage", "How much of the exposed ground is covered.", 85, 0, 100);
        this.coverage.setting.visible(this.ground::enabled);
        this.reflections = this.flag("Reflections", "Reflect scenery in the rain.", true);
        this.reflections.s().visible(() -> this.ground.enabled() && this.mode.is("Rain"));
        this.group("Storm");
        this.storm = this.flag("Thunderstorm", "Add lightning and distant thunder during rain.", false);
        this.storm.s().visible(() -> this.mode.is("Rain"));
        this.lightning = this.pct("Lightning", "Flash brightness. Set to zero to disable.", 65, 0, 100);
        this.lightning.setting.visible(() -> this.mode.is("Rain") && this.storm.enabled());
        this.group("Sound");
        this.sound = this.flag("Ambient sounds", "Rain, snow and wind.", true);
        this.volume = this.pct("Volume", "Also follows the Minecraft weather volume.", 65, 0, 100);
        this.volume.setting.visible(this.sound::enabled);
        for (Setting<?> setting : this.getSettings()) {
            setting.onChanged(object -> {
                if (!loading) {
                    Dusk.save();
                }
            });
        }
    }

    public boolean enabled() {
        return ClearView.weather(this.isActive(), this.mode.get());
    }

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public int presetCount() {
        return 2;
    }

    @Override
    public String presetName(int n) {
        return Type.values()[n].name();
    }

    @Override
    public int presetColor(int n) {
        return n == 0 ? -10444801 : -1639681;
    }

    @Override
    public boolean presetActive(int n) {
        return ((Type)((Object)this.mode.setting.get())).ordinal() == n;
    }

    @Override
    public String presetDescription() {
        return "Choose rain or snow.";
    }

    @Override
    public void selectPreset(int n) {
        if (n >= 0 && n < 2) {
            this.mode.setting.set(Type.values()[n]);
        }
    }

    @Override
    public void onEnable() {
        Dusk.save();
    }

    @Override
    public void onDisable() {
        Dusk.save();
    }

    static void register(ModuleManager moduleManager) {
        moduleManager.add(WEATHER);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void load(Properties properties) {
        loading = true;
        try {
            WEATHER.setEnabledSilently(Boolean.parseBoolean(properties.getProperty("air.enabled", "false")));
            for (Setting<?> setting : WEATHER.getSettings()) {
                String string = properties.getProperty("air." + setting.name);
                if (string == null) continue;
                try {
                    setting.load(JsonParser.parseString((String)string));
                }
                catch (RuntimeException runtimeException) {}
            }
        }
        finally {
            loading = false;
        }
    }

    static void save(Properties properties) {
        properties.setProperty("air.enabled", "" + WEATHER.enabled());
        for (Setting<?> setting : WEATHER.getSettings()) {
            properties.setProperty("air." + setting.name, setting.save().toString());
        }
    }

    static {
        WEATHER = new Atmosphere();
    }

    public record Amount(IntSetting setting, double factor) {
        public float floatValue() {
            return (float)((double)((Integer)this.setting.get()).intValue() * this.factor);
        }

        public Object get() {
            return (double)((Integer)this.setting.get()).intValue() * this.factor;
        }
    }

    public record Choice(EnumSetting<Type> setting) {
        public boolean is(String string) {
            return ((Type)((Object)this.setting.get())).name().equals(string);
        }

        public Object get() {
            return ((Type)((Object)this.setting.get())).name();
        }
    }

    public static enum Type {
        Rain,
        Snow;

    }
}

