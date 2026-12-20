/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.class_1041
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_307
 */
package dev.sober.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.sober.setting.Setting;
import java.util.function.Supplier;
import net.minecraft.class_1041;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;

public class KeySetting
extends Setting<Integer> {
    private final Supplier<class_304> fallback;

    public KeySetting(String string, String string2, Supplier<class_304> supplier) {
        super(string, string2, -1);
        this.fallback = supplier;
    }

    public KeySetting(String string, String string2, int n) {
        super(string, string2, n);
        this.fallback = null;
    }

    public boolean isPressed() {
        class_310 class_3102 = class_310.method_1551();
        if (class_3102.field_1755 != null) {
            return false;
        }
        if ((Integer)this.value >= 0) {
            return class_3675.method_15987((class_1041)class_3102.method_22683(), (int)((Integer)this.value));
        }
        class_304 class_3042 = this.fallback == null ? null : this.fallback.get();
        return class_3042 != null && class_3042.method_1434();
    }

    public void bind(int n) {
        this.set(n < 0 ? -1 : n);
    }

    @Override
    public String display() {
        if ((Integer)this.value >= 0) {
            return class_3675.class_307.field_1668.method_1447(((Integer)this.value).intValue()).method_27445().getString();
        }
        class_304 class_3042 = this.fallback == null ? null : this.fallback.get();
        return class_3042 == null ? "None" : "Game (" + class_3042.method_16007().getString() + ")";
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive((Number)this.value);
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            this.value = jsonElement.getAsInt() < 0 ? -1 : jsonElement.getAsInt();
        }
    }
}

