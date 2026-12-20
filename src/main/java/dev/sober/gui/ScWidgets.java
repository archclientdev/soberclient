/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_408
 *  net.minecraft.class_5348
 *  net.minecraft.class_634
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 *  org.joml.Matrix3x2fStack
 *  org.lwjgl.glfw.GLFW
 */
package dev.sober.gui;

import dev.sober.SoberClient;
import dev.sober.gui.Backdrop;
import dev.sober.gui.BrandTextures;
import dev.sober.gui.CrispText;
import dev.sober.gui.ScSpotifyCard;
import dev.sober.gui.Smooth;
import dev.sober.gui.SoberScreen;
import dev.sober.module.Module;
import dev.sober.modules.sc.ScClock;
import dev.sober.modules.sc.ScCoords;
import dev.sober.modules.sc.ScEffects;
import dev.sober.modules.sc.ScFps;
import dev.sober.modules.sc.ScModuleList;
import dev.sober.modules.sc.ScPing;
import dev.sober.modules.sc.ScSpeed;
import dev.sober.modules.sc.ScSpotify;
import dev.sober.modules.sc.ScTps;
import dev.sober.modules.sc.ScWatermark;
import dev.sober.modules.sc.ScWidget;
import dev.sober.music.SpotifyLink;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_5348;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_746;
import org.joml.Matrix3x2fStack;
import org.lwjgl.glfw.GLFW;

public final class ScWidgets {
    private static final String SANS = "geist-semibold.ttf";
    private static final String SANS_LIGHT = "geist-medium.ttf";
    private static final String MONO = "robotomono-medium.ttf";
    private static final String[] DIRS = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static final int WHITE = -1;
    private static final int SOFT = -1775634;
    private static final int MUTED = -5656643;
    private static final int TINT = 724241;
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 3.0f;
    private static final List<ScWidget> WIDGETS = new ArrayList<ScWidget>();
    private static final List<Module> EXTRA = new ArrayList<Module>();
    private static final Map<Module, Boolean> EXTRA_ON = new HashMap<Module, Boolean>();
    private static final Map<Module, Float> SLIDE = new HashMap<Module, Float>();
    private static final Map<ScWidget, Boolean> SAVED_ON = new HashMap<ScWidget, Boolean>();
    private static ScWidget dragging;
    private static ScSpotify volumeDrag;
    private static long lastVolumeSend;
    private static float grabDX;
    private static float grabDY;
    private static int lastSW;
    private static int lastSH;
    private static long lastFrame;
    private static boolean nameBroken;
    private static boolean effectsBroken;
    private static boolean pingBroken;
    private static final int CHIP_H = 15;
    private static final int PAD = 7;
    static final String MC_FONT = "minecraft";

    public static void remember(Module module) {
        EXTRA.add(module);
    }

    private ScWidgets() {
    }

    public static List<ScWidget> create() {
        if (WIDGETS.isEmpty()) {
            WIDGETS.add(new ScWatermark());
            WIDGETS.add(new ScFps());
            WIDGETS.add(new ScPing());
            WIDGETS.add(new ScTps());
            WIDGETS.add(new ScSpeed());
            WIDGETS.add(new ScCoords());
            WIDGETS.add(new ScClock());
            WIDGETS.add(new ScModuleList());
            WIDGETS.add(new ScEffects());
            WIDGETS.add(new ScSpotify());
            for (ScWidget scWidget : WIDGETS) {
                scWidget.resetLayout();
            }
        }
        return List.copyOf(WIDGETS);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render(class_332 class_3322) {
        Boolean bl;
        boolean bl2;
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1724 == null) {
            return;
        }
        boolean bl3 = class_3102.field_1755 instanceof class_408;
        if (!bl3 && class_3102.field_1690 != null && class_3102.field_1690.field_1842) {
            return;
        }
        if (!bl3 && dragging != null) {
            ScWidgets.endDrag();
        }
        long l = System.nanoTime();
        float f = lastFrame == 0L ? 1.0f : Math.min(4.0f, (float)(l - lastFrame) / 1.6666667E7f);
        lastFrame = l;
        int n = class_3322.method_51421();
        int n2 = class_3322.method_51443();
        lastSW = n;
        lastSH = n2;
        boolean bl4 = false;
        for (ScWidget module : WIDGETS) {
            bl2 = module.isActive();
            bl = SAVED_ON.get(module);
            if (bl != null && bl != bl2) {
                bl4 = true;
            }
            SAVED_ON.put(module, bl2);
            if (!bl2 || !ScWidgets.measure(module, class_3102, bl3, f)) continue;
            float[] fArray = ScWidgets.box(module, n, n2);
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            matrix3x2fStack.translate(fArray[0], fArray[1]);
            matrix3x2fStack.scale(module.scale, module.scale);
            try {
                ScWidgets.draw(module, class_3322, class_3102, bl3);
            }
            finally {
                matrix3x2fStack.popMatrix();
            }
        }
        for (Module module : EXTRA) {
            bl = EXTRA_ON.put(module, bl2 = module.isActive());
            if (bl == null || bl == bl2) continue;
            bl4 = true;
        }
        if (bl4) {
            ScWidgets.save();
        }
    }

