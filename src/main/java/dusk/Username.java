/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.yggdrasil.ProfileResult
 *  com.mojang.authlib.yggdrasil.response.NameAndId
 *  net.minecraft.class_1068
 *  net.minecraft.class_10799
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_7497
 *  net.minecraft.class_7920
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dusk;

import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.response.NameAndId;
import dev.sober.module.Module;
import dev.sober.setting.StringSetting;
import dusk.Dusk;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import net.minecraft.class_1068;
import net.minecraft.class_10799;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_7497;
import net.minecraft.class_7920;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Username
extends StringSetting {
    public static final Username field = new Username();
    private static String saved = "";
    private static String status = "";
    public static Module owner;
    private static int ticket;
    private static boolean pending;
    private static class_8685 skin;

    public static int count(int n, int n2) {
        return n2 == 5 ? 0 : n;
    }

    private Username() {
        super("Minecraft username", "Press Enter to look up a Java skin. Clear or choose a preset to reset.", "");
    }

    @Override
    public String display() {
        Username.resume();
        return !status.isEmpty() ? status : (((String)this.get()).isEmpty() ? "Type name..." : (String)this.get());
    }

    public static void load(Properties properties) {
        ++ticket;
        skin = null;
        status = "";
        saved = properties.getProperty("skin.username", "");
        if (!Username.valid(saved)) {
            saved = "";
        }
        Username.field.value = saved;
        pending = !saved.isEmpty();
    }

    static boolean valid(String string) {
        return string.matches("[A-Za-z0-9_]{1,16}");
    }

    public static void save(Properties properties) {
        properties.setProperty("skin.username", saved);
    }

    static void resume() {
        if (pending) {
            pending = false;
            field.search(saved, false);
        }
    }

    @Override
    public void set(String string) {
        this.search(string, true);
    }

    private void search(String string, boolean bl) {
        int n = ++ticket;
        pending = false;
        this.value = string.trim();
        if (((String)this.value).isEmpty()) {
            skin = null;
            status = "";
            saved = "";
            Dusk.save();
            return;
        }
        if (!Username.valid((String)this.value)) {
            status = "Invalid username";
            return;
        }
        String string2 = (String)this.value;
        status = "Searching...";
        class_310 class_3102 = class_310.method_1551();
        class_7497 class_74972 = class_3102.method_73361();
        ((CompletableFuture)CompletableFuture.supplyAsync(() -> {
            Optional optional = class_74972.comp_839().findProfileByName(string2);
            if (optional.isEmpty()) {
                return null;
            }
            ProfileResult profileResult = class_74972.comp_837().fetchProfile(((NameAndId)optional.get()).id(), true);
            if (profileResult == null) {
                throw new IllegalStateException();
            }
            return profileResult.profile();
        }).thenComposeAsync(gameProfile -> gameProfile == null ? CompletableFuture.completedFuture(Optional.empty()) : class_3102.method_1582().method_52863(gameProfile), (Executor)class_3102)).orTimeout(20L, TimeUnit.SECONDS).whenCompleteAsync((optional, throwable) -> {
            if (ticket != n) {
                return;
            }
            if (throwable != null) {
                status = "Lookup failed";
                return;
            }
            if (optional.isEmpty()) {
                status = "No skin found";
                return;
            }
            skin = (class_8685)optional.get();
            saved = string2;
            status = "";
            if (bl) {
                owner.setEnabled(true);
            }
            Dusk.save();
        }, (Executor)class_3102);
    }

    public static void preset(int n) {
        if (n == 5 && !((String)field.get()).isEmpty()) {
            field.set("");
        }
    }

    public static boolean active(boolean bl, int n) {
        return bl && (n != 5 || skin == null);
    }

    public static String title(String string, Module module) {
        return module != null && "Custom Skins".equals(module.name) ? (skin != null ? saved : "Your skin") : string;
    }

    public static void equip(CallbackInfoReturnable<class_8685> callbackInfoReturnable) {
        if (owner == null || !owner.isActive()) {
            return;
        }
        Username.resume();
        if (skin == null) {
            return;
        }
        class_8685 class_86852 = (class_8685)callbackInfoReturnable.getReturnValue();
        if (class_86852.comp_1626() == skin.comp_1626() && class_86852.comp_1629() == skin.comp_1629()) {
            return;
        }
        callbackInfoReturnable.setReturnValue((Object)new class_8685(skin.comp_1626(), class_86852.comp_1627(), class_86852.comp_1628(), skin.comp_1629(), class_86852.comp_1630() && skin.comp_1630()));
    }

    public static boolean draw(class_332 class_3322, Module module, float f, float f2, float f3, float f4, float f5) {
        int[][] nArrayArray;
        int n;
        if (module == null || !"Custom Skins".equals(module.name)) {
            return false;
        }
        Username.resume();
        class_8685 class_86852 = skin;
        if (class_86852 == null) {
            class_310 class_3102 = class_310.method_1551();
            class_8685 class_86853 = class_86852 = class_3102.field_1724 != null ? class_3102.field_1724.method_52814() : class_1068.method_4648((UUID)class_3102.method_53462().id());
        }
        if ((n = (int)Math.min(f4 / 36.0f, f3 / 20.0f)) < 1) {
            return true;
        }
        int n2 = Math.round(f + f3 / 2.0f);
        int n3 = Math.round(f2 + f4 / 2.0f) - 16 * n;
        int n4 = Math.clamp((long)Math.round(f5 * 255.0f), 0, 255);
        class_3322.method_25294(Math.round(f), Math.round(f2), Math.round(f + f3), Math.round(f2 + f4), n4 * 4 / 5 << 24 | 0x151C2D);
        int n5 = class_86852.comp_1629() == class_7920.field_41122 ? 3 : 4;
        for (int[] nArray : nArrayArray = new int[][]{{-4, 0, 8, 8, 8, 8, 40, 8}, {-4, 8, 8, 12, 20, 20, 20, 36}, {-4 - n5, 8, n5, 12, 44, 20, 44, 36}, {4, 8, n5, 12, 36, 52, 52, 52}, {-4, 20, 4, 12, 4, 20, 4, 36}, {0, 20, 4, 12, 20, 52, 4, 52}}) {
            for (int i = 4; i <= 6; i += 2) {
                class_3322.method_25293(class_10799.field_56883, class_86852.comp_1626().comp_3627(), n2 + nArray[0] * n, n3 + nArray[1] * n, (float)nArray[i], (float)nArray[i + 1], nArray[2] * n, nArray[3] * n, nArray[2], nArray[3], 64, 64, n4 << 24 | 0xFFFFFF);
            }
        }
        return true;
    }
}

