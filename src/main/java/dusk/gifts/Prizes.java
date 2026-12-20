/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_2960
 */
package dusk.gifts;

import dusk.gifts.Collection;
import dusk.gifts.PackLoot;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2960;

public final class Prizes {
    public static final Collection items = new Collection(FabricLoader.getInstance().getConfigDir().resolve("sober-gifts.properties"));

    public static class_2960 tex(int i) {
        return class_2960.method_60655((String)"sobercord", (String)("textures/gifts/" + i + ".png"));
    }

    public static class_2960 apply(class_2960 previous, class_2960 input) {
        int pack = PackLoot.reel.book.active;
        if (Prizes.items.active < 0 && pack < 0 || input == null || !input.method_12836().equals("minecraft")) {
            return previous;
        }
        String s = input.method_12832();
        return s.equals("textures/misc/enchanted_glint_item.png") || s.equals("textures/misc/enchanted_glint_armor.png") ? (pack >= 0 ? PackLoot.tex(pack) : Prizes.tex(Prizes.items.active)) : previous;
    }
}

