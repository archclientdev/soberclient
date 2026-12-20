/*
 * Decompiled with CFR 0.152.
 */
package dusk;

import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dusk.Dusk;
import java.util.Properties;

public final class SkyMotion {
    static boolean clouds = false;
    static int brightness = 100;
    static boolean enabled = true;
    static boolean meteors = true;
    static int speed = 100;
    static long prev;
    static double time;

    public static boolean hideClouds() {
        return !clouds && Dusk.mode(1) >= 0;
    }

    static float light() {
        return (float)brightness * 0.01f;
    }

    public static int tint(int n) {
        if (brightness == 100) {
            return n;
        }
        int n2 = n & 0xFF000000;
        for (int i = 0; i < 24; i += 8) {
            n2 |= Math.min(255, Math.round((float)(n >>> i & 0xFF) * SkyMotion.light())) << i;
        }
        return n2;
    }

    static BoolSetting cloudOption() {
        BoolSetting boolSetting = new BoolSetting("Minecraft Clouds", "Off hides only blocky clouds. On follows Minecraft video settings.", clouds);
        boolSetting.onChanged(bl -> {
            clouds = bl;
            Dusk.save();
        });
        return boolSetting;
    }

    static IntSetting brightnessOption() {
        IntSetting intSetting = new IntSetting("Brightness", "Sky brightness in percent. 100 restores the original colors.", brightness, 0, 200);
        intSetting.onChanged(n -> {
            brightness = n;
            Dusk.save();
        });
        return intSetting;
    }

    static void load(Properties properties) {
        clouds = Boolean.parseBoolean(properties.getProperty("sky.minecraftClouds", "false"));
        try {
            brightness = Math.max(0, Math.min(200, Integer.parseInt(properties.getProperty("sky.brightness", "100"))));
        }
        catch (NumberFormatException numberFormatException) {
            brightness = 100;
        }
        enabled = Boolean.parseBoolean(properties.getProperty("sky.animations", "true"));
        meteors = Boolean.parseBoolean(properties.getProperty("sky.meteors", "true"));
        try {
            speed = Math.max(0, Math.min(300, Integer.parseInt(properties.getProperty("sky.speed", "100"))));
        }
        catch (NumberFormatException numberFormatException) {
            speed = 100;
        }
    }

    static void save(Properties properties) {
        properties.setProperty("sky.minecraftClouds", "" + clouds);
        properties.setProperty("sky.brightness", "" + brightness);
        properties.setProperty("sky.animations", "" + enabled);
        properties.setProperty("sky.speed", "" + speed);
        properties.setProperty("sky.meteors", "" + meteors);
    }

    static BoolSetting animations() {
        BoolSetting boolSetting = new BoolSetting("Animations", "Animate the ten panoramic skies. Turn off to freeze the scene.", enabled);
        boolSetting.onChanged(bl -> {
            enabled = bl;
            Dusk.save();
        });
        return boolSetting;
    }

    static BoolSetting stars() {
        BoolSetting boolSetting = new BoolSetting("Shooting Stars", "Meteor trails in the night skies.", meteors);
        boolSetting.onChanged(bl -> {
            meteors = bl;
            Dusk.save();
        });
        return boolSetting;
    }

    static IntSetting rate() {
        IntSetting intSetting = new IntSetting("Speed", "Animation speed in percent. 100 is normal, 0 pauses motion.", speed, 0, 300);
        intSetting.onChanged(n -> {
            speed = n;
            Dusk.save();
        });
        return intSetting;
    }

    static double tick(long l) {
        long l2 = l - prev;
        if (prev != 0L && enabled && l2 > 0L && l2 < 1000000000L) {
            time += (double)l2 * 1.0E-11 * (double)speed;
        }
        prev = l;
        return time;
    }
}

