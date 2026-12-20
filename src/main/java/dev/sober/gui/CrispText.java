/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.AddressMode
 *  com.mojang.blaze3d.textures.FilterMode
 *  it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  net.minecraft.class_1011
 *  net.minecraft.class_1041
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_12137
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 *  org.joml.Vector2f
 */
package dev.sober.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import dev.sober.SoberClient;
import dev.sober.gui.Smooth;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1011;
import net.minecraft.class_1041;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

public final class CrispText {
    private static final int PHASES = 4;
    private static final int PAD = 1;
    private static final int MAX_ATLASES = 24;
    private static final FontRenderContext RENDER = new FontRenderContext(null, true, true);
    private static final Map<String, Font> FONTS = new HashMap<String, Font>();
    private static final Map<String, Atlas> ATLASES = new HashMap<String, Atlas>();
    private static final Map<String, Atlas> METRICS = new HashMap<String, Atlas>();
    private static int counter;

    private CrispText() {
    }

    private static Font base(String string2) {
        return FONTS.computeIfAbsent(string2, string -> {
            Font font;
            block8: {
                InputStream inputStream = class_310.method_1551().method_1478().open(class_2960.method_60655((String)"sober", (String)("font/" + string)));
                try {
                    font = Font.createFont(0, inputStream);
                    if (inputStream == null) break block8;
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
                        SoberClient.LOG.warn("Could not load {} for crisp text", string, (Object)exception);
                        return new Font("SansSerif", 1, 12);
                    }
                }
                inputStream.close();
            }
            return font;
        });
    }

    private static Atlas atlas(String string, int n, float f) {
        String string2 = string + "|" + n + "|" + f;
        Atlas atlas = ATLASES.get(string2);
        if (atlas == null) {
            if (ATLASES.size() >= 24) {
                CrispText.evict();
            }
            atlas = new Atlas(CrispText.base(string).deriveFont((float)n), n, f);
            ATLASES.put(string2, atlas);
        }
        atlas.used = System.currentTimeMillis();
        return atlas;
    }

    private static void evict() {
        long l = System.currentTimeMillis();
        Iterator<Map.Entry<String, Atlas>> iterator = ATLASES.entrySet().iterator();
        while (iterator.hasNext() && ATLASES.size() >= 24) {
            Atlas atlas = iterator.next().getValue();
            if (l - atlas.used < 2000L) continue;
            atlas.close();
            iterator.remove();
        }
    }

    private static Atlas metrics(String string, float f) {
        return METRICS.computeIfAbsent(string + "|" + f, string2 -> new Atlas(CrispText.base(string).deriveFont(100.0f), 100, f));
    }

    static boolean canDisplay(String string, String string2) {
        string2 = "xuong-regular.ttf";
        return string.isEmpty() || CrispText.base(string2).canDisplayUpTo(string) == -1;
    }

    private static float vanillaScale(float f) {
        return f / 8.0f;
    }

    public static float width(String string, String string2, float f, float f2) {
        int n;
        string2 = "xuong-regular.ttf";
        if (string.isEmpty()) {
            return 0.0f;
        }
        if (!CrispText.canDisplay(string, "xuong-regular.ttf")) {
            return (float)class_310.method_1551().field_1772.method_1727(string) * CrispText.vanillaScale(f);
        }
        Atlas atlas = CrispText.metrics(string2, f2);
        float f3 = 0.0f;
        for (int i = 0; i < string.length(); i += Character.charCount(n)) {
            n = string.codePointAt(i);
            f3 += atlas.advance(n);
        }
        return f3 / 100.0f * f;
    }

    public static void draw(class_332 class_3322, String string, String string2, float f, float f2, float f3, float f4, int n) {
        string2 = "xuong-regular.ttf";
        if (!CrispText.canDisplay(string, "xuong-regular.ttf")) {
            if (!string.isEmpty() && n >>> 24 != 0) {
                float f5 = CrispText.vanillaScale(f3);
                Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
                matrix3x2fStack.pushMatrix();
                matrix3x2fStack.translate(f, f2 - 7.0f * f5);
                matrix3x2fStack.scale(f5, f5);
                class_3322.method_51433(class_310.method_1551().field_1772, string, 0, 0, n, false);
                matrix3x2fStack.popMatrix();
            }
            return;
        }
        if (!string.isEmpty() && n >>> 24 != 0) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            float f6 = Smooth.pixelsPerUnit(class_3322);
            int n2 = Math.max(6, Math.round(f3 * f6));
            Atlas atlas = CrispText.atlas(string2, n2, f4);
            class_1041 class_10412 = class_310.method_1551().method_22683();
            float f7 = (float)class_10412.method_4506() / (float)Math.max(1, class_10412.method_4502());
            Vector2f vector2f = matrix3x2fStack.transformPosition(f, f2, new Vector2f());
            float f8 = vector2f.x * f7;
            int n3 = Math.round(vector2f.y * f7);
            int n4 = string.codePointCount(0, string.length());
            Glyph[] glyphArray = new Glyph[n4];
            int[] nArray = new int[n4];
            float f9 = f8;
            int n5 = 0;
            int n6 = 0;
            while (n6 < string.length()) {
                int n7 = string.codePointAt(n6);
                n6 += Character.charCount(n7);
                int n8 = (int)Math.floor(f9);
                int n9 = Math.min(3, (int)((f9 - (float)n8) * 4.0f));
                glyphArray[n5] = atlas.glyph(n7, n9);
                nArray[n5] = n8;
                f9 += atlas.advance(n7);
                ++n5;
            }
            for (Page page : atlas.pages) {
                if (!page.dirty) continue;
                page.texture.method_4524();
                page.dirty = false;
            }
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.identity();
            matrix3x2fStack.scale(1.0f / f7, 1.0f / f7);
            for (int i = 0; i < n5; ++i) {
                Glyph glyph = glyphArray[i];
                if (glyph.page() < 0) continue;
                class_2960 class_29602 = atlas.pages.get((int)glyph.page()).id;
                class_3322.method_25293(class_10799.field_56883, class_29602, nArray[i] + glyph.left(), n3 + glyph.top(), (float)glyph.u(), (float)glyph.v(), glyph.w(), glyph.h(), glyph.w(), glyph.h(), atlas.size, atlas.size, n);
            }
            matrix3x2fStack.popMatrix();
        }
    }

    private static final class Atlas {
        final Font font;
        final int pixels;
        final int size;
        final float extra;
        final int[] boost = new int[256];
        final List<Page> pages = new ArrayList<Page>();
        final Int2ObjectOpenHashMap<Glyph> glyphs = new Int2ObjectOpenHashMap();
        final Int2FloatOpenHashMap advances = new Int2FloatOpenHashMap();
        int x;
        int y;
        int row;
        long used;

        Atlas(Font font, int n, float f) {
            this.font = font;
            this.pixels = n;
            this.size = n <= 20 ? 256 : (n <= 48 ? 512 : 1024);
            this.extra = f * (float)n;
            double d = n <= 12 ? 0.6 : (n <= 24 ? 0.72 : (n <= 40 ? 0.84 : 1.0));
            for (int i = 0; i < 256; ++i) {
                this.boost[i] = (int)Math.round(255.0 * Math.pow((double)i / 255.0, d));
            }
        }

        float advance(int n) {
            if (this.advances.containsKey(n)) {
                return this.advances.get(n);
            }
            GlyphVector glyphVector = this.font.createGlyphVector(RENDER, Character.toChars(n));
            float f = glyphVector.getNumGlyphs() == 0 ? 0.0f : glyphVector.getGlyphMetrics(0).getAdvance();
            this.advances.put(n, f + this.extra);
            return f + this.extra;
        }

        Glyph glyph(int n, int n2) {
            int n3 = n * 4 + n2;
            Glyph glyph = (Glyph)this.glyphs.get(n3);
            if (glyph != null) {
                return glyph;
            }
            glyph = this.rasterize(n, n2);
            this.glyphs.put(n3, (Object)glyph);
            return glyph;
        }

        private Glyph rasterize(int n, int n2) {
            GlyphVector glyphVector = this.font.createGlyphVector(RENDER, Character.toChars(n));
            float f = (float)n2 / 4.0f;
            Rectangle rectangle = glyphVector.getPixelBounds(RENDER, f, 0.0f);
            if (rectangle.width > 0 && rectangle.height > 0) {
                int n3 = rectangle.width + 2;
                int n4 = rectangle.height + 2;
                if (n3 <= this.size && n4 <= this.size) {
                    BufferedImage bufferedImage = new BufferedImage(n3, n4, 2);
                    Graphics2D graphics2D = bufferedImage.createGraphics();
                    graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    graphics2D.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                    graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    graphics2D.setColor(Color.WHITE);
                    graphics2D.drawGlyphVector(glyphVector, f + 1.0f - (float)rectangle.x, 1 - rectangle.y);
                    graphics2D.dispose();
                    if (this.x + n3 > this.size) {
                        this.x = 0;
                        this.y += this.row;
                        this.row = 0;
                    }
                    if (this.pages.isEmpty() || this.y + n4 > this.size) {
                        this.pages.add(new Page(class_2960.method_60655((String)"sober", (String)("dynamic/crisp_atlas_" + counter++)), this.size));
                        this.x = 0;
                        this.y = 0;
                        this.row = 0;
                    }
                    Page page = this.pages.get(this.pages.size() - 1);
                    for (int i = 0; i < n4; ++i) {
                        for (int j = 0; j < n3; ++j) {
                            page.image.method_61941(this.x + j, this.y + i, this.boost[bufferedImage.getRGB(j, i) >>> 24] << 24 | 0xFFFFFF);
                        }
                    }
                    page.dirty = true;
                    Glyph glyph = new Glyph(this.pages.size() - 1, this.x, this.y, n3, n4, rectangle.x - 1, rectangle.y - 1);
                    this.x += n3;
                    this.row = Math.max(this.row, n4);
                    return glyph;
                }
                return new Glyph(-1, 0, 0, 0, 0, 0, 0);
            }
            return new Glyph(-1, 0, 0, 0, 0, 0, 0);
        }

        void close() {
            for (Page page : this.pages) {
                class_310.method_1551().method_1531().method_4615(page.id);
            }
            this.pages.clear();
        }
    }

    private record Glyph(int page, int u, int v, int w, int h, int left, int top) {
    }

    private static final class Page {
        final class_2960 id;
        final class_1011 image;
        final Texture texture;
        boolean dirty;

        Page(class_2960 class_29602, int n) {
            this.id = class_29602;
            this.image = new class_1011(n, n, true);
            this.texture = new Texture(class_29602, this.image);
            class_310.method_1551().method_1531().method_4616(class_29602, (class_1044)this.texture);
        }
    }

    private static final class Texture
    extends class_1043 {
        Texture(class_2960 class_29602, class_1011 class_10112) {
            super(() -> ((class_2960)class_29602).toString(), class_10112);
        }

        public class_12137 method_75484() {
            return RenderSystem.getSamplerCache().method_75293(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.LINEAR, false);
        }
    }
}

