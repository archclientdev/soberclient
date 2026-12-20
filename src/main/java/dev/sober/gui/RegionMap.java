/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_2583
 *  net.minecraft.class_2960
 */
package dev.sober.gui;

import net.minecraft.class_11719;
import net.minecraft.class_2583;
import net.minecraft.class_2960;

public final class RegionMap {
    private static final int REGION_BLOCKS = 50000;
    private static final int ORIGIN = -225000;
    private static final int SIZE = 9;
    private static final float UNIT = 0.5f;
    private static final float PAD = 10.0f;
    private static final float INFO_GAP = 8.0f;
    private static final float INFO_LINE_H = 22.0f;
    private static final float LEGEND_GAP = 4.0f;
    private static final float LEGEND_ROW_H = 16.0f;
    private static final float LEGEND_SWATCH = 9.0f;
    private static final float LABEL_GAP = 8.0f;
    private static final float TEXT_PX = 17.0f;
    private static final float LABEL_PX = 14.0f;
    private static final float FONT_PX = 9.0f;
    private static final float CARD_ROUNDING = 8.0f;
    private static final String MINUS = "\u2212";
    private static final String DOT = "  \u00b7  ";
    private static final String COORDINATE_LABEL = "Coordinate";
    private static final String REGION_LABEL = "Region";
    private static final int TEXT_VALUE = 0xF4F4F5;
    private static final int TEXT_NAME = 0xF4F4F5;
    private static final int TEXT_LABEL = 11447990;
    private static final int BORDER = -13750733;
    private static final int GUARD = -1946157056;
    private static final int ARROW_OUTLINE = -1728053248;
    private static final class_2583 TEXT_FONT = class_2583.field_24360.method_27704((class_11719)new class_11719.class_11721(class_2960.method_60655((String)"sober", (String)"geist_text")));
    private static final class_2583 LABEL_FONT = class_2583.field_24360.method_27704((class_11719)new class_11719.class_11721(class_2960.method_60655((String)"sober", (String)"geist_label")));
    private static final int[][] LAYOUT = new int[][]{{82, 5}, {100, 3}, {101, 3}, {102, 3}, {103, 2}, {104, 2}, {105, 2}, {106, 2}, {91, 2}, {83, 5}, {44, 3}, {75, 3}, {42, 3}, {41, 2}, {40, 2}, {39, 2}, {38, 2}, {92, 2}, {84, 5}, {45, 3}, {14, 3}, {13, 3}, {12, 2}, {11, 2}, {10, 2}, {37, 2}, {93, 2}, {85, 5}, {46, 5}, {74, 5}, {3, 3}, {2, 2}, {1, 2}, {25, 2}, {36, 2}, {94, 2}, {86, 4}, {47, 4}, {72, 4}, {71, 4}, {5, 2}, {4, 2}, {24, 2}, {35, 2}, {95, 2}, {87, 4}, {51, 1}, {17, 1}, {9, 0}, {8, 0}, {7, 0}, {23, 0}, {34, 0}, {96, 2}, {88, 4}, {54, 1}, {18, 1}, {61, 0}, {62, 0}, {21, 0}, {22, 0}, {33, 0}, {97, 0}, {89, 0}, {26, 1}, {27, 0}, {28, 0}, {29, 0}, {30, 0}, {59, 0}, {32, 0}, {98, 0}, {90, 0}, {107, 1}, {108, 1}, {109, 1}, {110, 1}, {111, 1}, {112, 1}, {113, 1}, {99, 0}};
    private static final Server[] TYPES = new Server[]{Server.EUC, Server.EUW, Server.NAE, Server.NAW, Server.ASIA, Server.OCE};

    private static Server server(int var0, int var1) {
        return TYPES[LAYOUT[var0 * 9 + var1][1]];
    }

    private static int regionId(int var0, int var1) {
        return LAYOUT[var0 * 9 + var1][0];
    }

    private static int cell(double var0) {
        long var2 = Math.floorDiv((long)Math.floor(var0) - -225000L, 50000);
        return (int)Math.max(0L, Math.min(8L, var2));
    }

    public static Region at(double var0, double var2) {
        int var4 = RegionMap.cell(var0);
        int var5 = RegionMap.cell(var2);
        double var6 = -225000.0 + (double)var4 * 50000.0;
        double var8 = -225000.0 + (double)var5 * 50000.0;
        double var10 = Math.max(var6, Math.min(var6 + 50000.0, var0));
        double var12 = Math.max(var8, Math.min(var8 + 50000.0, var2));
        double var14 = Math.min(Math.min(var10 - var6, var6 + 50000.0 - var10), Math.min(var12 - var8, var8 + 50000.0 - var12));
        return new Region(var5, var4, String.valueOf(RegionMap.regionId(var5, var4)), RegionMap.server(var5, var4), var14, (float)((var10 - var6) / 50000.0), (float)((var12 - var8) / 50000.0));
    }

    public static enum Server {
        EUC("EU-C", "EU Central", 10473059),
        EUW("EU-W", "EU West", 42595),
        NAE("NA-E", "NA East", 5221866),
        NAW("NA-W", "NA West", 3108538),
        ASIA("ASIA", "Asia", 16106050),
        OCE("OCE", "Oceania", 16549891);

        public final String title;
        public final String name;
        public final int color;

        private Server(String nullxx, String nullxxx, int nullxxxx) {
            this.title = nullxx;
            this.name = nullxxx;
            this.color = nullxxxx;
        }
    }

    public record Region(int row, int col, String number, Server server, double edge, float fx, float fz) {
    }
}

