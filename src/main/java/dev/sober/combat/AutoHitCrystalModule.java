/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1542
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_3489
 *  net.minecraft.class_3965
 *  net.minecraft.class_4969
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.AutoCrystalModule;
import dev.sober.combat.Combat;
import dev.sober.combat.Inventory;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import java.util.List;
import net.minecraft.class_1268;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_4969;

public final class AutoHitCrystalModule
extends SoberModule {
    private final KeySetting activateKey;
    private final BoolSetting checkPlace;
    private final BoolSetting workWithTotem;
    private final BoolSetting workWithCrystal;
    private final BoolSetting swordSwap;
    private final SoberModule.NumberOption switchDelay;
    private final SoberModule.NumberOption placeDelay;
    private int placeCooldown;
    private int switchCooldown;
    private boolean active;
    private boolean baseReady;
    private boolean selectedCrystal;

    public AutoHitCrystalModule() {
        super("Auto Hit Crystal", "Switch from a weapon to obsidian and crystals");
        this.group("Controls");
        this.activateKey = this.key("Action key", 1);
        this.group("Options");
        this.checkPlace = this.flag("Check place", false);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
        this.placeDelay = this.number("Place delay", 0.0, 20.0, 0.0, 1.0);
        this.group("Options");
        this.workWithTotem = this.flag("Work with totem", false);
        this.workWithCrystal = this.flag("Work with crystal", false);
        this.swordSwap = this.flag("Sword swap", true);
    }

    private boolean clearAbove(class_2338 base) {
        class_2338 above = base.method_10084();
        if (!AutoHitCrystalModule.mc.field_1687.method_22347(above)) {
            return false;
        }
        List occupants = AutoHitCrystalModule.mc.field_1687.method_8335(null, new class_238((double)above.method_10263(), (double)above.method_10264(), (double)above.method_10260(), (double)(above.method_10263() + 1), (double)(above.method_10264() + 1), (double)(above.method_10260() + 1)));
        occupants.removeIf(entity -> entity instanceof class_1542);
        return occupants.isEmpty();
    }

    private void reset() {
        this.placeCooldown = this.placeDelay.getIntValue();
        this.switchCooldown = this.switchDelay.getIntValue();
        this.active = false;
        this.baseReady = false;
        this.selectedCrystal = false;
    }

    @Override
    public void tick(Action event) {
        AutoCrystalModule crystal;
        class_239 block;
        class_3965 hit;
        class_3965 hit2;
        if (AutoHitCrystalModule.mc.field_1755 != null || AutoHitCrystalModule.mc.field_1724 == null || AutoHitCrystalModule.mc.field_1687 == null || AutoHitCrystalModule.mc.field_1761 == null) {
            return;
        }
        if (!Combat.pressed((Integer)this.activateKey.get())) {
            this.reset();
            return;
        }
        class_239 class_2392 = AutoHitCrystalModule.mc.field_1765;
        if (class_2392 instanceof class_3965 && (hit2 = (class_3965)class_2392).method_17783() == class_239.class_240.field_1332 && !this.active && !this.clearAbove(hit2.method_17777()) && ((Boolean)this.checkPlace.get()).booleanValue()) {
            return;
        }
        class_1799 main = AutoHitCrystalModule.mc.field_1724.method_6047();
        if (!(main.method_31573(class_3489.field_42611) || ((Boolean)this.workWithTotem.get()).booleanValue() && main.method_31574(class_1802.field_8288) || ((Boolean)this.workWithCrystal.get()).booleanValue() && main.method_31574(class_1802.field_8301) || this.active)) {
            return;
        }
        class_239 class_2393 = AutoHitCrystalModule.mc.field_1765;
        if (class_2393 instanceof class_3965) {
            hit = (class_3965)class_2393;
            if (!this.active && ((Boolean)this.swordSwap.get()).booleanValue() && hit.method_17783() == class_239.class_240.field_1332) {
                block = AutoHitCrystalModule.mc.field_1687.method_8320(hit.method_17777()).method_26204();
                this.baseReady = block == class_2246.field_10540 || block == class_2246.field_9987;
            }
        }
        this.active = true;
        if (!this.baseReady && (block = AutoHitCrystalModule.mc.field_1765) instanceof class_3965) {
            hit = (class_3965)block;
            if (hit.method_17783() == class_239.class_240.field_1333) {
                return;
            }
            class_2680 state = AutoHitCrystalModule.mc.field_1687.method_8320(hit.method_17777());
            if (state.method_26204() == class_2246.field_10540) {
                this.baseReady = true;
            } else {
                if (state.method_26204() == class_2246.field_23152 && (Integer)state.method_11654((class_2769)class_4969.field_23153) != 0) {
                    return;
                }
                if (!AutoHitCrystalModule.mc.field_1724.method_24518(class_1802.field_8281)) {
                    if (this.switchCooldown > 0) {
                        --this.switchCooldown;
                        return;
                    }
                    this.switchCooldown = this.switchDelay.getIntValue();
                    Inventory.selectHotbarItem(mc, class_1802.field_8281);
                    return;
                }
                if (this.placeCooldown > 0) {
                    --this.placeCooldown;
                    return;
                }
                if (AutoHitCrystalModule.mc.field_1761.method_2896(AutoHitCrystalModule.mc.field_1724, class_1268.field_5808, hit).method_23665()) {
                    AutoHitCrystalModule.mc.field_1724.method_6104(class_1268.field_5808);
                }
                this.placeCooldown = this.placeDelay.getIntValue();
                this.baseReady = true;
            }
        }
        if (!this.baseReady) {
            return;
        }
        if (!AutoHitCrystalModule.mc.field_1724.method_24518(class_1802.field_8301) && !this.selectedCrystal) {
            if (this.switchCooldown > 0) {
                --this.switchCooldown;
                return;
            }
            this.selectedCrystal = Inventory.selectHotbarItem(mc, class_1802.field_8301);
            this.switchCooldown = this.switchDelay.getIntValue();
            return;
        }
        if (AutoHitCrystalModule.mc.field_1724.method_24518(class_1802.field_8301) && (crystal = Combat.find(AutoCrystalModule.class)) != null && !crystal.isActive()) {
            crystal.tick(null);
        }
    }

    @Override
    public void use(Action event) {
        if (!this.active || AutoHitCrystalModule.mc.field_1724 == null) {
            return;
        }
        class_1799 main = AutoHitCrystalModule.mc.field_1724.method_6047();
        if ((main.method_31574(class_1802.field_8301) || main.method_31574(class_1802.field_8281)) && !Combat.pressed((Integer)this.activateKey.get())) {
            event.cancel();
        }
    }

    @Override
    public void attack(Action event) {
        if (this.active && AutoHitCrystalModule.mc.field_1724 != null && AutoHitCrystalModule.mc.field_1724.method_6047().method_31574(class_1802.field_8301) && !Combat.pressed((Integer)this.activateKey.get())) {
            event.cancel();
        }
    }
}

