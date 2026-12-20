/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_310
 *  net.minecraft.class_4050
 *  net.minecraft.class_591
 *  net.minecraft.class_746
 *  org.jspecify.annotations.Nullable
 */
package dusk.festive;

import dusk.Wardrobe;
import dusk.festive.Bounds;
import dusk.festive.HatCraft;
import dusk.festive.HatDesign;
import dusk.festive.HatMotion;
import net.minecraft.class_10055;
import net.minecraft.class_310;
import net.minecraft.class_4050;
import net.minecraft.class_591;
import net.minecraft.class_746;
import org.jspecify.annotations.Nullable;

public final class HatRenderer {
    private static final HatMotion RIG = new HatMotion();
    private static final HatCraft.Mesh MESH = new HatCraft.Mesh();
    private static final float[] HEAD = new float[7];
    private static boolean built;
    private static @Nullable HatDesign devDesign;

    private HatRenderer() {
    }

    public static Wardrobe.Hat module() {
        return Wardrobe.CHRISTMAS_HAT;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean wears(class_10055 class_100552) {
        class_746 class_7462 = class_310.method_1551().field_1724;
        if (!HatRenderer.module().wearing()) return false;
        if (class_7462 == null) return false;
        if (class_100552.field_53528 != class_7462.method_5628()) return false;
        if (class_100552.field_53333) return false;
        if (class_100552.field_53542) return false;
        if (class_100552.method_62613(class_4050.field_18078)) return false;
        if (false) return false;
        return true;
    }

    static HatCraft.Mesh update(class_10055 class_100552, class_591 class_5912) {
        Wardrobe.Hat hat = HatRenderer.module();
        HatDesign hatDesign = devDesign != null ? devDesign : hat.selected();
        boolean bl = RIG.update(class_100552, hat.floppy.enabled(), hatDesign);
        if (!bl && built) {
            return MESH;
        }
        built = true;
        Bounds.bounds(class_5912, class_100552, HEAD);
        MESH.clear();
        HatCraft.build(MESH, hatDesign, HEAD, RIG, hat.colour.get());
        return MESH;
    }

    public static void raise(class_10055 class_100552, float[] fArray) {
        if (!HatRenderer.wears(class_100552)) {
            return;
        }
        HatDesign hatDesign = devDesign != null ? devDesign : HatRenderer.module().selected();
        float f = (fArray[3] - fArray[0]) / 2.0f;
        float f2 = (fArray[5] - fArray[2]) / 2.0f;
        float f3 = Math.max(0.8f, Math.min(1.45f, Math.min(f, f2) / 4.5f));
        float f4 = switch (hatDesign) {
            default -> throw new MatchException(null, null);
            case HatDesign.SANTA, HatDesign.FROST -> 7.5f;
            case HatDesign.ELF -> 9.5f;
            case HatDesign.REINDEER -> 8.0f;
            case HatDesign.BEANIE -> 6.0f;
        };
        fArray[1] = fArray[1] - f4 * f3;
    }

    public static void preview(boolean bl) {
        if (bl) {
            RIG.kick(0.0f, -2.5f, 5.5f);
        } else {
            RIG.kick(7.5f, 1.2f, 0.0f);
        }
    }
}

