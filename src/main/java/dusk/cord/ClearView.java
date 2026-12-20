/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.loader.api.FabricLoader
 */
package dusk.cord;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class ClearView
extends Module
implements ClientModInitializer {
    static ClearView instance;
    Path file;
    boolean ready;
    final BoolSetting rain = this.choice("Rain", "Hide rain and rain splashes, including Atmosphere rain.", true);
    final BoolSetting water = this.choice("Water", "Remove underwater haze, tint and screen overlay.", true);
    final BoolSetting lava = this.choice("Lava", "Clear the view while submerged in lava.", true);
    final BoolSetting flames = this.choice("Fire overlay", "Hide first-person flames while burning outside lava.", true);

    private BoolSetting choice(String string, String string2, boolean bl2) {
        BoolSetting boolSetting = new BoolSetting(string, string2, bl2);
        this.add(boolSetting);
        boolSetting.onChanged(bl -> this.save());
        return boolSetting;
    }

    public ClearView() {
        super("Clear View", "Choose which weather and fluid effects to clear.", Category.VISUALS);
    }

    public void onInitializeClient() {
        instance = this;
        SoberClient.MODULES.add(this);
        Path path = FabricLoader.getInstance().getConfigDir();
        Path path2 = path.resolve("sober-clear-view.txt");
        this.file = path.resolve("sober-clear-view.properties");
        Properties properties = new Properties();
        try {
            if (Files.exists(this.file, new LinkOption[0])) {
                try (BoolSetting[] boolSettingArray = Files.newInputStream(this.file, new OpenOption[0]);){
                    properties.load((InputStream)boolSettingArray);
                }
            } else if (Files.isRegularFile(path2, new LinkOption[0])) {
                properties.setProperty("enabled", Files.readString(path2).strip());
            }
            for (BoolSetting boolSetting : new BoolSetting[]{this.rain, this.water, this.lava, this.flames}) {
                boolSetting.set(Boolean.parseBoolean(properties.getProperty(boolSetting.name, "true")));
            }
            this.setEnabledSilently(Boolean.parseBoolean(properties.getProperty("enabled")));
        }
        catch (Exception exception) {
            System.err.println(exception);
        }
        this.ready = true;
    }

    public static boolean on() {
        return instance != null && instance.isActive() && (Boolean)ClearView.instance.water.get() != false;
    }

    public static boolean rain() {
        return instance != null && instance.isActive() && (Boolean)ClearView.instance.rain.get() != false;
    }

    public static boolean lava() {
        return instance != null && instance.isActive() && (Boolean)ClearView.instance.lava.get() != false;
    }

    public static boolean flames() {
        return instance != null && instance.isActive() && (Boolean)ClearView.instance.flames.get() != false;
    }

    public static boolean weather(boolean bl, Object object) {
        return bl && (!ClearView.rain() || !"Rain".equals(String.valueOf(object)));
    }

    void save() {
        if (!this.ready) {
            return;
        }
        Properties properties = new Properties();
        properties.setProperty("enabled", String.valueOf(this.isActive()));
        for (BoolSetting boolSetting : new BoolSetting[]{this.rain, this.water, this.lava, this.flames}) {
            properties.setProperty(boolSetting.name, String.valueOf(boolSetting.get()));
        }
        try (OutputStream outputStream = Files.newOutputStream(this.file, new OpenOption[0]);){
            properties.store(outputStream, "Clear View");
        }
        catch (Exception exception) {
            System.err.println(exception);
        }
    }

    @Override
    public void onEnable() {
        this.save();
    }

    @Override
    public void onDisable() {
        this.save();
    }
}

