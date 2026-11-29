/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_2248
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package dev.sober.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.sober.setting.Setting;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_2248;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public class BlockListSetting
extends Setting<Set<class_2248>> {
    private final Map<class_2248, Integer> colors = new ConcurrentHashMap<class_2248, Integer>();

    public BlockListSetting(String name, String description, class_2248 ... defaults) {
        super(name, description, Collections.unmodifiableSet(new LinkedHashSet<class_2248>(Arrays.asList(defaults))));
    }

    public boolean contains(class_2248 block) {
        return ((Set)this.value).contains(block);
    }

    public void toggle(class_2248 block) {
        LinkedHashSet<class_2248> next = new LinkedHashSet<class_2248>((Collection)this.value);
        if (!next.remove(block)) {
            next.add(block);
        }
        this.set(Collections.unmodifiableSet(next));
    }

    public void clear() {
        this.set(Collections.unmodifiableSet(new LinkedHashSet()));
    }

    public Integer color(class_2248 block) {
        return this.colors.get(block);
    }

    public void setColor(class_2248 block, Integer rgb) {
        if (rgb == null) {
            this.colors.remove(block);
        } else {
            this.colors.put(block, rgb & 0xFFFFFF);
        }
    }

    @Override
    public String display() {
        return ((Set)this.value).size() == 1 ? "1 block" : ((Set)this.value).size() + " blocks";
    }

    @Override
    public JsonElement save() {
        JsonObject object = new JsonObject();
        JsonArray array = new JsonArray();
        for (class_2248 block : this.value) {
            array.add(class_7923.field_41175.method_10221(block).toString());
        }
        object.add("blocks", (JsonElement)array);
        JsonObject colorObject = new JsonObject();
        for (Map.Entry<class_2248, Integer> entry : this.colors.entrySet()) {
            colorObject.addProperty(class_7923.field_41175.method_10221(entry.getKey()).toString(), String.format("%06X", entry.getValue()));
        }
        object.add("colors", (JsonElement)colorObject);
        return object;
    }

    @Override
    public void load(JsonElement element) {
        class_2960 id;
        JsonArray array = null;
        this.colors.clear();
        if (element.isJsonArray()) {
            array = element.getAsJsonArray();
        } else if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("blocks") && object.get("blocks").isJsonArray()) {
                array = object.getAsJsonArray("blocks");
            }
            if (object.has("colors") && object.get("colors").isJsonObject()) {
                for (Map.Entry<String, JsonElement> entry : object.getAsJsonObject("colors").entrySet()) {
                    id = class_2960.method_12829((String)((String)entry.getKey()));
                    if (id == null || !class_7923.field_41175.method_10250(id)) continue;
                    try {
                        this.colors.put((class_2248)class_7923.field_41175.method_63535(id), Integer.parseInt(((JsonElement)entry.getValue()).getAsString(), 16) & 0xFFFFFF);
                    }
                    catch (NumberFormatException numberFormatException) {}
                }
            }
        }
        if (array != null) {
            LinkedHashSet<class_2248> loaded = new LinkedHashSet<class_2248>();
            for (JsonElement entry : array) {
                id = class_2960.method_12829((String)entry.getAsString());
                if (id == null || !class_7923.field_41175.method_10250(id)) continue;
                loaded.add((class_2248)class_7923.field_41175.method_63535(id));
            }
            this.value = Collections.unmodifiableSet(loaded);
        }
    }
}

