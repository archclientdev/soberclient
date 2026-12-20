/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_2960
 */
package dusk;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.module.Presets;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dusk.Atmosphere;
import dusk.Cameras;
import dusk.Dusk$Sky;
import dusk.Dusk$Totem;
import dusk.Fullbright;
import dusk.GlintFilter;
import dusk.ItemGlow;
import dusk.Landing;
import dusk.LiveGlint;
import dusk.Panorama;
import dusk.Plates;
import dusk.PlayerTools;
import dusk.SkyMotion;
import dusk.Username;
import dusk.Wardrobe;
import dusk.Wave;
import dusk.gifts.PackLoot;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2960;

public final class Dusk {
    static final String[] titles = new String[]{"Custom Glint", "Custom Sky", "Custom Totems", "Custom Pearls", "Custom Name Tags", "Custom Skins", "Custom Weapons"};
    static final String[][] choices;
    public static final int[] colors;
    static final boolean[] enabled;
    static final int[] modes;
    static Path path;
    public static final String[] files;
    public static int speed;
    public static int strength;
    public static Finish finish;
    static final String[] info;

    public static void install(ModuleManager moduleManager, Path path) {
        Dusk.path = path;
        Properties properties = new Properties();
        if (Files.isRegularFile(Dusk.path, new LinkOption[0])) {
            try (InputStream inputStream = Files.newInputStream(Dusk.path, new OpenOption[0]);){
                properties.load(inputStream);
                Atmosphere.load(properties);
                Properties properties2 = properties;
                SkyMotion.load(properties2);
                Plates.load(properties2);
                PlayerTools.load(properties2);
                Cameras.load(properties2);
                Wardrobe.load(properties2);
                ItemGlow.load(properties2);
                Wave.load(properties2);
                Username.load(properties2);
                Landing.load(properties2);
                GlintFilter.load(properties2);
                speed = Math.clamp((long)Integer.parseInt(properties2.getProperty("glint.speed", "100")), 0, 200);
                strength = Math.clamp((long)Integer.parseInt(properties.getProperty("glint.strength", "100")), 0, 100);
                try {
                    finish = Finish.valueOf(properties.getProperty("glint.texture", "Galaxy"));
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    finish = Finish.Galaxy;
                }
                for (int i = 0; i < 7; ++i) {
                    Dusk.enabled[i] = Boolean.parseBoolean(properties.getProperty(titles[i]));
                    Dusk.modes[i] = Math.floorMod(Landing.decode(Integer.parseInt(properties.getProperty(titles[i] + ".style", "0")), i), i == 2 ? Dusk$Totem.values().length : Pearl.count(i));
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        Dusk.add((ModuleManager)moduleManager, (int)0, (Enum[])Glint.values());
        Dusk.add((ModuleManager)moduleManager, (int)1, (Enum[])Dusk$Sky.values());
        Dusk.add((ModuleManager)moduleManager, (int)2, (Enum[])Dusk$Totem.values());
        Dusk.add((ModuleManager)moduleManager, (int)3, (Enum[])Pearl.values());
        Plates.add(moduleManager, 4, Tags.values());
        Dusk.add((ModuleManager)moduleManager, (int)5, (Enum[])Skin.values());
        ModuleManager moduleManager2 = moduleManager;
        PlayerTools.register(moduleManager2);
        Cameras.register(moduleManager2);
        Wardrobe.register(moduleManager2);
        ItemGlow.register(moduleManager2);
        Wave.register(moduleManager2);
        Fullbright.register(moduleManager2);
        Atmosphere.register(moduleManager);
    }

    public static int mode(int n) {
        return enabled[n] ? modes[n] : -1;
    }

    static void save() {
        Properties properties = new Properties();
        Atmosphere.save(properties);
        for (int i = 0; i < 7; ++i) {
            properties.setProperty(titles[i], "" + enabled[i]);
            properties.setProperty(titles[i] + ".style", "" + Landing.encode(modes[i], i));
        }
        Properties properties2 = properties;
        SkyMotion.save(properties2);
        Plates.save(properties2);
        PlayerTools.save(properties2);
        Cameras.save(properties2);
        Wardrobe.save(properties2);
        ItemGlow.save(properties2);
        Wave.save(properties2);
        Username.save(properties2);
        Landing.save(properties2);
        GlintFilter.save(properties2);
        properties2.setProperty("glint.speed", "" + speed);
        properties.setProperty("glint.strength", "" + strength);
        properties.setProperty("glint.texture", finish.name());
        try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
            properties.store(outputStream, "Dusk Visuals");
        }
        catch (IOException iOException) {
            System.err.println(iOException);
        }
    }

    public static class_2960 item(class_2960 class_29602) {
        int n;
        if (class_29602 == null || !class_29602.method_12836().equals("minecraft")) {
            return class_29602;
        }
        String string = class_29602.method_12832();
        int n2 = string.equals("totem_of_undying") ? 2 : (string.equals("ender_pearl") ? 3 : (string.endsWith("_sword") ? -1 : (n = -1)));
        if (n < 0 || Dusk.mode(n) < 0) {
            return class_29602;
        }
        return class_2960.method_60655((String)"dusk", (String)("v" + n + "_" + Dusk.mode(n)));
    }

    public static String textureName() {
        return files[finish.ordinal()];
    }

    public static class_2960 glintTexture(class_2960 class_29602) {
        if (LiveGlint.mode(0) < 0 || LiveGlint.mode(0) == 2 || class_29602 == null || !class_29602.method_12836().equals("minecraft")) {
            return class_29602;
        }
        String string = class_29602.method_12832();
        if (!string.equals("textures/misc/enchanted_glint_item.png") && !string.equals("textures/misc/enchanted_glint_armor.png")) {
            return class_29602;
        }
        return class_2960.method_60655((String)"dusk", (String)("textures/glints/" + Dusk.textureName() + ".png"));
    }

    static <E extends Enum<E>> void add(ModuleManager moduleManager, int n, E[] EArray) {
        moduleManager.add(new Visual(n, EArray));
    }

    public static void register(ModuleManager moduleManager) {
        Dusk.install(moduleManager, FabricLoader.getInstance().getConfigDir().resolve("dusk-visuals.properties"));
    }

    static {
        String[][] stringArrayArray = new String[][]{{"All items", "Swords only", "No glint"}, {"", "", ""}, {"Moth", "Ember", "Mint", "Void Knight", "Prism Shadow", "Arctic Glow", "Amethyst", "Midnight", "Rainbow Eyes", "Dark Angel", "Rose", "Sunburst", "Gold Mask", "Cotton Candy", "Red Alert", "Glacier", "Crimson", "Silver Gilt", "Moonstone", "Batman", "Holiday", "Wire Cat", "Blue Orbit"}, {"Purple", "Amber", "Arctic"}, {"Lilac", "Coral", "Aqua"}, {"Nightfall", "Solar", "Glacier"}, {"Amethyst", "Sunfire", "Frost"}};
        stringArrayArray[2] = new String[]{"Rose Eclipse", "Frostbite", "Deep Sea", "Black Gold", "Dusk Rose", "Pink Lemonade", "Blue Ice", "Snow Ghost", "Ruby Glow", "Lavender", "Lilac Dawn", "Hot Pink", "Amethyst", "Garnet", "Purple", "Orchid", "Sky Blue", "Sapphire", "Copper", "Blush", "Ocean", "Emerald", "Aqua", "Magenta", "Peach", "Honey", "Ember", "Purple Haze", "Bubblegum", "Cotton Candy", "Glacier", "Rainbow Eyes", "Moonstone", "Sunburst", "Gold Mask", "Holiday", "Shadow Iris", "Dark Ruby"};
        stringArrayArray[1] = Panorama.labels();
        choices = stringArrayArray;
        colors = new int[]{-4679169, -26511, -9834788};
        enabled = new boolean[7];
        modes = new int[7];
        files = new String[]{"aqua", "borealis_xxvi", "copper", "fancy", "fire", "galaxy", "gamma", "golden", "ice", "jade", "mirror", "pink", "purple_default", "rainbow", "scarlet_crimson", "shockblue", "summer", "sunset"};
        speed = 100;
        strength = 100;
        finish = Finish.Galaxy;
        info = new String[]{"Choose which items show an enchantment shimmer.", "Choose a sky color or a panoramic scene.", "Choose a totem design.", "Choose an ender pearl design.", "Color player name tags.", "Change your own skin on this client.", "Choose a sword design."};
        Pearl.labels(choices);
    }

    public static enum Finish {
        Aqua,
        BorealisXXVI,
        Copper,
        Fancy,
        Fire,
        Galaxy,
        Gamma,
        Golden,
        Ice,
        Jade,
        Mirror,
        Pink,
        PurpleDefault,
        Rainbow,
        ScarletCrimson,
        Shockblue,
        Summer,
        Sunset;

    }

    public static enum Glint {
        AllItems,
        SwordsOnly,
        NoGlint;

    }

    public static enum Pearl {
        P03,
        P04,
        P09,
        P10,
        P12,
        P13,
        P18,
        P20,
        P23,
        P27,
        P33,
        P40,
        P42,
        P63,
        P75;


        public String toString() {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> "Onyx";
                case 1 -> "Mulberry";
                case 2 -> "Lilac";
                case 3 -> "Bronze";
                case 4 -> "Mauve";
                case 5 -> "Graphite";
                case 6 -> "Lavender";
                case 7 -> "Tide";
                case 8 -> "Gold";
                case 9 -> "Solar";
                case 10 -> "Disco";
                case 11 -> "Candy";
                case 12 -> "Slate";
                case 13 -> "Snow";
                case 14 -> "Eclipse";
            };
        }

        public static int count(int n) {
            return n == 3 ? Pearl.values().length : Panorama.count(n);
        }

        public static void labels(String[][] stringArray) {
            Pearl[] pearlArray = Pearl.values();
            String[] stringArray2 = new String[pearlArray.length];
            for (int i = 0; i < pearlArray.length; ++i) {
                stringArray2[i] = pearlArray[i].toString();
            }
            stringArray[3] = stringArray2;
        }
    }

    public static enum Tags {
        Lilac,
        Coral,
        Aqua;

    }

    public static enum Skin {
        Nightfall,
        Solar,
        Glacier;

    }

    public static enum Weapon {
        Amethyst,
        Sunfire,
        Frost;

    }

    static final class Visual<E extends Enum<E>>
    extends Module
    implements Presets {
        final E[] variants;
        final EnumSetting<E> style;
        EnumSetting<Finish> effect;
        final int index;

        public int baseCount() {
            return Username.count(this.index == 0 ? Finish.values().length : this.variants.length, this.index);
        }

        public String basepresetName(int n) {
            return this.index == 0 ? Finish.values()[n].name().replace("BorealisXXVI", "Borealis XXVI").replace("PurpleDefault", "Purple Default").replace("ScarletCrimson", "Scarlet Crimson") : choices[this.index][n];
        }

        @Override
        public int presetColor(int n) {
            return -15362049;
        }

        public boolean basepresetActive(int n) {
            return Username.active(this.index == 0 ? finish.ordinal() == n : modes[this.index] == n, this.index);
        }

        public void baseselectPreset(int n) {
            Username.preset(this.index);
            if (n < 0 || n >= this.presetCount()) {
                return;
            }
            if (this.index == 0) {
                this.effect.set(Finish.values()[n]);
                if (modes[0] == 2) {
                    ((BoolSetting)this.getSettings().get(5)).set(false);
                }
            } else {
                this.style.set(this.variants[n]);
            }
        }

        @Override
        public String presetDescription() {
            return info[this.index];
        }

        Visual(int n2, E[] EArray) {
            super(titles[n2], info[n2], Category.VISUALS);
            this.index = n2;
            this.variants = EArray;
            this.style = new EnumSetting<E>(n2 == 0 ? "Apply to" : "Style", info[n2], EArray[0]);
            this.style.set(EArray[modes[n2]]);
            this.style.onChanged(enum_ -> {
                Dusk.modes[n] = enum_.ordinal();
                Dusk.save();
            });
            this.style.visible(() -> false);
            this.add(this.style);
            if (n2 == 1) {
                this.add(SkyMotion.animations());
                this.add(SkyMotion.rate());
                this.add(SkyMotion.stars());
                this.add(SkyMotion.cloudOption());
                this.add(SkyMotion.brightnessOption());
            }
            if (n2 == 0) {
                this.effect = new EnumSetting<Finish>("Glint", "Choose the shimmer texture.", Finish.Galaxy);
                this.effect.set(Dusk.finish);
                this.effect.onChanged(finish -> {
                    Dusk.finish = finish;
                    Dusk.save();
                });
                this.effect.visible(() -> false);
                this.add(this.effect);
                this.group("Glint");
                IntSetting intSetting = new IntSetting("Glint Speed", "Animation speed, from still to double speed.", speed, 0, 200);
                intSetting.onChanged(n -> {
                    speed = n;
                    Dusk.save();
                });
                this.add(intSetting);
                IntSetting intSetting2 = new IntSetting("Glint Strength", "Intensity of the enchantment shimmer.", strength, 0, 100);
                intSetting2.onChanged(n -> {
                    strength = n;
                    Dusk.save();
                });
                this.add(intSetting2);
                BoolSetting boolSetting = new BoolSetting("Swords Only", "Restrict the shimmer to swords.", modes[0] == 1);
                boolSetting.onChanged(bl -> this.style.set(this.variants[bl != false ? 1 : 0]));
                this.add(boolSetting);
                BoolSetting boolSetting2 = new BoolSetting("Hide Glint", "Hide the shimmer while this module is enabled.", modes[0] == 2);
                boolSetting2.onChanged(bl -> this.style.set(this.variants[bl != false ? 2 : ((Boolean)boolSetting.get() != false ? 1 : 0)]));
                this.add(boolSetting2);
                this.add(GlintFilter.option());
                boolSetting.visible(() -> (Boolean)boolSetting2.get() == false);
            }
            this.setEnabledSilently(enabled[n2]);
            this.addLanding();
            this.addSearch();
        }

        @Override
        public void onEnable() {
            Dusk.enabled[this.index] = true;
            Dusk.save();
        }

        @Override
        public void onDisable() {
            PackLoot.disabled(this.index);
            Dusk.enabled[this.index] = false;
            Dusk.save();
        }

        @Override
        public boolean bindable() {
            return false;
        }

        private void addLanding() {
            if (this.index == 3) {
                this.group("Landing");
                this.add(Landing.burst);
                this.add(Landing.sound);
            }
        }

        private void addSearch() {
            if (this.index == 5) {
                Username.owner = this;
                this.group("Press Enter to equip");
                this.add(Username.field);
            }
        }

        @Override
        public int presetCount() {
            return PackLoot.count(this.baseCount(), this.index);
        }

        @Override
        public String presetName(int n) {
            int n2 = PackLoot.entry(this.index, this.baseCount(), n);
            if (n2 >= 0) {
                return PackLoot.label(n2);
            }
            return this.basepresetName(n);
        }

        @Override
        public boolean presetActive(int n) {
            return PackLoot.active(this.index, PackLoot.entry(this.index, this.baseCount(), n), this.basepresetActive(n));
        }

        @Override
        public void selectPreset(int n) {
            if (PackLoot.select(this.index, PackLoot.entry(this.index, this.baseCount(), n))) {
                return;
            }
            this.baseselectPreset(n);
        }
    }
}

