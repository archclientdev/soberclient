/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Combat;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.ItemUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import java.util.function.Predicate;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1802;

public final class ElytraSwapModule
extends SoberModule {
    private final KeySetting activateKey;
    private final SoberModule.NumberOption delay;
    private final SoberModule.NumberOption switchDelay;
    private final SoberModule.NumberOption elytraSlot;
    private final BoolSetting switchBack;
    private final BoolSetting moveToSlot;
    private boolean active;
    private boolean used;
    private boolean selected;
    private int ticks;
    private int restoreTicks;
    private int activationCooldown;
    private int previousSlot = -1;

    public ElytraSwapModule() {
        super("Elytra Swap (Combat)", "Switch between wings and chest armor");
        this.group("Controls");
        this.activateKey = this.key("Action key", 71);
        this.group("Timing");
        this.delay = this.number("Delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.switchBack = this.flag("Switch back", true);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.moveToSlot = this.flag("Move to slot", true);
        this.elytraSlot = this.number("Elytra slot", 1.0, 9.0, 9.0, 1.0);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    private void reset() {
        this.previousSlot = -1;
        this.ticks = 0;
        this.restoreTicks = 0;
        this.selected = false;
        this.used = false;
        this.active = false;
    }

    @Override
    public void tick(Action event) {
        Predicate<class_1792> wanted;
        if (ElytraSwapModule.mc.field_1755 != null || ElytraSwapModule.mc.field_1724 == null || ElytraSwapModule.mc.field_1761 == null) {
            return;
        }
        if (this.activationCooldown > 0) {
            --this.activationCooldown;
        } else if (Combat.pressed((Integer)this.activateKey.get())) {
            this.active = true;
            this.activationCooldown = 4;
        }
        if (!this.active) {
            return;
        }
        if (this.previousSlot == -1) {
            this.previousSlot = ElytraSwapModule.mc.field_1724.method_31548().method_67532();
        }
        if (this.ticks < this.delay.getIntValue()) {
            ++this.ticks;
            return;
        }
        Predicate<class_1792> predicate = wanted = ElytraSwapModule.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) ? ElytraSwapModule::chestArmor : item -> item == class_1802.field_8833;
        if (!this.selected) {
            if (!InventoryUtils.selectItem(new Object[]{wanted, 0L})) {
                if (!((Boolean)this.moveToSlot.get()).booleanValue()) {
                    this.reset();
                    return;
                }
                int inventorySlot = -1;
                for (int slot = 9; slot < 35; ++slot) {
                    if (!wanted.test(ElytraSwapModule.mc.field_1724.method_31548().method_5438(slot).method_7909())) continue;
                    inventorySlot = slot;
                    break;
                }
                if (inventorySlot == -1) {
                    this.reset();
                    return;
                }
                ElytraSwapModule.mc.field_1761.method_2906(ElytraSwapModule.mc.field_1724.field_7512.field_7763, inventorySlot, this.elytraSlot.getIntValue() - 1, class_1713.field_7791, (class_1657)ElytraSwapModule.mc.field_1724);
                this.ticks = 0;
                return;
            }
            this.selected = true;
        }
        if (!this.used) {
            ElytraSwapModule.mc.field_1761.method_2919((class_1657)ElytraSwapModule.mc.field_1724, class_1268.field_5808);
            ElytraSwapModule.mc.field_1724.method_6104(class_1268.field_5808);
            this.used = true;
        }
        if (((Boolean)this.switchBack.get()).booleanValue()) {
            if (this.restoreTicks < this.switchDelay.getIntValue()) {
                ++this.restoreTicks;
                return;
            }
            InventoryUtils.selectHotbarSlot(this.previousSlot);
        }
        this.reset();
    }

    private static boolean chestArmor(class_1792 item) {
        return ItemUtils.isChestArmor(item);
    }
}

