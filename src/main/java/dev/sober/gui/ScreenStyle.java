/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_437
 *  net.minecraft.class_5223
 *  net.minecraft.class_5348
 *  org.joml.Matrix3x2fStack
 */
package dev.sober.gui;

import dev.sober.gui.CrispText;
import dev.sober.gui.Theme;
import dev.sober.module.Module;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5223;
import net.minecraft.class_5348;
import org.joml.Matrix3x2fStack;

public final class ScreenStyle {
    private static final int CARD = 2895926;
    private static final int CARD_HOVER = 3817287;
    private static final int DEEP = 1777187;
    private static final int ACCENT = 14014942;
    static final int SOBER_R = 4;

    private ScreenStyle() {
    }

    private static Module menu() {
        return null;
    }

    public static boolean screens() {
        return false;
    }

    public static boolean widgets() {
        return false;
    }

    public static int color() {
        return 0;
    }

    private static int tint() {
        return 0;
    }

    static int alpha(int n, float f) {
        return 0;
    }

    static int mix(int n, int n2, float f) {
        return 0;
    }

    private static float hash(int n) {
        return 0.0f;
    }

    private static float animate(Object object, boolean bl) {
        return 0.0f;
    }

    public static void primary(Object object) {
    }

    public static boolean glassMenu() {
        return false;
    }

    public static boolean glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        return false;
    }

    public static void shadow(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
    }

    public static void flat(Object object) {
    }

    public static void sdf(class_332 class_3322, String string, float f, float f2, float f3, int n) {
    }

    public static void sdf(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
    }

    public static boolean label(class_332 class_3322, Object object, class_2561 class_25612, int n, int n2, int n3, int n4, boolean bl, float f) {
        return false;
    }

    public static boolean consumeLabel() {
        return false;
    }

    public static int readable(int n) {
        return 0;
    }

    public static void neon(class_332 class_3322, int n, int n2, int n3, int n4, int n5, int n6, float f) {
    }

    public static void topLight(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
    }

    public static boolean vanillaPlus() {
        return false;
    }

    public static boolean home() {
        return false;
    }

    public static boolean soberStyle() {
        return false;
    }

    private static int accent() {
        return 0;
    }

    public static void crispPanel(class_332 class_3322, float f, float f2, float f3, float f4, float f5, int n, int n2) {
    }

    public static void soberPill(class_332 class_3322, int n, int n2, int n3, int n4, float f, boolean bl, float f2) {
    }

    public static void soberPanel(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f, float f2, float f3) {
    }

    public static float intro(long l, class_310 class_3102, class_437 class_4372) {
        return 0.0f;
    }

    public static void introVeil(class_332 class_3322, int n, int n2, float f) {
    }

    private static void homeBackdrop(class_332 class_3322, int n, int n2, float f) {
    }

    public static void backdrop(class_332 class_3322, int n, int n2) {
    }

    public static void serverIconOverlay(class_332 class_3322, int n, int n2) {
    }

    public static void serverIconSprite(class_332 class_3322, int n, int n2, String string) {
    }

    public static void darkening(class_332 class_3322, int n, int n2, int n3, int n4) {
    }

    public static void button(class_332 class_3322, Object object, int n, int n2, int n3, int n4, boolean bl, boolean bl2, float f) {
    }

    private static void plainButton(class_332 class_3322, Object object, int n, int n2, int n3, int n4, boolean bl, boolean bl2, float f) {
    }

    private static int mixAlpha(int n, int n2, float f, float f2) {
        return 0;
    }

    private static void homeButton(class_332 class_3322, Object object, int n, int n2, int n3, int n4, boolean bl, boolean bl2, float f) {
    }

    public static void textField(class_332 class_3322, Object object, int n, int n2, int n3, int n4, boolean bl) {
    }

    public static void sliderTrack(class_332 class_3322, int n, int n2, int n3, int n4, float f) {
    }

    public static void sliderHandle(class_332 class_3322, int n, int n2, int n3, int n4, boolean bl, float f) {
    }

    public static void listBackground(class_332 class_3322, int n, int n2, int n3, int n4) {
    }

    public static void separators(class_332 class_3322, int n, int n2, int n3, int n4) {
    }

    public static void selection(class_332 class_3322, int n, int n2, int n3, int n4, boolean bl) {
    }

    public static void scrollTrack(class_332 class_3322, int n, int n2, int n3, int n4) {
    }

    public static void scrollThumb(class_332 class_3322, int n, int n2, int n3, int n4) {
    }

    private static /* synthetic */ float[] lambda$animate$0(long l, Object object) {
        return null;
    }

    public static void crisp(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        if (string != null && !string.isEmpty() && n >>> 24 != 0) {
            if (!ScreenStyle.formatted(string)) {
                String string2 = Theme.crispFile(bl);
                if (!CrispText.canDisplay(string, string2)) {
                    Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
                    matrix3x2fStack.pushMatrix();
                    matrix3x2fStack.translate(f, f2);
                    matrix3x2fStack.scale(f3, f3);
                    class_3322.method_51433(class_310.method_1551().field_1772, string, 0, 0, n, false);
                    matrix3x2fStack.popMatrix();
                } else {
                    float f4 = 9.4f * f3 * Theme.crispScale();
                    float f5 = f2 + 7.6f * f3;
                    CrispText.draw(class_3322, string, string2, f, f5, f4, 0.0f, n);
                }
            } else {
                float f6 = f;
                for (Run run : ScreenStyle.runs(class_5348.method_29430((String)string), n)) {
                    ScreenStyle.crisp(class_3322, run.text(), f6, f2, f3, run.color(), bl);
                    f6 += ScreenStyle.crispWidth(run.text(), f3, bl);
                }
            }
        }
    }

    public static float crispWidth(String string, float f, boolean bl) {
        if (string == null || string.isEmpty()) {
            return 0.0f;
        }
        if (!ScreenStyle.formatted(string)) {
            String string2 = Theme.crispFile(bl);
            return !CrispText.canDisplay(string, string2) ? (float)class_310.method_1551().field_1772.method_1727(string) * f : CrispText.width(string, string2, 9.4f * f * Theme.crispScale(), 0.0f);
        }
        float f2 = 0.0f;
        for (Run run : ScreenStyle.runs(class_5348.method_29430((String)string), -1)) {
            f2 += ScreenStyle.crispWidth(run.text(), f, bl);
        }
        return f2;
    }

    public static List<Run> runs(class_5348 class_53482, int n) {
        ArrayList<Run> arrayList = new ArrayList<Run>();
        StringBuilder stringBuilder = new StringBuilder();
        int[] nArray = new int[]{n};
        class_5223.method_27476((class_5348)class_53482, (class_2583)class_2583.field_24360, (n2, class_25832, n3) -> {
            int n4;
            int n5 = n4 = class_25832.method_10973() != null ? n & 0xFF000000 | class_25832.method_10973().method_27716() & 0xFFFFFF : n;
            if (n4 != nArray[0] && stringBuilder.length() > 0) {
                arrayList.add(new Run(stringBuilder.toString(), nArray[0]));
                stringBuilder.setLength(0);
            }
            nArray[0] = n4;
            stringBuilder.appendCodePoint(n3);
            return true;
        });
        if (stringBuilder.length() > 0) {
            arrayList.add(new Run(stringBuilder.toString(), nArray[0]));
        }
        return arrayList;
    }

    public static boolean formatted(String string) {
        return string.indexOf(167) >= 0;
    }

    public record Run(String text, int color) {
    }
}

