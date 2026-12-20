/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1723
 *  net.minecraft.class_1735
 *  net.minecraft.class_1802
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Inventory;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1802;
import net.minecraft.class_437;
import net.minecraft.class_490;

public final class HoverTotemModule
extends SoberModule {
    private final SoberModule.NumberOption tickDelay;
    private final BoolSetting hotbarTotem;
    private final SoberModule.NumberOption hotbarSlot;
    private final BoolSetting autoSwitch;
    private int remainingTicks;

    public HoverTotemModule() {
        super("Hover Totem", "Equip a hovered inventory totem");
        this.group("Timing");
        this.tickDelay = this.number("Tick delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.hotbarTotem = this.flag("Hotbar totem", true);
        this.hotbarSlot = this.number("Hotbar slot", 1.0, 9.0, 1.0, 1.0);
        this.autoSwitch = this.flag("Auto switch", false);
    }

    @Override
    public void onEnable() {
        this.resetDelay();
    }

    private void resetDelay() {
        this.remainingTicks = this.tickDelay.getIntValue();
    }

    @Override
    public void tick(Action event) {
        int button;
        if (HoverTotemModule.mc.field_1724 == null || HoverTotemModule.mc.field_1761 == null) {
            return;
        }
        class_437 class_4372 = HoverTotemModule.mc.field_1755;
        if (!(class_4372 instanceof class_490)) {
            this.resetDelay();
            return;
        }
        class_490 inventory = (class_490)class_4372;
        class_1735 hovered = Inventory.focusedSlot(inventory);
        if (hovered == null || hovered.method_34266() > 35) {
            return;
        }
        int destination = this.hotbarSlot.getIntValue() - 1;
        if (((Boolean)this.autoSwitch.get()).booleanValue()) {
            HoverTotemModule.mc.field_1724.method_31548().method_61496(destination);
        }
        if (!hovered.method_7677().method_31574(class_1802.field_8288)) {
            return;
        }
        if (this.remainingTicks > 0) {
            --this.remainingTicks;
            return;
        }
        if (!HoverTotemModule.mc.field_1724.method_6079().method_31574(class_1802.field_8288)) {
            button = 40;
        } else {
            if (!((Boolean)this.hotbarTotem.get()).booleanValue() || HoverTotemModule.mc.field_1724.method_31548().method_5438(destination).method_31574(class_1802.field_8288)) {
                return;
            }
            button = destination;
        }
        HoverTotemModule.mc.field_1761.method_2906(((class_1723)inventory.method_17577()).field_7763, hovered.method_34266(), button, class_1713.field_7791, (class_1657)HoverTotemModule.mc.field_1724);
        this.resetDelay();
    }
}

