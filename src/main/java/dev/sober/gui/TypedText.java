/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.MenuKit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_332;

final class TypedText {
    private static final float IN = 0.16f;
    private static final float OUT = 0.14f;
    private static final float RISE = 3.0f;
    private final List<Glyph> glyphs = new ArrayList<Glyph>();
    private final List<Ghost> ghosts = new ArrayList<Ghost>();
    private String value = "";
    private float caretX = Float.NaN;
    private float placeholder = 1.0f;
    private long lastFrame = System.nanoTime();
    private long typedAt;

    TypedText() {
    }

    void sync(String string, Measure measure) {
        if (!string.equals(this.value)) {
            int n;
            int n2;
            for (n2 = 0; n2 < this.value.length() && n2 < string.length() && this.value.charAt(n2) == string.charAt(n2); ++n2) {
            }
            for (n = 0; n < this.value.length() - n2 && n < string.length() - n2 && this.value.charAt(this.value.length() - 1 - n) == string.charAt(string.length() - 1 - n); ++n) {
            }
            long l = System.nanoTime();
            for (int i = n2; i < this.value.length() - n; ++i) {
                this.ghosts.add(new Ghost(String.valueOf(this.value.charAt(i)), measure.width(this.value.substring(0, i)), l));
            }
            ArrayList<Glyph> arrayList = new ArrayList<Glyph>(this.glyphs.subList(0, n2));
            for (int i = n2; i < string.length() - n; ++i) {
                arrayList.add(new Glyph(String.valueOf(string.charAt(i)), l));
            }
            arrayList.addAll(this.glyphs.subList(this.value.length() - n, this.value.length()));
            this.glyphs.clear();
            this.glyphs.addAll(arrayList);
            this.value = string;
            this.typedAt = l;
        }
    }

    private static int fade(int n, float f) {
        return MenuKit.alpha(n, Math.max(0.0f, Math.min(1.0f, f)));
    }

    private static float out(float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        return 1.0f - (1.0f - f) * (1.0f - f) * (1.0f - f);
    }

    void draw(class_332 class_3322, float f, float f2, float f3, float f4, boolean bl, String string, int n, int n2, int n3, float f5, Measure measure, Draw draw) {
        float f6;
        float f7;
        Record record;
        int n4;
        long l = System.nanoTime();
        float f8 = Math.min(0.06f, (float)(l - this.lastFrame) / 1.0E9f);
        this.lastFrame = l;
        float f9 = measure.width(this.value);
        float f10 = Math.max(0.0f, f9 - f3);
        this.placeholder = MenuKit.approach(this.placeholder, this.value.isEmpty() ? 1.0f : 0.0f, 18.0f, f8);
        if (this.placeholder > 0.01f && string != null && !string.isEmpty()) {
            draw.text(class_3322, string, f + (1.0f - this.placeholder) * 6.0f, f2, TypedText.fade(n2, this.placeholder));
        }
        for (n4 = 0; n4 < this.glyphs.size(); ++n4) {
            record = this.glyphs.get(n4);
            f7 = measure.width(this.value.substring(0, n4)) - f10;
            if (f7 < -0.5f) continue;
            f6 = TypedText.out((float)(l - ((Glyph)record).born()) / 1.0E9f / 0.16f);
            draw.text(class_3322, ((Glyph)record).value(), f + f7, f2 + (1.0f - f6) * 3.0f, TypedText.fade(n, f6));
        }
        for (n4 = this.ghosts.size() - 1; n4 >= 0; --n4) {
            record = this.ghosts.get(n4);
            f7 = (float)(l - ((Ghost)record).died()) / 1.0E9f / 0.14f;
            if (f7 >= 1.0f) {
                this.ghosts.remove(n4);
                continue;
            }
            f6 = ((Ghost)record).x() - f10;
            if (f6 < -0.5f) continue;
            draw.text(class_3322, ((Ghost)record).value(), f + f6, f2 + f7 * 2.0f, TypedText.fade(n, 1.0f - TypedText.out(f7)));
        }
        float f11 = f + f9 - f10;
        float f12 = this.caretX = Float.isNaN(this.caretX) ? f11 : this.caretX + (f11 - this.caretX) * (1.0f - (float)Math.exp(-f8 * 30.0f));
        if (bl) {
            float f13 = (float)(l - this.typedAt) / 1.0E9f;
            f7 = f13 < 0.5f ? 1.0f : 0.5f + 0.5f * (float)Math.cos((double)(f13 - 0.5f) * Math.PI / (double)0.55f);
            int n5 = Math.round(this.caretX + 0.5f);
            class_3322.method_25294(n5, Math.round(f2 - 1.0f), n5 + 1, Math.round(f2 + f4), MenuKit.alpha(TypedText.fade(n3, f7), f5));
        }
    }

    private record Ghost(String value, float x, long died) {
    }

    static interface Measure {
        public float width(String var1);
    }

    private record Glyph(String value, long born) {
    }

    static interface Draw {
        public void text(class_332 var1, String var2, float var3, float var4, int var5);
    }

    static final class Arrivals {
        private final Map<Object, Long> since = new HashMap<Object, Long>();
        private Set<Object> seen = new HashSet<Object>();
        private int fresh;

        Arrivals() {
        }

        void begin() {
            this.seen = new HashSet<Object>();
            this.fresh = 0;
        }

        float alpha(Object object) {
            this.seen.add(object);
            long l = System.nanoTime();
            Long l2 = this.since.get(object);
            if (l2 == null) {
                l2 = l + (long)this.fresh++ * 25000000L;
                this.since.put(object, l2);
            }
            return MenuKit.quint(Math.max(0.0f, (float)(l - l2) / 1.0E9f / 0.28f));
        }

        void end() {
            this.since.keySet().retainAll(this.seen);
        }

        void reset() {
            this.since.clear();
        }
    }
}

