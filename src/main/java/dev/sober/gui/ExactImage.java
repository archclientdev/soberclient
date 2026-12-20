/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1041
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 *  org.joml.Vector2f
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.SharpTexture;
import dev.sober.gui.Smooth;
import java.io.InputStream;
import net.minecraft.class_1011;
import net.minecraft.class_1041;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

final class ExactImage {
    private final class_2960 source;
    private final String key;
    private class_1011 image;
    private boolean failed;
    private class_2960 current;
    private int shownW;
    private int texW;
    private int texH;
    private static int instances;

    ExactImage(String string) {
        this.source = class_2960.method_60655((String)"sober", (String)string);
        this.key = string.replace('/', '_').replace(".png", "") + "_" + instances++;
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

    void draw(class_332 class_3322, float f, float f2, float f3, int n) {
        if (n >>> 24 != 0 && !(f3 <= 0.0f) && this.load()) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            class_1041 class_10412 = class_310.method_1551().method_22683();
            float f4 = (float)class_10412.method_4506() / (float)Math.max(1, class_10412.method_4502());
            float f5 = (float)Math.sqrt(matrix3x2fStack.m00() * matrix3x2fStack.m00() + matrix3x2fStack.m01() * matrix3x2fStack.m01());
            int n2 = Math.max(1, Math.round(f3 * f5 * f4));
            int n3 = Math.max(1, Math.round((float)(n2 * this.image.method_4323()) / (float)this.image.method_4307()));
            if (this.current == null || n2 != this.shownW) {
                this.rebuild(n2, n3);
            }
            Vector2f vector2f = matrix3x2fStack.transformPosition(f, f2, new Vector2f());
            int n4 = Math.round(vector2f.x * f4);
            int n5 = Math.round(vector2f.y * f4);
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.identity();
            matrix3x2fStack.scale(1.0f / f4, 1.0f / f4);
            class_3322.method_25293(class_10799.field_56883, this.current, n4, n5, 0.0f, 0.0f, n2, n3, this.texW, this.texH, this.texW, this.texH, n);
            matrix3x2fStack.popMatrix();
        }
    }

    private void rebuild(int n, int n2) {
        class_1011 class_10112;
        if (n >= this.image.method_4307()) {
            class_10112 = new class_1011(this.image.method_4307(), this.image.method_4323(), false);
            class_10112.method_4317(this.image);
        } else {
            class_10112 = SharpTexture.downscale(this.image, n, n2);
        }
        if (this.current != null) {
            class_310.method_1551().method_1531().method_4615(this.current);
        }
        this.current = class_2960.method_60655((String)"sober", (String)("dynamic/exact_" + this.key + "_" + n));
        Smooth.register(this.current, class_10112);
        this.shownW = n;
        this.texW = class_10112.method_4307();
        this.texH = class_10112.method_4323();
    }
}

