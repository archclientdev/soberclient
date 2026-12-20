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

public class BoolSetting
extends Setting<Boolean> {
    public BoolSetting(String string, String string2, boolean bl) {
        super(string, string2, bl);
    }

    public void toggle() {
        this.set((Boolean)this.value == false);
    }

    @Override
    public String display() {
        return (Boolean)this.value != false ? "On" : "Off";
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive((Boolean)this.value);
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            this.value = jsonElement.getAsBoolean();
        }
    }
}

