/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_2248
 */
package dev.sober.combat;

import dev.sober.combat.Action;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.BlockListSetting;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.ItemSetting;
import dev.sober.setting.KeySetting;
import dev.sober.setting.Setting;
import dev.sober.setting.StringSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

abstract class SoberModule
extends Module {
    StringSetting excluded;

    SoberModule(String name, String description) {
        super(name, description, Category.COMBAT);
    }

    boolean skip(class_1657 p) {
        for (String n : ((String)this.excluded.get()).split(",")) {
            if (!n.trim().equalsIgnoreCase(p.method_5477().getString())) continue;
            return true;
        }
        return false;
    }

    <T, S extends Setting<T>> S option(S s) {
        this.add(s);
        return s;
    }

    BoolSetting flag(String n, boolean d) {
        return this.option(new BoolSetting(n, this.description + " / " + n, d));
    }

    KeySetting key(String n, int d) {
        return this.option(new KeySetting(n, "Hold to activate. Default 1 means right mouse.", d));
    }

    ItemSetting item(String n, class_1792 i) {
        return this.option(new ItemSetting(n, "Choose an item", i));
    }

    BlockListSetting blocks(String n) {
        return this.option(new BlockListSetting(n, "Allow normal mining for these blocks", new class_2248[0]));
    }

    StringSetting text(String n) {
        return this.option(new StringSetting(n, n.equals("Skip players") ? "Comma-separated player names" : n, ""));
    }

    <E extends Enum<E>> EnumSetting<E> choice(String n, E v) {
        return this.option(new EnumSetting<E>(n, this.description, v));
    }

    NumberOption number(String n, double min, double max, double val, double step) {
        int k = (int)Math.round(1.0 / step);
        return new NumberOption(this.option(new IntSetting(n + (String)(k == 1 ? "" : " x" + k), (String)(k == 1 ? n : "Divide value by " + k), (int)Math.round(val * (double)k), (int)Math.round(min * (double)k), (int)Math.round(max * (double)k))), k);
    }

    RangeOption range(String n, double max, double step, double a, double b) {
        return new RangeOption(this.number(n + " min", 0.0, max, a, step), this.number(n + " max", 0.0, max, b, step));
    }

    public void tick(Action e) {
    }

    public void frame(Action e) {
    }

    public void pop(Action e) {
    }

    public void attack(Action e) {
    }

    public void use(Action e) {
    }

    public void mine(Action e) {
    }

    public void margin(Action e) {
    }

    public void packet(Action e) {
    }

    record NumberOption(IntSetting slider, int factor) {
        double getDoubleValue() {
            return (double)((Integer)this.slider.get()).intValue() / (double)this.factor;
        }

        int getIntValue() {
            return (int)this.getDoubleValue();
        }
    }

    record RangeOption(NumberOption a, NumberOption b) {
        double sampleDouble() {
            double x = this.a.getDoubleValue();
            return x + Math.random() * (this.b.getDoubleValue() - x);
        }

        int sampleInt() {
            int x = this.a.getIntValue();
            int y = this.b.getIntValue();
            return ThreadLocalRandom.current().nextInt(Math.min(x, y), Math.max(x, y) + 1);
        }
    }
}

