/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1792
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
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1893;
import net.minecraft.class_3489;
import net.minecraft.class_5321;

public final class SpearSwapModule
extends SoberModule {
    private static final class_1792[] SPEARS = new class_1792[]{class_1802.field_63390, class_1802.field_63389, class_1802.field_63387, class_1802.field_63388, class_1802.field_63386, class_1802.field_63385, class_1802.field_63384};
    private final BoolSetting lunge;
    private final BoolSetting sharpness;
    private final BoolSetting onlySword;
    private final BoolSetting onlyAxe;
    private final BoolSetting switchBack;
    private final SoberModule.NumberOption switchDelay;
    private boolean restoring;
    private int previousSlot = -1;
    private int restoreTicks;

    public SpearSwapModule() {
        super("Spear Swap", "Switch to a spear for an attack");
        this.group("Options");
        this.lunge = this.flag("Lunge", true);
        this.sharpness = this.flag("Sharpness", false);
        this.onlySword = this.flag("Only sword", false);
        this.onlyAxe = this.flag("Only axe", false);
        this.switchBack = this.flag("Switch back", true);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 20.0, 1.0, 1.0);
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

    private boolean holdingSpear() {
        for (class_1792 item : SPEARS) {
            if (!SpearSwapModule.mc.field_1724.method_6047().method_31574(item)) continue;
            return true;
        }
        return false;
    }

    @Override
    public void attack(Action event) {
        boolean selected;
        if (SpearSwapModule.mc.field_1724 == null || this.holdingSpear()) {
            return;
        }
        class_1799 hand = SpearSwapModule.mc.field_1724.method_6047();
        boolean sword = hand.method_31573(class_3489.field_42611);
        boolean axe = hand.method_31573(class_3489.field_42612);
        if ((Boolean)this.onlySword.get() != false && (Boolean)this.onlyAxe.get() != false ? !sword && !axe : (Boolean)this.onlySword.get() != false && !sword || (Boolean)this.onlyAxe.get() != false && !axe) {
            return;
        }
        if (this.previousSlot == -1) {
            this.previousSlot = SpearSwapModule.mc.field_1724.method_31548().method_67532();
        }
        boolean bl = selected = (Boolean)this.lunge.get() != false && this.selectEnchanted((class_5321<class_1887>)class_1893.field_63420);
        if (!selected && ((Boolean)this.sharpness.get()).booleanValue()) {
            selected = this.selectEnchanted((class_5321<class_1887>)class_1893.field_9118);
        }
        if (!selected) {
            for (class_1792 item : SPEARS) {
                if (InventoryUtils.selectHotbarItem(item)) break;
            }
        }
        this.restoring = true;
    }

    private boolean selectEnchanted(class_5321<class_1887> enchantment) {
        return InventoryUtils.selectStack(new Object[]{stack -> {
            boolean spear = false;
            for (class_1792 item : SPEARS) {
                if (!stack.method_31574(item)) continue;
                spear = true;
                break;
            }
            return spear && ItemUtils.hasEnchantment(stack, enchantment);
        }, 0L});
    }

    @Override
    public void tick(Action event) {
        if (SpearSwapModule.mc.field_1755 != null || SpearSwapModule.mc.field_1724 == null || !this.restoring) {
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

