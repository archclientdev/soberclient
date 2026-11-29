/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongSet
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_12175
 *  net.minecraft.class_12177
 *  net.minecraft.class_12180
 *  net.minecraft.class_1923
 *  net.minecraft.class_243
 *  net.minecraft.class_9848
 */
package dev.sober.util;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12175;
import net.minecraft.class_12177;
import net.minecraft.class_12180;
import net.minecraft.class_1923;
import net.minecraft.class_243;
import net.minecraft.class_9848;

@Environment(value=EnvType.CLIENT)
public final class ChunkTileOverlay {
    public static final double MARKER_Y = 63.0;
    private double height = 63.0;

    public void setHeight(double height) {
        this.height = height;
    }

    public void drawFilled(LongSet chunks, int color) {
        if (!chunks.isEmpty() && color >>> 24 >= 3) {
            class_243[][] squares = new class_243[chunks.size()][];
            double y = this.height;
            int i = 0;
            LongIterator keys = chunks.iterator();
            while (keys.hasNext() && i < squares.length) {
                long key = keys.nextLong();
                double x0 = class_1923.method_8325((long)key) << 4;
                double z0 = class_1923.method_8332((long)key) << 4;
                squares[i++] = new class_243[]{new class_243(x0, y, z0), new class_243(x0 + 16.0, y, z0), new class_243(x0 + 16.0, y, z0 + 16.0), new class_243(x0, y, z0 + 16.0)};
            }
            class_12180.method_75553((class_12175)new Squares(squares, i, color)).method_75533();
        }
    }

    private record Squares(class_243[][] squares, int count, int color) implements class_12175
    {
        public void method_75531(class_12177 consumer, float opacity) {
            int faded = class_9848.method_61330((int)Math.round((float)class_9848.method_61320((int)this.color) * opacity), (int)this.color);
            for (int i = 0; i < this.count; ++i) {
                consumer.method_75478(this.squares[i], faded);
            }
        }
    }
}

