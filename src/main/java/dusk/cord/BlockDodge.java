/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dusk.cord;

import dusk.cord.FlightPlan;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

final class BlockDodge {
    private FlightPlan.Heading last;
    private int timer;
    private boolean blocked;
    private int climbTicks;

    BlockDodge() {
    }

    void reset() {
        this.climbTicks = 0;
        this.last = null;
        this.timer = 0;
        this.blocked = false;
    }

    boolean diverting() {
        return this.blocked || this.last != null;
    }

    boolean waterAhead(class_310 game, FlightPlan.Heading goal) {
        class_746 player = game.field_1724;
        class_243 v = player.method_18798();
        class_243 aim = class_243.method_1030((float)((float)goal.pitch()), (float)((float)goal.yaw()));
        double reach = Math.clamp(v.method_1033() * 21.0, 18.0, 54.0);
        if (this.wet(game, v.method_1029(), reach) || this.wet(game, aim, reach)) {
            this.climbTicks = 10;
        } else if (this.climbTicks > 0) {
            --this.climbTicks;
        }
        return this.climbTicks > 0;
    }

    private boolean wet(class_310 game, class_243 direction, double reach) {
        class_238 area;
        class_238 box = game.field_1724.method_5829().method_1009(0.45, 0.1, 0.45).method_1012(0.0, -4.0, 0.0);
        class_243 step = direction.method_1021(2.0);
        int i = 0;
        while ((double)i < reach && this.loaded(game, area = box.method_18804(step))) {
            if (game.field_1687.method_22345(area)) {
                return true;
            }
            box = box.method_997(step);
            i += 2;
        }
        return false;
    }

    private boolean loaded(class_310 game, class_238 box) {
        return game.field_1687.method_33597((int)Math.floor(box.field_1323), (int)Math.floor(box.field_1321), (int)Math.floor(box.field_1320), (int)Math.floor(box.field_1324));
    }

    boolean clearForBoost(class_310 game, boolean detour) {
        class_243 intended;
        class_746 player = game.field_1724;
        class_243 velocity = player.method_18798();
        class_243 look = player.method_5720();
        FlightPlan.Heading aim = new FlightPlan.Heading(player.method_36454(), player.method_36455());
        if (this.blocked) {
            return false;
        }
        if (this.last != null && look.method_1026(intended = class_243.method_1030((float)((float)this.last.pitch()), (float)((float)this.last.yaw()))) < 0.94) {
            return false;
        }
        double distance = 36.0;
        if (this.wet(game, look, distance) || this.scan(game, aim, velocity, distance) < distance || this.scan(game, aim, look, distance) < distance) {
            return false;
        }
        return velocity.method_1027() < 0.01 || !this.wet(game, velocity.method_1029(), 10.0);
    }

    FlightPlan.Heading choose(class_310 game, FlightPlan.Heading goal, double distance) {
        FlightPlan.Heading escape;
        if (this.timer-- > 0 && this.last != null && this.climbTicks == 0 && this.scan(game, this.last, game.field_1724.method_18798(), 24.0) >= 24.0) {
            return this.last;
        }
        class_746 player = game.field_1724;
        class_243 velocity = player.method_18798();
        double range = Math.min(distance, Math.clamp(velocity.method_1033() * 32.0, 36.0, 88.0));
        FlightPlan.Heading result = FlightPlan.select(goal, this.last, range, h -> this.climbTicks > 0 && h.pitch() > 0.0 ? 0.0 : this.scan(game, h, velocity, range));
        if (result == null && this.climbTicks > 0 && this.scan(game, escape = new FlightPlan.Heading(player.method_36454(), -38.0), class_243.field_1353, 8.0) >= 8.0) {
            result = escape;
        }
        if (result == null) {
            if (!this.blocked || player.field_6012 % 30 == 0) {
                game.field_1705.method_1758((class_2561)class_2561.method_43470((String)"Block Dodge: no clear route - steer manually"), false);
            }
            this.blocked = true;
            this.last = null;
            return null;
        }
        this.blocked = false;
        this.last = result.equals(goal) ? null : result;
        this.timer = 2;
        return result;
    }

    private double scan(class_310 game, FlightPlan.Heading h, class_243 velocity, double range) {
        class_638 level = game.field_1687;
        class_746 player = game.field_1724;
        class_238 box = player.method_5829().method_1009(0.35, 0.12, 0.35);
        class_243 desired = class_243.method_1030((float)((float)h.pitch()), (float)((float)h.yaw()));
        class_243 current = velocity.method_1029();
        double inertia = Math.clamp(velocity.method_1033() * 6.0, 2.0, 24.0);
        for (double d = 0.0; d < range; d += 2.0) {
            class_243 dir = current.method_35590(desired, Math.min(1.0, (d + 1.0) / inertia)).method_1029();
            if (dir.method_1027() < 0.5) {
                return d;
            }
            class_243 step = dir.method_1021(Math.min(2.0, range - d));
            class_238 sweep = box.method_18804(step);
            if (!this.loaded(game, sweep) || level.method_22345(sweep) || !level.method_8621().method_11966(sweep) || !level.method_52569((class_1297)player, sweep)) {
                return d;
            }
            box = box.method_997(step);
        }
        return range;
    }
}

