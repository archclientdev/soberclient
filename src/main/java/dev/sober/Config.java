/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.JsonObject
 *  net.fabricmc.loader.api.FabricLoader
 */
package dev.sober;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Gson GSON;
    private static final Map<String, String> LEGACY;
    private static final int BACKUPS = 5;
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("soberclient.json");
    private final Path backups = FabricLoader.getInstance().getConfigDir().resolve("sober").resolve("backups");
    private final ModuleManager modules;
    private final Map<String, JsonObject> unread = new HashMap<String, JsonObject>();
    private boolean readable = true;

    public Config(ModuleManager moduleManager) {
        this.modules = moduleManager;
    }

    public void load() {
    }

    public boolean loadedCleanly(Module module) {
        return false;
    }

    private void backup() {
    }

    public JsonObject toJson() {
        return null;
    }

    public void apply(JsonObject jsonObject, Predicate<Module> predicate, Predicate<Module> predicate2) {
    }

    public void resetTo(JsonObject jsonObject) {
    }

    public void save() {
    }

    private static /* synthetic */ boolean lambda$resetTo$2(Module module) {
        return false;
    }

    private static /* synthetic */ boolean lambda$resetTo$1(Module module) {
        return false;
    }

    private static /* synthetic */ boolean lambda$backup$0(Path path) {
        return false;
    }
}

