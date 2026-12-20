/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1802
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3966
 *  org.lwjgl.glfw.GLFW
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.combat.SoberModule;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.ItemSetting;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3966;
import org.lwjgl.glfw.GLFW;

public final class AimAssistModule
extends SoberModule {
    private final BoolSetting onlySlot;
    private final BoolSetting onlyItem;
    private final BoolSetting onLeftClick;
    private final BoolSetting stopVertical;
    private final BoolSetting stopHorizontal;
    private final BoolSetting filterFov;
    private final BoolSetting visibleOnly;
    private final BoolSetting horizontal;
    private final BoolSetting vertical;
    private final SoberModule.NumberOption slot;
    private final SoberModule.NumberOption radius;
    private final SoberModule.NumberOption fov;
    private final ItemSetting item;
    private final EnumSetting aimAt;
    private final SoberModule.RangeOption verticalSpeed;
    private final SoberModule.RangeOption horizontalSpeed;
    private float sampledVertical;
    private float sampledHorizontal;

    public AimAssistModule() {
        super("Aim Assist", "Track a nearby player with separate yaw and pitch speeds");
        this.group("Options");
        this.onlySlot = this.flag("Only slot", false);
        this.slot = this.number("Slot", 1.0, 9.0, 1.0, 1.0);
        this.onlyItem = this.flag("Only item", false);
        this.item = this.item("Item", class_1802.field_8802);
        this.onLeftClick = this.flag("On left click", false);
        this.aimAt = this.choice("Aim at", AimAt.Chest);
        this.stopVertical = this.flag("Stop vertical", true);
        this.stopHorizontal = this.flag("Stop horizontal", false);
        this.radius = this.number("Radius", 0.1, 64.0, 32.0, 0.1);
        this.fov = this.number("Fov", 5.0, 360.0, 180.0, 1.0);
        this.group("Timing");
        this.verticalSpeed = this.range("Vertical speed", 10.0, 0.1, 2.0, 4.0);
        this.horizontalSpeed = this.range("Horizontal speed", 10.0, 0.1, 2.0, 4.0);
        this.group("Options");
        this.filterFov = this.flag("Filter FOV", false);
        this.visibleOnly = this.flag("Visible only", false);
        this.horizontal = this.flag("Horizontal", true);
        this.vertical = this.flag("Vertical", true);
    }

    @Override
    public void onEnable() {
        this.sampledVertical = (float)this.verticalSpeed.sampleDouble();
        this.sampledHorizontal = (float)this.horizontalSpeed.sampleDouble();
    }

    @Override
    public void frame(Action event) {
        class_3966 hit;
        boolean looking;
        if (AimAssistModule.mc.field_1724 == null || AimAssistModule.mc.field_1687 == null || AimAssistModule.mc.field_1755 != null) {
            return;
        }
        if (((Boolean)this.onlySlot.get()).booleanValue() && AimAssistModule.mc.field_1724.method_31548().method_67532() != this.slot.getIntValue() - 1) {
            return;
        }
        if (((Boolean)this.onlyItem.get()).booleanValue() && AimAssistModule.mc.field_1724.method_6047().method_7909() != this.item.get()) {
            return;
        }
        if (((Boolean)this.onLeftClick.get()).booleanValue() && GLFW.glfwGetMouseButton((long)mc.method_22683().method_4490(), (int)0) != 1) {
            return;
        }
        class_1657 target = this.findTarget();
        if (target == null) {
            return;
        }
        double height = this.aimAt.get() == AimAt.Head ? 1.62 : (this.aimAt.get() == AimAt.Chest ? 1.0 : 0.5);
        float[] angles = this.anglesTo(target.method_73189().method_1031(0.0, height, 0.0));
        if (this.angleDistance(angles) > (double)this.fov.getIntValue() / 2.0) {
            return;
        }
        class_239 class_2392 = AimAssistModule.mc.field_1765;
        boolean bl = looking = class_2392 instanceof class_3966 && (hit = (class_3966)class_2392).method_17782() == target;
        if (!(!((Boolean)this.horizontal.get()).booleanValue() || ((Boolean)this.stopHorizontal.get()).booleanValue() && looking)) {
            AimAssistModule.mc.field_1724.method_36456(AimAssistModule.interpolateAngle(AimAssistModule.mc.field_1724.method_36454(), angles[0], this.sampledHorizontal / 50.0f));
        }
        if (!(!((Boolean)this.vertical.get()).booleanValue() || ((Boolean)this.stopVertical.get()).booleanValue() && looking)) {
            AimAssistModule.mc.field_1724.method_36457(AimAssistModule.interpolateAngle(AimAssistModule.mc.field_1724.method_36455(), angles[1], this.sampledVertical / 50.0f));
        }
    }

    private class_1657 findTarget() {
        class_1657 result = null;
        double nearest = this.radius.getDoubleValue();
        for (class_1657 candidate : AimAssistModule.mc.field_1687.method_18456()) {
            double distance;
            if (candidate == AimAssistModule.mc.field_1724 || candidate.method_29504() || candidate.method_6032() <= 0.0f || (distance = (double)AimAssistModule.mc.field_1724.method_5739((class_1297)candidate)) > this.radius.getDoubleValue() || ((Boolean)this.filterFov.get()).booleanValue() && this.angleDistance(this.anglesTo(candidate.method_73189().method_1031(0.0, 1.0, 0.0))) > (double)this.fov.getIntValue() / 2.0 || ((Boolean)this.visibleOnly.get()).booleanValue() && !this.visible(candidate) || !(distance < nearest)) continue;
            nearest = distance;
            result = candidate;
        }
        return result;
    }

    private boolean visible(class_1657 target) {
        return this.clearRay(target.method_33571()) || this.clearRay(target.method_73189().method_1031(0.0, 1.0, 0.0)) || this.clearRay(target.method_73189());
    }

    private boolean clearRay(class_243 to) {
        return AimAssistModule.mc.field_1687.method_17742(new class_3959(AimAssistModule.mc.field_1724.method_33571(), to, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)AimAssistModule.mc.field_1724)).method_17783() == class_239.class_240.field_1333;
    }

    private float[] anglesTo(class_243 to) {
        class_243 delta = to.method_1020(AimAssistModule.mc.field_1724.method_33571());
        return new float[]{(float)Math.toDegrees(Math.atan2(delta.field_1350, delta.field_1352)) - 90.0f, (float)(-Math.toDegrees(Math.atan2(delta.field_1351, Math.sqrt(delta.field_1352 * delta.field_1352 + delta.field_1350 * delta.field_1350))))};
    }

    private double angleDistance(float[] angles) {
        float yaw = class_3532.method_15393((float)(angles[0] - AimAssistModule.mc.field_1724.method_36454()));
        float pitch = angles[1] - AimAssistModule.mc.field_1724.method_36455();
        return Math.sqrt(yaw * yaw + pitch * pitch);
    }

    private static float interpolateAngle(float from, float to, float fraction) {
        return from + class_3532.method_15393((float)(to - from)) * fraction;
    }

    public static enum AimAt {
        Head,
        Chest,
        Legs;

    }
}

