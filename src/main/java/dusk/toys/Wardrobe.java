/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package dusk.toys;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Wardrobe {
    public static final String[] titles = new String[]{"Maple Bear", "Petal Bunny", "Cocoa Reindeer", "Cloud Panda", "Peach Fox", "Pip Penguin", "Santa", "Holiday Elf"};
    public static final int[] colors = new int[]{-1266827, -15908, -15204, -3870515, -18805, -5443841, -1, -1};
    public static final String[] names = (String[])titles.clone();
    public static final int[] sizes = new int[]{100, 100, 100, 100, 100, 100, 100, 100};
    public static int worn = -1;
    public static int selected;
    private static final String[] keys;
    private static final Path path;

    private static int resolve(Properties p, String key, int fallback) {
        String id = p.getProperty(key + ".id");
        if (id != null) {
            for (int i = 0; i < keys.length; ++i) {
                if (!keys[i].equals(id)) continue;
                return i;
            }
            return fallback;
        }
        int legacy = Wardrobe.number(p, key, fallback, -1, 5);
        return legacy == 0 ? legacy : fallback;
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        try {
            return Math.clamp((long)Integer.parseInt(p.getProperty(key)), min, max);
        }
        catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void toggle() {
        worn = worn == selected ? -1 : selected;
        Wardrobe.save();
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("worn.id", worn < 0 ? "normal" : keys[worn]);
        p.setProperty("selected.id", keys[selected]);
        for (int i = 0; i < keys.length; ++i) {
            p.setProperty("name." + keys[i], names[i]);
            p.setProperty("size." + keys[i], "" + sizes[i]);
        }
        try (OutputStream out = Files.newOutputStream(path, new OpenOption[0]);){
            p.store(out, "Sober toy skins");
        }
        catch (Exception e) {
            System.err.println("Sober wardrobe: " + String.valueOf(e));
        }
    }

    static {
        keys = new String[]{"maple", "petal", "cocoa", "cloud", "peach", "pip", "santa", "elf"};
        path = FabricLoader.getInstance().getConfigDir().resolve("sober-toys.properties");
        Properties p = new Properties();
        if (Files.isRegularFile(path, new LinkOption[0])) {
            try (InputStream in = Files.newInputStream(path, new OpenOption[0]);){
                p.load(in);
                worn = Wardrobe.resolve(p, "worn", -1);
                selected = Wardrobe.resolve(p, "selected", Math.max(0, worn));
                for (int i = 0; i < keys.length; ++i) {
                    String n;
                    Object key = keys[i];
                    if (!p.containsKey("worn.id") && i == 0) {
                        key = "" + i;
                    }
                    if (!(n = p.getProperty("name." + (String)key, "").strip()).isEmpty() && n.length() <= 36) {
                        Wardrobe.names[i] = n;
                    }
                    Wardrobe.sizes[i] = Wardrobe.number(p, "size." + (String)key, 100, 50, 150);
                }
            }
            catch (Exception e) {
                System.err.println("Sober wardrobe: " + String.valueOf(e));
            }
        }
    }
}

