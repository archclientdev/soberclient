/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 */
package dev.sober.gui;

import dev.sober.gui.MenuFace;
import dusk.cord.LobbyGlass;
import dusk.toys.ToyRenderer;
import dusk.toys.Wardrobe;
import java.util.ArrayList;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class SkinTab {
    private final ArrayList<Hit> hits = new ArrayList();
    private String draft;
    private int mode = 1;
    private int mx;
    private int my;
    private double last;
    private boolean turning;
    private float yaw = -22.0f;
    private static final int TEXT = -1;
    private static final int MUTED = -1118482;
    private static final class_2960 PANE = class_2960.method_60655((String)"sobercord", (String)"textures/toys/glass.png");
    private static final class_2960 DARK = class_2960.method_60655((String)"sobercord", (String)"textures/toys/dark.png");
    private static final class_2960 LIGHT = class_2960.method_60655((String)"sobercord", (String)"textures/toys/light.png");

    public void reset() {
        this.draft = null;
        this.turning = false;
        this.hits.clear();
        this.yaw = -22.0f;
    }

    public boolean searching() {
        return this.draft != null;
    }

    private void card(class_332 g, int x, int y, int w, int h, int bg) {
        if (h > 35) {
            LobbyGlass.lens(g, x, y, w, h);
        }
        class_2960 surface = PANE;
        if (bg == -401269455 || bg == -720101064 || bg == -348961186 || bg == -383766454) {
            surface = DARK;
            bg = bg & 0xFF000000 | 0xFFFFFF;
        }
        int rad = Math.min(Math.min(w / 2, h / 2), h > 35 ? 11 : 6);
        for (int j = 0; j < 3; ++j) {
            for (int i = 0; i < 3; ++i) {
                int dh;
                int dx;
                int n = i == 0 ? 0 : (dx = i == 1 ? rad : w - rad);
                int dy = j == 0 ? 0 : (j == 1 ? rad : h - rad);
                int dw = i == 1 ? w - 2 * rad : rad;
                int n2 = dh = j == 1 ? h - 2 * rad : rad;
                if (dw <= 0 || dh <= 0) continue;
                g.method_25293(class_10799.field_56883, surface, x + dx, y + dy, (float)i * 40.0f, (float)j * 40.0f, dw, dh, 40, 40, 120, 120, bg);
            }
        }
    }

    private void text(class_332 class_3322, String string, int n, int n2, int n3, int n4, boolean bl) {
        MenuFace.skin(class_3322, string, n, n2, n3, n4, bl);
    }

    private void button(class_332 g, int id, int x, int y, int w, int h, String title, boolean on) {
        Hit hit = new Hit(id, x, y, w, h);
        this.hits.add(hit);
        this.card(g, x, y, w, h, on ? -1 : (hit.has(this.mx, this.my) ? -2130706433 : -348961186));
        this.text(g, title, x + 2, y + (h - 8) / 2, w - 4, on ? -15724528 : -1, true);
    }

    public void render(class_332 g, int x, int y, int w, int h, int mouseX, int mouseY, float alpha, float dt, float zoom) {
        this.hits.clear();
        this.mx = mouseX;
        this.my = mouseY;
        if (w < 210 || h < 125 || alpha < 0.05f) {
            return;
        }
        int l = x + 7;
        int top = y + 5;
        int left = Math.min(130, w * 36 / 100);
        int r = l + left + 5;
        int right = w - left - 19;
        int foot = y + h - 24;
        int anim = foot - 21;
        int hh = anim - top - 3;
        this.card(g, l, top, left, foot - top - 3, -401269455);
        this.text(g, "3D SKINS", l + 7, top + 6, left - 12, -1118482, false);
        int rows = (foot - top - 24) / Wardrobe.names.length;
        for (int i = 0; i < Wardrobe.names.length; ++i) {
            int by = top + 18 + i * rows;
            Hit hit = new Hit(100 + i, l + 3, by, left - 6, rows - 1);
            this.hits.add(hit);
            if (i == Wardrobe.selected || hit.has(this.mx, this.my)) {
                this.card(g, l + 3, by, left - 6, rows - 1, i == Wardrobe.selected ? 0x58FFFFFF : 0x3FFFFFFF);
            }
            int mid = by + (rows - 1) / 2;
            this.text(g, Wardrobe.names[i], l + 9, mid - 4, left - 21, i == Wardrobe.selected ? -1 : -1118482, false);
            if (i != Wardrobe.worn) continue;
            g.method_25294(l + left - 9, mid - 2, l + left - 6, mid + 2, -1);
        }
        this.card(g, r, top, right, hh, -720101064);
        g.method_25293(class_10799.field_56883, LIGHT, r + 2, top + 2, 0.0f, 0.0f, right - 4, hh - 4, 128, 128, 128, 128, 0x45FFFFFF);
        this.text(g, Wardrobe.titles[Wardrobe.selected], r + 9, top + 6, right - 19, -1, false);
        if (right >= 180) {
            this.text(g, "Drag to turn", r + right - 79, top + 6, 74, -1118482, true);
        }
        this.hits.add(new Hit(16, r, top + 15, right, hh - 15));
        ToyRenderer.preview(g, r + 1, top + 13, right - 2, hh - 14, Wardrobe.selected, this.yaw, this.mode);
        this.button(g, 14, r + 4, top + hh / 2 - 8, 16, 17, "<", false);
        this.button(g, 15, r + right - 20, top + hh / 2 - 8, 16, 17, ">", false);
        int third = (right - 4) / 3;
        this.button(g, 6, r, anim, third, 18, "Idle", this.mode == 0);
        this.button(g, 7, r + third + 2, anim, third, 18, "Walk", this.mode == 1);
        this.button(g, 8, r + third * 2 + 4, anim, right - third * 2 - 4, 18, "Jump", this.mode == 2);
        this.button(g, 9, l, foot, left, 19, (String)(this.draft == null ? "Rename" : this.draft + "_"), this.draft != null);
        this.button(g, 10, r, foot, 16, 19, "-", false);
        this.card(g, r + 16, foot, 30, 19, -383766454);
        this.text(g, Wardrobe.sizes[Wardrobe.selected] + "%", r + 16, foot + 5, 30, -1, true);
        this.button(g, 11, r + 46, foot, 16, 19, "+", false);
        this.button(g, 12, r + 65, foot, right - 65, 19, Wardrobe.worn == Wardrobe.selected ? "On" : "Off", Wardrobe.worn == Wardrobe.selected);
    }

    private void commit() {
        if (this.draft == null) {
            return;
        }
        Wardrobe.names[Wardrobe.selected] = this.draft.isBlank() ? Wardrobe.titles[Wardrobe.selected] : this.draft.strip();
        this.draft = null;
        Wardrobe.save();
    }

    public boolean click(double x, double y, int button) {
        if (button != 0) {
            return false;
        }
        this.turning = false;
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (!hit.has(x, y)) continue;
            int id = hit.id;
            if (id == 9) {
                if (this.draft == null) {
                    this.draft = "";
                } else {
                    this.commit();
                }
                return true;
            }
            this.commit();
            if (id >= 100) {
                Wardrobe.selected = id - 100;
                Wardrobe.save();
            } else if (id < 9) {
                this.mode = id - 6;
            } else if (id == 10 || id == 11) {
                this.size(id == 10 ? -5 : 5);
            } else if (id == 12) {
                Wardrobe.toggle();
            } else if (id == 14 || id == 15) {
                this.yaw += id == 14 ? -30.0f : 30.0f;
            } else {
                this.turning = true;
                this.last = x;
            }
            return true;
        }
        return false;
    }

    public boolean drag(double x) {
        if (!this.turning) {
            return false;
        }
        this.yaw += (float)(x - this.last) * 1.7f;
        this.last = x;
        return true;
    }

    public boolean release() {
        boolean old = this.turning;
        this.turning = false;
        return old;
    }

    private void size(int change) {
        Wardrobe.sizes[Wardrobe.selected] = Math.clamp((long)(Wardrobe.sizes[Wardrobe.selected] + change), 50, 150);
        Wardrobe.save();
    }

    public void scroll(double amount) {
        if (amount != 0.0 && this.draft == null) {
            this.size(amount > 0.0 ? 5 : -5);
        }
    }

    public boolean key(int code) {
        if (this.draft == null) {
            return false;
        }
        if (code == 256) {
            this.draft = null;
        } else if (code == 257 || code == 335) {
            this.commit();
        } else if (code == 259 && !this.draft.isEmpty()) {
            this.draft = this.draft.substring(0, this.draft.offsetByCodePoints(this.draft.length(), -1));
        }
        return true;
    }

    public void typed(String s) {
        if (this.draft != null && !s.isEmpty() && s.codePoints().allMatch(c -> c != 167 && !Character.isISOControl(c)) && (this.draft + s).codePointCount(0, this.draft.length() + s.length()) <= 18) {
            this.draft = this.draft + s;
        }
    }

    private record Hit(int id, int x, int y, int w, int h) {
        boolean has(double a, double b) {
            return a >= (double)this.x && a < (double)(this.x + this.w) && b >= (double)this.y && b < (double)(this.y + this.h);
        }
    }
}

