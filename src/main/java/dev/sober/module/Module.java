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

import dev.sober.gui.Notifications;
import dev.sober.module.Category;
import dev.sober.module.Exclusions;
import dev.sober.render.Render3D;
import dev.sober.setting.Setting;
import dev.sober.util.Chat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_2338;
import net.minecraft.class_2604;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_310;

public abstract class Module {
    protected static class_310 mc = class_310.method_1551();
    public final String name;
    public final String description;
    public final Category category;
    private final List<Setting<?>> settings = new ArrayList();
    private String currentGroup = "General";
    private boolean enabled;
    private int key = -1;
    private long enabledAt;

    public static void bindClient() {
        if (mc == null) {
            mc = class_310.method_1551();
        }
    }

    protected Module(String string, String string2, Category category) {
        this.name = string;
        this.description = string2;
        this.category = category;
    }

    protected void group(String string) {
        this.currentGroup = string;
    }

    protected <T> Setting<T> add(Setting<T> setting) {
        setting.setGroup(this.currentGroup);
        this.settings.add(setting);
        return setting;
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(this.settings);
    }

    public boolean isActive() {
        return Exclusions.allow(this.enabled, this);
    }

    public void toggle() {
        this.setEnabled(!this.enabled);
    }

    public void setEnabled(boolean bl) {
        if (this.enabled != (bl = Exclusions.allow(bl, this))) {
            this.enabled = Exclusions.allow(bl, this);
            if (bl) {
                this.enabledAt = System.currentTimeMillis();
                this.onEnable();
            } else {
                this.onDisable();
            }
            Notifications.toggled(this);
        }
    }

    public float fadeIn() {
        float f = Math.min(1.0f, (float)(System.currentTimeMillis() - this.enabledAt) / 600.0f);
        float f2 = 1.0f - f;
        return 1.0f - f2 * f2 * f2;
    }

    public void setEnabledSilently(boolean bl) {
        bl = Exclusions.allow(bl, this);
        this.enabled = Exclusions.allow(bl, this);
    }

    public int getKey() {
        return this.key;
    }

    public void setKey(int n) {
        this.key = n;
    }

    public String getInfoString() {
        return null;
    }

    public boolean showInHud() {
        return true;
    }

    public boolean bindable() {
        return true;
    }

    public void onEnable() {
    }

    public void onDisable() {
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

    protected void info(String string, Object ... objectArray) {
        Chat.info(this.name, String.format(string, objectArray));
    }

    protected void warning(String string, Object ... objectArray) {
        Chat.warning(this.name, String.format(string, objectArray));
    }

    protected void error(String string, Object ... objectArray) {
        Chat.error(this.name, String.format(string, objectArray));
    }
}

