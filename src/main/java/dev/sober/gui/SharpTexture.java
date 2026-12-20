/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Smooth;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

final class SharpTexture {
    private static final float STEP = 0.84f;
    private final class_2960 source;
    private final String key;
    private final Map<Integer, class_2960> levels = new HashMap<Integer, class_2960>();
    private final Map<Integer, int[]> sizes = new HashMap<Integer, int[]>();
    private class_1011 image;
    private boolean failed;

    SharpTexture(String string) {
        this.source = class_2960.method_60655((String)"sober", (String)string);
        this.key = string.replace('/', '_').replace(".png", "");
    }

    private boolean load() {
        boolean bl;
        block10: {
            if (this.image != null) {
                return true;
            }
            if (this.failed) {
                return false;
            }
            InputStream inputStream = class_310.method_1551().method_1478().open(this.source);
            try {
                this.image = class_1011.method_4309((InputStream)inputStream);
                bl = true;
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception exception) {
                    this.failed = true;
                    SoberClient.LOG.error("Could not load {}", (Object)this.source, (Object)exception);
                    return false;
                }
            }
            inputStream.close();
        }
        return bl;
    }

    float aspect() {
        return this.load() ? (float)this.image.method_4323() / (float)this.image.method_4307() : 1.0f;
    }

    void draw(class_332 class_3322, float f, float f2, float f3, float f4, int n) {
        this.draw(class_3322, f, f2, f3, f4, f3, n);
    }

    void draw(class_332 class_3322, float f, float f2, float f3, float f4, float f5, int n) {
        if (n >>> 24 != 0 && !(f3 <= 0.0f) && !(f4 <= 0.0f) && this.load()) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            float f6 = (float)Math.sqrt(matrix3x2fStack.m00() * matrix3x2fStack.m00() + matrix3x2fStack.m01() * matrix3x2fStack.m01());
            float f7 = f5 * f6 * (float)class_310.method_1551().method_22683().method_4495();
            int n2 = f7 >= (float)this.image.method_4307() ? 0 : Math.max(0, (int)Math.floor(Math.log(f7 / (float)this.image.method_4307()) / Math.log(0.84f)));
            class_2960 class_29602 = this.levels.get(n2);
            if (class_29602 == null) {
                class_29602 = this.create(n2);
            }
            int[] nArray = this.sizes.get(n2);
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(f, f2);
            matrix3x2fStack.scale(f3 / (float)nArray[0], f4 / (float)nArray[1]);
            class_3322.method_25293(class_10799.field_56883, class_29602, 0, 0, 0.0f, 0.0f, nArray[0], nArray[1], nArray[0], nArray[1], nArray[0], nArray[1], n);
            matrix3x2fStack.popMatrix();
        }
    }

    private class_2960 create(int n) {
        class_1011 class_10112;
        int n2 = Math.max(1, Math.round((float)this.image.method_4307() * (float)Math.pow(0.84f, n)));
        int n3 = Math.max(1, Math.round((float)this.image.method_4323() * (float)Math.pow(0.84f, n)));
        if (n == 0) {
            class_10112 = new class_1011(this.image.method_4307(), this.image.method_4323(), false);
            class_10112.method_4317(this.image);
            n2 = this.image.method_4307();
            n3 = this.image.method_4323();
        } else {
            class_10112 = SharpTexture.downscale(this.image, n2, n3);
        }
        class_2960 class_29602 = class_2960.method_60655((String)"sober", (String)("dynamic/" + this.key + "_" + n));
        Smooth.register(class_29602, class_10112);
        this.levels.put(n, class_29602);
        this.sizes.put(n, new int[]{n2, n3});
        return class_29602;
    }

    static class_1011 downscale(class_1011 class_10112, int n, int n2) {
        int n3 = class_10112.method_4307();
        int n4 = class_10112.method_4323();
        float f = (float)n3 / (float)n;
        float f2 = (float)n4 / (float)n2;
        class_1011 class_10113 = new class_1011(n, n2, false);
        for (int i = 0; i < n2; ++i) {
            float f3 = (float)i * f2;
            float f4 = f3 + f2;
            for (int j = 0; j < n; ++j) {
                int n5;
                float f5 = (float)j * f;
                float f6 = f5 + f;
                double d = 0.0;
                double d2 = 0.0;
                double d3 = 0.0;
                double d4 = 0.0;
                double d5 = 0.0;
                for (n5 = (int)f3; n5 < Math.min(n4, (int)Math.ceil(f4)); ++n5) {
                    float f7 = Math.min(f4, (float)(n5 + 1)) - Math.max(f3, (float)n5);
                    for (int k = (int)f5; k < Math.min(n3, (int)Math.ceil(f6)); ++k) {
                        float f8 = f7 * (Math.min(f6, (float)(k + 1)) - Math.max(f5, (float)k));
                        int n6 = class_10112.method_61940(k, n5);
                        double d6 = (double)(n6 >>> 24) / 255.0 * (double)f8;
                        d += d6;
                        d2 += (double)(n6 >> 16 & 0xFF) * d6;
                        d3 += (double)(n6 >> 8 & 0xFF) * d6;
                        d4 += (double)(n6 & 0xFF) * d6;
                        d5 += (double)f8;
                    }
                }
                if (!(d <= 0.0) && !(d5 <= 0.0)) {
                    n5 = (int)Math.round(Math.min(1.0, d / d5) * 255.0);
                    class_10113.method_61941(j, i, n5 << 24 | (int)Math.round(d2 / d) << 16 | (int)Math.round(d3 / d) << 8 | (int)Math.round(d4 / d));
                    continue;
                }
                class_10113.method_61941(j, i, 0);
            }
        }
        return class_10113;
    }
}

