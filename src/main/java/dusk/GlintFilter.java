/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_9304
 *  net.minecraft.class_9334
 */
package dusk;

import dev.sober.setting.BoolSetting;
import dusk.Dusk;
import java.util.Properties;
import net.minecraft.class_1799;
import net.minecraft.class_9304;
import net.minecraft.class_9334;

public final class GlintFilter {
    static boolean only;

    static void load(Properties properties) {
        only = Boolean.parseBoolean(properties.getProperty("glint.enchantedOnly", "false"));
    }

    static void save(Properties properties) {
        properties.setProperty("glint.enchantedOnly", Boolean.toString(only));
    }

    static BoolSetting option() {
        BoolSetting boolSetting = new BoolSetting("Enchanted Only", "On for enchanted items and books. Off for all items unless another filter applies.", only);
        boolSetting.onChanged(bl -> {
            only = bl;
            Dusk.save();
        });
        return boolSetting;
    }

    public static boolean allow(boolean bl, class_1799 class_17992) {
        return bl && (!only || class_17992.method_7942() || !((class_9304)class_17992.method_58695(class_9334.field_49643, (Object)class_9304.field_49385)).method_57543());
    }
}

