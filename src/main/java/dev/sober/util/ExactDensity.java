/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3542
 *  net.minecraft.class_6910
 *  net.minecraft.class_6910$class_6911
 *  net.minecraft.class_6910$class_6912
 *  net.minecraft.class_6910$class_6914
 *  net.minecraft.class_6910$class_6915
 *  net.minecraft.class_6916$class_6927
 *  net.minecraft.class_6916$class_6927$class_6928
 *  net.minecraft.class_7243
 */
package dev.sober.util;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_3542;
import net.minecraft.class_6910;
import net.minecraft.class_6916;
import net.minecraft.class_7243;

public final class ExactDensity {
    private ExactDensity() {
    }

    public static class_6910 of(class_6910 root) {
        return root.method_40469(df -> {
            if (df instanceof class_6916.class_6927) {
                String name;
                class_6916.class_6927 w = (class_6916.class_6927)df;
                class_6916.class_6927.class_6928 type = w.comp_383();
                if (type instanceof class_3542) {
                    class_3542 id = (class_3542)type;
                    v0 = id.method_15434();
                } else {
                    v0 = name = String.valueOf(type);
                }
                if ("interpolated".equals(name)) {
                    return new Interpolated(w.comp_469());
                }
                if ("flat_cache".equals(name)) {
                    return new Flat(w.comp_469());
                }
            }
            return df;
        });
    }

    private static long key(int x, int y, int z) {
        return ((long)x & 0x3FFFFFFL) << 38 | ((long)y & 0xFFFL) << 26 | (long)z & 0x3FFFFFFL;
    }

    private static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }

    private record Interpolated(class_6910 wrapped, ConcurrentHashMap<Long, Double> corners) implements class_6910
    {
        Interpolated(class_6910 wrapped) {
            this(wrapped, new ConcurrentHashMap<Long, Double>());
        }

        private double corner(int cx, int cy, int cz) {
            long k = ExactDensity.key(cx, cy, cz);
            Double v = this.corners.get(k);
            if (v == null) {
                v = this.wrapped.method_40464((class_6910.class_6912)new class_6910.class_6914(cx * 4, cy * 8, cz * 4));
                if (this.corners.size() > 1500000) {
                    this.corners.clear();
                }
                this.corners.put(k, v);
            }
            return v;
        }

        public double method_40464(class_6910.class_6912 pos) {
            int x = pos.comp_371();
            int y = pos.comp_372();
            int z = pos.comp_373();
            int cx = Math.floorDiv(x, 4);
            int cy = Math.floorDiv(y, 8);
            int cz = Math.floorDiv(z, 4);
            double tx = (double)(x - cx * 4) / 4.0;
            double ty = (double)(y - cy * 8) / 8.0;
            double tz = (double)(z - cz * 4) / 4.0;
            double x00 = ExactDensity.lerp(tx, this.corner(cx, cy, cz), this.corner(cx + 1, cy, cz));
            double x10 = ExactDensity.lerp(tx, this.corner(cx, cy + 1, cz), this.corner(cx + 1, cy + 1, cz));
            double x01 = ExactDensity.lerp(tx, this.corner(cx, cy, cz + 1), this.corner(cx + 1, cy, cz + 1));
            double x11 = ExactDensity.lerp(tx, this.corner(cx, cy + 1, cz + 1), this.corner(cx + 1, cy + 1, cz + 1));
            return ExactDensity.lerp(tz, ExactDensity.lerp(ty, x00, x10), ExactDensity.lerp(ty, x01, x11));
        }

        public void method_40470(double[] densities, class_6910.class_6911 applier) {
            applier.method_40478(densities, (class_6910)this);
        }

        public class_6910 method_40469(class_6910.class_6915 visitor) {
            return visitor.apply((class_6910)new Interpolated(this.wrapped.method_40469(visitor)));
        }

        public double comp_377() {
            return this.wrapped.comp_377();
        }

        public double comp_378() {
            return this.wrapped.comp_378();
        }

        public class_7243<? extends class_6910> method_41062() {
            return this.wrapped.method_41062();
        }
    }

    private record Flat(class_6910 wrapped, ConcurrentHashMap<Long, Double> cells) implements class_6910
    {
        Flat(class_6910 wrapped) {
            this(wrapped, new ConcurrentHashMap<Long, Double>());
        }

        public double method_40464(class_6910.class_6912 pos) {
            int qz;
            int qx = Math.floorDiv(pos.comp_371(), 4);
            long k = ExactDensity.key(qx, 0, qz = Math.floorDiv(pos.comp_373(), 4));
            Double v = this.cells.get(k);
            if (v == null) {
                v = this.wrapped.method_40464((class_6910.class_6912)new class_6910.class_6914(qx * 4, 0, qz * 4));
                if (this.cells.size() > 500000) {
                    this.cells.clear();
                }
                this.cells.put(k, v);
            }
            return v;
        }

        public void method_40470(double[] densities, class_6910.class_6911 applier) {
            applier.method_40478(densities, (class_6910)this);
        }

        public class_6910 method_40469(class_6910.class_6915 visitor) {
            return visitor.apply((class_6910)new Flat(this.wrapped.method_40469(visitor)));
        }

        public double comp_377() {
            return this.wrapped.comp_377();
        }

        public double comp_378() {
            return this.wrapped.comp_378();
        }

        public class_7243<? extends class_6910> method_41062() {
            return this.wrapped.method_41062();
        }
    }
}

