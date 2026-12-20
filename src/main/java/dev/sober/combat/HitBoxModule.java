/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import net.minecraft.class_1657;

public final class HitBoxModule
extends SoberModule {
    private final SoberModule.NumberOption expansion;
    private final BoolSetting renderExpansion;

    public HitBoxModule() {
        super("Hit Box", "Adjust player targeting margins");
        this.group("Options");
        this.expansion = this.number("Expansion", 0.0, 2.0, 0.5, 0.05);
        this.renderExpansion = this.flag("Render expansion", true);
    }

    @Override
    public void margin(Action event) {
        if (event.entity instanceof class_1657) {
            event.callback.setReturnValue((Object)Float.valueOf((float)this.expansion.getDoubleValue()));
        }
    }

    public double getRenderExpansion() {
        return (Boolean)this.renderExpansion.get() != false ? this.expansion.getDoubleValue() : 0.0;
    }
}

