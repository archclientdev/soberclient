/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_1819
 *  net.minecraft.class_2246
 *  net.minecraft.class_239
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_3965
 *  net.minecraft.class_4969
 *  net.minecraft.class_9334
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Combat;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.SoberModule;
import net.minecraft.class_1268;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1819;
import net.minecraft.class_2246;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_3965;
import net.minecraft.class_4969;
import net.minecraft.class_9334;

public final class AnchorMacroModule
extends SoberModule {
    private final SoberModule.NumberOption switchDelay;
    private final SoberModule.NumberOption chargeDelay;
    private final SoberModule.NumberOption detonateDelay;
    private final SoberModule.NumberOption detonateSlot;
    private int switchTicks;
    private int chargeTicks;
    private int detonateTicks;

    public AnchorMacroModule() {
        super("Anchor Macro", "Charge and use a targeted anchor while holding use");
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
        this.chargeDelay = this.number("Charge delay", 0.0, 20.0, 0.0, 1.0);
        this.detonateDelay = this.number("Detonate delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.detonateSlot = this.number("Detonate slot", 1.0, 9.0, 1.0, 1.0);
    }

    @Override
    public void onEnable() {
        this.detonateTicks = 0;
        this.chargeTicks = 0;
        this.switchTicks = 0;
    }

    @Override
    public void tick(Action event) {
        if (AnchorMacroModule.mc.field_1724 == null || AnchorMacroModule.mc.field_1687 == null || AnchorMacroModule.mc.field_1761 == null || AnchorMacroModule.mc.field_1755 != null) {
            return;
        }
        class_1792 main = AnchorMacroModule.mc.field_1724.method_6047().method_7909();
        class_1792 off = AnchorMacroModule.mc.field_1724.method_6079().method_7909();
        boolean held = Combat.pressed(1);
        if (!held || main.method_57347().method_57832(class_9334.field_50075) || off.method_57347().method_57832(class_9334.field_50075) || main instanceof class_1819 || off instanceof class_1819) {
            return;
        }
        class_239 class_2392 = AnchorMacroModule.mc.field_1765;
        if (!(class_2392 instanceof class_3965)) {
            return;
        }
        class_3965 hit = (class_3965)class_2392;
        class_2680 state = AnchorMacroModule.mc.field_1687.method_8320(hit.method_17777());
        if (!state.method_27852(class_2246.field_23152)) {
            return;
        }
        AnchorMacroModule.mc.field_1690.field_1904.method_23481(false);
        if ((Integer)state.method_11654((class_2769)class_4969.field_23153) == 0) {
            this.charge(hit);
        } else {
            this.detonate(hit);
        }
    }

    private void charge(class_3965 hit) {
        if (!AnchorMacroModule.mc.field_1724.method_6047().method_31574(class_1802.field_8801)) {
            if (this.switchTicks < this.switchDelay.getIntValue()) {
                ++this.switchTicks;
                return;
            }
            this.switchTicks = 0;
            InventoryUtils.selectHotbarItem(class_1802.field_8801);
        }
        if (!AnchorMacroModule.mc.field_1724.method_6047().method_31574(class_1802.field_8801)) {
            return;
        }
        if (this.chargeTicks < this.chargeDelay.getIntValue()) {
            ++this.chargeTicks;
            return;
        }
        this.chargeTicks = 0;
        this.interact(hit);
    }

    private void detonate(class_3965 hit) {
        int slot = this.detonateSlot.getIntValue() - 1;
        if (AnchorMacroModule.mc.field_1724.method_31548().method_67532() != slot) {
            if (this.switchTicks < this.switchDelay.getIntValue()) {
                ++this.switchTicks;
                return;
            }
            this.switchTicks = 0;
            AnchorMacroModule.mc.field_1724.method_31548().method_61496(slot);
        }
        if (AnchorMacroModule.mc.field_1724.method_31548().method_67532() != slot) {
            return;
        }
        if (this.detonateTicks < this.detonateDelay.getIntValue()) {
            ++this.detonateTicks;
            return;
        }
        this.detonateTicks = 0;
        this.interact(hit);
    }

    private void interact(class_3965 hit) {
        if (AnchorMacroModule.mc.field_1761.method_2896(AnchorMacroModule.mc.field_1724, class_1268.field_5808, hit).method_23665()) {
            AnchorMacroModule.mc.field_1724.method_6104(class_1268.field_5808);
        }
    }
}

