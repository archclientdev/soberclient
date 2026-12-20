/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10017$class_10018
 *  net.minecraft.class_10017$class_11680
 *  net.minecraft.class_10444$class_10445
 *  net.minecraft.class_1058
 *  net.minecraft.class_1087
 *  net.minecraft.class_11515
 *  net.minecraft.class_11659
 *  net.minecraft.class_11659$class_11660
 *  net.minecraft.class_11659$class_11947
 *  net.minecraft.class_11785
 *  net.minecraft.class_11791
 *  net.minecraft.class_12075
 *  net.minecraft.class_1920
 *  net.minecraft.class_1921
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2680
 *  net.minecraft.class_327$class_6415
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_5481
 *  net.minecraft.class_630
 *  net.minecraft.class_777
 *  net.minecraft.class_811
 *  org.joml.Quaternionf
 *  org.jspecify.annotations.Nullable
 */
package dusk.light;

import java.util.List;
import java.util.function.Function;
import net.minecraft.class_10017;
import net.minecraft.class_10444;
import net.minecraft.class_1058;
import net.minecraft.class_1087;
import net.minecraft.class_11515;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_11791;
import net.minecraft.class_12075;
import net.minecraft.class_1920;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_327;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_5481;
import net.minecraft.class_630;
import net.minecraft.class_777;
import net.minecraft.class_811;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

final class GlowModelWrapper
implements class_11659 {
    private final class_11659 root;
    private final class_11785 target;
    private final Marker marker;

    GlowModelWrapper(class_11659 class_116592, class_11785 class_117852, Marker marker) {
        this.root = class_116592;
        this.target = class_117852;
        this.marker = marker;
    }

    public class_11785 method_73529(int n) {
        return new GlowModelWrapper(this.root, this.root.method_73529(n), this.marker);
    }

    private int outline(int n, class_1921 class_19212) {
        if (n != 0 || class_19212.method_24295()) {
            return n;
        }
        return this.marker.marker();
    }

    public <S> void method_73490(class_3879<? super S> class_38792, S s, class_4587 class_45872, class_1921 class_19212, int n, int n2, int n3, @Nullable class_1058 class_10582, int n4, // Could not load outer class - annotation placement on inner may be incorrect
     @Nullable class_11683.class_11792 class_117922) {
        int n5 = this.outline(n4, class_19212);
        if (n5 != n4) {
            this.marker.model(class_38792, class_45872);
        }
        this.target.method_73490(class_38792, s, class_45872, class_19212, n, n2, n3, class_10582, n5, class_117922);
    }

    public void method_73494(class_630 class_6302, class_4587 class_45872, class_1921 class_19212, int n, int n2, @Nullable class_1058 class_10582, boolean bl, boolean bl2, int n3, // Could not load outer class - annotation placement on inner may be incorrect
     @Nullable class_11683.class_11792 class_117922, int n4) {
        int n5 = this.outline(n4, class_19212);
        if (n5 != n4) {
            this.marker.part(class_6302, class_45872);
        }
        this.target.method_73494(class_6302, class_45872, class_19212, n, n2, class_10582, bl, bl2, n3, class_117922, n5);
    }

    public void method_73480(class_4587 class_45872, class_811 class_8112, int n, int n2, int n3, int[] nArray, List<class_777> list, class_1921 class_19212, class_10444.class_10445 class_104452) {
        int n4 = this.outline(n3, class_19212);
        if (n4 != n3) {
            this.marker.quads(list, class_45872);
        }
        this.target.method_73480(class_45872, class_8112, n, n2, n4, nArray, list, class_19212, class_104452);
    }

    public void method_73484(class_4587 class_45872, class_1921 class_19212, class_1087 class_10872, float f, float f2, float f3, int n, int n2, int n3) {
        int n4 = this.outline(n3, class_19212);
        if (n4 != n3) {
            this.marker.block(class_45872);
        }
        this.target.method_73484(class_45872, class_19212, class_10872, f, f2, f3, n, n2, n4);
    }

    public void submitBlockStateModel(class_4587 class_45872, Function<class_11515, class_1921> function, class_1087 class_10872, float f, float f2, float f3, int n, int n2, int n3, class_1920 class_19202, class_2338 class_23382, class_2680 class_26802) {
        int n4;
        int n5 = n4 = n3 != 0 ? n3 : this.marker.marker();
        if (n4 != n3) {
            this.marker.block(class_45872);
        }
        this.target.submitBlockStateModel(class_45872, function, class_10872, f, f2, f3, n, n2, n4, class_19202, class_23382, class_26802);
    }

    public void method_73481(class_4587 class_45872, class_2680 class_26802, int n, int n2, int n3) {
        int n4;
        int n5 = n4 = n3 != 0 ? n3 : this.marker.marker();
        if (n4 != n3) {
            this.marker.block(class_45872);
        }
        this.target.method_73481(class_45872, class_26802, n, n2, n4);
    }

    public void submitBlock(class_4587 class_45872, class_2680 class_26802, int n, int n2, int n3, class_1920 class_19202, class_2338 class_23382) {
        int n4;
        int n5 = n4 = n3 != 0 ? n3 : this.marker.marker();
        if (n4 != n3) {
            this.marker.block(class_45872);
        }
        this.target.submitBlock(class_45872, class_26802, n, n2, n4, class_19202, class_23382);
    }

    public void method_73485(class_4587 class_45872, class_11791 class_117912) {
        this.target.method_73485(class_45872, class_117912);
    }

    public void method_73483(class_4587 class_45872, class_1921 class_19212, class_11659.class_11660 class_116602) {
        this.target.method_73483(class_45872, class_19212, class_116602);
    }

    public void method_73479(class_4587 class_45872, float f, List<class_10017.class_11680> list) {
        this.target.method_73479(class_45872, f, list);
    }

    public void method_73482(class_4587 class_45872, @Nullable class_243 class_2432, int n, class_2561 class_25612, boolean bl, int n2, double d, class_12075 class_120752) {
        this.target.method_73482(class_45872, class_2432, n, class_25612, bl, n2, d, class_120752);
    }

    public void method_73478(class_4587 class_45872, float f, float f2, class_5481 class_54812, boolean bl, class_327.class_6415 class_64152, int n, int n2, int n3, int n4) {
        this.target.method_73478(class_45872, f, f2, class_54812, bl, class_64152, n, n2, n3, n4);
    }

    public void method_73488(class_4587 class_45872, class_10017 class_100172, Quaternionf quaternionf) {
        this.target.method_73488(class_45872, class_100172, quaternionf);
    }

    public void method_73486(class_4587 class_45872, class_10017.class_10018 class_100182) {
        this.target.method_73486(class_45872, class_100182);
    }

    public void method_74315(class_11659.class_11947 class_119472) {
        this.target.method_74315(class_119472);
    }

    static interface Marker {
        public int marker();

        default public void model(class_3879<?> class_38792, class_4587 class_45872) {
        }

        default public void part(class_630 class_6302, class_4587 class_45872) {
        }

        default public void quads(List<class_777> list, class_4587 class_45872) {
        }

        default public void block(class_4587 class_45872) {
        }
    }
}

