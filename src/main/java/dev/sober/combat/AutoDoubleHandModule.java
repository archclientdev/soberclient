/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1802
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Inventory;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import net.minecraft.class_1802;

public final class AutoDoubleHandModule
extends SoberModule {
    private final BoolSetting skipWhileBlocking;
    private final BoolSetting whenOffhandMissing;
    private final BoolSetting whenLowHealth;
    private final BoolSetting whenAirborne;
    private final SoberModule.NumberOption healthThreshold;
    private boolean healthTriggered;
    private boolean offhandTriggered;
    private boolean airborneTriggered;

    public AutoDoubleHandModule() {
        super("Auto Double Hand", "Select a hotbar totem when a chosen condition triggers");
        this.group("Options");
        this.skipWhileBlocking = this.flag("Skip while blocking", false);
        this.whenOffhandMissing = this.flag("When offhand missing", false);
        this.whenLowHealth = this.flag("When low health", false);
        this.whenAirborne = this.flag("When airborne", false);
        this.healthThreshold = this.number("Health threshold", 1.0, 20.0, 2.0, 1.0);
    }

    @Override
    public void frame(Action event) {
        if (AutoDoubleHandModule.mc.field_1724 == null || ((Boolean)this.skipWhileBlocking.get()).booleanValue() && AutoDoubleHandModule.mc.field_1724.method_6039()) {
            return;
        }
        boolean hasOffhandTotem = AutoDoubleHandModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288);
        if (!hasOffhandTotem && ((Boolean)this.whenOffhandMissing.get()).booleanValue() && !this.offhandTriggered) {
            this.offhandTriggered = true;
            Inventory.selectHotbarItem(mc, class_1802.field_8288);
        }
        if (hasOffhandTotem) {
            this.offhandTriggered = false;
        }
        if ((double)AutoDoubleHandModule.mc.field_1724.method_6032() <= this.healthThreshold.getDoubleValue()) {
            if (((Boolean)this.whenLowHealth.get()).booleanValue() && !this.healthTriggered) {
                this.healthTriggered = true;
                Inventory.selectHotbarItem(mc, class_1802.field_8288);
            }
        } else {
            this.healthTriggered = false;
        }
        if (!AutoDoubleHandModule.mc.field_1724.method_24828()) {
            if (((Boolean)this.whenAirborne.get()).booleanValue() && !this.airborneTriggered) {
                this.airborneTriggered = true;
                Inventory.selectHotbarItem(mc, class_1802.field_8288);
            }
        } else {
            this.airborneTriggered = false;
        }
    }
}

