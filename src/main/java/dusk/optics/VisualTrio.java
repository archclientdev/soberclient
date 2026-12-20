/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1058
 *  net.minecraft.class_1059
 *  net.minecraft.class_10725
 *  net.minecraft.class_1087
 *  net.minecraft.class_10889
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_5611
 *  net.minecraft.class_5819
 *  net.minecraft.class_777
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dusk.optics;

import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.IntSetting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_10725;
import net.minecraft.class_1087;
import net.minecraft.class_10889;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5611;
import net.minecraft.class_5819;
import net.minecraft.class_777;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class VisualTrio
implements ClientModInitializer {
    static final Map<String, IntSetting> sliders = new LinkedHashMap<String, IntSetting>();
    static final Option tiny = new Option("tiny", "Tiny Totem", "Shrink only the totem pop animation.");
    static final Option fire = new Option("fire", "Custom Fire", "Shape regular and soul fire in the world. Changes apply after dragging.");
    static final Option aspect = new Option("aspect", "Aspect", "Set the base field of view while keeping movement and zoom effects.");
    static final Option particles = new Option("particles", "Particles", "Hide crystal and anchor blasts, explosion debris, anchor sparks and flame particles.");
    static final ColorSetting tint = fire.tint();
    static final IntSetting pop = tiny.slider("pop", "Pop size (%)", "100 is normal size.", 28, 5, 100);
    static final IntSetting lift = fire.slider("lift", "Floor offset (%)", "Vertical offset in percent of a block. Zero rests on the ground.", 0, -50, 100);
    static final IntSetting height = fire.slider("height", "Flame height (%)", "Scale flame height from the base.", 58, 10, 175);
    static final IntSetting width = fire.slider("width", "Flame width (%)", "Scale flame width around the center of the block.", 90, 20, 150);
    static final BoolSetting smoke = fire.smoke();
    static final IntSetting fov = aspect.slider("fov", "FOV", "Base field of view in degrees.", 90, 30, 140);
    static final List<Option> all = List.of(tiny, fire, aspect, particles);
    static Path file;
    static boolean ready;
    static long refresh;
    static long save;
    static volatile Shape shape;

    public static boolean clear() {
        return ready && particles.isActive();
    }

    public static boolean noSmoke() {
        return ready && fire.isActive() && (Boolean)smoke.get() != false;
    }

    public void onInitializeClient() {
        file = FabricLoader.getInstance().getConfigDir().resolve("sober-optics.properties");
        Properties properties = new Properties();
        if (Files.exists(file, new LinkOption[0])) {
            try (Iterator<Option> iterator = Files.newInputStream(file, new OpenOption[0]);){
                properties.load((InputStream)((Object)iterator));
            }
            catch (Exception exception) {
                System.err.println(exception);
            }
        }
        for (Map.Entry object : sliders.entrySet()) {
            if (!properties.containsKey(object.getKey())) continue;
            try {
                IntSetting intSetting = (IntSetting)object.getValue();
                intSetting.set(Math.clamp((long)Integer.parseInt(properties.getProperty((String)object.getKey())), intSetting.min, intSetting.max));
            }
            catch (NumberFormatException numberFormatException) {}
        }
        smoke.set(Boolean.parseBoolean(properties.getProperty("noSmoke")));
        if (properties.containsKey("tint")) {
            try {
                tint.set(Color.fromPacked(Integer.parseInt(properties.getProperty("tint"))));
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        for (Option option : all) {
            SoberClient.MODULES.add(option);
            option.setEnabledSilently(Boolean.parseBoolean(properties.getProperty(option.key)));
        }
        VisualTrio.updateShape();
        ready = true;
    }

    static void changed(Option option) {
        if (!ready) {
            return;
        }
        save = System.nanoTime() + 200000000L;
        if (option == fire) {
            refresh = System.nanoTime() + 350000000L;
        }
    }

    static void updateShape() {
        shape = fire.isActive() ? new Shape((float)((Integer)width.get()).intValue() * 0.01f, (float)((Integer)height.get()).intValue() * 0.01f, (float)((Integer)lift.get()).intValue() * 0.01f, ((Color)tint.get()).packed()) : null;
    }

    public static void tick(class_310 class_3102) {
        Object object;
        long l = System.nanoTime();
        if (refresh != 0L && l >= refresh) {
            refresh = 0L;
            object = shape;
            VisualTrio.updateShape();
            if (!Objects.equals(object, shape) && class_3102.field_1687 != null) {
                class_3102.field_1769.method_3279();
            }
        }
        if (save != 0L && l >= save) {
            save = 0L;
            object = new Properties();
            for (Option option : all) {
                ((Properties)object).setProperty(option.key, "" + option.isActive());
            }
            ((Properties)object).setProperty("noSmoke", ((Boolean)smoke.get()).toString());
            ((Properties)object).setProperty("tint", String.valueOf(((Color)tint.get()).packed()));
            sliders.forEach((arg_0, arg_1) -> VisualTrio.lambda$tick$0((Properties)object, arg_0, arg_1));
            try (OutputStream outputStream = Files.newOutputStream(file, new OpenOption[0]);){
                ((Properties)object).store(outputStream, "Sober visuals");
            }
            catch (Exception exception) {
                System.err.println(exception);
            }
        }
    }

    public static int baseFov(int n) {
        return aspect.isActive() ? (Integer)fov.get() : n;
    }

    public static float size(class_1799 class_17992) {
        return tiny.isActive() && class_17992 != null && class_17992.method_31574(class_1802.field_8288) ? (float)((Integer)pop.get()).intValue() * 0.01f : 1.0f;
    }

    public static class_1087 fireModel(class_1087 class_10872, class_2680 class_26802) {
        Shape shape = VisualTrio.shape;
        if (shape == null || class_10872 == null) {
            return class_10872;
        }
        class_2248 class_22482 = class_26802.method_26204();
        return class_22482 == class_2246.field_10036 || class_22482 == class_2246.field_22089 ? new Flame(class_10872, shape) : class_10872;
    }

    public static int color() {
        Shape shape = VisualTrio.shape;
        return shape == null ? -1 : shape.argb | 0xFF000000;
    }

    static long map(long l, class_1058 class_10582, class_1058 class_10583) {
        float f = (class_5611.method_76641((long)l) - class_10582.method_4594()) / (class_10582.method_4577() - class_10582.method_4594());
        float f2 = (class_5611.method_76642((long)l) - class_10582.method_4593()) / (class_10582.method_4575() - class_10582.method_4593());
        return class_5611.method_76640((float)class_10583.method_4580(f), (float)class_10583.method_4570(f2));
    }

    private static /* synthetic */ void lambda$tick$0(Properties properties, String string, IntSetting intSetting) {
        properties.setProperty(string, String.valueOf(intSetting.get()));
    }

    static final class Option
    extends Module {
        final String key;

        Option(String string, String string2, String string3) {
            super(string2, string3, Category.VISUALS);
            this.key = string;
        }

        BoolSetting smoke() {
            BoolSetting boolSetting = new BoolSetting("No Smoke", "Hide smoke from fire and soul fire blocks.", false);
            this.add(boolSetting);
            boolSetting.onChanged(bl -> VisualTrio.changed(null));
            return boolSetting;
        }

        ColorSetting tint() {
            ColorSetting colorSetting = new ColorSetting("Flame color", "Recolor regular and soul fire. Set alpha to zero for vanilla textures.", new Color(255, 139, 48, 255));
            this.add(colorSetting);
            colorSetting.onChanged(color -> VisualTrio.changed(this));
            return colorSetting;
        }

        IntSetting slider(String string, String string2, String string3, int n2, int n3, int n4) {
            IntSetting intSetting = new IntSetting(string2, string3, n2, n3, n4);
            this.add(intSetting);
            sliders.put(string, intSetting);
            intSetting.onChanged(n -> VisualTrio.changed(this));
            return intSetting;
        }

        @Override
        public void onEnable() {
            VisualTrio.changed(this);
        }

        @Override
        public void onDisable() {
            VisualTrio.changed(this);
        }
    }

    record Shape(float width, float height, float lift, int argb) {
        Vector3fc point(Vector3fc vector3fc) {
            return new Vector3f(0.5f + (vector3fc.x() - 0.5f) * this.width, vector3fc.y() * this.height + this.lift, 0.5f + (vector3fc.z() - 0.5f) * this.width);
        }

        class_777 quad(class_777 class_7772) {
            class_1059 class_10592;
            class_1058 class_10582;
            class_1058 class_10583 = class_7772.comp_3724();
            if (this.argb >>> 24 > 0 && (class_10582 = (class_10592 = class_310.method_1551().method_72703().method_73025(class_10725.field_56382)).method_4608(class_10583.method_45851().method_45816().toString().endsWith("_1") ? Sprites.B : Sprites.A)) != class_10592.method_73023()) {
                return new class_777(this.point(class_7772.comp_5238()), this.point(class_7772.comp_5239()), this.point(class_7772.comp_5240()), this.point(class_7772.comp_5241()), VisualTrio.map(class_7772.comp_5242(), class_10583, class_10582), VisualTrio.map(class_7772.comp_5243(), class_10583, class_10582), VisualTrio.map(class_7772.comp_5244(), class_10583, class_10582), VisualTrio.map(class_7772.comp_5245(), class_10583, class_10582), 0, class_7772.comp_3723(), class_10582, class_7772.comp_3725(), class_7772.comp_3726());
            }
            return new class_777(this.point(class_7772.comp_5238()), this.point(class_7772.comp_5239()), this.point(class_7772.comp_5240()), this.point(class_7772.comp_5241()), class_7772.comp_5242(), class_7772.comp_5243(), class_7772.comp_5244(), class_7772.comp_5245(), class_7772.comp_3722(), class_7772.comp_3723(), class_7772.comp_3724(), class_7772.comp_3725(), class_7772.comp_3726());
        }
    }

    record Flame(class_1087 base, Shape shape) implements class_1087
    {
        public class_1058 method_68511() {
            return this.base.method_68511();
        }

        public void method_68513(class_5819 class_58192, List<class_10889> list) {
            int n = list.size();
            this.base.method_68513(class_58192, list);
            for (int i = n; i < list.size(); ++i) {
                list.set(i, new Part(list.get(i), this.shape));
            }
        }
    }

    record Part(class_10889 base, Shape shape) implements class_10889
    {
        public class_1058 comp_3752() {
            return this.base.comp_3752();
        }

        public boolean comp_3751() {
            return this.base.comp_3751();
        }

        public List<class_777> method_68509(class_2350 class_23502) {
            List list = this.base.method_68509(class_23502);
            if (list.isEmpty()) {
                return list;
            }
            ArrayList<class_777> arrayList = new ArrayList<class_777>(list.size());
            for (class_777 class_7772 : list) {
                arrayList.add(this.shape.quad(class_7772));
            }
            return arrayList;
        }
    }

    static final class Sprites {
        static final class_2960 A = class_2960.method_60655((String)"sober", (String)"block/ember_a");
        static final class_2960 B = class_2960.method_60655((String)"sober", (String)"block/ember_b");

        Sprites() {
        }
    }
}

