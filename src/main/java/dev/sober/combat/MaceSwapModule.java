/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_1893
 *  net.minecraft.class_3489
 *  net.minecraft.class_5321
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.ItemUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_3489;
import net.minecraft.class_5321;

public final class MaceSwapModule
extends SoberModule {
    private final BoolSetting windBurst;
    private final BoolSetting breach;
    private final BoolSetting onlySword;
    private final BoolSetting onlyAxe;
    private final BoolSetting switchBack;
    private final SoberModule.NumberOption switchDelay;
    private boolean restoring;
    private int previousSlot = -1;
    private int restoreTicks;

    public MaceSwapModule() {
        super("Mace Swap", "Equip a mace during a falling attack");
        this.group("Options");
        this.windBurst = this.flag("Wind burst", true);
        this.breach = this.flag("Breach", true);
        this.onlySword = this.flag("Only sword", false);
        this.onlyAxe = this.flag("Only axe", false);
        this.switchBack = this.flag("Switch back", true);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 0.0, 1.0);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    private void reset() {
        this.previousSlot = -1;
        this.restoreTicks = 0;
        this.restoring = false;
    }

    @Override
    public void attack(Action event) {
        if (MaceSwapModule.mc.field_1724 == null) {
            return;
        }
        class_1799 hand = MaceSwapModule.mc.field_1724.method_6047();
        boolean sword = hand.method_31573(class_3489.field_42611);
        boolean axe = hand.method_31573(class_3489.field_42612);
        if ((Boolean)this.onlySword.get() != false && (Boolean)this.onlyAxe.get() != false ? !sword && !axe : (Boolean)this.onlySword.get() != false && !sword || (Boolean)this.onlyAxe.get() != false && !axe) {
            return;
        }
        if (this.previousSlot == -1) {
            this.previousSlot = MaceSwapModule.mc.field_1724.method_31548().method_67532();
        }
        if (this.windBurst.get() == this.breach.get()) {
            InventoryUtils.selectHotbarItem(class_1802.field_49814);
        } else if (((Boolean)this.windBurst.get()).booleanValue()) {
            InventoryUtils.selectStack(new Object[]{stack -> ItemUtils.hasEnchantment(stack, (class_5321<class_1887>)class_1893.field_50159), 0L});
        } else {
            InventoryUtils.selectStack(new Object[]{stack -> ItemUtils.hasEnchantment(stack, (class_5321<class_1887>)class_1893.field_50158), 0L});
        }
        this.restoring = true;
    }

    @Override
    public void tick(Action event) {
        if (MaceSwapModule.mc.field_1755 != null || MaceSwapModule.mc.field_1724 == null || !this.restoring) {
            return;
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
}