    public static void editor(class_332 class_3322, int n, int n2) {
        boolean bl;
        class_310 class_3102 = class_310.method_1551();
        if (volumeDrag != null) {
            bl = false;
            try {
                bl = GLFW.glfwGetMouseButton((long)class_3102.method_22683().method_4490(), (int)0) == 1;
            }
            catch (LinkageError | RuntimeException throwable) {
                // empty catch block
            }
            if (bl) {
                float[] fArray = ScWidgets.box(volumeDrag, lastSW, lastSH);
                long l = System.currentTimeMillis();
                if (l - lastVolumeSend > 90L) {
                    ScSpotifyCard.volumeAt(((float)n - fArray[0]) / ScWidgets.volumeDrag.scale);
                    lastVolumeSend = l;
                }
            } else {
                volumeDrag = null;
            }
        }
        if (dragging != null) {
            bl = true;
            try {
                bl = GLFW.glfwGetMouseButton((long)class_3102.method_22683().method_4490(), (int)0) == 1;
            }
            catch (LinkageError | RuntimeException throwable) {
                // empty catch block
            }
            if (bl) {
                float f = ScWidgets.dragging.w * ScWidgets.dragging.scale;
                float f2 = ScWidgets.dragging.h * ScWidgets.dragging.scale;
                float f3 = ScWidgets.clamp((float)n - grabDX, 0.0f, Math.max(0.0f, (float)lastSW - f));
                float f4 = ScWidgets.clamp((float)n2 - grabDY, 0.0f, Math.max(0.0f, (float)lastSH - f2));
                ScWidgets.place(dragging, f3, f4, lastSW, lastSH);
            } else {
                ScWidgets.endDrag();
            }
        }
        ScWidget scWidget = ScWidgets.hit(n, n2);
        for (ScWidget scWidget2 : WIDGETS) {
            if (!scWidget2.isActive()) continue;
            float[] fArray = ScWidgets.box(scWidget2, lastSW, lastSH);
            int n3 = Math.round(fArray[0]) - 2;
            int n4 = Math.round(fArray[1]) - 2;
            int n5 = Math.round(scWidget2.w * scWidget2.scale) + 4;
            int n6 = Math.round(scWidget2.h * scWidget2.scale) + 4;
            int n7 = scWidget2 == dragging ? -520093697 : (scWidget2 == scWidget ? -1593835521 : 0x50FFFFFF);
            Smooth.outline(class_3322, n3, n4, n5, n6, Math.round(9.0f * scWidget2.scale) + 2, n7);
            if (scWidget2 != scWidget && scWidget2 != dragging) continue;
            String string = scWidget2.name + "  " + Math.round(scWidget2.scale * 100.0f) + "%";
            float f = ScWidgets.width(string, SANS_LIGHT, 6.0f, 0.0f);
            int n8 = n4 - 11 < 0 ? n4 + n6 + 2 : n4 - 11;
            Smooth.rect(class_3322, n3, n8, Math.round(f + 8.0f), 10, 4, -1342177280);
            ScWidgets.text(class_3322, string, SANS_LIGHT, n3 + 4, (float)n8 + 7.0f, 6.0f, 0.0f, -1);
        }
    }

    public static boolean grab(int n, int n2) {
        float f;
        float f2;
        ScSpotify scSpotify;
        ScWidget scWidget = ScWidgets.hit(n, n2);
        if (scWidget == null) {
            return false;
        }
        float[] fArray = ScWidgets.box(scWidget, lastSW, lastSH);
        if (scWidget instanceof ScSpotify && ScSpotifyCard.click(scSpotify = (ScSpotify)scWidget, f2 = ((float)n - fArray[0]) / scWidget.scale, f = ((float)n2 - fArray[1]) / scWidget.scale)) {
            if (ScSpotifyCard.overVolume(f2, f)) {
                volumeDrag = scSpotify;
            }
            return true;
        }
        dragging = scWidget;
        grabDX = (float)n - fArray[0];
        grabDY = (float)n2 - fArray[1];
        return true;
    }

