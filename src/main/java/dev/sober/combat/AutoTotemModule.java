/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import dev.sober.combat.TotemMode;
import dev.sober.setting.EnumSetting;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

public final class AutoTotemModule
extends SoberModule {
    private final EnumSetting mode;
    private final SoberModule.NumberOption delay;
    private int countdown;
    private boolean popPending;

    public AutoTotemModule() {
        super("Auto Totem", "Move an inventory totem to the offhand");
        this.group("Options");
        this.mode = this.choice("Mode", TotemMode.ALWAYS);
        this.group("Timing");
        this.delay = this.number("Delay", 0.0, 5.0, 1.0, 1.0);
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.popPending = false;
        this.countdown = 0;
    }

    @Override
    public void pop(Action event) {
        if (this.mode.get() != TotemMode.ON_POP || AutoTotemModule.mc.field_1724 == null) {
            return;
        }
        this.popPending = true;
        this.countdown = this.delay.getIntValue();
    }

    @Override
    public void tick(Action event) {
        if (AutoTotemModule.mc.field_1724 == null || AutoTotemModule.mc.field_1761 == null) {
            return;
        }
        if (AutoTotemModule.mc.field_1755 != null || AutoTotemModule.mc.field_1724.field_7512 != AutoTotemModule.mc.field_1724.field_7498) {
            return;
        }
        if (this.mode.get() == TotemMode.ON_POP) {
            if (!this.popPending) {
                return;
            }
            if (this.countdown > 0) {
                --this.countdown;
                return;
            }
            this.popPending = false;
            this.equipTotem();
            return;
        }
        if (AutoTotemModule.mc.field_1724.method_31548().method_5438(40).method_31574(class_1802.field_8288)) {
            this.countdown = this.delay.getIntValue();
            return;
        }
        if (this.countdown > 0) {
            --this.countdown;
            return;
        }
        if (this.equipTotem()) {
            this.countdown = this.delay.getIntValue();
        }
    }

    private boolean equipTotem() {
        int slot = this.findInventoryItem(class_1802.field_8288);
        if (slot == -1) {
            return false;
        }
        AutoTotemModule.mc.field_1761.method_2906(AutoTotemModule.mc.field_1724.field_7512.field_7763, slot < 9 ? slot + 36 : slot, 40, class_1713.field_7791, (class_1657)AutoTotemModule.mc.field_1724);
        AutoTotemModule.mc.field_1724.method_7346();
        return true;
    }

    public int findInventoryItem(class_1792 item) {
        if (AutoTotemModule.mc.field_1724 == null) {
            return -1;
        }
        for (int slot = 0; slot < 36; ++slot) {
            if (!AutoTotemModule.mc.field_1724.method_31548().method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }
}

