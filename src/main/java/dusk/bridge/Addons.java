/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 */
package dusk.bridge;

import com.google.gson.JsonParser;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.module.ModuleManager;
import dev.sober.modules.AuctionSniper;
import dev.sober.modules.AutoJump;
import dev.sober.modules.AutoLog;
import dev.sober.modules.AutoMine;
import dev.sober.modules.AutoReconnect;
import dev.sober.modules.AutoSell;
import dev.sober.modules.AutoShop;
import dev.sober.modules.AutoTool;
import dev.sober.modules.AutoWalk;
import dev.sober.modules.BoatNoclip;
import dev.sober.modules.Boatfly;
import dev.sober.modules.ClickTp;
import dev.sober.modules.Criticals;
import dev.sober.modules.ElytraFly;
import dev.sober.modules.ElytraSwap;
import dev.sober.modules.EntityControl;
import dev.sober.modules.EntitySpeed;
import dev.sober.modules.FakePay;
import dev.sober.modules.FakeStats;
import dev.sober.modules.Fly;
import dev.sober.modules.FlySpeed;
import dev.sober.modules.Gamble;
import dev.sober.modules.HomeReset;
import dev.sober.modules.Jesus;
import dev.sober.modules.KeyHomesetter;
import dev.sober.modules.KillAura;
import dev.sober.modules.NetheriteFinder;
import dev.sober.modules.NoFall;
import dev.sober.modules.NoJumpDelay;
import dev.sober.modules.PanicPay;
import dev.sober.modules.Reach;
import dev.sober.modules.RelogMethod;
import dev.sober.modules.RtpMethod;
import dev.sober.modules.Sneak;
import dev.sober.modules.Speed;
import dev.sober.modules.SpeedMine;
import dev.sober.modules.Spider;
import dev.sober.modules.Sprint;
import dev.sober.modules.StaffLive;
import dev.sober.modules.TridentBoost;
import dev.sober.modules.Velocity;
import dev.sober.setting.Setting;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_3675;