    public static boolean scroll(int n, int n2, double d) {
        float f;
        float f2;
        ScWidget scWidget = ScWidgets.hit(n, n2);
        if (scWidget == null) {
            return false;
        }
        float[] fArray = ScWidgets.box(scWidget, lastSW, lastSH);
        if (scWidget instanceof ScSpotify) {
            ScSpotify scSpotify = (ScSpotify)scWidget;
            f2 = ((float)n - fArray[0]) / scWidget.scale;
            f = ((float)n2 - fArray[1]) / scWidget.scale;
            if (ScSpotifyCard.overVolume(f2, f)) {
                ScSpotifyCard.scrollVolume(scSpotify, d);
                return true;
            }
        }
        float f3 = fArray[0] + scWidget.w * scWidget.scale / 2.0f;
        f2 = fArray[1] + scWidget.h * scWidget.scale / 2.0f;
        scWidget.scale = ScWidgets.clamp((float)Math.round((scWidget.scale + (float)d * 0.1f) * 10.0f) / 10.0f, 0.5f, 3.0f);
        f = scWidget.w * scWidget.scale;
        float f4 = scWidget.h * scWidget.scale;
        ScWidgets.place(scWidget, ScWidgets.clamp(f3 - f / 2.0f, 0.0f, Math.max(0.0f, (float)lastSW - f)), ScWidgets.clamp(f2 - f4 / 2.0f, 0.0f, Math.max(0.0f, (float)lastSH - f4)), lastSW, lastSH);
        ScWidgets.save();
        return true;
    }

    private static ScWidget hit(int n, int n2) {
        for (int i = WIDGETS.size() - 1; i >= 0; --i) {
            float[] fArray;
            ScWidget scWidget = WIDGETS.get(i);
            if (!scWidget.isActive() || scWidget.w <= 0.0f || !((float)n >= (fArray = ScWidgets.box(scWidget, lastSW, lastSH))[0]) || !((float)n2 >= fArray[1]) || !((float)n <= fArray[0] + scWidget.w * scWidget.scale) || !((float)n2 <= fArray[1] + scWidget.h * scWidget.scale)) continue;
            return scWidget;
        }
        return null;
    }

    private static void endDrag() {
        dragging = null;
        ScWidgets.save();
    }

    private static float[] box(ScWidget scWidget, int n, int n2) {
        float f = scWidget.w * scWidget.scale;
        float f2 = scWidget.h * scWidget.scale;
        float f3 = scWidget.right ? (float)n - scWidget.edgeX - f : scWidget.edgeX;
        float f4 = scWidget.bottom ? (float)n2 - scWidget.edgeY - f2 : scWidget.edgeY;
        return new float[]{ScWidgets.clamp(f3, 0.0f, Math.max(0.0f, (float)n - f)), ScWidgets.clamp(f4, 0.0f, Math.max(0.0f, (float)n2 - f2))};
    }

    private static void place(ScWidget scWidget, float f, float f2, int n, int n2) {
        float f3 = scWidget.w * scWidget.scale;
        float f4 = scWidget.h * scWidget.scale;
        scWidget.right = f + f3 / 2.0f > (float)n / 2.0f;
        scWidget.bottom = f2 + f4 / 2.0f > (float)n2 / 2.0f;
        scWidget.edgeX = scWidget.right ? (float)n - f - f3 : f;
        scWidget.edgeY = scWidget.bottom ? (float)n2 - f2 - f4 : f2;
    }

