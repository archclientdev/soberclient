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

public class StringSetting
extends Setting<String> {
    private final boolean hidden;

    public StringSetting(String string, String string2, String string3) {
        this(string, string2, string3, false);
    }

    public StringSetting(String string, String string2, String string3, boolean bl) {
        super(string, string2, string3);
        this.hidden = bl;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    @Override
    public String display() {
        return this.hidden && !((String)this.value).isEmpty() ? "*".repeat(Math.min(12, ((String)this.value).length())) : (String)this.value;
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive((String)this.value);
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            this.value = jsonElement.getAsString();
        }
    }
}

