/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_239
 *  net.minecraft.class_3965
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Combat;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.KeySetting;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_239;
import net.minecraft.class_3965;

public final class DoubleAnchorModule
extends SoberModule {
    private final KeySetting activateKey;
    private final SoberModule.NumberOption switchDelay;
    private final SoberModule.NumberOption totemSlot;
    private int delayTicks;
    private int stage;
    private boolean active;

    public DoubleAnchorModule() {
        super("Double Anchor", "Run a two-anchor placement sequence");
        this.group("Controls");
        this.activateKey = this.key("Action key", 71);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.totemSlot = this.number("Totem slot", 1.0, 9.0, 1.0, 1.0);
    }

    @Override
    public void tick(Action event) {
        class_3965 hit;
        class_239 class_2392;
        if (DoubleAnchorModule.mc.field_1755 != null || DoubleAnchorModule.mc.field_1724 == null || DoubleAnchorModule.mc.field_1687 == null || DoubleAnchorModule.mc.field_1761 == null || !this.hasMaterials()) {
            return;
        }
        if (!this.active) {
            if ((Integer)this.activateKey.get() == -1 || !Combat.pressed((Integer)this.activateKey.get())) {
                this.delayTicks = 0;
                return;
            }
            this.active = true;
        }
        if (!((class_2392 = DoubleAnchorModule.mc.field_1765) instanceof class_3965) || DoubleAnchorModule.mc.field_1687.method_8320((hit = (class_3965)class_2392).method_17777()).method_27852(class_2246.field_10124)) {
            this.active = false;
            this.delayTicks = 0;
            return;
        }
        if (this.delayTicks < this.switchDelay.getIntValue()) {
            ++this.delayTicks;
            return;
        }
        switch (this.stage) {
            case 0: 
            case 4: {
                InventoryUtils.selectHotbarItem(class_1802.field_23141);
                break;
            }
            case 2: 
            case 6: {
                InventoryUtils.selectHotbarItem(class_1802.field_8801);
                break;
            }
            case 1: 
            case 3: 
            case 7: 
            case 9: {
                this.interact(hit);
                break;
            }
            case 5: {
                this.interact(hit);
                this.interact(hit);
                break;
            }
            case 8: {
                InventoryUtils.selectHotbarSlot(this.totemSlot.getIntValue() - 1);
                break;
            }
            case 10: {
                this.active = false;
                this.stage = 0;
                this.delayTicks = 0;
                return;
            }
        }
        ++this.stage;
    }

    private boolean hasMaterials() {
        boolean anchor = false;
        boolean glowstone = false;
        for (int slot = 0; slot < 9; ++slot) {
            class_1799 stack = DoubleAnchorModule.mc.field_1724.method_31548().method_5438(slot);
            anchor |= stack.method_31574(class_1802.field_23141);
            glowstone |= stack.method_31574(class_1802.field_8801);
        }
        return anchor && glowstone;
    }

    private void interact(class_3965 hit) {
        class_1269 result = DoubleAnchorModule.mc.field_1761.method_2896(DoubleAnchorModule.mc.field_1724, class_1268.field_5808, hit);
        if (result.method_23665()) {
            DoubleAnchorModule.mc.field_1724.method_6104(class_1268.field_5808);
        }
    }
}