    private static boolean measure(ScWidget scWidget, class_310 class_3102, boolean bl, float f) {
        if (scWidget instanceof ScSpotify) {
            ScSpotify scSpotify = (ScSpotify)scWidget;
            SpotifyLink.start();
            if (!SpotifyLink.connected && !bl) {
                return false;
            }
            scWidget.w = 172.0f;
            scWidget.h = ScSpotifyCard.height(scSpotify);
            return true;
        }
        if (scWidget instanceof ScWatermark) {
            ScWatermark scWatermark = (ScWatermark)scWidget;
            float f2 = ScWidgets.logoWidth(14.0f);
            String string = scWatermark.showName.get() != false ? ScWidgets.playerName(class_3102.field_1724) : null;
            float f3 = Math.max(ScWidgets.width("SoberClient", SANS, 8.0f, 0.2f), string == null ? 0.0f : ScWidgets.width(string, MONO, 6.4f, 0.0f));
            scWidget.w = 9.0f + f2 + 8.0f + f3 + 11.0f;
            scWidget.h = string == null ? 24.0f : 31.0f;
            return true;
        }
        if (scWidget instanceof ScModuleList) {
            ScModuleList scModuleList = (ScModuleList)scWidget;
            List<Module> list = ScWidgets.shownModules(scModuleList, f);
            if (list.isEmpty()) {
                if (!bl) {
                    return false;
                }
                scWidget.w = ScWidgets.width("Module List", SANS_LIGHT, 6.8f, 0.0f) + 12.0f;
                scWidget.h = 22.0f;
                return true;
            }
            float f4 = 0.0f;
            float f5 = 0.0f;
            for (Module module : list) {
                float f6 = ScWidgets.ease(SLIDE.get(module));
                f4 = Math.max(f4, ScWidgets.rowWidth(module, scModuleList.info.get()) * f6);
                f5 += 11.0f * f6;
            }
            scWidget.w = f4 + 12.0f;
            scWidget.h = f5 + 10.0f;
            return true;
        }
        if (scWidget instanceof ScEffects) {
            List<String[]> list = ScWidgets.effectRows(class_3102);
            if (list.isEmpty()) {
                if (!bl) {
                    return false;
                }
                scWidget.w = ScWidgets.width("Effects", SANS_LIGHT, 6.6f, 0.0f) + 12.0f;
                scWidget.h = 22.0f;
                return true;
            }
            float f7 = 0.0f;
            float f8 = 0.0f;
            for (String[] stringArray : list) {
                f7 = Math.max(f7, ScWidgets.width(stringArray[0], SANS_LIGHT, 6.6f, 0.0f));
                f8 = Math.max(f8, ScWidgets.width(stringArray[1], MONO, 6.3f, 0.0f));
            }
            scWidget.w = 6.0f + f7 + 12.0f + f8 + 6.0f;
            scWidget.h = list.size() * 11 + 10;
            return true;
        }
        String[] stringArray = ScWidgets.chip(scWidget, class_3102);
        if (stringArray == null) {
            return false;
        }
        scWidget.w = 7.0f + ScWidgets.width(stringArray[0], SANS_LIGHT, 6.5f, 0.0f) + 6.0f + ScWidgets.width(stringArray[1], MONO, 6.6f, 0.0f) + 7.0f;
        scWidget.h = 15.0f;
        return true;
    }

