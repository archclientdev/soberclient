/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 */
package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.sober.setting.Setting;

public class EnumSetting<E extends Enum<E>>
extends Setting<E> {
    private final E[] values;

    public EnumSetting(String string, String string2, E e) {
        super(string, string2, e);
        this.values = (Enum[])((Enum)e).getDeclaringClass().getEnumConstants();
    }

    public void cycle(boolean bl) {
        int n = ((Enum)this.value).ordinal() + (bl ? 1 : -1);
        if (n < 0) {
            n = this.values.length - 1;
        }
        if (n >= this.values.length) {
            n = 0;
        }
        this.set(this.values[n]);
    }

    @Override
    public String display() {
        return ((Enum)this.value).toString();
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(((Enum)this.value).name());
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            String string = jsonElement.getAsString();
            for (E e : this.values) {
                if (!((Enum)e).name().equals(string)) continue;
                this.value = e;
            }
        }
    }
}

