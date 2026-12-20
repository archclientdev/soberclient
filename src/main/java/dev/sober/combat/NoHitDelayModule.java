/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1802
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_3965
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BlockListSetting;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ItemSetting;
import java.util.Set;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_3965;

public final class NoHitDelayModule
extends SoberModule {
    private final BoolSetting onlyItem;
    private final ItemSetting item;
    private final BoolSetting air;
    private final BoolSetting blocks;
    private final BlockListSetting whitelist;

    public NoHitDelayModule() {
        super("No Hit Delay", "Filter missed attacks and block swings");
        this.group("Options");
        this.onlyItem = this.flag("Only item", true);
        this.item = this.item("Item", class_1802.field_8162);
        this.air = this.flag("Air", true);
        this.blocks = this.flag("Blocks", false);
        this.whitelist = this.blocks("Allowed blocks");
    }

    private boolean matchesItem() {
        return NoHitDelayModule.mc.field_1724 != null && ((Boolean)this.onlyItem.get() == false || NoHitDelayModule.mc.field_1724.method_6047().method_7909() == this.item.get());
    }

    private boolean cancelBlockAction() {
        class_239 class_2392;
        if (!((Boolean)this.blocks.get()).booleanValue()) {
            return false;
        }
        if (((Set)this.whitelist.get()).isEmpty()) {
            return true;
        }
        if (NoHitDelayModule.mc.field_1687 != null && (class_2392 = NoHitDelayModule.mc.field_1765) instanceof class_3965) {
            class_3965 hit = (class_3965)class_2392;
            return !((Set)this.whitelist.get()).contains(NoHitDelayModule.mc.field_1687.method_8320(hit.method_17777()).method_26204());
        }
        return true;
    }

    @Override
    public void attack(Action event) {
        if (!this.matchesItem() || NoHitDelayModule.mc.field_1765 == null) {
            return;
        }
        switch (NoHitDelayModule.mc.field_1765.method_17783()) {
            case field_1333: {
                if (!((Boolean)this.air.get()).booleanValue()) break;
                event.cancel();
                break;
            }
            case field_1332: {
                if (!this.cancelBlockAction()) break;
                event.cancel();
                break;
            }
        }
    }

    @Override
    public void mine(Action event) {
        if (this.matchesItem() && NoHitDelayModule.mc.field_1765 != null && NoHitDelayModule.mc.field_1765.method_17783() == class_239.class_240.field_1332 && this.cancelBlockAction()) {
            event.cancel();
        }
    }
}