    private static void draw(ScWidget scWidget, class_332 class_3322, class_310 class_3102, boolean bl) {
        int n = Math.round(scWidget.w);
        int n2 = Math.round(scWidget.h);
        float f = scWidget.glassStrength();
        if (scWidget instanceof ScSpotify) {
            ScSpotify scSpotify = (ScSpotify)scWidget;
            ScWidgets.glass(class_3322, 0, 0, n, n2, 10, f);
            ScSpotifyCard.draw(class_3322, scSpotify, n, n2, scWidget.scale);
            return;
        }
        if (scWidget instanceof ScWatermark) {
            ScWatermark scWatermark = (ScWatermark)scWidget;
            ScWidgets.glass(class_3322, 0, 0, n, n2, 9, f);
            float f2 = 14.0f;
            float f3 = ScWidgets.logoWidth(f2);
            BrandTextures.Sprite sprite = BrandTextures.fit("sc_logo", f2 * Smooth.pixelsPerUnit(class_3322) * 2.0f * scWidget.scale);
            if (sprite != null) {
                SoberScreen.image(class_3322, sprite, 9.0f, ((float)n2 - f2) / 2.0f, f3, f2, -1);
            }
            int n3 = Math.round(9.0f + f3 + 8.0f);
            Smooth.rect(class_3322, n3 - 5, 7, 1, n2 - 14, 0, 0x26FFFFFF);
            String string = scWatermark.showName.get() != false ? ScWidgets.playerName(class_3102.field_1724) : null;
            ScWidgets.shadowed(class_3322, "SoberClient", SANS, n3, string == null ? 15.0f : 13.0f, 8.0f, 0.2f, -1);
            if (string != null) {
                ScWidgets.shadowed(class_3322, string, MONO, n3, 23.5f, 6.4f, 0.0f, -5656643);
            }
            return;
        }
        if (scWidget instanceof ScModuleList) {
            ScModuleList scModuleList = (ScModuleList)scWidget;
            ScWidgets.glass(class_3322, 0, 0, n, n2, 8, f);
            List<Module> list = ScWidgets.shownModules(scModuleList, 0.0f);
            if (list.isEmpty()) {
                ScWidgets.shadowed(class_3322, "Module List", SANS_LIGHT, 6.0f, 14.0f, 6.8f, 0.0f, -5656643);
                return;
            }
            boolean bl2 = scModuleList.info.get();
            float f4 = 5.0f;
            for (Module module : list) {
                String string;
                float f5 = ScWidgets.ease(SLIDE.get(module));
                int n4 = Math.round(255.0f * f5);
                float f6 = ScWidgets.rowWidth(module, bl2);
                float f7 = scWidget.right ? (float)(n - 6) - f6 + (1.0f - f5) * 14.0f : 6.0f - (1.0f - f5) * 14.0f;
                ScWidgets.shadowed(class_3322, module.name, SANS_LIGHT, f7, f4 + 6.6f, 6.8f, 0.0f, ScWidgets.alpha(-1, n4));
                String string2 = string = bl2 ? ScWidgets.info(module) : null;
                if (string != null) {
                    ScWidgets.shadowed(class_3322, string, MONO, f7 + ScWidgets.width(module.name, SANS_LIGHT, 6.8f, 0.0f) + 4.0f, f4 + 6.6f, 6.1f, 0.0f, ScWidgets.alpha(-5656643, n4));
                }
                f4 += 11.0f * f5;
            }
            return;
        }
        if (scWidget instanceof ScEffects) {
            ScWidgets.glass(class_3322, 0, 0, n, n2, 8, f);
            List<String[]> list = ScWidgets.effectRows(class_3102);
            if (list.isEmpty()) {
                ScWidgets.shadowed(class_3322, "Effects", SANS_LIGHT, 6.0f, 14.0f, 6.6f, 0.0f, -5656643);
                return;
            }
            boolean bl3 = System.currentTimeMillis() / 400L % 2L == 0L;
            float f8 = 5.0f;
            for (String[] stringArray : list) {
                ScWidgets.shadowed(class_3322, stringArray[0], SANS_LIGHT, 6.0f, f8 + 6.6f, 6.6f, 0.0f, -1);
                float f9 = ScWidgets.width(stringArray[1], MONO, 6.3f, 0.0f);
                ScWidgets.shadowed(class_3322, stringArray[1], MONO, (float)(n - 6) - f9, f8 + 6.6f, 6.3f, 0.0f, stringArray[2].equals("1") && bl3 ? -5656643 : -1775634);
                f8 += 11.0f;
            }
            return;
        }
        String[] stringArray = ScWidgets.chip(scWidget, class_3102);
        if (stringArray == null) {
            return;
        }
        ScWidgets.glass(class_3322, 0, 0, n, n2, 7, f);
        ScWidgets.shadowed(class_3322, stringArray[0], SANS_LIGHT, 7.0f, 10.0f, 6.5f, 0.0f, -5656643);
        float f10 = ScWidgets.width(stringArray[1], MONO, 6.6f, 0.0f);
        ScWidgets.shadowed(class_3322, stringArray[1], MONO, (float)(n - 7) - f10, 10.1f, 6.6f, 0.0f, -1775634);
    }

