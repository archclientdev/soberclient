/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules.sc;

import dev.sober.modules.sc.ScWidget;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.Setting;

public final class ScCoords
extends ScWidget {
    public final Setting<Boolean> facing;

    public ScCoords() {
        super("Coordinates", "Your block coordinates on a glass card.", 6, 118, false, false);
        this.group("Coordinates");
        this.facing = this.add(new BoolSetting("Facing", "Adds the direction you face.", true));
        this.style();
    }
}

