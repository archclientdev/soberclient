/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2338
 *  net.minecraft.class_2604
 *  net.minecraft.class_2680
 *  net.minecraft.class_2818
 *  net.minecraft.class_310
 */
package dev.sober.module;

import dev.sober.SoberClient;
import dev.sober.gui.MenuOptions;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Render3D;
import dusk.bridge.Addons;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.class_2338;
import net.minecraft.class_2604;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_310;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<Module>();
    private final Set<Integer> heldKeys = new HashSet<Integer>();

    public void add(Module module) {
        this.modules.add(module);
    }

    public List<Module> all() {
        return Collections.unmodifiableList(this.modules);
    }

    public List<Module> inCategory(Category category) {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        for (Module module : this.modules) {
            if (module.category != category) continue;
            arrayList.add(module);
        }
        return arrayList;
    }

    public <T extends Module> T get(Class<T> clazz) {
        if (clazz == MenuOptions.class) {
            return (T)SoberClient.MENU;
        }
        return (T)Addons.find(this, clazz);
    }

    public Module byName(String string) {
        return Addons.byName(this, string);
    }

    public boolean isBound(int n) {
        return false;
    }

    public void pollKeybinds(class_310 class_3102) {
    }

    public void onTick() {
    }

    public void onRender(Render3D render3D) {
    }

    public void onChunkLoad(class_2818 class_28182) {
    }

    public void onBlockUpdate(class_2338 class_23382, class_2680 class_26802, class_2680 class_26803) {
    }

    public void onGameLeft() {
    }

    public boolean onEntitySpawn(class_2604 class_26042) {
        return false;
    }

    private static void safely(Module module, Runnable runnable) {
    }

    private static /* synthetic */ void lambda$onBlockUpdate$2(Module module, class_2338 class_23382, class_2680 class_26802, class_2680 class_26803) {
    }

    private static /* synthetic */ void lambda$onChunkLoad$1(Module module, class_2818 class_28182) {
    }

    private static /* synthetic */ void lambda$onRender$0(Module module, Render3D render3D) {
    }
}

