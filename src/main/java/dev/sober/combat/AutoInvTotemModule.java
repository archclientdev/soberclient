/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1723
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.AutomatedInventoryScreen;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_437;
import net.minecraft.class_490;

public final class AutoInvTotemModule
extends SoberModule {
    private final EnumSetting mode;
    private final SoberModule.NumberOption delay;
    private final SoberModule.NumberOption totemSlot;
    private final SoberModule.NumberOption stayOpenFor;
    private final BoolSetting hotbar;
    private final BoolSetting autoSwitch;
    private final BoolSetting forceTotem;
    private final BoolSetting autoOpen;
    private int delayTicks = -1;
    private int closeTicks = -1;
    private boolean popPending;

    public AutoInvTotemModule() {
        super("Auto Inventory Totem", "Refill offhand and hotbar from the inventory screen");
        this.group("Options");
        this.mode = this.choice("Mode", Mode.ALWAYS);
        this.group("Timing");
        this.delay = this.number("Delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.hotbar = this.flag("Hotbar", true);
        this.totemSlot = this.number("Totem slot", 1.0, 9.0, 1.0, 1.0);
        this.autoSwitch = this.flag("Auto switch", false);
        this.forceTotem = this.flag("Force totem", false);
        this.autoOpen = this.flag("Auto open", false);
        this.stayOpenFor = this.number("Stay open for", 0.0, 20.0, 0.0, 1.0);
    }

    @Override
    public void onEnable() {
        this.closeTicks = -1;
        this.delayTicks = -1;
        this.popPending = false;
    }

    @Override
    public void onDisable() {
        this.popPending = false;
    }

    @Override
    public void pop(Action event) {
        if (this.mode.get() != Mode.ON_POP || AutoInvTotemModule.mc.field_1724 == null) {
            return;
        }
        this.popPending = true;
        this.delayTicks = this.delay.getIntValue();
    }

    public boolean needsInventory() {
        if (AutoInvTotemModule.mc.field_1724 == null || AutoInvTotemModule.mc.field_1755 instanceof AutomatedInventoryScreen) {
            return false;
        }
        boolean offhandFilled = AutoInvTotemModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288);
        boolean hotbarFilled = AutoInvTotemModule.mc.field_1724.method_31548().method_5438(this.totemSlot.getIntValue() - 1).method_31574(class_1802.field_8288);
        if (offhandFilled && (!((Boolean)this.hotbar.get()).booleanValue() || hotbarFilled)) {
            return false;
        }
        for (int slot = 9; slot < 36; ++slot) {
            if (!AutoInvTotemModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) continue;
            return true;
        }
        return false;
    }

    public boolean isComplete() {
        return AutoInvTotemModule.mc.field_1724 != null && AutoInvTotemModule.mc.field_1755 instanceof AutomatedInventoryScreen && AutoInvTotemModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288) && ((Boolean)this.hotbar.get() == false || AutoInvTotemModule.mc.field_1724.method_31548().method_5438(this.totemSlot.getIntValue() - 1).method_31574(class_1802.field_8288));
    }

    @Override
    public void tick(Action event) {
        int slot;
        int slot2;
        class_437 class_4372;
        if (AutoInvTotemModule.mc.field_1724 == null || AutoInvTotemModule.mc.field_1761 == null) {
            return;
        }
        if (this.mode.get() == Mode.ON_POP && !this.popPending) {
            return;
        }
        if (this.needsInventory() && ((Boolean)this.autoOpen.get()).booleanValue()) {
            mc.method_1507((class_437)new AutomatedInventoryScreen((class_1657)AutoInvTotemModule.mc.field_1724));
        }
        if (!((class_4372 = AutoInvTotemModule.mc.field_1755) instanceof class_490)) {
            this.closeTicks = -1;
            this.delayTicks = -1;
            return;
        }
        class_490 inventory = (class_490)class_4372;
        if (this.delayTicks == -1) {
            this.delayTicks = this.delay.getIntValue();
        }
        if (this.closeTicks == -1) {
            this.closeTicks = this.stayOpenFor.getIntValue();
        }
        if (this.delayTicks > 0) {
            --this.delayTicks;
        }
        if (((Boolean)this.autoSwitch.get()).booleanValue()) {
            AutoInvTotemModule.mc.field_1724.method_31548().method_61496(this.totemSlot.getIntValue() - 1);
        }
        if (this.delayTicks > 0) {
            return;
        }
        if (!AutoInvTotemModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288) && (slot2 = this.randomTotemSlot()) != -1) {
            AutoInvTotemModule.mc.field_1761.method_2906(((class_1723)inventory.method_17577()).field_7763, slot2, 40, class_1713.field_7791, (class_1657)AutoInvTotemModule.mc.field_1724);
            this.popPending = false;
            return;
        }
        class_1799 hand = AutoInvTotemModule.mc.field_1724.method_6047();
        if (((Boolean)this.hotbar.get()).booleanValue() && (hand.method_7960() || ((Boolean)this.forceTotem.get()).booleanValue() && !hand.method_31574(class_1802.field_8288)) && (slot = this.randomTotemSlot()) != -1) {
            AutoInvTotemModule.mc.field_1761.method_2906(((class_1723)inventory.method_17577()).field_7763, slot, AutoInvTotemModule.mc.field_1724.method_31548().method_67532(), class_1713.field_7791, (class_1657)AutoInvTotemModule.mc.field_1724);
            return;
        }
        if (!this.isComplete() || !((Boolean)this.autoOpen.get()).booleanValue()) {
            return;
        }
        if (this.closeTicks != 0) {
            --this.closeTicks;
            return;
        }
        AutoInvTotemModule.mc.field_1755.method_25419();
        this.closeTicks = this.stayOpenFor.getIntValue();
    }

    private int randomTotemSlot() {
        ArrayList<Integer> slots = new ArrayList<Integer>();
        for (int slot = 9; slot < 36; ++slot) {
            if (!AutoInvTotemModule.mc.field_1724.method_31548().method_5438(slot).method_31574(class_1802.field_8288)) continue;
            slots.add(slot);
        }
        return slots.isEmpty() ? -1 : (Integer)slots.get(new Random().nextInt(slots.size()));
    }

    public static enum Mode {
        ALWAYS("Always"),
        ON_POP("On Pop");

        private final String label;

        private Mode(String label) {
            this.label = label;
        }

        public String toString() {
            return this.label;
        }
    }
}

