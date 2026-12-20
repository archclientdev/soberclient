/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_1890
 *  net.minecraft.class_1893
 *  net.minecraft.class_2378
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2680
 *  net.minecraft.class_3965
 *  net.minecraft.class_6880
 *  net.minecraft.class_7924
 */
package dev.sober.modules;

import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;
import net.minecraft.class_1799;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2378;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_3965;
import net.minecraft.class_6880;
import net.minecraft.class_7924;

public class AutoTool
extends Module {
    private final Setting<Boolean> switchBack = this.add(new BoolSetting("Switch Back", "Goes back to your old slot when you stop mining.", true));
    private final Setting<Boolean> antiBreak = this.add(new BoolSetting("Anti Break", "Never uses tools that are about to break.", true));
    private final Setting<Integer> minDurability = this.add(new IntSetting("Min Durability", "Durability a tool needs to still be used.", 10, 1, 100)).visible(this.antiBreak::get);
    private final Setting<Boolean> preferSilk = this.add(new BoolSetting("Prefer Silk Touch", "Takes silk touch tools when they mine just as fast.", false));
    private int previousSlot = -1;

    public AutoTool() {
        super("Auto Tool", "Switches to the best tool in your hotbar while mining.", Category.BASE_FINDING);
    }

    @Override
    public void onDisable() {
        this.restore();
    }

    @Override
    public void onGameLeft() {
        this.previousSlot = -1;
    }

    @Override
    public void onTick() {
        if (AutoTool.mc.field_1724 != null && AutoTool.mc.field_1687 != null && AutoTool.mc.field_1761 != null) {
            boolean bl;
            boolean bl2 = bl = AutoTool.mc.field_1690.field_1886.method_1434() && AutoTool.mc.field_1755 == null && AutoTool.mc.field_1765 != null && AutoTool.mc.field_1765.method_17783() == class_239.class_240.field_1332;
            if (bl && !AutoTool.mc.field_1724.method_68878()) {
                class_2680 class_26802 = AutoTool.mc.field_1687.method_8320(((class_3965)AutoTool.mc.field_1765).method_17777());
                if (!class_26802.method_26215()) {
                    int n;
                    int n2 = n = AutoTool.mc.field_1724.method_31548().method_67532();
                    double d = this.score(AutoTool.mc.field_1724.method_31548().method_5438(n), class_26802);
                    for (int i = 0; i < 9; ++i) {
                        double d2 = this.score(AutoTool.mc.field_1724.method_31548().method_5438(i), class_26802);
                        if (!(d2 > d + 0.001)) continue;
                        d = d2;
                        n2 = i;
                    }
                    if (n2 != n) {
                        if (this.previousSlot == -1) {
                            this.previousSlot = n;
                        }
                        AutoTool.mc.field_1724.method_31548().method_61496(n2);
                    }
                }
            } else {
                this.restore();
            }
        }
    }

    private double score(class_1799 class_17992, class_2680 class_26802) {
        class_2378 class_23782;
        int n;
        if (this.antiBreak.get().booleanValue() && class_17992.method_7963() && class_17992.method_7936() - class_17992.method_7919() <= this.minDurability.get()) {
            return -1.0;
        }
        double d = class_17992.method_7924(class_26802);
        if (d <= 1.0) {
            return class_17992.method_7963() ? 0.5 : 1.0;
        }
        if (class_17992.method_7951(class_26802)) {
            d += 1000.0;
        }
        if ((n = class_1890.method_8225((class_6880)(class_23782 = AutoTool.mc.field_1687.method_30349().method_30530(class_7924.field_41265)).method_46747(class_1893.field_9131), (class_1799)class_17992)) > 0) {
            d += (double)(n * n + 1);
        }
        if (this.preferSilk.get().booleanValue() && class_1890.method_8225((class_6880)class_23782.method_46747(class_1893.field_9099), (class_1799)class_17992) > 0) {
            d += 0.5;
        }
        return d;
    }

    private void restore() {
        if (this.previousSlot != -1 && this.switchBack.get().booleanValue() && AutoTool.mc.field_1724 != null) {
            AutoTool.mc.field_1724.method_31548().method_61496(this.previousSlot);
        }
        this.previousSlot = -1;
    }
}

