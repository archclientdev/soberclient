/*
 * Decompiled with CFR 0.152.
 */
package dusk.gifts;

import dusk.gifts.Collection;
import dusk.gifts.Wrap;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Random;

public final class Reel {
    public final Collection book;
    public int sky = -1;
    private final Path file;
    public int phase;
    public int stop;
    public int won = -1;
    public Wrap wrap = new Wrap();
    public double start;
    public double lastTear = -10.0;

    public Reel(Path folder) {
        this.book = new Collection(folder.resolve("sober-packs.properties"));
        this.file = folder.resolve("sober-pack-sky.txt");
        try {
            int n = Integer.parseInt(Files.readString(this.file));
            if (!Reel.foil(n) && this.book.has(n)) {
                this.sky = n;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public void equip(int i) {
        if (!this.book.has(i)) {
            return;
        }
        if (Reel.foil(i)) {
            this.book.equip(i);
        } else {
            this.sky(i);
        }
    }

    public static boolean foil(int i) {
        return i >= 0 && (i < 3 || i >= 6 && i <= 12);
    }

    public void sky(int i) {
        this.sky = i;
        try {
            Files.writeString(this.file, (CharSequence)("" + i), new OpenOption[0]);
        }
        catch (Exception e) {
            System.err.println(e);
        }
    }

    public void restore() {
        this.book.equip(-1);
        this.sky(-1);
    }

    public void spin(double now) {
        if (this.phase == 1 || this.phase == 2 || this.phase == 3 && now - this.start < 0.9) {
            return;
        }
        this.phase = 1;
        this.start = now;
        this.stop = 19 + new Random().nextInt(9);
        this.wrap = new Wrap();
    }

    public double offset(double now) {
        if (this.phase == 0) {
            return 0.0;
        }
        if (this.phase != 1) {
            return this.stop;
        }
        double f = Math.clamp((now - this.start) / 3.8, 0.0, 1.0);
        if (f >= 1.0) {
            this.phase = 2;
            this.start = now;
        }
        return (double)this.stop * (1.0 - Math.pow(1.0 - f, 3.0));
    }

    public int tear(double now, double x, double y) {
        if (this.phase != 2 || now - this.start < 0.32) {
            return 0;
        }
        int old = this.wrap.progress();
        this.wrap.move(x, y);
        int diff = this.wrap.progress() - old;
        if (diff > 0) {
            this.lastTear = now;
        }
        if (this.wrap.progress() >= 14) {
            this.phase = 3;
            this.start = now;
            this.won = this.book.open();
        }
        return diff;
    }
}

