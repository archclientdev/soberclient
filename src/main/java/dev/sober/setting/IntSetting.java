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

public class IntSetting
extends Setting<Integer> {
    public final int min;
    public final int max;

    public IntSetting(String string, String string2, int n, int n2, int n3) {
        super(string, string2, n);
        this.min = n2;
        this.max = n3;
    }

    @Override
    protected Integer validate(Integer n) {
        return Math.max(this.min, Math.min(this.max, n));
    }

    @Override
    public String display() {
        return Integer.toString((Integer)this.value);
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive((Number)this.value);
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            this.value = this.validate(jsonElement.getAsInt());
        }
    }
}