    private static String[] chip(ScWidget scWidget, class_310 class_3102) {
        class_746 class_7462 = class_3102.field_1724;
        if (scWidget instanceof ScFps) {
            return new String[]{"FPS", Integer.toString(class_3102.method_47599())};
        }
        if (scWidget instanceof ScPing) {
            int n = ScWidgets.ping(class_3102, class_7462);
            return new String[]{"Ping", n < 0 ? "--" : n + " ms"};
        }
        if (scWidget instanceof ScTps) {
            double d = Metrics.tps();
            return new String[]{"TPS", d <= 0.0 ? "--" : String.format(Locale.ROOT, "%.1f", d)};
        }
        if (scWidget instanceof ScSpeed) {
            return new String[]{"Speed", String.format(Locale.ROOT, "%.1f b/s", Metrics.bps(class_7462))};
        }
        if (scWidget instanceof ScCoords) {
            ScCoords scCoords = (ScCoords)scWidget;
            Object object = String.format(Locale.ROOT, "%d  %d  %d", (int)Math.floor(class_7462.method_23317()), (int)Math.floor(class_7462.method_23318()), (int)Math.floor(class_7462.method_23321()));
            if (scCoords.facing.get().booleanValue()) {
                object = (String)object + "  " + ScWidgets.facing(class_7462);
            }
            return new String[]{"XYZ", object};
        }
        if (scWidget instanceof ScClock) {
            ScClock scClock = (ScClock)scWidget;
            DateTimeFormatter dateTimeFormatter = scClock.twelveHour.get() != false ? DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT) : DateTimeFormatter.ofPattern("HH:mm");
            return new String[]{"Time", LocalTime.now().format(dateTimeFormatter)};
        }
        return null;
    }

    private static List<Module> shownModules(ScModuleList scModuleList, float f) {
        ArrayList<Module> arrayList = new ArrayList<Module>();
        for (Module module2 : SoberClient.MODULES.all()) {
            boolean bl = module2.isActive() && module2.showInHud() && !(module2 instanceof ScWidget);
            float f2 = SLIDE.getOrDefault(module2, Float.valueOf(0.0f)).floatValue();
            if (f > 0.0f) {
                f2 += ((bl ? 1.0f : 0.0f) - f2) * Math.min(1.0f, 0.22f * f);
                float f3 = bl ? 1.0f : 0.0f;
                if (Math.abs(f2 - f3) < 0.01f) {
                    f2 = bl ? 1.0f : 0.0f;
                }
                SLIDE.put(module2, Float.valueOf(f2));
            }
            if (!(f2 > 0.01f)) continue;
            arrayList.add(module2);
        }
        boolean bl = scModuleList.info.get();
        if (scModuleList.sort.get() == ScModuleList.Sort.Alphabetical) {
            arrayList.sort(Comparator.comparing(module -> module.name.toLowerCase(Locale.ROOT)));
        } else {
            arrayList.sort(Comparator.comparingDouble(module -> -ScWidgets.rowWidth(module, bl)));
        }
        return arrayList;
    }

    private static float rowWidth(Module module, boolean bl) {
        String string;
        float f = ScWidgets.width(module.name, SANS_LIGHT, 6.8f, 0.0f);
        String string2 = string = bl ? ScWidgets.info(module) : null;
        if (string != null) {
            f += ScWidgets.width(string, MONO, 6.1f, 0.0f) + 4.0f;
        }
        return f;
    }

    private static String info(Module module) {
        try {
            String string = module.getInfoString();
            return string == null || string.isBlank() ? null : string;
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    private static List<String[]> effectRows(class_310 class_3102) {
        Collection collection;
        ArrayList<String[]> arrayList = new ArrayList<String[]>();
        if (effectsBroken) {
            return arrayList;
        }
        try {
            collection = class_3102.field_1724.method_6026();
        }
        catch (LinkageError linkageError) {
            effectsBroken = true;
            return arrayList;
        }
        if (collection == null) {
            return arrayList;
        }
        for (class_1293 class_12932 : collection) {
            int n;
            Object object = ScWidgets.effectName(class_12932);
            int n2 = class_12932.method_5578();
            if (n2 > 0) {
                object = (String)object + " " + ScWidgets.roman(n2 + 1);
            }
            String string = (n = class_12932.method_5584()) < 0 ? "--:--" : String.format(Locale.ROOT, "%d:%02d", n / 1200, n / 20 % 60);
            arrayList.add(new String[]{object, string, n >= 0 && n < 200 ? "1" : "0"});
        }
        return arrayList;
    }

    private static String effectName(class_1293 class_12932) {
        try {
            class_1291 class_12912 = (class_1291)class_12932.method_5579().comp_349();
            String string = class_12912.method_5560().getString();
            if (string != null && !string.isBlank()) {
                return string;
            }
        }
        catch (LinkageError | RuntimeException throwable) {
            // empty catch block
        }
        return "Effect";
    }

    private static String playerName(class_746 class_7462) {
        if (nameBroken) {
            return null;
        }
        try {
            return class_7462.method_5477().getString();
        }
        catch (LinkageError | RuntimeException throwable) {
            nameBroken = true;
            return null;
        }
    }

    private static int ping(class_310 class_3102, class_746 class_7462) {
        if (pingBroken) {
            return -1;
        }
        try {
            class_634 class_6342 = class_3102.method_1562();
            if (class_6342 == null) {
                return -1;
            }
            class_640 class_6402 = class_6342.method_2871(class_7462.method_5667());
            return class_6402 == null ? -1 : class_6402.method_2959();
        }
        catch (LinkageError | RuntimeException throwable) {
            pingBroken = true;
            return -1;
        }
    }

    private static String facing(class_746 class_7462) {
        float f = (class_7462.method_5705(1.0f) % 360.0f + 360.0f) % 360.0f;
        return DIRS[Math.round(f / 45.0f) & 7];
    }

    private static String roman(int n) {
        return switch (n) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> Integer.toString(n);
        };
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("sober-sc-hud.properties");
    }

    public static void load() {
        Properties properties;
        block15: {
            properties = new Properties();
            try {
                Iterator<Module> iterator = ScWidgets.file();
                if (!Files.exists((Path)((Object)iterator), new LinkOption[0])) break block15;
                try (InputStream object = Files.newInputStream((Path)((Object)iterator), new OpenOption[0]);){
                    properties.load(object);
                }
            }
            catch (Exception exception) {
                System.err.println("[Sober] SC HUD layout could not be read: " + String.valueOf(exception));
            }
        }
        for (ScWidget scWidget : WIDGETS) {
            String string = scWidget.getClass().getSimpleName() + ".";
            try {
                if (properties.containsKey(string + "x")) {
                    scWidget.edgeX = Float.parseFloat(properties.getProperty(string + "x"));
                    scWidget.edgeY = Float.parseFloat(properties.getProperty(string + "y"));
                    scWidget.right = Boolean.parseBoolean(properties.getProperty(string + "right"));
                    scWidget.bottom = Boolean.parseBoolean(properties.getProperty(string + "bottom"));
                    scWidget.scale = ScWidgets.clamp(Float.parseFloat(properties.getProperty(string + "scale", "1")), 0.5f, 3.0f);
                }
            }
            catch (RuntimeException runtimeException) {
                scWidget.resetLayout();
            }
            boolean bl = Boolean.parseBoolean(properties.getProperty(string + "on", "true"));
            if (bl != scWidget.isActive()) {
                scWidget.setEnabledSilently(bl);
            }
            SAVED_ON.put(scWidget, bl);
        }
        for (Module module : EXTRA) {
            boolean bl = Boolean.parseBoolean(properties.getProperty(module.getClass().getSimpleName() + ".on", "false"));
            if (bl != module.isActive()) {
                module.setEnabledSilently(bl);
            }
            EXTRA_ON.put(module, bl);
        }
    }

    public static void save() {
        Properties properties = new Properties();
        for (ScWidget object : WIDGETS) {
            String string = object.getClass().getSimpleName() + ".";
            properties.setProperty(string + "x", Float.toString(object.edgeX));
            properties.setProperty(string + "y", Float.toString(object.edgeY));
            properties.setProperty(string + "right", Boolean.toString(object.right));
            properties.setProperty(string + "bottom", Boolean.toString(object.bottom));
            properties.setProperty(string + "scale", Float.toString(object.scale));
            properties.setProperty(string + "on", Boolean.toString(object.isActive()));
        }
        for (Module module : EXTRA) {
            properties.setProperty(module.getClass().getSimpleName() + ".on", Boolean.toString(module.isActive()));
        }
        try {
            Path path = ScWidgets.file();
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
                properties.store(outputStream, "SC HUD layout");
            }
        }
        catch (Exception exception) {
            System.err.println("[Sober] SC HUD layout could not be saved: " + String.valueOf(exception));
        }
    }

    private static float logoWidth(float f) {
        BrandTextures.Sprite sprite = BrandTextures.get("sc_logo");
        return sprite == null ? f * 1.84f : f * (float)sprite.width() / (float)sprite.height();
    }

    private static void glass(class_332 class_3322, int n, int n2, int n3, int n4, int n5, float f) {
        boolean bl;
        float f2 = Math.max(2.0f, Math.min(13.0f, (float)Math.min(n3, n4) * 0.13f));
        try {
            bl = Backdrop.glass(class_3322, n, n2, n3, n4, n5, f, f2, 724241);
        }
        catch (RuntimeException runtimeException) {
            bl = false;
        }
        if (!bl) {
            Smooth.rect(class_3322, n, n2, n3, n4, n5, ScWidgets.alpha(1382173, Math.round(150.0f * f)));
        }
        Smooth.rect(class_3322, n + n5, n2 + 1, Math.max(0, n3 - n5 * 2), 1, 0, ScWidgets.alpha(-1, Math.round(44.0f * f)));
        Smooth.outline(class_3322, n, n2, n3, n4, n5, ScWidgets.alpha(-1, Math.round(58.0f * f)));
    }

    static float width(String string, String string2, float f, float f2) {
        if (MC_FONT.equals(string2)) {
            class_310 class_3102 = class_310.method_1551();
            return (float)class_3102.field_1772.method_27525((class_5348)class_2561.method_43470((String)string)) * f / 8.0f;
        }
        if (CrispText.canDisplay(string, string2)) {
            return CrispText.width(string, string2, f, f2);
        }
        class_310 class_3103 = class_310.method_1551();
        return (float)class_3103.field_1772.method_27525((class_5348)class_2561.method_43470((String)string)) * f / 8.6f;
    }

    static void shadowed(class_332 class_3322, String string, String string2, float f, float f2, float f3, float f4, int n) {
        if (MC_FONT.equals(string2)) {
            ScWidgets.mcText(class_3322, string, f, f2, f3, n, true);
            return;
        }
        ScWidgets.text(class_3322, string, string2, f + 0.5f, f2 + 0.6f, f3, f4, ScWidgets.alpha(-16777216, (n >>> 24) * 110 / 255));
        ScWidgets.text(class_3322, string, string2, f, f2, f3, f4, n);
    }

    static void text(class_332 class_3322, String string, String string2, float f, float f2, float f3, float f4, int n) {
        if (MC_FONT.equals(string2)) {
            ScWidgets.mcText(class_3322, string, f, f2, f3, n, false);
            return;
        }
        if (CrispText.canDisplay(string, string2)) {
            CrispText.draw(class_3322, string, string2, f, f2, f3, f4, n);
        } else {
            class_310 class_3102 = class_310.method_1551();
            class_3322.method_51439(class_3102.field_1772, (class_2561)class_2561.method_43470((String)string), Math.round(f), Math.round(f2 - 7.0f), n, false);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void mcText(class_332 class_3322, String string, float f, float f2, float f3, int n, boolean bl) {
        class_310 class_3102 = class_310.method_1551();
        float f4 = f3 / 8.0f;
        Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
        matrix3x2fStack.pushMatrix();
        matrix3x2fStack.translate(f, f2 - 7.0f * f4);
        matrix3x2fStack.scale(f4, f4);
        try {
            class_3322.method_51439(class_3102.field_1772, (class_2561)class_2561.method_43470((String)string), 0, 0, n, bl);
        }
        finally {
            matrix3x2fStack.popMatrix();
        }
    }

    private static float ease(Float f) {
        float f2 = f == null ? 0.0f : f.floatValue();
        return 1.0f - (1.0f - f2) * (1.0f - f2);
    }

    private static float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    private static int alpha(int n, int n2) {
        return Math.max(0, Math.min(255, n2)) << 24 | n & 0xFFFFFF;
    }

    static {
        lastSW = 1;
        lastSH = 1;
    }

    private static final class Metrics {
        private static double lastX = Double.NaN;
        private static double lastZ;
        private static double speed;
        private static long lastNanos;
        private static final Map<String, Field> FIELDS;

        private Metrics() {
        }

        static double bps(class_746 class_7462) {
            long l = System.nanoTime();
            double d = class_7462.method_23317();
            double d2 = class_7462.method_23321();
            if (Double.isNaN(lastX)) {
                lastX = d;
                lastZ = d2;
                lastNanos = l;
                return speed;
            }
            double d3 = (double)(l - lastNanos) / 1.0E9;
            if (d3 >= 0.05) {
                double d4 = d - lastX;
                double d5 = d2 - lastZ;
                double d6 = Math.sqrt(d4 * d4 + d5 * d5) / d3;
                if (d6 < 200.0) {
                    speed += (d6 - speed) * 0.5;
                }
                lastX = d;
                lastZ = d2;
                lastNanos = l;
            }
            return speed;
        }

        static double tps() {
            double d = Metrics.readStatic("dev.sober.gui.HudMetrics", "tps");
            if (d > 0.0) {
                return d;
            }
            return Metrics.readStatic("dusk.cord.ClientWidgets", "tps");
        }

        private static double readStatic(String string, String string2) {
            String string3 = string + "#" + string2;
            try {
                double d;
                Field field = FIELDS.get(string3);
                if (field == null) {
                    if (FIELDS.containsKey(string3)) {
                        return -1.0;
                    }
                    field = Class.forName(string).getDeclaredField(string2);
                    field.setAccessible(true);
                    FIELDS.put(string3, field);
                }
                return (d = field.getDouble(null)) > 0.0 && d <= 25.0 ? d : -1.0;
            }
            catch (LinkageError | ReflectiveOperationException | RuntimeException throwable) {
                FIELDS.put(string3, null);
                return -1.0;
            }
        }

        static {
            FIELDS = new HashMap<String, Field>();
        }
    }
}

