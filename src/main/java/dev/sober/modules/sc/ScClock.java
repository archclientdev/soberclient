/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules.sc;

import dev.sober.modules.sc.ScWidget;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.Setting;

public final class ScClock
extends ScWidget {
    public final Setting<Boolean> twelveHour;

    public ScClock() {
        super("Clock", "The time on its own glass card.", 6, 137, false, false);
        this.group("Clock");
        this.twelveHour = this.add(new BoolSetting("12 Hour", "Shows the time as 12 hour with AM and PM.", false));
        this.style();
    }
}

