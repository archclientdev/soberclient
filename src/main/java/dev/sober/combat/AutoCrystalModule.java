/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1511
 *  net.minecraft.class_1621
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.Combat;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.KeySetting;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import net.minecraft.class_3966;

public final class AutoCrystalModule
extends SoberModule {
    private final KeySetting activateKey;
    private final BoolSetting stopOnKill;
    private final SoberModule.NumberOption placeDelay;
    private final SoberModule.NumberOption breakDelay;
    private int placeCooldown;
    private int breakCooldown;

    public AutoCrystalModule() {
        super("Auto Crystal", "Place or break crystals under the crosshair");
        this.group("Controls");
        this.activateKey = this.key("Action key", 1);
        this.group("Options");
        this.stopOnKill = this.flag("Stop on kill", false);
        this.group("Timing");
        this.placeDelay = this.number("Place delay", 0.0, 20.0, 0.0, 1.0);
        this.breakDelay = this.number("Break delay", 0.0, 20.0, 0.0, 1.0);
    }

    private void resetCooldowns() {
        this.placeCooldown = 0;
        this.breakCooldown = 0;
    }

    @Override
    public void onEnable() {
        this.resetCooldowns();
        super.onEnable();
    }

    private boolean nearbyPlayerDied() {
        return AutoCrystalModule.mc.field_1687.method_18456().parallelStream().filter(player -> player != AutoCrystalModule.mc.field_1724).filter(player -> player.method_5858((class_1297)AutoCrystalModule.mc.field_1724) <= 36.0).anyMatch(player -> player.method_29504());
    }

    private boolean crystalBase(class_2338 position) {
        class_2248 block = AutoCrystalModule.mc.field_1687.method_8320(position).method_26204();
        return block == class_2246.field_10540 || block == class_2246.field_9987;
    }

    private boolean placeable(class_2338 base) {
        class_2338 position = base.method_10084();
        if (!AutoCrystalModule.mc.field_1687.method_22347(position)) {
            return false;
        }
        double x = position.method_10263();
        double y = position.method_10264();
        double z = position.method_10260();
        return AutoCrystalModule.mc.field_1687.method_8335(null, new class_238(x, y, z, x + 1.0, y + 2.0, z + 1.0)).isEmpty();
    }

    @Override
    public void tick(Action event) {
        if (AutoCrystalModule.mc.field_1755 != null || AutoCrystalModule.mc.field_1724 == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1761 == null) {
            return;
        }
        if (((Boolean)this.stopOnKill.get()).booleanValue() && this.nearbyPlayerDied()) {
            return;
        }
        if (this.placeCooldown > 0) {
            --this.placeCooldown;
        }
        if (this.breakCooldown > 0) {
            --this.breakCooldown;
        }
        if (AutoCrystalModule.mc.field_1724.method_6115()) {
            return;
        }
        int key = (Integer)this.activateKey.get();
        if (key != -1 && !Combat.pressed(key)) {
            this.resetCooldowns();
            return;
        }
        if (AutoCrystalModule.mc.field_1724.method_6047().method_7909() != class_1802.field_8301) {
            return;
        }
        class_239 class_2392 = AutoCrystalModule.mc.field_1765;
        if (class_2392 instanceof class_3965) {
            class_3965 hit = (class_3965)class_2392;
            this.placeCrystal(hit);
        } else {
            class_2392 = AutoCrystalModule.mc.field_1765;
            if (class_2392 instanceof class_3966) {
                class_3966 hit = (class_3966)class_2392;
                this.breakCrystal(hit);
            }
        }
    }

    private void placeCrystal(class_3965 hit) {
        if (hit.method_17783() != class_239.class_240.field_1332 || this.placeCooldown > 0) {
            return;
        }
        class_2338 base = hit.method_17777();
        if (!this.crystalBase(base) || !this.placeable(base)) {
            return;
        }
        if (AutoCrystalModule.mc.field_1761.method_2896(AutoCrystalModule.mc.field_1724, class_1268.field_5808, hit).method_23665()) {
            AutoCrystalModule.mc.field_1724.method_6104(class_1268.field_5808);
        }
        this.placeCooldown = this.placeDelay.getIntValue();
    }

    private void breakCrystal(class_3966 hit) {
        if (this.breakCooldown > 0) {
            return;
        }
        class_1297 target = hit.method_17782();
        if (!(target instanceof class_1511) && !(target instanceof class_1621)) {
            return;
        }
        AutoCrystalModule.mc.field_1761.method_2918((class_1657)AutoCrystalModule.mc.field_1724, target);
        AutoCrystalModule.mc.field_1724.method_6104(class_1268.field_5808);
        this.breakCooldown = this.breakDelay.getIntValue();
    }

    @Override
    public void use(Action event) {
        class_3965 hit;
        if (AutoCrystalModule.mc.field_1724 == null || AutoCrystalModule.mc.field_1687 == null || AutoCrystalModule.mc.field_1724.method_6047().method_7909() != class_1802.field_8301) {
            return;
        }
        class_239 class_2392 = AutoCrystalModule.mc.field_1765;
        if (class_2392 instanceof class_3965 && (hit = (class_3965)class_2392).method_17783() == class_239.class_240.field_1332 && this.crystalBase(hit.method_17777())) {
            event.cancel();
        }
    }
}

