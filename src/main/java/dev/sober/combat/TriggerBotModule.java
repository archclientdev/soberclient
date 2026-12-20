/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1642
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1819
 *  net.minecraft.class_2246
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_3966
 *  net.minecraft.class_9334
 *  org.lwjgl.glfw.GLFW
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ItemSetting;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1642;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1819;
import net.minecraft.class_2246;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3966;
import net.minecraft.class_9334;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotModule
extends SoberModule {
    private final BoolSetting onLeftClick;
    private final BoolSetting checkShield;
    private final BoolSetting onlyCrit;
    private final BoolSetting whileAscending;
    private final BoolSetting allEntities;
    private final BoolSetting samePlayer;
    private final BoolSetting onlyItem;
    private final SoberModule.RangeOption hitDelay;
    private final ItemSetting item;
    private int cooldown;

    public TriggerBotModule() {
        super("Trigger Bot", "Attack a valid target under the crosshair");
        this.group("Options");
        this.onLeftClick = this.flag("On left click", false);
        this.group("Timing");
        this.hitDelay = this.range("Hit delay", 20.0, 1.0, 9.0, 11.0);
        this.group("Options");
        this.checkShield = this.flag("Check shield", false);
        this.onlyCrit = this.flag("Only crit", false);
        this.whileAscending = this.flag("While ascending", false);
        this.allEntities = this.flag("All entities", false);
        this.samePlayer = this.flag("Same player", false);
        this.onlyItem = this.flag("Only item", false);
        this.item = this.item("Item", class_1802.field_8162);
        this.excluded = this.text("Skip players");
    }

    private boolean mousePressed(int button) {
        return GLFW.glfwGetMouseButton((long)mc.method_22683().method_4490(), (int)button) == 1;
    }

    private static boolean foodOrShield(class_1799 stack) {
        return stack.method_7909().method_57347().method_57832(class_9334.field_50075) || stack.method_7909() instanceof class_1819;
    }

    private boolean behindShield(class_1657 target) {
        class_243 towardUs = TriggerBotModule.mc.field_1724.method_73189().method_1020(target.method_73189()).method_1029();
        double yaw = Math.toRadians(target.method_36454());
        double pitch = Math.toRadians(target.method_36455());
        class_243 facing = new class_243(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).method_1029();
        return facing.method_1026(towardUs) < 0.0;
    }

    @Override
    public void tick(Action event) {
        class_1657 player;
        class_239 class_2392;
        if (this.cooldown > 0) {
            --this.cooldown;
            return;
        }
        if (TriggerBotModule.mc.field_1755 != null || TriggerBotModule.mc.field_1724 == null || TriggerBotModule.mc.field_1761 == null) {
            return;
        }
        if (((Boolean)this.onlyItem.get()).booleanValue() && TriggerBotModule.mc.field_1724.method_6047().method_7909() != this.item.get()) {
            return;
        }
        if (((Boolean)this.onLeftClick.get()).booleanValue() && !this.mousePressed(0)) {
            return;
        }
        if ((TriggerBotModule.foodOrShield(TriggerBotModule.mc.field_1724.method_6047()) || TriggerBotModule.foodOrShield(TriggerBotModule.mc.field_1724.method_6079())) && this.mousePressed(1)) {
            return;
        }
        if (!((Boolean)this.whileAscending.get()).booleanValue()) {
            if (!TriggerBotModule.mc.field_1724.method_24828() && TriggerBotModule.mc.field_1724.method_18798().field_1351 > 0.0 && !TriggerBotModule.mc.field_1724.method_52535() && TriggerBotModule.mc.field_1724.method_55667().method_26204() != class_2246.field_10343) {
                return;
            }
            if (!TriggerBotModule.mc.field_1724.method_24828() && TriggerBotModule.mc.field_1724.field_6017 <= 0.0) {
                return;
            }
        }
        if (!((class_2392 = TriggerBotModule.mc.field_1765) instanceof class_3966)) {
            return;
        }
        class_3966 hit = (class_3966)class_2392;
        class_1297 target = hit.method_17782();
        if (TriggerBotModule.mc.field_1724.method_6052() != null && ((Boolean)this.samePlayer.get()).booleanValue() && target != TriggerBotModule.mc.field_1724.method_6052()) {
            return;
        }
        if (!(target instanceof class_1657 || target instanceof class_1642 || ((Boolean)this.allEntities.get()).booleanValue())) {
            return;
        }
        if (target instanceof class_1657 && this.skip(player = (class_1657)target)) {
            return;
        }
        if (target instanceof class_1657) {
            player = (class_1657)target;
            if (((Boolean)this.checkShield.get()).booleanValue() && player.method_6039() && !this.behindShield(player)) {
                return;
            }
        }
        if (((Boolean)this.onlyCrit.get()).booleanValue() && TriggerBotModule.mc.field_1724.field_6017 <= 0.0) {
            return;
        }
        TriggerBotModule.mc.field_1761.method_2918((class_1657)TriggerBotModule.mc.field_1724, target);
        TriggerBotModule.mc.field_1724.method_6104(class_1268.field_5808);
        this.cooldown = this.hitDelay.sampleInt();
    }

    @Override
    public void attack(Action event) {
        if (!this.mousePressed(0)) {
            event.cancel();
        }
    }
}

