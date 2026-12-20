/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.sober.setting.Setting;
import java.util.function.Predicate;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

public class ItemSetting
extends Setting<class_1792> {
    private final Predicate<class_1792> filter;

    public ItemSetting(String string, String string2, class_1792 class_17923) {
        this(string, string2, class_17923, class_17922 -> true);
    }

    public ItemSetting(String string, String string2, class_1792 class_17922, Predicate<class_1792> predicate) {
        super(string, string2, class_17922);
        this.filter = predicate;
    }

    public boolean accepts(class_1792 class_17922) {
        return this.filter.test(class_17922);
    }

    public boolean setFromId(String string) {
        String string2 = string.trim().toLowerCase().replace(' ', '_');
        if (string2.isEmpty()) {
            return false;
        }
        class_2960 class_29602 = class_2960.method_12829((String)(string2.contains(":") ? string2 : "minecraft:" + string2));
        if (class_29602 != null && class_7923.field_41178.method_10250(class_29602)) {
            class_1792 class_17922 = (class_1792)class_7923.field_41178.method_63535(class_29602);
            if (class_17922 == class_1802.field_8162 && !string2.endsWith("air")) {
                return false;
            }
            if (!this.filter.test(class_17922)) {
                return false;
            }
            this.set(class_17922);
            return true;
        }
        return false;
    }

    @Override
    protected class_1792 validate(class_1792 class_17922) {
        return this.filter.test(class_17922) ? class_17922 : null;
    }

    public String id() {
        return class_7923.field_41178.method_10221((Object)((class_1792)this.value)).method_12832();
    }

    @Override
    public String display() {
        return ((class_1792)this.value).method_63680().getString();
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(class_7923.field_41178.method_10221((Object)((class_1792)this.value)).toString());
    }

    @Override
    public void load(JsonElement jsonElement) {
        class_1792 class_17922;
        class_2960 class_29602;
        if (jsonElement.isJsonPrimitive() && (class_29602 = class_2960.method_12829((String)jsonElement.getAsString())) != null && class_7923.field_41178.method_10250(class_29602) && this.filter.test(class_17922 = (class_1792)class_7923.field_41178.method_63535(class_29602))) {
            this.value = class_17922;
        }
    }
}

