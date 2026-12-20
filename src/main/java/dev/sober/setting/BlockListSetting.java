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

    public BlockListSetting(String string, String string2, class_2248 ... class_2248Array) {
        super(string, string2, Collections.unmodifiableSet(new LinkedHashSet<class_2248>(Arrays.asList(class_2248Array))));
    }

    public boolean contains(class_2248 class_22482) {
        return ((Set)this.value).contains(class_22482);
    }

    public void toggle(class_2248 class_22482) {
        LinkedHashSet<class_2248> linkedHashSet = new LinkedHashSet<class_2248>((Collection)this.value);
        if (!linkedHashSet.remove(class_22482)) {
            linkedHashSet.add(class_22482);
        }
        this.set(Collections.unmodifiableSet(linkedHashSet));
    }

    public void clear() {
        this.set(Collections.unmodifiableSet(new LinkedHashSet()));
    }

    public Integer color(class_2248 class_22482) {
        return this.colors.get(class_22482);
    }

    public void setColor(class_2248 class_22482, Integer n) {
        if (n == null) {
            this.colors.remove(class_22482);
        } else {
            this.colors.put(class_22482, n & 0xFFFFFF);
        }
    }

    @Override
    public String display() {
        return ((Set)this.value).size() == 1 ? "1 block" : ((Set)this.value).size() + " blocks";
    }

    @Override
    public JsonElement save() {
        JsonObject jsonObject = new JsonObject();
        JsonArray jsonArray = new JsonArray();
        for (Object object : (Set)this.value) {
            jsonArray.add(class_7923.field_41175.method_10221(object).toString());
        }
        jsonObject.add("blocks", (JsonElement)jsonArray);
        JsonObject jsonObject2 = new JsonObject();
        for (Map.Entry entry : this.colors.entrySet()) {
            jsonObject2.addProperty(class_7923.field_41175.method_10221((Object)((class_2248)entry.getKey())).toString(), String.format("%06X", entry.getValue()));
        }
        jsonObject.add("colors", (JsonElement)jsonObject2);
        return jsonObject;
    }

    @Override
    public void load(JsonElement jsonElement) {
        class_2960 class_29602;
        Object object;
        JsonArray jsonArray = null;
        this.colors.clear();
        if (jsonElement.isJsonArray()) {
            jsonArray = jsonElement.getAsJsonArray();
        } else if (jsonElement.isJsonObject()) {
            object = jsonElement.getAsJsonObject();
            if (object.has("blocks") && object.get("blocks").isJsonArray()) {
                jsonArray = object.getAsJsonArray("blocks");
            }
            if (object.has("colors") && object.get("colors").isJsonObject()) {
                for (Object object2 : object.getAsJsonObject("colors").entrySet()) {
                    class_29602 = class_2960.method_12829((String)((String)object2.getKey()));
                    if (class_29602 == null || !class_7923.field_41175.method_10250(class_29602)) continue;
                    try {
                        this.colors.put((class_2248)class_7923.field_41175.method_63535(class_29602), Integer.parseInt(((JsonElement)object2.getValue()).getAsString(), 16) & 0xFFFFFF);
                    }
                    catch (NumberFormatException numberFormatException) {}
                }
            }
        }
        if (jsonArray != null) {
            object = new LinkedHashSet();
            for (Object object2 : jsonArray) {
                class_29602 = class_2960.method_12829((String)object2.getAsString());
                if (class_29602 == null || !class_7923.field_41175.method_10250(class_29602)) continue;
                object.add((class_2248)class_7923.field_41175.method_63535(class_29602));
            }
            this.value = Collections.unmodifiableSet(object);
        }
    }
}

