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
import dev.sober.render.Color;
import dev.sober.setting.Setting;

public class ColorSetting
extends Setting<Color> {
    private float hue = -1.0f;
    private float saturation;

    public ColorSetting(String string, String string2, Color color) {
        super(string, string2, color);
    }

    public void setChannel(int n, int n2) {
        Color color = (Color)this.value;
        int n3 = Math.max(0, Math.min(255, n2));
        this.set(switch (n) {
            case 0 -> new Color(n3, color.g(), color.b(), color.a());
            case 1 -> new Color(color.r(), n3, color.b(), color.a());
            case 2 -> new Color(color.r(), color.g(), n3, color.a());
            default -> new Color(color.r(), color.g(), color.b(), n3);
        });
    }

    public float[] hsv() {
        float[] fArray = ((Color)this.value).toHsv();
        if (this.hue < 0.0f) {
            this.hue = fArray[0];
            this.saturation = fArray[1];
        }
        if (fArray[2] > 0.001f && fArray[1] > 0.001f) {
            this.hue = fArray[0];
            this.saturation = fArray[1];
        } else if (fArray[2] > 0.001f) {
            this.saturation = fArray[1];
        }
        return new float[]{this.hue, this.saturation, fArray[2]};
    }

    public void setHsv(float f, float f2, float f3) {
        this.hue = f;
        this.saturation = f2;
        this.set(Color.fromHsv(f, f2, f3, ((Color)this.value).a()));
    }

    public void setAlpha(int n) {
        this.set(((Color)this.value).withAlpha(n));
    }

    public boolean setHex(String string) {
        Object object = string.trim();
        if (((String)object).startsWith("#")) {
            object = ((String)object).substring(1);
        } else if (((String)object).regionMatches(true, 0, "0x", 0, 2)) {
            object = ((String)object).substring(2);
        }
        if (!((String)object).matches("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8}")) {
            return false;
        }
        if (((String)object).length() == 3) {
            object = "" + ((String)object).charAt(0) + ((String)object).charAt(0) + ((String)object).charAt(1) + ((String)object).charAt(1) + ((String)object).charAt(2) + ((String)object).charAt(2);
        }
        int n = Integer.parseInt(((String)object).substring(0, 6), 16);
        int n2 = ((String)object).length() == 8 ? Integer.parseInt(((String)object).substring(6), 16) : ((Color)this.value).a();
        this.hue = -1.0f;
        this.set(new Color(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, n2));
        return true;
    }

    public int channel(int n) {
        return switch (n) {
            case 0 -> ((Color)this.value).r();
            case 1 -> ((Color)this.value).g();
            case 2 -> ((Color)this.value).b();
            default -> ((Color)this.value).a();
        };
    }

    @Override
    public String display() {
        return String.format("#%02X%02X%02X", ((Color)this.value).r(), ((Color)this.value).g(), ((Color)this.value).b());
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive((Number)((Color)this.value).packed());
    }

    @Override
    public void load(JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            this.value = Color.fromPacked(jsonElement.getAsInt());
        }
    }
}

