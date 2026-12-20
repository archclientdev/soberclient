/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.modules.sc;

import dev.sober.module.Category;
import dev.sober.modules.sc.ScWidget;
import dev.sober.music.SpotifyLink;
import dev.sober.render.Color;
import dev.sober.setting.BoolSetting;
import dev.sober.setting.ColorSetting;
import dev.sober.setting.IntSetting;
import dev.sober.setting.Setting;

public final class ScSpotify
extends ScWidget {
    public final Setting<Boolean> albumArt;
    public final Setting<Boolean> bars;
    public final Setting<Boolean> progress;
    public final Setting<Boolean> buttons;
    public final Setting<Boolean> volumeBar;
    public final Setting<Boolean> mcFont;
    public final Setting<Integer> volumeStep;
    public final Setting<Color> titleColor;
    public final Setting<Color> artistColor;
    public final Setting<Color> accentColor;
    public final Setting<Color> iconColor;
    public final Setting<Color> tintColor;

    public ScSpotify() {
        super("Spotify", "Spotify player card. Links to the Spotify app on Windows by itself, no sign in. Open chat to use the buttons.", Category.VISUALS, 6, 30, true, true);
        this.group("Card");
        this.albumArt = this.add(new BoolSetting("Album Art", "Shows the cover of the song.", true));
        this.bars = this.add(new BoolSetting("Equalizer", "Little moving bars in the corner while music plays.", true));
        this.progress = this.add(new BoolSetting("Progress Bar", "Shows the time and a bar you can click to jump in the song.", true));
        this.buttons = this.add(new BoolSetting("Buttons", "Shuffle, back, play and pause, next and repeat.", true));
        this.volumeBar = this.add(new BoolSetting("Volume Bar", "Shows Spotify's own volume next to the buttons.", true));
        this.mcFont = this.add(new BoolSetting("Minecraft Font", "Uses Minecraft's pixel font on the card.", true));
        this.volumeStep = this.add(new IntSetting("Volume Step", "How much one scroll on the volume bar changes the volume, in percent.", 5, 1, 20));
        this.group("Card Colors");
        this.titleColor = this.add(new ColorSetting("Title Color", "Color of the song title.", new Color(255, 255, 255, 255)));
        this.artistColor = this.add(new ColorSetting("Artist Color", "Color of the artist name and times.", new Color(178, 184, 198, 255)));
        this.accentColor = this.add(new ColorSetting("Accent Color", "Play button, progress bar, equalizer and active shuffle or repeat.", new Color(255, 143, 171, 255)));
        this.iconColor = this.add(new ColorSetting("Button Color", "Color of the other buttons and the volume bar.", new Color(226, 230, 238, 255)));
        this.tintColor = this.add(new ColorSetting("Card Tint", "Color laid over the glass. Turn the alpha up for a solid card.", new Color(20, 18, 30, 60)));
        this.style();
    }

    @Override
    public void onEnable() {
        SpotifyLink.start();
    }
}

