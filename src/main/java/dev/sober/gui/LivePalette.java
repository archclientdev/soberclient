/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.MenuKit;
import dev.sober.gui.MenuOptions;
import dev.sober.gui.Silver;
import dev.sober.gui.Smooth;
import dev.sober.gui.Theme;
import dev.sober.gui.UiTheme;
import dev.sober.module.Module;
import dev.sober.render.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_332;

public final class LivePalette {
    static boolean loaded;

    public static Enum<?>[] tabs(Enum<?>[] enumArray) {
        Enum<?>[] enumArray2 = Arrays.copyOf(enumArray, enumArray.length - 1);
        int n = 0;
        for (Enum<?> enum_ : enumArray) {
            if (enum_.name().equals("HUD")) continue;
            enumArray2[n++] = enum_;
        }
        return enumArray2;
    }

    static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("sober-gui-theme.txt");
    }

    public static void restore() {
        block4: {
            if (loaded) {
                return;
            }
            loaded = true;
            try {
                if (!Files.exists(LivePalette.path(), new LinkOption[0])) break block4;
                String string = Files.readString(LivePalette.path()).strip();
                for (int i = 0; i < MenuKit.themeCount(); ++i) {
                    if (!MenuKit.themeName(i).equals(string)) continue;
                    MenuKit.selectPreset(SoberClient.MENU, i);
                    break;
                }
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    public static void choose(Module module, int n) {
        if (module instanceof MenuOptions) {
            MenuOptions menuOptions = (MenuOptions)module;
            menuOptions.themeColor.set(Color.fromPacked(Theme.accent() | 0xFF000000));
            menuOptions.theme.set(UiTheme.Preset.Custom);
            try {
                Files.createDirectories(LivePalette.path().getParent(), new FileAttribute[0]);
                Files.writeString(LivePalette.path(), (CharSequence)MenuKit.themeName(n), new OpenOption[0]);
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    public static int rgb() {
        return Theme.accent() & 0xFFFFFF;
    }

    public static void glass(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
        Silver.glass(class_3322, n, n2, n3, n4, f);
        int n5 = Theme.accent();
        Smooth.rect(class_3322, n + 1, n2 + 1, n3 - 2, n4 - 2, 17, MenuKit.withAlpha(n5, (int)(52.0f * f)));
        Smooth.outline(class_3322, n + 1, n2 + 1, n3 - 2, n4 - 2, 17, MenuKit.withAlpha(n5, (int)(156.0f * f)));
    }
}

