/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 */
package dev.sober.setting;

import com.google.gson.JsonElement;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class Setting<T> {
    public final String name;
    public final String description;
    protected final T defaultValue;
    protected T value;
    private String group = "General";
    private BooleanSupplier visible = () -> true;
    private Consumer<T> onChanged;

    protected Setting(String string, String string2, T t) {
        this.name = string;
        this.description = string2;
        this.defaultValue = t;
        this.value = t;
    }

    public T get() {
        return this.value;
    }

    public void set(T t) {
        T t2;
        if (t != null && (t2 = this.validate(t)) != null && !t2.equals(this.value)) {
            this.value = t2;
            if (this.onChanged != null) {
                this.onChanged.accept(this.value);
            }
        }
    }

    public void reset() {
        this.set(this.defaultValue);
    }

    public JsonElement defaultJson() {
        T t = this.value;
        this.value = this.defaultValue;
        try {
            JsonElement jsonElement = this.save();
            return jsonElement;
        }
        finally {
            this.value = t;
        }
    }

    public void apply(JsonElement jsonElement) {
        T t = this.value;
        this.load(jsonElement);
        if (this.onChanged != null && this.value != null && !this.value.equals(t)) {
            this.onChanged.accept(this.value);
        }
    }

    protected T validate(T t) {
        return t;
    }

    public Setting<T> visible(BooleanSupplier booleanSupplier) {
        this.visible = booleanSupplier;
        return this;
    }

    public Setting<T> onChanged(Consumer<T> consumer) {
        this.onChanged = consumer;
        return this;
    }

    public void setGroup(String string) {
        this.group = string;
    }

    public String getGroup() {
        return this.group;
    }

    public boolean isVisible() {
        return this.visible.getAsBoolean();
    }

    public abstract String display();

    public abstract JsonElement save();

    public abstract void load(JsonElement var1);
}