public final class Addons
implements ClientModInitializer {
    static final List<Module> items = new ArrayList<Module>();
    static final Set<Integer> held = new HashSet<Integer>();
    static boolean joined;
    static boolean open;
    static Path file;
    static final Properties p;

    static String id(Module module) {
        return module.getClass().getSimpleName() + ".";
    }

    static boolean secret(String string) {
        return string.toLowerCase(Locale.ROOT).contains("api key");
    }

    public static boolean belongs(Module module, Category category) {
        return module.category == category || category == Category.BASE_FINDING && module instanceof AutoTool;
    }

    public static Module find(ModuleManager moduleManager, Class<?> clazz) {
        for (Module module : moduleManager.all()) {
            if (module.getClass() != clazz) continue;
            return module;
        }
        return null;
    }

    public static Module byName(ModuleManager moduleManager, String string) {
        for (Module module : moduleManager.all()) {
            if (!module.name.equalsIgnoreCase(string)) continue;
            return module;
        }
        return null;
    }

    public static boolean share(Module module) {
        return module.category != Category.DONUT || !Set.of("Gamble", "PanicPay", "AutoShop", "RtpMethod", "RelogMethod", "HomeReset", "KeyHomesetter", "AuctionSniper", "AutoSell", "AutoReconnect").contains(module.getClass().getSimpleName());
    }

    public static void add(Module module) {
        items.add(module);
        SoberClient.MODULES.add(module);
        try {
            module.setKey(Integer.parseInt(p.getProperty(Addons.id(module) + "key", "" + module.getKey())));
        }
        catch (Exception exception) {
            // empty catch block
        }
        for (Setting<?> setting : module.getSettings()) {
            String string = Addons.id(module) + "s." + setting.name;
            if (Addons.secret(setting.name) || !p.containsKey(string)) continue;
            try {
                setting.load(JsonParser.parseString((String)p.getProperty(string)));
            }
            catch (Exception exception) {}
        }
    }

    public void onInitializeClient() {
        file = FabricLoader.getInstance().getConfigDir().resolve("sober-donut-movement.properties");
        if (Files.exists(file, new LinkOption[0])) {
            try (InputStream inputStream = Files.newInputStream(file, new OpenOption[0]);){
                p.load(inputStream);
            }
            catch (Exception exception) {
                System.err.println(exception);
            }
        }
        Addons.add(new AuctionSniper());
        Addons.add(new AutoSell());
        Addons.add(new AutoShop());
        Addons.add(new RtpMethod());
        Addons.add(new RelogMethod());
        Addons.add(new AutoReconnect());
        Addons.add(new AutoLog());
        Addons.add(new FakeStats());
        Addons.add(new FakePay());
        Addons.add(new StaffLive());
        Addons.add(new Gamble());
        Addons.add(new NetheriteFinder());
        Addons.add(new PanicPay());
        Addons.add(new HomeReset());
        Addons.add(new KeyHomesetter());
        Addons.add(new FlySpeed());
        Addons.add(new Boatfly());
        Addons.add(new Fly());
        Addons.add(new Speed());
        Addons.add(new Sprint());
        Addons.add(new Jesus());
        Addons.add(new Spider());
        Addons.add(new ElytraFly());
        Addons.add(new ElytraSwap());
        Addons.add(new BoatNoclip());
        Addons.add(new EntityControl());
        Addons.add(new EntitySpeed());
        Addons.add(new AutoWalk());
        Addons.add(new AutoJump());
        Addons.add(new ClickTp());
        Addons.add(new Sneak());
        Addons.add(new NoJumpDelay());
        Addons.add(new TridentBoost());
        Addons.add(new KillAura());
        Addons.add(new Criticals());
        Addons.add(new Velocity());
        Addons.add(new NoFall());
        Addons.add(new Reach());
        Addons.add(new SpeedMine());
        Addons.add(new AutoMine());
    }

    static void save() {
        Properties properties = new Properties();
        for (Module module : items) {
            properties.setProperty(Addons.id(module) + "key", "" + module.getKey());
            for (Setting<?> setting : module.getSettings()) {
                if (Addons.secret(setting.name)) continue;
                try {
                    properties.setProperty(Addons.id(module) + "s." + setting.name, setting.save().toString());
                }
                catch (Exception exception) {}
            }
        }
        if (properties.equals(p)) {
            return;
        }
        try (OutputStream outputStream = Files.newOutputStream(file, new OpenOption[0]);){
            properties.store(outputStream, "Donut and AC Off settings");
            p.clear();
            p.putAll((Map<?, ?>)properties);
        }
        catch (Exception exception) {
            System.err.println(exception);
        }
    }

    public static void tick(class_310 class_3102) {
        if (items.isEmpty()) {
            return;
        }
        if (open && class_3102.field_1755 == null) {
            Addons.save();
        }
        boolean bl = open = class_3102.field_1755 != null;
        if (class_3102.field_1724 == null || class_3102.field_1687 == null) {
            if (joined) {
                for (Module module : items) {
                    if (!module.isActive()) continue;
                    module.onGameLeft();
                }
                held.clear();
                joined = false;
            }
            return;
        }
        joined = true;
        HashSet<Integer> hashSet = new HashSet<Integer>();
        for (Module module : items) {
            try {
                int n = module.getKey();
                if (n >= 32 && n <= 348 && class_3675.method_15987((class_1041)class_3102.method_22683(), (int)n)) {
                    hashSet.add(n);
                    if (!open && !held.contains(n)) {
                        module.toggle();
                    }
                }
                if (!module.isActive()) continue;
                module.onTick();
            }
            catch (RuntimeException runtimeException) {
                module.setEnabled(false);
                System.err.println(runtimeException);
            }
        }
        held.clear();
        held.addAll(hashSet);
    }

    static {
        p = new Properties();
    }
}

