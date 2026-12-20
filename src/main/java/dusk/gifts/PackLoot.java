/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_2960
 *  net.minecraft.class_437
 *  org.joml.Matrix4f
 */
package dusk.gifts;

import dev.sober.module.Category;
import dusk.gifts.Prizes;
import dusk.gifts.Reel;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2960;
import net.minecraft.class_437;
import org.joml.Matrix4f;

public final class PackLoot {
    static final Reel reel = new Reel(FabricLoader.getInstance().getConfigDir());
    static final String[] names = new String[]{"Pearl Arc", "Wild Berry", "Lime Spark", "Peach Moon", "Ice Curtain", "Iris Eclipse", "Ruby Lattice", "North Star", "Blue Pulse", "Gilt Scales", "Orchid", "Emberfall", "Sea Glass", "Solar Reef", "Star River", "Velvet Dawn", "Jade Storm", "Copper Sun", "Blue Orbit", "Pink Frost"};

    static int slot(int i) {
        return i < 3 ? i : (i < 13 ? i - 3 : i - 10);
    }

    public static int mode(int original) {
        return PackLoot.reel.sky >= 3 ? 1 : original;
    }

    public static String panorama(String name) {
        return PackLoot.reel.sky >= 3 ? "packsky" + PackLoot.slot(PackLoot.reel.sky) : name;
    }

    static class_2960 tex(int i) {
        return Reel.foil(i) ? class_2960.method_60655((String)"sobercord", (String)("textures/packs/foil" + PackLoot.slot(i) + ".png")) : class_2960.method_60655((String)"dusk", (String)("textures/world/packsky" + PackLoot.slot(i) + ".png"));
    }

    public static int sidebarCount(int original, Category cat) {
        return cat.name().equals("PACKS") ? Integer.bitCount(PackLoot.reel.book.owned) : original;
    }

    public static void disabled(int type) {
        if (type == 0 && PackLoot.reel.book.active >= 0) {
            PackLoot.reel.book.equip(-1);
        }
        if (type == 1 && PackLoot.reel.sky >= 0) {
            reel.sky(-1);
        }
    }

    public static Category choose(Category next, class_437 owner, Category old) {
        return next;
    }

    public static int count(int base, int type) {
        if (type == 0 || type == 1) {
            for (int i = 0; i < 20; ++i) {
                if (!PackLoot.reel.book.has(i) || Reel.foil(i) != (type == 0)) continue;
                ++base;
            }
        }
        return base;
    }

    public static int entry(int type, int base, int index) {
        if (index >= base && (type == 0 || type == 1)) {
            for (int i = 0; i < 20; ++i) {
                if (!PackLoot.reel.book.has(i) || Reel.foil(i) != (type == 0) || base++ != index) continue;
                return i;
            }
        }
        return -1;
    }

    public static String label(int id) {
        return names[id];
    }

    public static boolean active(int type, int id, boolean original) {
        int current;
        int n = type == 0 ? PackLoot.reel.book.active : (current = type == 1 ? PackLoot.reel.sky : -1);
        return current < 0 ? original : current == id;
    }

    public static boolean select(int type, int id) {
        if (id >= 0) {
            reel.equip(id);
            return true;
        }
        if (type == 0) {
            if (PackLoot.reel.book.active >= 0) {
                PackLoot.reel.book.equip(-1);
            }
            if (Prizes.items.active >= 0) {
                Prizes.items.equip(-1);
            }
        }
        if (type == 1 && PackLoot.reel.sky >= 0) {
            reel.sky(-1);
        }
        return false;
    }

    private static double time() {
        return (double)System.nanoTime() * 1.0E-9;
    }

    public static String veil() {
        return "packveil" + PackLoot.slot(PackLoot.reel.sky);
    }

    public static Matrix4f drift(Matrix4f m) {
        double t = PackLoot.time();
        int n = PackLoot.slot(PackLoot.reel.sky);
        return m.rotateY((float)(t * (0.022 + (double)n * 0.004) * (double)(n % 2 == 0 ? 1 : -1) % (Math.PI * 2))).rotateX((float)(0.055 * Math.sin(t * 0.45 + (double)n)));
    }

    public static float shimmer() {
        return PackLoot.reel.sky < 0 ? 0.0f : (float)(0.61 + 0.26 * Math.sin(PackLoot.time() * 0.87 + (double)PackLoot.reel.sky));
    }
}

