/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1743
 *  net.minecraft.class_243
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Combat;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.KeySetting;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_243;

public final class ShieldBreakerModule
extends SoberModule {
    private final EnumSetting mode;
    private final KeySetting activateKey;
    private final BoolSetting switchBack;
    private final SoberModule.NumberOption switchDelay;
    private int previousSlot = -1;
    private int ticks;
    private boolean restoring;

    public ShieldBreakerModule() {
        super("Shield Breaker", "Switch to an axe against a blocking player");
        this.group("Options");
        this.mode = this.choice("Mode", Mode.Automatic);
        this.group("Controls");
        this.activateKey = this.key("Action key", -1);
        this.group("Options");
        this.switchBack = this.flag("Switch back", true);
        this.group("Timing");
        this.switchDelay = this.number("Switch delay", 0.0, 3.0, 0.0, 1.0);
    }

    @Override
    public void onEnable() {
        this.reset();
    }

    @Override
    public void onDisable() {
        this.reset();
    }

    private void reset() {
        this.previousSlot = -1;
        this.ticks = 0;
        this.restoring = false;
    }

    @Override
    public void tick(Action event) {
        class_1657 player;
        if (ShieldBreakerModule.mc.field_1724 == null || ShieldBreakerModule.mc.field_1761 == null) {
            return;
        }
        if (this.restoring && ((Boolean)this.switchBack.get()).booleanValue()) {
            if (this.ticks < this.switchDelay.getIntValue()) {
                ++this.ticks;
                return;
            }
            if (this.previousSlot != -1) {
                InventoryUtils.selectHotbarSlot(this.previousSlot);
            }
            this.reset();
            return;
        }
        if (this.mode.get() != Mode.Automatic && !Combat.pressed((Integer)this.activateKey.get())) {
            return;
        }
        class_1297 class_12972 = ShieldBreakerModule.mc.field_1692;
        if (!(class_12972 instanceof class_1657) || !(player = (class_1657)class_12972).method_6039() || this.behindShield(player)) {
            return;
        }
        if (((Boolean)this.switchBack.get()).booleanValue() && this.previousSlot == -1) {
            this.previousSlot = ShieldBreakerModule.mc.field_1724.method_31548().method_67532();
        }
        if (!InventoryUtils.selectItem(new Object[]{item -> item instanceof class_1743, 0L})) {
            return;
        }
        ShieldBreakerModule.mc.field_1761.method_2918((class_1657)ShieldBreakerModule.mc.field_1724, (class_1297)player);
        ShieldBreakerModule.mc.field_1724.method_6104(class_1268.field_5808);
        if (((Boolean)this.switchBack.get()).booleanValue() && this.previousSlot != -1) {
            this.restoring = true;
            this.ticks = 0;
        }
    }

    private boolean behindShield(class_1657 player) {
        class_243 towardUs = ShieldBreakerModule.mc.field_1724.method_73189().method_1020(player.method_73189()).method_1029();
        double yaw = Math.toRadians(player.method_36454());
        double pitch = Math.toRadians(player.method_36455());
        class_243 facing = new class_243(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch)).method_1029();
        return facing.method_1026(towardUs) < 0.0;
    }

    public static enum Mode {
        Automatic,
        Manual;

    }
}

