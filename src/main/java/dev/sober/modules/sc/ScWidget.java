/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules.sc;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;

public abstract class ScWidget
extends Module {
    public float edgeX;
    public float edgeY;
    public float scale = 1.0f;
    public boolean right;
    public boolean bottom;
    public boolean placed;
    public float w;
    public float h;
    public final int defaultX;
    public final int defaultY;
    public final boolean defaultRight;
    public final boolean defaultBottom;
    protected Setting<Integer> glass;

    protected ScWidget(String string, String string2, int n, int n2, boolean bl, boolean bl2) {
        this(string, string2, Category.CLIENT, n, n2, bl, bl2);
    }

    protected ScWidget(String string, String string2, Category category, int n, int n2, boolean bl, boolean bl2) {
        super(string, string2, category);
        this.defaultX = n;
        this.defaultY = n2;
        this.defaultRight = bl;
        this.defaultBottom = bl2;
    }

    protected final void style() {
        this.group("Style");
        this.glass = this.add(new IntSetting("Glass", "How strong the liquid glass is, in percent.", 90, 10, 100));
    }

    public float glassStrength() {
        return this.glass == null ? 0.9f : (float)this.glass.get().intValue() / 100.0f;
    }

    public void resetLayout() {
        this.edgeX = this.defaultX;
        this.edgeY = this.defaultY;
        this.right = this.defaultRight;
        this.bottom = this.defaultBottom;
        this.scale = 1.0f;
        this.placed = true;
    }

    @Override
    public boolean showInHud() {
        return false;
    }
}

