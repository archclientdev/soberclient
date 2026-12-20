/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules.sc;

import dev.sober.modules.sc.ScWidget;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.Setting;

public final class ScWatermark
extends ScWidget {
    public final Setting<Boolean> showName;

    public ScWatermark() {
        super("Watermark", "SC logo and the client name on a glass card.", 6, 6, false, false);
        this.group("Watermark");
        this.showName = this.add(new BoolSetting("Player Name", "Shows your name under the client name.", true));
        this.style();
    }
}

