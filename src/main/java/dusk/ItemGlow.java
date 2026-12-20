/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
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
import dusk.Wave;
import java.util.Locale;
import java.util.Properties;

public final class ItemGlow
extends Module {
    public static final ItemGlow RADIANCE = new ItemGlow();
    public final Choice style;
    public final Choice palette;
    public final Choice mobs;
    public final Wave.Tint color;
    public final Wave.Option hand;
    public final Wave.Option items;
    public final Wave.Option players;
    public final Wave.Option drops;
    public final Wave.Option sparkles;
    public final Wave.Option hits;
    public final Wave.Option health;
    public final Wave.Option rarity;
    public final Amount width;
    public final Amount glow;
    public final Amount fill;
    public final Amount speed;
    public final Amount range;
    boolean loading;

    private ItemGlow() {
        super("Item Glow", "Light up held items, hands, dropped items and creatures.", Category.VISUALS);
        this.group("Look");
        this.style = this.choose("Style", "Glow, rising aura or a clean outline.", Style.Glow);
        this.palette = this.choose("Palette", "Choose the light colours.", Wave.Look.Accent);
        ColorSetting colorSetting = new ColorSetting("Colour", "Base colour for custom glow.", new Color(98, 173, 255, 255));
        colorSetting.visible(() -> this.palette.get().equals("Custom"));
        this.add(colorSetting);
        this.color = new Wave.Tint(colorSetting);
        this.group("What glows");
        this.hand = this.option("Your hand", "Your first-person arm.", true);
        this.items = this.option("Held items", "Items in either hand.", true);
        this.players = this.option("Players", "Other players and your third-person model.", true);
        this.mobs = this.choose("Mobs", "All creatures, monsters only or none.", Mobs.All);
        this.drops = this.option("Dropped items", "Items lying on the ground.", true);
        this.group("Fine-tuning");
        this.width = this.amount("Line width", "Width of the edge in pixels.", 4, 1, 8, 2);
        this.glow = this.amount("Glow (%)", "Reach of the soft light.", 60, 5, 100, 100);
        this.glow.s().visible(() -> !this.style.get().equals("Outline"));
        this.fill = this.amount("Fill (%)", "Tint inside the outline.", 20, 0, 100, 100);
        this.speed = this.amount("Animation speed (%)", "Set to zero for still colours.", 100, 0, 300, 100);
        this.range = this.amount("Range", "Maximum distance in blocks.", 48, 8, 128, 1);
        this.group("Extras");
        this.sparkles = this.option("Sparkles", "Twinkling lights along the edge.", true);
        this.hits = this.option("Hit flash", "Flash and ripple when hit.", true);
        this.health = this.option("Health colours", "Warmer colours at lower health.", false);
        this.rarity = this.option("Rarity colours", "Colour rare items by rarity.", false);
        for (Setting<?> setting : this.getSettings()) {
            setting.onChanged(object -> {
                if (!this.loading) {
                    Dusk.save();
                }
            });
        }
    }

    private <T extends Enum<T>> Choice choose(String string, String string2, T t) {
        EnumSetting<T> enumSetting = new EnumSetting<T>(string, string2, t);
        this.add(enumSetting);
        return new Choice(enumSetting);
    }

    private Amount amount(String string, String string2, int n, int n2, int n3, final int n4) {
        IntSetting intSetting = new IntSetting(this, string, string2, n, n2, n3){

            @Override
            public String display() {
                return n4 == 2 ? String.format(Locale.ROOT, "%.1f px", Float.valueOf((float)((Integer)this.get()).intValue() / 2.0f)) : super.display();
            }
        };
        this.add(intSetting);
        return new Amount(intSetting, n4);
    }

    private Wave.Option option(String string, String string2, boolean bl) {
        BoolSetting boolSetting = new BoolSetting(string, string2, bl);
        this.add(boolSetting);
        return new Wave.Option(boolSetting);
    }

    public static void register(ModuleManager moduleManager) {
        moduleManager.add(RADIANCE);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void load(Properties properties) {
        ItemGlow itemGlow = RADIANCE;
        itemGlow.loading = true;
        try {
            itemGlow.setEnabledSilently(Boolean.parseBoolean(properties.getProperty("itemGlow.enabled", "false")));
            for (Setting<?> setting : itemGlow.getSettings()) {
                setting.reset();
                String string = properties.getProperty("itemGlow." + setting.name);
                if (string == null) continue;
                try {
                    setting.load(JsonParser.parseString((String)string));
                }
                catch (RuntimeException runtimeException) {}
            }
        }
        finally {
            itemGlow.loading = false;
        }
    }

    public static void save(Properties properties) {
        ItemGlow itemGlow = RADIANCE;
        properties.setProperty("itemGlow.enabled", "" + itemGlow.isActive());
        for (Setting<?> setting : itemGlow.getSettings()) {
            properties.setProperty("itemGlow." + setting.name, setting.save().toString());
        }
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
        Dusk.save();
    }

    public static enum Style {
        Glow,
        Aura,
        Outline;

    }

    public record Choice(EnumSetting<?> s) {
        public Object get() {
            return ((Enum)this.s.get()).name();
        }
    }

    public static enum Mobs {
        Off,
        Monsters,
        All;

    }

    public record Amount(IntSetting s, float unit) {
        public float floatValue() {
            return (float)((Integer)this.s.get()).intValue() / this.unit;
        }
    }
}

