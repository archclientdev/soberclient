/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2596
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2596;
import net.minecraft.class_2846;

public final class TotemOffhandModule
extends SoberModule {
    private final SoberModule.NumberOption switchDelay;
    private final SoberModule.NumberOption equipDelay;
    private final SoberModule.NumberOption healthThreshold;
    private final BoolSetting switchBack;
    private final BoolSetting healthCheck;
    private int remainingTicks;
    private int previousSlot = -1;
    private boolean active;
    private boolean equipWaiting;
    private boolean swapped;

    public TotemOffhandModule() {
        super("Totem Offhand", "Switch to a hotbar totem and equip it offhand");
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 5.0, 0.0, 1.0);
        this.equipDelay = this.number("Equip delay", 1.0, 5.0, 1.0, 1.0);
        this.group("Options");
        this.switchBack = this.flag("Switch back", false);
        this.healthCheck = this.flag("Health check", false);
        this.healthThreshold = this.number("Health threshold", 2.0, 20.0, 1.0, 0.5);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    private void reset() {
        this.remainingTicks = 0;
        this.previousSlot = -1;
        this.swapped = false;
        this.equipWaiting = false;
        this.active = false;
    }

    @Override
    public void tick(Action event) {
        if (TotemOffhandModule.mc.field_1755 != null || TotemOffhandModule.mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        if (this.remainingTicks > 0) {
            --this.remainingTicks;
            return;
        }
        if (!this.active) {
            if (TotemOffhandModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
                return;
            }
            if (((Boolean)this.healthCheck.get()).booleanValue() && (double)TotemOffhandModule.mc.field_1724.method_6032() > this.healthThreshold.getDoubleValue()) {
                return;
            }
            this.reset();
            this.active = true;
            this.remainingTicks = this.switchDelay.getIntValue();
            return;
        }
        if (this.previousSlot == -1) {
            this.previousSlot = TotemOffhandModule.mc.field_1724.method_31548().method_67532();
        }
        if (!InventoryUtils.selectHotbarItem(class_1802.field_8288)) {
            this.reset();
            return;
        }
        if (!this.equipWaiting) {
            this.remainingTicks = this.equipDelay.getIntValue();
            this.equipWaiting = true;
            return;
        }
        if (!this.swapped) {
            mc.method_1562().method_48296().method_10743((class_2596)new class_2846(class_2846.class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
            this.swapped = true;
            if (((Boolean)this.switchBack.get()).booleanValue()) {
                this.remainingTicks = this.switchDelay.getIntValue();
                return;
            }
            this.reset();
            return;
        }
        if (this.previousSlot != -1) {
            InventoryUtils.selectHotbarSlot(this.previousSlot);
        }
        this.reset();
    }
}

