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
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Dusk;
import dusk.wave.Shockwaves;
import java.util.Properties;
import net.minecraft.class_2960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Wave
extends Module {
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober Shockwave");
    public static final Wave SHOCKWAVE = new Wave();
    public final Choice palette;
    public final Tint color;
    public final Amount strength;
    public final Amount size;
    public final Amount glow;
    public final Option steps;
    public final Option blasts;
    public final Option others;
    boolean loading;

    private Wave() {
        super("Shockwave", "Send a ripple of light across the ground when you land.", Category.VISUALS);
        this.group("Look");
        EnumSetting<Look> enumSetting = new EnumSetting<Look>("Palette", "Choose the wave colours.", Look.Accent);
        this.add(enumSetting);
        this.palette = new Choice(enumSetting);
        ColorSetting colorSetting = new ColorSetting("Colour", "Base colour for custom waves.", new Color(98, 173, 255, 255));
        colorSetting.visible(() -> enumSetting.get() == Look.Custom);
        this.add(colorSetting);
        this.color = new Tint(colorSetting);
        this.strength = this.amount("Strength (%)", "How deep the blocks sink.", 100, 40, 200);
        this.size = this.amount("Size (%)", "How far the wave spreads.", 100, 50, 200);
        this.glow = this.amount("Glow (%)", "Light between the blocks.", 70, 0, 100);
        this.group("Triggers");
        this.steps = this.option("Footsteps", "Add a smaller wave with each step.", true);
        this.blasts = this.option("Explosions", "Send waves from nearby explosions.", true);
        this.others = this.option("Other players", "Include other players' landings and steps.", false);
        for (Setting<?> setting : this.getSettings()) {
            setting.onChanged(object -> {
                if (!this.loading) {
                    Dusk.save();
                }
            });
        }
    }

    private Amount amount(String string, String string2, int n, int n2, int n3) {
        IntSetting intSetting = new IntSetting(string, string2, n, n2, n3);
        this.add(intSetting);
        return new Amount(intSetting);
    }

    private Option option(String string, String string2, boolean bl) {
        BoolSetting boolSetting = new BoolSetting(string, string2, bl);
        this.add(boolSetting);
        return new Option(boolSetting);
    }

    public static void register(ModuleManager moduleManager) {
        moduleManager.add(SHOCKWAVE);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void load(Properties properties) {
        Wave wave = SHOCKWAVE;
        wave.loading = true;
        try {
            wave.setEnabledSilently(Boolean.parseBoolean(properties.getProperty("wave.enabled", "false")));
            for (Setting<?> setting : wave.getSettings()) {
                setting.reset();
                String string = properties.getProperty("wave." + setting.name);
                if (string == null) continue;
                try {
                    setting.load(JsonParser.parseString((String)string));
                }
                catch (RuntimeException runtimeException) {}
            }
        }
        finally {
            wave.loading = false;
        }
    }

    public static void save(Properties properties) {
        Wave wave = SHOCKWAVE;
        properties.setProperty("wave.enabled", "" + wave.isActive());
        for (Setting<?> setting : wave.getSettings()) {
            properties.setProperty("wave." + setting.name, setting.save().toString());
        }
    }

    public static class_2960 id(String string) {
        return class_2960.method_60655((String)"sober", (String)string);
    }

    public boolean enabled() {
        return this.isActive();
    }

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public void onEnable() {
        Dusk.save();
    }

    @Override
    public void onDisable() {
        Shockwaves.clear();
        Dusk.save();
    }

    static enum Look {
        Accent,
        Sober,
        Dream,
        Custom;

    }

    public record Choice(EnumSetting<Look> s) {
        public Object get() {
            return ((Look)((Object)this.s.get())).name();
        }
    }

    public record Tint(ColorSetting s) {
        public int argb() {
            return ((Color)this.s.get()).packed();
        }
    }

    public record Amount(IntSetting s) {
        public float floatValue() {
            return (float)((Integer)this.s.get()).intValue() / 100.0f;
        }
    }

    public record Option(BoolSetting s) {
        public boolean enabled() {
            return (Boolean)this.s.get();
        }
    }

    public static final class Palette {
        public final int first;
        public final int second;
        public final int accent;

        public Palette(int n, int n2, int n3) {
            this.first = n;
            this.second = n2;
            this.accent = n3;
        }

        public int first() {
            return this.first;
        }

        public int second() {
            return this.second;
        }

        public int accent() {
            return this.accent;
        }

        public static Palette resolve(String string, int n) {
            return switch (string) {
                case "Sober" -> new Palette(9854207, 12607999, 16740054);
                case "Dream" -> new Palette(16758499, 12890367, 10404095);
                case "Custom" -> new Palette(n & 0xFFFFFF, Color.fromPacked(n).lerp(Color.WHITE, 0.35).packed() & 0xFFFFFF, Color.fromPacked(n).lerp(Color.WHITE, 0.7).packed() & 0xFFFFFF);
                default -> new Palette(13481727, 11306751, 15442687);
            };
        }
    }
}

