/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_243
 *  net.minecraft.class_304
 *  net.minecraft.class_3532
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_746
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.InventoryUtils;
import dev.sober.combat.ItemUtils;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.StringSetting;
import java.util.Comparator;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_746;

public final class MaceBomberModule
extends SoberModule {
    private final EnumSetting priority;
    private final StringSetting targetName;
    private final BoolSetting ignoreFriends;
    private Phase phase = Phase.IDLE;
    private class_1657 target;
    private class_243 lastTargetPosition;
    private class_243 targetVelocity = class_243.field_1353;
    private int ticks;
    private float desiredYaw;
    private float desiredPitch;
    private float smoothing = 0.5f;
    private boolean rotating;

    public MaceBomberModule() {
        super("Mace Bomber", "Track a target in flight and switch for a mace strike");
        this.group("Options");
        this.priority = this.choice("Priority", TargetPriority.Nearest);
        this.targetName = this.text("Target name");
        this.ignoreFriends = this.flag("Ignore friends", true);
        this.excluded = this.text("Skip players");
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.reset();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.reset();
    }

    private void reset() {
        this.phase = Phase.IDLE;
        this.target = null;
        this.lastTargetPosition = null;
        this.targetVelocity = class_243.field_1353;
        this.ticks = 0;
        this.rotating = false;
    }

    private void transition(Phase next) {
        this.phase = next;
        this.ticks = 0;
    }

    @Override
    public void tick(Action event) {
        if (MaceBomberModule.mc.field_1724 == null || MaceBomberModule.mc.field_1687 == null || MaceBomberModule.mc.field_1755 != null) {
            return;
        }
        ++this.ticks;
        switch (this.phase.ordinal()) {
            case 0: {
                this.idle();
                break;
            }
            case 1: {
                this.circle();
                break;
            }
            case 2: {
                this.strike();
            }
        }
    }

    @Override
    public void frame(Action event) {
        if (MaceBomberModule.mc.field_1724 == null || MaceBomberModule.mc.field_1687 == null || !this.rotating) {
            return;
        }
        MaceBomberModule.mc.field_1724.method_36456(MaceBomberModule.mc.field_1724.method_36454() + class_3532.method_15393((float)(this.desiredYaw - MaceBomberModule.mc.field_1724.method_36454())) * this.smoothing);
        MaceBomberModule.mc.field_1724.method_36457(MaceBomberModule.mc.field_1724.method_36455() + class_3532.method_15393((float)(this.desiredPitch - MaceBomberModule.mc.field_1724.method_36455())) * this.smoothing);
    }

    private void idle() {
        this.rotating = false;
        if (!MaceBomberModule.mc.field_1724.method_24828() && MaceBomberModule.mc.field_1724.method_6128()) {
            this.target = this.findTarget();
            if (this.target != null) {
                this.transition(Phase.CIRCLING);
            }
        }
    }

    private void circle() {
        float pitch;
        float yaw;
        if (MaceBomberModule.mc.field_1724.method_24828()) {
            this.reset();
            return;
        }
        if (!MaceBomberModule.mc.field_1724.method_6128()) {
            this.transition(Phase.STRIKING);
            return;
        }
        this.target = this.findTarget();
        if (this.target == null) {
            this.transition(Phase.IDLE);
            return;
        }
        this.trackTarget();
        class_243 playerPosition = MaceBomberModule.mc.field_1724.method_73189();
        class_243 targetPosition = this.target.method_73189();
        class_243 velocity = MaceBomberModule.mc.field_1724.method_18798();
        double height = playerPosition.field_1351 - targetPosition.field_1351;
        double distance = MaceBomberModule.horizontalDistance(playerPosition, targetPosition);
        double speed = velocity.method_37267();
        double fallTicks = Math.sqrt(2.0 * Math.max(height, 1.0) / 0.08);
        class_243 landing = new class_243(playerPosition.field_1352 + velocity.field_1352 * fallTicks * 0.7, targetPosition.field_1351, playerPosition.field_1350 + velocity.field_1350 * fallTicks * 0.7);
        class_243 targetLanding = targetPosition.method_1031(this.targetVelocity.field_1352 * fallTicks, 0.0, this.targetVelocity.field_1350 * fallTicks);
        double landingDistance = MaceBomberModule.horizontalDistance(landing, targetLanding);
        if (landingDistance < 2.5 && height > 5.0 && height < 14.0) {
            this.swapToChestArmor();
            this.selectMace();
            this.transition(Phase.STRIKING);
            return;
        }
        if (distance > 15.0 || distance > 8.0 && speed < 0.5) {
            double lead = Math.min(speed > 0.2 ? distance / speed : 40.0, 50.0);
            class_243 ahead = targetPosition.method_1031(this.targetVelocity.field_1352 * lead, 0.0, this.targetVelocity.field_1350 * lead);
            yaw = (float)Math.toDegrees(Math.atan2(ahead.field_1350 - playerPosition.field_1350, ahead.field_1352 - playerPosition.field_1352)) - 90.0f;
            double leadDistance = MaceBomberModule.horizontalDistance(playerPosition, ahead);
            pitch = leadDistance > 40.0 ? 20.0f : (leadDistance > 25.0 ? 30.0f : (leadDistance > 15.0 ? 40.0f : 50.0f));
        } else {
            yaw = (float)Math.toDegrees(Math.atan2(targetLanding.field_1350 - landing.field_1350, targetLanding.field_1352 - landing.field_1352)) - 90.0f;
            float f = speed > 1.0 ? 75.0f : (speed > 0.6 ? 65.0f : (pitch = speed > 0.3 ? 55.0f : 45.0f));
            if (landingDistance > 8.0 && speed < 0.4) {
                pitch = 35.0f;
            }
        }
        this.smoothing = (float)class_3532.method_15350((double)(0.3 + speed * 0.2), (double)0.3, (double)0.6);
        this.desiredYaw = yaw;
        this.desiredPitch = pitch;
        this.rotating = true;
        if (this.ticks > 400) {
            this.swapToChestArmor();
            this.transition(Phase.STRIKING);
        }
    }

    private void strike() {
        if (MaceBomberModule.mc.field_1724.method_6128()) {
            this.swapToChestArmor();
        }
        this.target = this.findTarget();
        this.selectMace();
        this.trackTarget();
        if (this.target != null && !this.target.method_29504() && !this.target.method_31481()) {
            class_243 position = MaceBomberModule.mc.field_1724.method_73189();
            class_243 destination = this.target.method_73189();
            double time = Math.min((position.field_1351 - destination.field_1351) / Math.max(Math.abs(MaceBomberModule.mc.field_1724.method_18798().field_1351), 0.5), 20.0);
            this.aim(destination.method_1031(this.targetVelocity.field_1352 * time, (double)(this.target.method_17682() / 2.0f), this.targetVelocity.field_1350 * time));
        }
        class_304.method_1420((class_3675.class_306)class_3675.class_307.field_1672.method_1447(0));
        if (MaceBomberModule.mc.field_1724.method_24828()) {
            this.reset();
        }
    }

    private void aim(class_243 position) {
        class_243 delta = position.method_1020(MaceBomberModule.mc.field_1724.method_33571());
        this.desiredYaw = (float)Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0f;
        this.desiredPitch = class_3532.method_15363((float)((float)(-Math.toDegrees(Math.atan2(delta.field_1351, Math.sqrt(delta.field_1352 * delta.field_1352 + delta.field_1350 * delta.field_1350))))), (float)-90.0f, (float)90.0f);
        this.smoothing = delta.method_1033() < 5.0 ? 0.7f : 0.5f;
        this.rotating = true;
    }

    private void swapToChestArmor() {
        if (!MaceBomberModule.mc.field_1724.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) || MaceBomberModule.mc.field_1761 == null) {
            return;
        }
        int armor = -1;
        for (int slot = 0; slot < 9; ++slot) {
            if (!ItemUtils.isChestArmor(MaceBomberModule.mc.field_1724.method_31548().method_5438(slot).method_7909())) continue;
            armor = slot;
            break;
        }
        if (armor == -1) {
            return;
        }
        int selected = MaceBomberModule.mc.field_1724.method_31548().method_67532();
        MaceBomberModule.mc.field_1724.method_31548().method_61496(armor);
        try {
            MaceBomberModule.mc.field_1761.method_2919((class_1657)MaceBomberModule.mc.field_1724, class_1268.field_5808);
        }
        finally {
            MaceBomberModule.mc.field_1724.method_31548().method_61496(selected);
        }
    }

    private boolean selectMace() {
        return MaceBomberModule.mc.field_1724.method_6047().method_31574(class_1802.field_49814) || InventoryUtils.selectHotbarItem(class_1802.field_49814);
    }

    private void trackTarget() {
        if (this.target == null) {
            return;
        }
        class_243 position = this.target.method_73189();
        if (this.lastTargetPosition != null) {
            this.targetVelocity = position.method_1020(this.lastTargetPosition);
        }
        this.lastTargetPosition = position;
    }

    private boolean eligible(class_1657 candidate) {
        if (candidate == MaceBomberModule.mc.field_1724 || candidate.method_29504() || candidate.method_31481()) {
            return false;
        }
        return (Boolean)this.ignoreFriends.get() == false || !this.skip(candidate);
    }

    private class_1657 findTarget() {
        if (this.priority.get() == TargetPriority.Named) {
            String name = (String)this.targetName.get();
            if (name == null || name.isEmpty()) {
                return null;
            }
            return MaceBomberModule.mc.field_1687.method_18456().stream().filter(this::eligible).filter(player -> player.method_5477().getString().equalsIgnoreCase(name)).findFirst().orElse(null);
        }
        return MaceBomberModule.mc.field_1687.method_18456().stream().filter(this::eligible).min(Comparator.comparingDouble(arg_0 -> ((class_746)MaceBomberModule.mc.field_1724).method_5739(arg_0))).orElse(null);
    }

    private static double horizontalDistance(class_243 from, class_243 to) {
        double x = from.field_1352 - to.field_1352;
        double z = from.field_1350 - to.field_1350;
        return Math.sqrt(x * x + z * z);
    }

    public static enum Phase {
        IDLE,
        CIRCLING,
        STRIKING;

    }

    public static enum TargetPriority {
        Nearest,
        Named;

    }
}

