/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dusk;

import com.google.gson.JsonParser;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import dusk.Choreo;
import dusk.Dance;
import dusk.Dusk;
import dusk.Wave;
import dusk.feather.WingDesign;
import dusk.festive.HatDesign;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Wardrobe
extends Module {
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"Sober Cosmetics");
    static boolean loading;
    static final Wardrobe instance;
    public static final Wings WINGS;
    public static final Hat CHRISTMAS_HAT;
    static final Keys keys;
    final BoolSetting wings = new BoolSetting("Wings", "Animated wings on your back.", true);
    final EnumSetting<Design> design = new EnumSetting<Design>("Wing design", "Choose the shape of your wings.", Design.Seraph);
    final ColorSetting wingColour = new ColorSetting("Wing colour", "Tint your wings.", Color.fromPacked(-4222985));
    final IntSetting size = new IntSetting("Size (%)", "Wingspan.", 100, 50, 160);
    final IntSetting brightness = new IntSetting("Glow (%)", "Wing brightness in the dark.", 70, 0, 100);
    final EnumSetting<Rest> rest = new EnumSetting<Rest>("At rest", "How your wings rest.", Rest.Folded);
    final BoolSetting jump = new BoolSetting("Beat on jump", "Beat your wings twice when jumping.", true);
    final BoolSetting replace = new BoolSetting("Replace elytra", "Show wings in place of the elytra.", true);
    final BoolSetting hat = new BoolSetting("Christmas Hat", "Wear a festive hat.", true);
    final EnumSetting<Cap> cap = new EnumSetting<Cap>("Hat design", "Choose your festive hat.", Cap.Santa);
    final ColorSetting hatColour = new ColorSetting("Hat colour", "Tint Frost or Beanie.", Color.fromPacked(-4222985));
    final BoolSetting swing = new BoolSetting("Floppy", "Let the tip and pompom swing.", true);

    private Wardrobe() {
        super("Cosmetics", "Wear animated wings and festive hats on your player.", Category.VISUALS);
        this.group("Wings");
        this.add(this.wings);
        this.add(this.design);
        this.add(this.wingColour);
        this.add(this.size);
        this.add(this.brightness);
        this.add(this.rest);
        this.add(this.jump);
        this.add(this.replace);
        for (Setting<?> setting : this.getSettings()) {
            if (setting == this.wings) continue;
            setting.visible(this.wings::get);
        }
        this.group("Christmas");
        this.add(this.hat);
        this.add(this.cap.visible(this.hat::get));
        this.add(this.hatColour.visible(() -> (Boolean)this.hat.get() != false && Wardrobe.CHRISTMAS_HAT.selected().tinted));
        this.add(this.swing.visible(this.hat::get));
        for (Setting<?> setting : this.getSettings()) {
            setting.onChanged(object -> {
                if (!loading) {
                    Dusk.save();
                }
            });
        }
    }

    public static void key(long l, int n, int n2) {
        if (!keys.isActive() || n2 < 0 || n != 0 && n != 1) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.method_22683().method_4490() == l) {
            keys.play(n2, n);
        }
    }

    public static void register(ModuleManager moduleManager) {
        moduleManager.add(keys);
        moduleManager.add(instance);
        moduleManager.add(Dance.kick);
        moduleManager.add(Dance.bounce);
        moduleManager.add(Dance.wave);
        moduleManager.add(Dance.slide);
        Choreo.register(moduleManager);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void load(Properties properties) {
        loading = true;
        try {
            for (Module module : List.of(keys, instance)) {
                String string = "extras." + module.name + ".";
                module.setEnabledSilently(Boolean.parseBoolean(properties.getProperty(string + "enabled", "false")));
                for (Setting<?> setting : module.getSettings()) {
                    setting.reset();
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

    public static void save(Properties properties) {
        for (Module module : List.of(keys, instance)) {
            String string = "extras." + module.name + ".";
            properties.setProperty(string + "enabled", "" + module.isActive());
            for (Setting<?> setting : module.getSettings()) {
                properties.setProperty(string + setting.name, setting.save().toString());
            }
        }
    }

    public static class_2960 id(String string) {
        return class_2960.method_60655((String)"sober", (String)string);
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
        Dusk.save();
    }

    static {
        instance = new Wardrobe();
        WINGS = new Wings();
        CHRISTMAS_HAT = new Hat();
        keys = new Keys();
    }

    static enum Design {
        Seraph,
        Raven,
        Phoenix,
        Dragon,
        Butterfly;

    }

    static enum Rest {
        Folded,
        Unfolded;

    }

    static enum Cap {
        Santa,
        Elf,
        Frost,
        Reindeer,
        Beanie;

    }

    public static class Keys
    extends Module
    implements Presets {
        final EnumSetting<Voice> style = new EnumSetting<Voice>("Sound style", "Keyboard sound.", Voice.Creamy);
        final IntSetting volume = new IntSetting("Keyboard volume (%)", "Key press volume.", 70, 0, 100);
        final IntSetting release = new IntSetting("Release volume (%)", "Relative to the press.", 85, 0, 100);
        final IntSetting pitch = new IntSetting("Pitch (%)", "Lower or brighten the sound.", 100, 88, 112);
        final IntSetting variation = new IntSetting("Variation (%)", "Small changes in pitch.", 2, 0, 8);
        static final String[] names = new String[]{"Creamy", "Clacky", "Thocky", "Honey Cream"};
        static final String[] files = new String[]{"creamy", "clacky", "thocky", "honey_creamy"};

        Keys() {
            super("Creamy Keys", "Keyboard press and release sounds.", Category.VISUALS);
            this.add(this.style.visible(() -> false));
            this.add(this.volume);
            this.add(this.release);
            this.add(this.pitch);
            this.add(this.variation);
            for (Setting<?> setting : this.getSettings()) {
                setting.onChanged(object -> {
                    if (!loading) {
                        Dusk.save();
                    }
                });
            }
        }

        @Override
        public int presetCount() {
            return 4;
        }

        @Override
        public String presetName(int n) {
            return names[n];
        }

        @Override
        public int presetColor(int n) {
            return (new int[]{-5164, -7744769, -4873473, -16560})[n];
        }

        @Override
        public boolean presetActive(int n) {
            return ((Voice)((Object)this.style.get())).ordinal() == n;
        }

        @Override
        public String presetDescription() {
            return "Select a sound to hear a sample.";
        }

        @Override
        public void selectPreset(int n) {
            if (n >= 0 && n < 4) {
                this.style.set(Voice.values()[n]);
                this.play(65, 1);
            }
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
            Dusk.save();
        }

        String sound(int n, int n2, int n3) {
            int n4 = n == 32 ? 13 : (n == 257 || n == 335 ? 14 : n3);
            return "creamy_keys/" + files[((Voice)((Object)this.style.get())).ordinal()] + (n2 == 1 ? "/press_" : "/release_") + (n4 < 10 ? "0" : "") + n4;
        }

        void play(int n, int n2) {
            class_310 class_3102 = class_310.method_1551();
            if (class_3102 == null || !class_3102.method_1569()) {
                return;
            }
            ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
            float f = (float)((Integer)this.volume.get()).intValue() * 0.01f * (n2 == 1 ? 1.0f : (float)((Integer)this.release.get()).intValue() * 0.01f);
            if (f <= 0.0f) {
                return;
            }
            float f2 = ((float)((Integer)this.pitch.get()).intValue() + (threadLocalRandom.nextFloat() * 2.0f - 1.0f) * (float)((Integer)this.variation.get()).intValue()) * 0.01f;
            class_3414 class_34142 = class_3414.method_47908((class_2960)class_2960.method_60655((String)"soberkeys", (String)this.sound(n, n2, threadLocalRandom.nextInt(1, 13))));
            class_3102.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)class_34142, (float)f2, (float)f));
        }

        static enum Voice {
            Creamy,
            Clacky,
            Thocky,
            HoneyCream;

        }
    }

    public static class Hat {
        public final Tint colour;
        public final Wave.Option floppy;

        public Hat() {
            this.colour = new Tint(Wardrobe.instance.hatColour);
            this.floppy = new Wave.Option(Wardrobe.instance.swing);
        }

        public boolean wearing() {
            return instance.isActive() && (Boolean)Wardrobe.instance.hat.get() != false;
        }

        public HatDesign selected() {
            return HatDesign.values()[((Cap)((Object)Wardrobe.instance.cap.get())).ordinal()];
        }
    }

    public static class Wings {
        public final Tint colour;
        public final Amount glow;
        public final Wave.Option elytra;

        public Wings() {
            this.colour = new Tint(Wardrobe.instance.wingColour);
            this.glow = new Amount(Wardrobe.instance.brightness);
            this.elytra = new Wave.Option(Wardrobe.instance.replace);
        }

        public boolean enabled() {
            return instance.isActive() && (Boolean)Wardrobe.instance.wings.get() != false;
        }

        public boolean restsOpen() {
            return Wardrobe.instance.rest.get() == Rest.Unfolded;
        }

        public boolean flapOnJump() {
            return (Boolean)Wardrobe.instance.jump.get();
        }

        public float size() {
            return (float)((Integer)Wardrobe.instance.size.get()).intValue() * 0.01f;
        }

        public WingDesign selected() {
            return WingDesign.values()[((Design)((Object)Wardrobe.instance.design.get())).ordinal()];
        }
    }

    public record Tint(ColorSetting s) {
        public Integer get() {
            return ((Color)this.s.get()).packed();
        }
    }

    public record Amount(IntSetting s) {
        public Object get() {
            return (double)((Integer)this.s.get()).intValue() / 100.0;
        }
    }
}

