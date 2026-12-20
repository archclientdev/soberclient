/*
 * Decompiled with CFR 0.152.
 */
package dusk.cord;

import java.util.ArrayList;
import java.util.List;

public record KeyBed(int code, String label, int x, int y, int width) {
    public static final List<KeyBed> KEYS = new ArrayList<KeyBed>();

    private static void row(int row, String layout) {
        int x = 9;
        for (String token : layout.split(" ")) {
            String[] fields = token.split(":");
            int w = fields.length > 2 ? Integer.parseInt(fields[2]) : 12;
            int code = Integer.parseInt(fields[0]);
            if (code > 0) {
                KEYS.add(new KeyBed(code, fields[1], x, 8 + row * 12, w - 1));
            }
            x += w;
        }
        if (x > 201) {
            throw new AssertionError((Object)layout);
        }
    }

    static {
        KeyBed.row(0, "256:Esc 0:_:4 290:F1 291:F2 292:F3 293:F4 0:_:4 294:F5 295:F6 296:F7 297:F8 0:_:4 298:F9 299:F10 300:F11 301:F12 260:Ins 261:Del");
        KeyBed.row(1, "96:~ 49:1 50:2 51:3 52:4 53:5 54:6 55:7 56:8 57:9 48:0 45:- 61:= 259:Back:24 268:Home");
        KeyBed.row(2, "258:Tab:18 81:Q 87:W 69:E 82:R 84:T 89:Y 85:U 73:I 79:O 80:P 91:[ 93:] 92:\\:18 266:PgUp");
        KeyBed.row(3, "280:Caps:21 65:A 83:S 68:D 70:F 71:G 72:H 74:J 75:K 76:L 59:; 39:' 257:Enter:27 267:PgDn");
        KeyBed.row(4, "340:Shift:27 90:Z 88:X 67:C 86:V 66:B 78:N 77:M 44:, 46:. 47:/ 344:Shift:21 265:Up 269:End");
        KeyBed.row(5, "341:Ctrl:15 343:Win:15 342:Alt:15 32:_:75 346:Alt 348:Fn 345:Ctrl 263:Left 264:Down 262:Right");
    }
}

