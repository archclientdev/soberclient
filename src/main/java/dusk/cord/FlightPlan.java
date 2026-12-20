/*
 * Decompiled with CFR 0.152.
 */
package dusk.cord;

final class FlightPlan {
    FlightPlan() {
    }

    static double wrap(double degrees) {
        return degrees - 360.0 * Math.floor((degrees + 180.0) / 360.0);
    }

    static double cruise(double error, double verticalSpeed) {
        return Math.clamp(-2.0 - error * 1.55 + verticalSpeed * 13.0, -26.0, 17.0);
    }

    static double ease(double error, double rate, double limit) {
        double desired = Math.clamp(error * 0.24, -limit, limit);
        double next = rate + Math.clamp(desired - rate, -limit * 0.22, limit * 0.22);
        return Math.copySign(Math.min(Math.abs(error), Math.max(0.0, next * Math.signum(error))), error);
    }

    static boolean detourBoost(double speed, long now, long lastUse) {
        return speed < 1.15 && (lastUse == 0L || now - lastUse >= 1000000000L);
    }

    static boolean needsRocket(double speed, long now, long cooldown, double remaining) {
        return speed < 0.9 && now >= cooldown && remaining >= 25.0;
    }

    static Heading select(Heading goal, Heading last, double range, Probe probe) {
        double direct = probe.clear(goal);
        if (direct >= range) {
            return goal;
        }
        Heading best = null;
        double score = Double.NEGATIVE_INFINITY;
        for (int turn : new int[]{0, 22, -22, 45, -45, 70, -70, 95, -95, 125, -125}) {
            for (int slope : new int[]{0, -17, -34, 14, 28}) {
                double pitch;
                Heading h;
                double clear;
                if (turn == 0 && slope == 0 || (clear = probe.clear(h = new Heading(goal.yaw + (double)turn, pitch = slope == 0 ? Math.clamp(goal.pitch, -8.0, 4.0) : (double)slope))) < Math.min(6.0, range) || clear < range && clear <= direct) continue;
                double value = clear * 2.0 - (double)Math.abs(turn) * 0.12 - Math.abs(pitch - goal.pitch) * 0.36 - (double)(pitch > 0.0 ? 4 : 0) + (double)(clear >= range ? 15 : 0);
                if (last != null) {
                    value -= 0.09 * Math.abs(FlightPlan.wrap(last.yaw - h.yaw)) + 0.06 * Math.abs(last.pitch - pitch);
                }
                if (!(value > score)) continue;
                score = value;
                best = h;
            }
        }
        return best;
    }

    static interface Probe {
        public double clear(Heading var1);
    }

    record Heading(double yaw, double pitch) {
    }
}

