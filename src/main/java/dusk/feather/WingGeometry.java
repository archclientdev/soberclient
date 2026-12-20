/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package dusk.feather;

import dusk.feather.WingAtlas;
import dusk.feather.WingDesign;
import dusk.feather.WingPalette;
import dusk.feather.WingPose;
import java.util.Arrays;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

final class WingGeometry {
    static final int SURFACE = 1;
    static final int GLOW = 2;
    private static final float DEG = (float)Math.PI / 180;
    private static final int GRID = 640;
    float[] pos = new float[49152];
    float[] uv = new float[32768];
    float[] nrm = new float[49152];
    int[] colour = new int[16384];
    int[] light = new int[16384];
    byte[] passes = new byte[4096];
    int vertices;
    final float[] tips = new float[6];
    final float[] shoulders = new float[6];
    private final float[] gp = new float[1920];
    private final float[] gn = new float[1920];
    private final float[] gr = new float[1920];
    private final float[] gu = new float[1280];
    private final int[] gc = new int[640];
    private final int[] gg = new int[640];
    private final Matrix3f shoulder = new Matrix3f();
    private final Matrix3f upper = new Matrix3f();
    private final Matrix3f fore = new Matrix3f();
    private final Matrix3f hand = new Matrix3f();
    private final Vector3f root = new Vector3f();
    private final Vector3f elbow = new Vector3f();
    private final Vector3f wrist = new Vector3f();
    private final Vector3f end = new Vector3f();
    private final Vector3f t0 = new Vector3f();
    private final Vector3f t1 = new Vector3f();
    private final Vector3f t2 = new Vector3f();
    private final Vector3f t3 = new Vector3f();
    private final Vector3f t4 = new Vector3f();
    private final Vector3f d = new Vector3f();
    private final Vector3f n = new Vector3f();
    private final Vector3f w = new Vector3f();
    private final Vector3f at = new Vector3f();
    private final Vector3f dOpen = new Vector3f();
    private final Vector3f dFold = new Vector3f();
    private final Vector3f nOpen = new Vector3f();
    private final Vector3f nFold = new Vector3f();
    private float foldAmount;
    private float foldWrist;
    private static final Outline SERAPH;
    private static final Outline RAVEN;
    private static final Outline PHOENIX;
    private static final float[] PRIMARY_AT;
    private static final float[] SECONDARY_AT;
    private static final float[] TERTIAL_AT;
    private static final float[] PRIMARY_OPEN;
    private static final float[] PRIMARY_FOLD;
    private static final float[] SECONDARY_OPEN;
    private static final float[] SECONDARY_FOLD;
    private static final float[] TERTIAL_OPEN;
    private static final float[] TERTIAL_FOLD;
    private final float[] flightAt = new float[75];
    private final float[] flightDir = new float[75];
    private final float[] flightNormal = new float[75];
    private final float[] flightC = new float[25];
    private final float[] flightLength = new float[25];
    private static final float WRIST_T = 0.72f;
    private final Vector3f lead = new Vector3f();
    private final Vector3f arm = new Vector3f();
    private final Vector3f layer = new Vector3f();
    private final Vector3f tangent = new Vector3f();
    private final Vector3f trail = new Vector3f();
    private final Vector3f[] fingerTips = new Vector3f[]{new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
    private final Vector3f body = new Vector3f();
    private final Matrix3f restFrame = new Matrix3f();
    private static final float[] FINGER_ANGLE;
    private static final float[] FINGER_LENGTH;
    private static final float D_UPPER;
    private static final float D_FORE;
    private static final float D_UPPER_ANGLE;
    private static final float D_ELBOW_FLEX;
    private static final WingAtlas.FeatherShape CLAW_SHAPE;

    WingGeometry() {
    }

    void clear() {
        this.vertices = 0;
    }

    int quads() {
        return this.vertices / 4;
    }

    private void skeleton(WingPose wingPose, Vector3f vector3f, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        float f11;
        this.foldAmount = f11 = WingGeometry.clamp01(wingPose.fold);
        this.foldWrist = WingGeometry.clamp01((f11 - 0.06f) / 0.94f);
        float f12 = WingGeometry.lerp(f5, f6, WingGeometry.ease(f11)) + wingPose.sweep;
        float f13 = WingGeometry.lerp(f7, f8, f11) - wingPose.lagRaise * 0.35f;
        float f14 = WingGeometry.lerp(f9, f10, this.foldWrist) + wingPose.lagRaise * 0.45f;
        float f15 = 1.0f - f11;
        this.shoulder.identity().rotateY(-wingPose.stroke).rotateZ(-wingPose.raise).rotateX(wingPose.twist);
        this.upper.set((Matrix3fc)this.shoulder).rotateZ(f12);
        this.fore.set((Matrix3fc)this.upper).rotateZ(-f13).rotateY(-(wingPose.elbowBend * f15 + wingPose.lagStroke * 0.4f));
        this.hand.set((Matrix3fc)this.fore).rotateZ(f14).rotateY(-(wingPose.wristBend * f15 + wingPose.lagStroke * 0.6f));
        this.root.set((Vector3fc)vector3f);
        this.upper.getColumn(0, this.t0);
        this.elbow.set((Vector3fc)this.t0).mul(f2 * f).add((Vector3fc)this.root);
        this.fore.getColumn(0, this.t0);
        this.wrist.set((Vector3fc)this.t0).mul(f3 * f).add((Vector3fc)this.elbow);
        this.hand.getColumn(0, this.t0);
        this.end.set((Vector3fc)this.t0).mul(f4 * f).add((Vector3fc)this.wrist);
    }

    private void chain(float f, Vector3f vector3f) {
        if (f <= 1.0f) {
            vector3f.set((Vector3fc)this.root).lerp((Vector3fc)this.elbow, WingGeometry.clamp01(f));
        } else if (f <= 2.0f) {
            vector3f.set((Vector3fc)this.elbow).lerp((Vector3fc)this.wrist, f - 1.0f);
        } else {
            vector3f.set((Vector3fc)this.wrist).lerp((Vector3fc)this.end, Math.min(1.0f, f - 2.0f));
        }
    }

    private Matrix3f frameAt(float f) {
        return f < 1.0f ? this.upper : (f < 2.0f ? this.fore : this.hand);
    }

    private static void direction(Matrix3f matrix3f, float f, float f2, Vector3f vector3f, Vector3f vector3f2) {
        float f3 = (float)Math.cos(f);
        float f4 = (float)Math.sin(f);
        float f5 = (float)Math.cos(f2);
        float f6 = (float)Math.sin(f2);
        matrix3f.getColumn(0, vector3f).mul(f3 * f5);
        matrix3f.getColumn(1, vector3f2).mul(f4 * f5);
        vector3f.add((Vector3fc)vector3f2);
        matrix3f.getColumn(2, vector3f2).mul(f6);
        vector3f.add((Vector3fc)vector3f2).normalize();
    }

    void build(WingDesign wingDesign, WingPose wingPose, WingPose wingPose2, Vector3f vector3f, float f, WingPalette wingPalette, float f2, float f3) {
        this.clear();
        for (int i = 0; i < 2; ++i) {
            int n = this.vertices;
            WingPose wingPose3 = i == 0 ? wingPose : wingPose2;
            Vector3f vector3f2 = this.at.set((Vector3fc)vector3f);
            if (i == 1) {
                vector3f2.z += 0.15f;
            }
            switch (wingDesign.kind) {
                case FEATHERS: {
                    this.feathered(wingDesign, wingPose3, vector3f2, f, wingPalette, f2, i);
                    break;
                }
                case MEMBRANE: {
                    this.dragon(wingPose3, vector3f2, f, wingPalette, f2, i);
                    break;
                }
                case BUTTERFLY: {
                    this.butterfly(wingPose3, vector3f2, f, wingPalette, f2, i);
                }
            }
            if (i == 1) {
                this.mirror(n);
            }
            int n2 = i * 3;
            this.shoulders[n2] = i == 0 ? vector3f.x : -vector3f.x;
            this.shoulders[n2 + 1] = vector3f.y;
            this.shoulders[n2 + 2] = vector3f.z;
        }
    }

    private void mirror(int n) {
        int n2;
        for (n2 = n; n2 < this.vertices; ++n2) {
            this.pos[n2 * 3] = -this.pos[n2 * 3];
            this.nrm[n2 * 3] = -this.nrm[n2 * 3];
        }
        for (n2 = n / 4; n2 < this.vertices / 4; ++n2) {
            this.swap(n2 * 4 + 1, n2 * 4 + 3);
        }
        this.tips[3] = -this.tips[3];
    }

    private void swap(int n, int n2) {
        float f;
        int n3;
        for (n3 = 0; n3 < 3; ++n3) {
            f = this.pos[n * 3 + n3];
            this.pos[n * 3 + n3] = this.pos[n2 * 3 + n3];
            this.pos[n2 * 3 + n3] = f;
            f = this.nrm[n * 3 + n3];
            this.nrm[n * 3 + n3] = this.nrm[n2 * 3 + n3];
            this.nrm[n2 * 3 + n3] = f;
        }
        for (n3 = 0; n3 < 2; ++n3) {
            f = this.uv[n * 2 + n3];
            this.uv[n * 2 + n3] = this.uv[n2 * 2 + n3];
            this.uv[n2 * 2 + n3] = f;
        }
        n3 = this.colour[n];
        this.colour[n] = this.colour[n2];
        this.colour[n2] = n3;
        n3 = this.light[n];
        this.light[n] = this.light[n2];
        this.light[n2] = n3;
    }

    private void feathered(WingDesign wingDesign, WingPose wingPose, Vector3f vector3f, float f, WingPalette wingPalette, float f2, int n) {
        int n2;
        float f3;
        float f4;
        int n3;
        Outline outline = wingDesign == WingDesign.RAVEN ? RAVEN : (wingDesign == WingDesign.PHOENIX ? PHOENIX : SERAPH);
        float f5 = WingGeometry.clamp01(wingPose.fold);
        this.skeleton(wingPose, vector3f, f, WingGeometry.lerp(6.0f, 8.2f, f5), WingGeometry.lerp(10.0f, 8.2f, f5), 6.5f, -0.10471976f, 1.3613569f, 0.31415927f, 2.75762f, 0.4886922f, 2.9321532f);
        float f6 = this.foldAmount;
        float f7 = this.foldWrist;
        float f8 = 1.0f - f6;
        float f9 = wingPose.clock;
        boolean bl = wingDesign == WingDesign.PHOENIX;
        float f10 = 1.0f - 0.7f * f6;
        float f11 = -0.7f * f7 * f;
        float f12 = outline.glow * f2;
        int n4 = n * 101;
        for (n3 = 0; n3 < 25; ++n3) {
            Matrix3f matrix3f;
            float f13;
            float f14;
            if (n3 < 10) {
                f14 = PRIMARY_AT[n3];
                f13 = outline.primaries[n3];
                f4 = PRIMARY_OPEN[n3] * (1.0f + 0.22f * (outline.fan - 1.0f)) - wingPose.fan * (float)(9 - n3) * 1.0f;
                f3 = PRIMARY_FOLD[n3];
                matrix3f = this.hand;
            } else if (n3 < 21) {
                int n5 = n3 - 10;
                f14 = SECONDARY_AT[n5];
                f13 = outline.secondaries[n5];
                f4 = SECONDARY_OPEN[n5];
                f3 = SECONDARY_FOLD[n5];
                matrix3f = this.fore;
            } else {
                int n6 = n3 - 21;
                f14 = TERTIAL_AT[n6];
                f13 = outline.tertials[n6];
                f4 = TERTIAL_OPEN[n6];
                f3 = TERTIAL_FOLD[n6];
                matrix3f = this.upper;
            }
            float f15 = wingPose.ruffle * 0.13f * (float)Math.sin(f9 * 29.0f + (float)n3 * 2.3f + (float)n4) + wingPose.flutter * 0.035f * (float)(10 - Math.min(10, n3)) / 10.0f * (float)Math.sin(f9 * 37.0f + (float)n3 * 1.7f + (float)n4);
            float f16 = wingPose.ruffle * 0.09f * (float)Math.sin(f9 * 23.0f + (float)n3 * 3.1f + (float)n4) + wingPose.flutter * 0.05f * (float)Math.sin(f9 * 41.0f + (float)n3);
            WingGeometry.direction(matrix3f, f4 * ((float)Math.PI / 180) + f15, f16, this.dOpen, this.t1);
            WingGeometry.direction(this.hand, f3 * ((float)Math.PI / 180) + f15 * 0.4f, f16 * 0.3f, this.dFold, this.t1);
            float f17 = n3 < 10 ? f7 : WingGeometry.smooth(0.05f, 0.8f, f6);
            WingGeometry.slerp(this.dOpen, this.dFold, f17, this.d);
            matrix3f.getColumn(2, this.nOpen);
            this.hand.getColumn(2, this.nFold);
            this.n.set((Vector3fc)this.nOpen).lerp((Vector3fc)this.nFold, f17);
            WingGeometry.orthonormal(this.n, this.d);
            this.chain(f14, this.t2);
            float f18 = (0.045f * (float)n3 + (n3 < 10 ? f11 : 0.0f)) * f;
            this.t2.fma(f18, (Vector3fc)this.n);
            WingGeometry.put3(this.flightAt, n3, this.t2);
            WingGeometry.put3(this.flightDir, n3, this.d);
            WingGeometry.put3(this.flightNormal, n3, this.n);
            this.flightC[n3] = f14;
            this.flightLength[n3] = f13 * f;
        }
        this.t2.set((Vector3fc)WingGeometry.get(this.flightAt, 0, this.t3)).fma(this.flightLength[0], (Vector3fc)WingGeometry.get(this.flightDir, 0, this.t4));
        this.tips[n * 3] = this.t2.x;
        this.tips[n * 3 + 1] = this.t2.y;
        this.tips[n * 3 + 2] = this.t2.z;
        for (n3 = 0; n3 < 25; ++n3) {
            WingAtlas.FeatherShape featherShape;
            WingAtlas.Sprite sprite;
            WingAtlas.Sprite sprite2 = n3 < 10 ? outline.primary : (sprite = n3 < 21 ? outline.secondary : outline.tertial);
            WingAtlas.FeatherShape featherShape2 = n3 < 10 ? outline.primaryShape : (featherShape = n3 < 21 ? outline.secondaryShape : outline.tertialShape);
            f4 = (n3 < 10 ? outline.primaryWidth : (n3 < 21 ? outline.secondaryWidth : outline.tertialWidth)) * f;
            f3 = wingPose.curl + wingPose.lagStroke * 0.7f + (n3 < 10 ? wingPose.flutter * 0.04f * (float)Math.sin(f9 * 43.0f + (float)n3 * 1.3f + (float)n4) : 0.0f);
            if (n3 < 6) {
                f3 += (float)(6 - n3) * 0.012f * f8 * (outline.fan - 0.6f);
            }
            float f19 = f12 * WingGeometry.flicker(bl, f9, n3 + n4);
            this.feather(WingGeometry.get(this.flightAt, n3, this.t2), WingGeometry.get(this.flightDir, n3, this.d), WingGeometry.get(this.flightNormal, n3, this.n), this.flightLength[n3], f4, sprite, featherShape, outline.camber * f10, f3, 0.1f, wingPalette.root, wingPalette.middle, wingPalette.tip, wingPalette.sheen, outline.sheen, 0.6f, wingPalette.glow, f19, 3);
        }
        float f20 = wingPose.ruffle * 0.35f * f;
        for (n2 = 0; n2 < 25; ++n2) {
            WingGeometry.get(this.flightAt, n2, this.t2);
            WingGeometry.get(this.flightDir, n2, this.d);
            WingGeometry.get(this.flightNormal, n2, this.n);
            this.frameAt(this.flightC[n2]).getColumn(1, this.t3);
            this.t2.fma(-0.35f * f, (Vector3fc)this.t3).fma(0.32f * f + f20 * (0.5f + 0.5f * (float)Math.sin(f9 * 21.0f + (float)n2)), (Vector3fc)this.n);
            float f21 = this.flightLength[n2] * (n2 < 10 ? 0.36f : 0.44f);
            f4 = (n2 < 10 ? outline.primaryWidth : outline.secondaryWidth) * 0.98f * f;
            this.feather(this.t2, this.d, this.n, f21, f4, outline.covert, outline.covertShape, 0.02f * f10, wingPose.curl * 0.5f, 0.08f, wingPalette.covert, wingPalette.covert, wingPalette.covertTip, wingPalette.sheen, outline.sheen * 0.6f, 0.78f, wingPalette.glow, f12 * 0.6f * WingGeometry.flicker(bl, f9, n2 + 40 + n4), 2);
        }
        for (n2 = 0; n2 < 15; ++n2) {
            float f22 = 2.85f - (float)n2 * 0.16071428f;
            this.flightAround(f22, this.t2, this.d, this.n);
            this.frameAt(f22).getColumn(1, this.t3);
            this.t2.fma(-1.0f * f, (Vector3fc)this.t3).fma(0.58f * f + f20, (Vector3fc)this.n);
            this.feather(this.t2, this.d, this.n, 3.6f * f, 2.6f * f, outline.covert, outline.covertShape, 0.02f, wingPose.curl * 0.3f, 0.07f, wingPalette.covert, wingPalette.covert, wingPalette.covertTip, wingPalette.sheen, outline.sheen * 0.5f, 0.82f, wingPalette.glow, f12 * 0.45f * WingGeometry.flicker(bl, f9, n2 + 70 + n4), 1);
        }
        this.lesserCoverts(wingPose, f, wingPalette, outline.covert, outline.covertShape, outline.sheen, f12 * 0.4f);
        this.limb(f, wingPalette, f12 * 0.5f);
        for (n2 = 0; n2 < 3; ++n2) {
            this.chain(2.04f + (float)n2 * 0.05f, this.t2);
            WingGeometry.direction(this.hand, (float)(-6 + n2 * 5) * ((float)Math.PI / 180), 0.05f, this.d, this.t1);
            this.hand.getColumn(2, this.n);
            WingGeometry.orthonormal(this.n, this.d);
            this.t2.fma((0.95f + (float)n2 * 0.04f) * f + f11 * 0.5f, (Vector3fc)this.n);
            this.feather(this.t2, this.d, this.n, (4.6f - (float)n2 * 0.7f) * f, 1.7f * f, WingAtlas.ALULA, WingAtlas.ALULA_F, 0.03f, 0.02f, 0.06f, wingPalette.covert, wingPalette.covertTip, wingPalette.covertTip, wingPalette.sheen, outline.sheen * 0.5f, 0.9f, wingPalette.glow, f12 * 0.5f, 1);
        }
        for (n2 = 0; n2 < 5; ++n2) {
            this.t2.set((Vector3fc)this.root);
            this.upper.getColumn(0, this.t3);
            this.t2.fma((0.4f + (float)n2 * 0.55f) * f, (Vector3fc)this.t3);
            WingGeometry.get(this.flightDir, 24, this.dOpen);
            this.dFold.set(0.03f + (float)n2 * 0.02f, 1.0f, 0.1f).normalize();
            WingGeometry.slerp(this.dFold, this.dOpen, 0.55f * f8 + 0.15f, this.d);
            this.upper.getColumn(2, this.n);
            WingGeometry.orthonormal(this.n, this.d);
            this.t2.fma((1.15f + 0.06f * (float)n2) * f + f20, (Vector3fc)this.n);
            this.feather(this.t2, this.d, this.n, (6.2f - (float)n2 * 0.55f) * f, 3.0f * f, outline.down, outline.downShape, 0.03f, 0.02f, 0.08f, wingPalette.covert, wingPalette.covert, wingPalette.covertTip, wingPalette.sheen, outline.sheen * 0.5f, 0.85f, wingPalette.glow, f12 * 0.35f, 2);
        }
        if (bl && f2 > 0.0f) {
            this.embers(wingPose, f, wingPalette, f2, n4);
        }
    }

    private void flightAround(float f, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3) {
        int n;
        int n2 = 0;
        for (n = 0; n < 25; ++n) {
            if (!(this.flightC[n] >= f)) continue;
            n2 = n;
        }
        float f2 = this.flightC[n2];
        n = Math.min(24, n2 + 1);
        float f3 = this.flightC[n];
        float f4 = f2 == f3 ? 0.0f : WingGeometry.clamp01((f2 - f) / (f2 - f3));
        WingGeometry.get(this.flightDir, n2, vector3f2);
        WingGeometry.get(this.flightDir, n, this.t4);
        vector3f2.lerp((Vector3fc)this.t4, f4).normalize();
        WingGeometry.get(this.flightNormal, n2, vector3f3);
        WingGeometry.get(this.flightNormal, n, this.t4);
        vector3f3.lerp((Vector3fc)this.t4, f4);
        WingGeometry.orthonormal(vector3f3, vector3f2);
        this.chain(f, vector3f);
        WingGeometry.get(this.flightAt, n2, this.t3);
        WingGeometry.get(this.flightAt, n, this.t4);
        this.t3.lerp((Vector3fc)this.t4, f4);
        this.chain(f, this.t4);
        float f5 = this.t3.sub((Vector3fc)this.t4).dot((Vector3fc)vector3f3);
        vector3f.fma(f5, (Vector3fc)vector3f3);
    }

    private void embers(WingPose wingPose, float f, WingPalette wingPalette, float f2, int n) {
        for (int i = 0; i < 14; ++i) {
            float f3 = 1.6f + 0.9f * WingAtlas.hash(i, 7 + n);
            float f4 = (wingPose.clock + WingAtlas.hash(i, 3 + n) * f3) % f3 / f3;
            int n2 = (int)(WingAtlas.hash(i, 11 + n) * 24.99f);
            WingGeometry.get(this.flightAt, n2, this.t2);
            WingGeometry.get(this.flightDir, n2, this.d);
            WingGeometry.get(this.flightNormal, n2, this.n);
            this.t2.fma(this.flightLength[n2] * (0.7f + 0.35f * WingAtlas.hash(i, 13 + n)), (Vector3fc)this.d);
            this.t2.add(0.0f, -f4 * 9.0f * f, f4 * 2.5f * f).fma((float)Math.sin(wingPose.clock * 3.0f + (float)i) * 0.8f * f * f4, (Vector3fc)this.n);
            float f5 = (0.55f + 0.45f * WingAtlas.hash(i, 17 + n)) * (1.0f - f4) * f;
            int n3 = WingPalette.mix(wingPalette.spots, wingPalette.glow, f4);
            float f6 = f2 * (1.0f - f4) * (f4 < 0.1f ? f4 * 10.0f : 1.0f);
            this.t3.set((Vector3fc)this.d).mul(f5);
            this.t4.set((Vector3fc)this.d).cross((Vector3fc)this.n).normalize().mul(f5);
            this.sprite(this.t2, this.t3, this.t4, n3, f6);
        }
    }

    private void sprite(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, int n, float f) {
        WingAtlas.Sprite sprite = WingAtlas.EMBER;
        for (int i = 0; i < 4; ++i) {
            float f2 = i == 0 || i == 3 ? -1.0f : 1.0f;
            float f3 = i < 2 ? -1.0f : 1.0f;
            int n2 = this.vertices + i;
            this.ensure(n2 + 1);
            this.pos[n2 * 3] = vector3f.x + vector3f2.x * f2 + vector3f3.x * f3;
            this.pos[n2 * 3 + 1] = vector3f.y + vector3f2.y * f2 + vector3f3.y * f3;
            this.pos[n2 * 3 + 2] = vector3f.z + vector3f2.z * f2 + vector3f3.z * f3;
            this.uv[n2 * 2] = f2 < 0.0f ? sprite.u0 : sprite.u1;
            this.uv[n2 * 2 + 1] = f3 < 0.0f ? sprite.v0 : sprite.v1;
            this.nrm[n2 * 3] = 0.0f;
            this.nrm[n2 * 3 + 1] = -1.0f;
            this.nrm[n2 * 3 + 2] = 0.0f;
            this.colour[n2] = 0;
            this.light[n2] = WingGeometry.alphaOf(n, f);
        }
        this.passes[this.vertices / 4] = 2;
        this.vertices += 4;
    }

    private void feather(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, float f, float f2, WingAtlas.Sprite sprite, WingAtlas.FeatherShape featherShape, float f3, float f4, float f5, int n, int n2, int n3, int n4, float f6, float f7, int n5, float f8, int n6) {
        this.w.set((Vector3fc)vector3f2).cross((Vector3fc)vector3f3).normalize();
        float f9 = featherShape.shaft();
        int n7 = n6 + 1;
        for (int i = 0; i < n7; ++i) {
            float f10 = (float)i / (float)n6;
            float f11 = f * (f3 * 4.0f * f10 * (1.0f - f10) + f4 * f10 * f10);
            float f12 = vector3f.x + vector3f2.x * f * f10 + vector3f3.x * f11;
            float f13 = vector3f.y + vector3f2.y * f * f10 + vector3f3.y * f11;
            float f14 = vector3f.z + vector3f2.z * f * f10 + vector3f3.z * f11;
            int n8 = WingPalette.along(n, n2, n3, f10);
            float f15 = f7 + (1.0f - f7) * WingGeometry.smooth(0.0f, 0.5f, f10);
            for (int j = 0; j < 3; ++j) {
                float f16 = j == 0 ? 0.0f : (j == 1 ? f9 : 1.0f);
                float f17 = (f9 - f16) * f2;
                float f18 = f5 * Math.abs(f17);
                int n9 = i * 3 + j;
                this.gp[n9 * 3] = f12 + this.w.x * f17 - vector3f3.x * f18;
                this.gp[n9 * 3 + 1] = f13 + this.w.y * f17 - vector3f3.y * f18;
                this.gp[n9 * 3 + 2] = f14 + this.w.z * f17 - vector3f3.z * f18;
                this.gr[n9 * 3] = vector3f3.x;
                this.gr[n9 * 3 + 1] = vector3f3.y;
                this.gr[n9 * 3 + 2] = vector3f3.z;
                this.gu[n9 * 2] = sprite.u(f16);
                this.gu[n9 * 2 + 1] = sprite.v(0.008f + 0.988f * f10);
                int n10 = j == 1 ? WingPalette.mix(n8, n4, f6 * 0.55f) : n8;
                this.gc[n9] = WingPalette.scale(n10, f15);
                this.gg[n9] = WingGeometry.alphaOf(n5, f8);
            }
        }
        this.grid(n7, 3, f8 > 0.004f);
    }

    private void leading(float f, Vector3f vector3f) {
        if (f <= 0.72f) {
            vector3f.set((Vector3fc)this.root).lerp((Vector3fc)this.wrist, f / 0.72f);
        } else {
            vector3f.set((Vector3fc)this.wrist).lerp((Vector3fc)this.end, (f - 0.72f) / 0.27999997f * 0.95f);
        }
    }

    private static float armAt(float f) {
        return f <= 0.72f ? 2.0f * f / 0.72f : 2.0f + 0.95f * (f - 0.72f) / 0.27999997f;
    }

    private float leadingAt(float f) {
        float f2;
        float f3 = this.root.distance((Vector3fc)this.wrist);
        float f4 = f * (f3 + (f2 = 0.95f * this.wrist.distance((Vector3fc)this.end)));
        return f4 <= f3 ? 0.72f * f4 / Math.max(1.0E-4f, f3) : 0.72f + 0.27999997f * (f4 - f3) / Math.max(1.0E-4f, f2);
    }

    private void edgeAt(float f) {
        float f2 = WingGeometry.armAt(f);
        this.flightAround(f2, this.arm, this.d, this.n);
        this.chain(f2, this.t4);
        this.layer.set((Vector3fc)this.arm).sub((Vector3fc)this.t4);
        this.leading(f, this.lead);
        this.lead.add((Vector3fc)this.layer);
        this.leading(Math.min(1.0f, f + 0.01f), this.t3);
        this.leading(Math.max(0.0f, f - 0.01f), this.t4);
        this.tangent.set((Vector3fc)this.t3).sub((Vector3fc)this.t4);
        if (this.tangent.lengthSquared() < 1.0E-8f) {
            this.frameAt(f2).getColumn(0, this.tangent);
        }
        this.tangent.normalize();
        WingGeometry.orthonormal(this.n, this.tangent);
        this.trail.set((Vector3fc)this.n).cross((Vector3fc)this.tangent).normalize();
    }

    private void lesserCoverts(WingPose wingPose, float f, WingPalette wingPalette, WingAtlas.Sprite sprite, WingAtlas.FeatherShape featherShape, float f2, float f3) {
        int n = 11;
        for (int i = 0; i < 4; ++i) {
            float f4 = (float)i / 3.0f;
            for (int j = 0; j < n; ++j) {
                float f5 = this.leadingAt(((float)j + 0.35f + (float)(i & 1) * 0.5f) / ((float)n + 0.4f));
                this.edgeAt(f5);
                float f6 = WingGeometry.armAt(f5);
                this.frameAt(f6).getColumn(1, this.w);
                WingGeometry.orthonormal(this.w, this.n);
                this.t2.set((Vector3fc)this.lead).fma(-0.45f * f, (Vector3fc)this.trail);
                this.t3.set((Vector3fc)this.arm).fma(0.9f * f, (Vector3fc)this.w);
                this.t2.lerp((Vector3fc)this.t3, f4);
                float f7 = this.lead.distance((Vector3fc)this.arm);
                float f8 = Math.max(2.7f * f, Math.min(4.8f * f, f7 * 0.5f + 1.8f * f));
                this.t2.fma((0.86f + 0.07f * (float)(3 - i) + 0.008f * (float)j) * f + wingPose.ruffle * 0.2f * f, (Vector3fc)this.n);
                this.t3.set((Vector3fc)this.n);
                this.feather(this.t2, this.d, this.t3, f8, 2.3f * f, sprite, featherShape, 0.02f, wingPose.curl * 0.3f, 0.05f, wingPalette.covert, wingPalette.covert, wingPalette.covertTip, wingPalette.sheen, f2 * 0.4f, 0.9f, wingPalette.glow, f3, 1);
            }
        }
    }

    private void limb(float f, WingPalette wingPalette, float f2) {
        int n = 16;
        int n2 = 6;
        WingAtlas.Sprite sprite = WingAtlas.LIMB;
        for (int i = 0; i <= n; ++i) {
            float f3 = 0.01f + 0.97f * (float)i / (float)n;
            this.edgeAt(f3);
            float f4 = (1.0f - 0.3f * Math.max(0.0f, (f3 - 0.72f) / 0.27999997f)) * f;
            this.lead.fma(0.2f * f, (Vector3fc)this.trail).fma(0.55f * f, (Vector3fc)this.n);
            for (int j = 0; j <= n2; ++j) {
                float f5 = (float)(Math.PI * 2 * (double)j / (double)n2);
                float f6 = (float)Math.cos(f5);
                float f7 = (float)Math.sin(f5);
                int n3 = i * (n2 + 1) + j;
                float f8 = this.trail.x * f6 * 0.95f + this.n.x * f7 * 0.62f;
                float f9 = this.trail.y * f6 * 0.95f + this.n.y * f7 * 0.62f;
                float f10 = this.trail.z * f6 * 0.95f + this.n.z * f7 * 0.62f;
                this.gp[n3 * 3] = this.lead.x + f8 * f4;
                this.gp[n3 * 3 + 1] = this.lead.y + f9 * f4;
                this.gp[n3 * 3 + 2] = this.lead.z + f10 * f4;
                this.gr[n3 * 3] = f8;
                this.gr[n3 * 3 + 1] = f9;
                this.gr[n3 * 3 + 2] = f10;
                this.gu[n3 * 2] = sprite.u((float)i / (float)n);
                this.gu[n3 * 2 + 1] = sprite.vDown((float)j / (float)n2);
                this.gc[n3] = WingPalette.scale(wingPalette.covert, 0.9f + 0.1f * Math.max(0.0f, f7));
                this.gg[n3] = WingGeometry.alphaOf(wingPalette.glow, f2 * Math.max(0.0f, -f6));
            }
        }
        this.grid(n + 1, n2 + 1, f2 > 0.004f);
    }

    private void dragon(WingPose wingPose, Vector3f vector3f, float f, WingPalette wingPalette, float f2, int n) {
        int n2;
        this.skeleton(wingPose, vector3f, f, D_UPPER, D_FORE, 0.0f, D_UPPER_ANGLE, 1.2915436f, D_ELBOW_FLEX, 2.7227137f, 0.0f, 0.0f);
        float f3 = this.foldAmount;
        float f4 = this.foldWrist;
        float f5 = 1.0f - f3;
        float f6 = 1.0f * f2;
        for (n2 = 0; n2 < 4; ++n2) {
            float f7 = WingGeometry.lerp(FINGER_ANGLE[n2], (166.0f + 2.5f * (float)n2) * ((float)Math.PI / 180), f4) + wingPose.fan * 0.05f * (float)n2 + wingPose.lagRaise * 0.3f * (float)(n2 + 1) / 4.0f;
            float f8 = (wingPose.wristBend * f5 + wingPose.lagStroke * 0.7f) * (0.6f + 0.15f * (float)n2);
            this.hand.set((Matrix3fc)this.fore).rotateZ(f7).rotateY(-f8);
            this.hand.getColumn(0, this.t0);
            this.fingerTips[n2].set((Vector3fc)this.t0).mul(FINGER_LENGTH[n2] * (1.0f - 0.38f * f4) * f).add((Vector3fc)this.wrist);
            this.fore.getColumn(2, this.t1);
            this.fingerTips[n2].fma(-(0.25f + 0.18f * (float)n2) * f4 * f, (Vector3fc)this.t1);
        }
        this.tips[n * 3] = this.fingerTips[0].x;
        this.tips[n * 3 + 1] = this.fingerTips[0].y;
        this.tips[n * 3 + 2] = this.fingerTips[0].z;
        this.restFrame.identity().rotateY(-wingPose.stroke * 0.35f).rotateZ(-wingPose.raise * 0.3f);
        this.restFrame.getColumn(0, this.t0).mul(WingAtlas.D_BODY[0] * f);
        this.restFrame.getColumn(1, this.t1).mul(WingAtlas.D_BODY[1] * 0.78f * f);
        this.body.set((Vector3fc)this.root).add((Vector3fc)this.t0).add((Vector3fc)this.t1);
        this.body.z += 0.2f * f;
        this.shoulder.getColumn(2, this.n);
        for (n2 = 0; n2 < 3; ++n2) {
            this.panel(this.wrist, this.fingerTips[n2], this.wrist, this.fingerTips[n2 + 1], WingAtlas.D_WRIST, WingAtlas.D_TIPS[n2], WingAtlas.D_WRIST, WingAtlas.D_TIPS[n2 + 1], wingPose.billow, f, wingPalette, f6, 7, 4);
        }
        this.armPanel(wingPose.billow, f, wingPalette, f6);
        this.fore.getColumn(2, this.n);
        this.bone(this.root, this.elbow, 0.95f * f, 0.85f * f, wingPalette, 0.0f);
        this.bone(this.elbow, this.wrist, 0.85f * f, 0.75f * f, wingPalette, 0.0f);
        for (n2 = 0; n2 < 4; ++n2) {
            this.bone(this.wrist, this.fingerTips[n2], (0.62f - 0.06f * (float)n2) * f, 0.16f * f, wingPalette, 0.0f);
        }
        this.fore.getColumn(1, this.t1);
        this.fore.getColumn(0, this.t0);
        this.d.set((Vector3fc)this.t0).mul(0.45f).sub((Vector3fc)this.t1).normalize();
        this.fore.getColumn(2, this.n);
        WingGeometry.orthonormal(this.n, this.d);
        this.t2.set((Vector3fc)this.wrist).fma(0.3f * f, (Vector3fc)this.n);
        this.feather(this.t2, this.d, this.n, 3.4f * f, 1.6f * f, WingAtlas.CLAW, CLAW_SHAPE, 0.0f, 0.05f, 0.0f, wingPalette.claw, wingPalette.claw, wingPalette.claw, wingPalette.claw, 0.0f, 0.8f, wingPalette.glow, 0.0f, 1);
        this.t3.set((Vector3fc)this.d).cross((Vector3fc)this.n).normalize();
        this.feather(this.t2, this.d, this.t3, 3.4f * f, 1.6f * f, WingAtlas.CLAW, CLAW_SHAPE, 0.0f, 0.05f, 0.0f, wingPalette.claw, wingPalette.claw, wingPalette.claw, wingPalette.claw, 0.0f, 0.8f, wingPalette.glow, 0.0f, 1);
        this.scalePatch(f, wingPalette);
    }

    private void panel(Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, Vector3f vector3f4, float[] fArray, float[] fArray2, float[] fArray3, float[] fArray4, float f, float f2, WingPalette wingPalette, float f3, int n, int n2) {
        WingAtlas.Sprite sprite = WingAtlas.MEMBRANE;
        int n3 = n2 + 1;
        for (int i = 0; i <= n; ++i) {
            float f4 = (float)i / (float)n;
            for (int j = 0; j <= n2; ++j) {
                float f5 = (float)j / (float)n2;
                int n4 = i * n3 + j;
                this.t0.set((Vector3fc)vector3f).lerp((Vector3fc)vector3f2, f4);
                this.t1.set((Vector3fc)vector3f3).lerp((Vector3fc)vector3f4, f4);
                this.t0.lerp((Vector3fc)this.t1, f5);
                float f6 = f * (float)Math.sin(Math.PI * (double)f5) * (float)Math.sin(Math.PI * (double)Math.min(1.0f, f4 * 1.15f)) * 1.6f * f2;
                this.t0.fma(f6, (Vector3fc)this.n);
                WingGeometry.put3(this.gp, n4, this.t0);
                WingGeometry.put3(this.gr, n4, this.n);
                float f7 = WingGeometry.lerp(WingGeometry.lerp(fArray[0], fArray2[0], f4), WingGeometry.lerp(fArray3[0], fArray4[0], f4), f5);
                float f8 = WingGeometry.lerp(WingGeometry.lerp(fArray[1], fArray2[1], f4), WingGeometry.lerp(fArray3[1], fArray4[1], f4), f5);
                this.membraneVertex(n4, sprite, f7, f8, wingPalette, f3);
            }
        }
        this.grid(n + 1, n3, f3 > 0.004f);
    }

    private void armPanel(float f, float f2, WingPalette wingPalette, float f3) {
        WingAtlas.Sprite sprite = WingAtlas.MEMBRANE;
        int n = 8;
        int n2 = 5;
        int n3 = n2 + 1;
        float[] fArray = WingAtlas.D_WRIST;
        float[] fArray2 = WingAtlas.D_ELBOW;
        float[] fArray3 = WingAtlas.D_SHOULDER;
        float[] fArray4 = WingAtlas.D_TIPS[3];
        float[] fArray5 = WingAtlas.D_BODY;
        for (int i = 0; i <= n; ++i) {
            float f4 = (float)i / (float)n;
            if (f4 < 0.5f) {
                this.t2.set((Vector3fc)this.wrist).lerp((Vector3fc)this.elbow, f4 * 2.0f);
            } else {
                this.t2.set((Vector3fc)this.elbow).lerp((Vector3fc)this.root, f4 * 2.0f - 1.0f);
            }
            float f5 = f4 < 0.5f ? WingGeometry.lerp(fArray[0], fArray2[0], f4 * 2.0f) : WingGeometry.lerp(fArray2[0], fArray3[0], f4 * 2.0f - 1.0f);
            float f6 = f4 < 0.5f ? WingGeometry.lerp(fArray[1], fArray2[1], f4 * 2.0f) : WingGeometry.lerp(fArray2[1], fArray3[1], f4 * 2.0f - 1.0f);
            this.t3.set((Vector3fc)this.fingerTips[3]).lerp((Vector3fc)this.body, f4);
            float f7 = WingGeometry.lerp(fArray4[0], fArray5[0], f4);
            float f8 = WingGeometry.lerp(fArray4[1], fArray5[1], f4);
            for (int j = 0; j <= n2; ++j) {
                float f9 = (float)j / (float)n2;
                int n4 = i * n3 + j;
                this.t0.set((Vector3fc)this.t2).lerp((Vector3fc)this.t3, f9);
                float f10 = f * (float)Math.sin(Math.PI * (double)f9) * (float)Math.sin(Math.PI * (double)f4) * 1.3f * f2;
                this.t0.fma(f10, (Vector3fc)this.n);
                WingGeometry.put3(this.gp, n4, this.t0);
                WingGeometry.put3(this.gr, n4, this.n);
                this.membraneVertex(n4, sprite, WingGeometry.lerp(f5, f7, f9), WingGeometry.lerp(f6, f8, f9), wingPalette, f3);
            }
        }
        this.grid(n + 1, n3, f3 > 0.004f);
    }

    private void membraneVertex(int n, WingAtlas.Sprite sprite, float f, float f2, WingPalette wingPalette, float f3) {
        float f4 = (f - -2.5f) / 38.5f;
        float f5 = (f2 - -9.5f) / 38.5f;
        this.gu[n * 2] = sprite.u(f4);
        this.gu[n * 2 + 1] = sprite.vDown(f5);
        float f6 = WingGeometry.clamp01((float)Math.hypot(f - WingAtlas.D_WRIST[0], f2 - WingAtlas.D_WRIST[1]) / 22.0f);
        this.gc[n] = WingPalette.along(wingPalette.root, wingPalette.middle, wingPalette.tip, f6);
        this.gg[n] = WingGeometry.alphaOf(wingPalette.glow, f3);
    }

    private void bone(Vector3f vector3f, Vector3f vector3f2, float f, float f2, WingPalette wingPalette, float f3) {
        int n = 3;
        int n2 = 6;
        WingAtlas.Sprite sprite = WingAtlas.BONE;
        this.d.set((Vector3fc)vector3f2).sub((Vector3fc)vector3f);
        float f4 = this.d.length();
        if (f4 < 1.0E-4f) {
            return;
        }
        this.d.div(f4);
        this.t1.set((Vector3fc)this.n);
        WingGeometry.orthonormal(this.t1, this.d);
        this.t4.set((Vector3fc)this.d).cross((Vector3fc)this.t1).normalize();
        for (int i = 0; i <= n; ++i) {
            float f5 = (float)i / (float)n;
            this.t2.set((Vector3fc)vector3f).lerp((Vector3fc)vector3f2, f5);
            float f6 = WingGeometry.lerp(f, f2, f5);
            for (int j = 0; j <= n2; ++j) {
                float f7 = (float)(Math.PI * 2 * (double)j / (double)n2);
                float f8 = (float)Math.cos(f7);
                float f9 = (float)Math.sin(f7);
                float f10 = this.t4.x * f8 + this.t1.x * f9;
                float f11 = this.t4.y * f8 + this.t1.y * f9;
                float f12 = this.t4.z * f8 + this.t1.z * f9;
                int n3 = i * (n2 + 1) + j;
                this.gp[n3 * 3] = this.t2.x + f10 * f6;
                this.gp[n3 * 3 + 1] = this.t2.y + f11 * f6;
                this.gp[n3 * 3 + 2] = this.t2.z + f12 * f6;
                this.gr[n3 * 3] = f10;
                this.gr[n3 * 3 + 1] = f11;
                this.gr[n3 * 3 + 2] = f12;
                this.gu[n3 * 2] = sprite.u(f5);
                this.gu[n3 * 2 + 1] = sprite.vDown((float)j / (float)n2);
                this.gc[n3] = wingPalette.bone;
                this.gg[n3] = WingGeometry.alphaOf(wingPalette.glow, f3);
            }
        }
        this.grid(n + 1, n2 + 1, false);
    }

    private void scalePatch(float f, WingPalette wingPalette) {
        WingAtlas.Sprite sprite = WingAtlas.DRAGON_SCALE;
        int n = 5;
        this.upper.getColumn(2, this.n);
        this.upper.getColumn(1, this.t3);
        for (int i = 0; i <= n; ++i) {
            float f2 = (float)i / (float)n;
            this.t2.set((Vector3fc)this.root).lerp((Vector3fc)this.elbow, f2 * 0.95f);
            for (int j = 0; j < 3; ++j) {
                float f3 = (float)j / 2.0f;
                int n2 = i * 3 + j;
                this.t4.set((Vector3fc)this.t2).fma((-1.1f + 3.2f * f3 * (1.0f - 0.5f * f2)) * f, (Vector3fc)this.t3).fma((0.9f + 0.25f * (float)Math.sin(Math.PI * (double)f3)) * f, (Vector3fc)this.n);
                WingGeometry.put3(this.gp, n2, this.t4);
                WingGeometry.put3(this.gr, n2, this.n);
                this.gu[n2 * 2] = sprite.u(f3);
                this.gu[n2 * 2 + 1] = sprite.vDown(f2);
                this.gc[n2] = WingPalette.mix(wingPalette.covert, wingPalette.covertTip, f2);
                this.gg[n2] = 0;
            }
        }
        this.grid(n + 1, 3, false);
    }

    private void butterfly(WingPose wingPose, Vector3f vector3f, float f, WingPalette wingPalette, float f2, int n) {
        this.shoulder.identity().rotateY(-wingPose.stroke).rotateZ(-wingPose.raise).rotateX(wingPose.twist);
        this.root.set((Vector3fc)vector3f);
        this.root.x -= 0.6f * f;
        float f3 = 0.95f * f2;
        this.wingPanel(WingAtlas.FORE, WingAtlas.FORE_SPOTS, -1.0f, -13.2f, 17.4f, this.shoulder, wingPose, f, wingPalette, f3, 0.0f);
        this.tips[n * 3] = this.t2.x;
        this.tips[n * 3 + 1] = this.t2.y;
        this.tips[n * 3 + 2] = this.t2.z;
        this.restFrame.set((Matrix3fc)this.shoulder).rotateZ((10.0f + 14.0f * wingPose.fold) * ((float)Math.PI / 180)).rotateY(-0.12f);
        this.wingPanel(WingAtlas.HIND, WingAtlas.HIND_SPOTS, -1.0f, -0.6f, 15.4f, this.restFrame, wingPose, f, wingPalette, f3, -0.05f * f);
    }

    private void wingPanel(WingAtlas.Sprite sprite, WingAtlas.Sprite sprite2, float f, float f2, float f3, Matrix3f matrix3f, WingPose wingPose, float f4, WingPalette wingPalette, float f5, float f6) {
        int n = 8;
        int n2 = n + 1;
        f4 *= 1.4f;
        float f7 = f3 * 0.03f;
        f += f7;
        f2 += f7;
        float f8 = f3 - 2.0f * f7;
        float f9 = f7 / f3;
        float f10 = f8 / f3;
        matrix3f.getColumn(0, this.t0);
        matrix3f.getColumn(1, this.t1);
        matrix3f.getColumn(2, this.n);
        float f11 = -1.0E9f;
        for (int i = 0; i < 3; ++i) {
            float f12 = i == 0 ? 0.0f : (i == 1 ? 0.04f * f4 : -0.04f * f4);
            for (int j = 0; j <= n; ++j) {
                for (int k = 0; k <= n; ++k) {
                    float f13 = f + f8 * (float)k / (float)n;
                    float f14 = f2 + f8 * (float)j / (float)n;
                    float f15 = (float)Math.hypot(f13, f14) / 15.0f;
                    float f16 = (wingPose.curl + wingPose.lagStroke * 0.8f) * f15 * f15 * 6.0f * f4 + wingPose.billow * (float)Math.sin(Math.PI * (double)WingGeometry.clamp01(f15)) * f4;
                    int n3 = j * n2 + k;
                    this.t2.set((Vector3fc)this.root).fma(f13 * f4, (Vector3fc)this.t0).fma(f14 * f4, (Vector3fc)this.t1).fma(f16 + f12 + f6, (Vector3fc)this.n);
                    WingGeometry.put3(this.gp, n3, this.t2);
                    WingGeometry.put3(this.gr, n3, this.n);
                    WingAtlas.Sprite sprite3 = i == 0 ? sprite : sprite2;
                    this.gu[n3 * 2] = sprite3.u(f9 + f10 * (float)k / (float)n);
                    this.gu[n3 * 2 + 1] = sprite3.vDown(f9 + f10 * (float)j / (float)n);
                    float f17 = WingGeometry.clamp01(f15);
                    this.gc[n3] = i == 0 ? WingPalette.along(wingPalette.root, wingPalette.middle, wingPalette.tip, f17) : wingPalette.spots;
                    int n4 = this.gg[n3] = i == 0 ? WingGeometry.alphaOf(wingPalette.glow, f5) : 0;
                    if (i != 0 || !(f13 - f14 > f11)) continue;
                    f11 = f13 - f14;
                    this.t3.set((Vector3fc)this.t2);
                }
            }
            this.grid(n2, n2, i == 0 && f5 > 0.004f);
        }
        this.t2.set((Vector3fc)this.t3);
    }

    private void grid(int n, int n2, boolean bl) {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7;
        float f8;
        float f9;
        float f10;
        float f11;
        float f12;
        int n3;
        int n4;
        int n5;
        int n6;
        int n7;
        int n8;
        byte by;
        for (by = 0; by < n; ++by) {
            for (n8 = 0; n8 < n2; ++n8) {
                n7 = by * n2 + n8;
                n6 = Math.max(0, by - 1);
                n5 = Math.min(n - 1, by + 1);
                n4 = Math.max(0, n8 - 1);
                n3 = Math.min(n2 - 1, n8 + 1);
                f12 = this.gp[(n5 * n2 + n8) * 3] - this.gp[(n6 * n2 + n8) * 3];
                f11 = this.gp[(n5 * n2 + n8) * 3 + 1] - this.gp[(n6 * n2 + n8) * 3 + 1];
                f10 = this.gp[(n5 * n2 + n8) * 3 + 2] - this.gp[(n6 * n2 + n8) * 3 + 2];
                f9 = this.gp[(by * n2 + n3) * 3] - this.gp[(by * n2 + n4) * 3];
                f8 = this.gp[(by * n2 + n3) * 3 + 1] - this.gp[(by * n2 + n4) * 3 + 1];
                f7 = this.gp[(by * n2 + n3) * 3 + 2] - this.gp[(by * n2 + n4) * 3 + 2];
                f6 = f11 * f7 - f10 * f8;
                f5 = f10 * f9 - f12 * f7;
                f4 = f12 * f8 - f11 * f9;
                f3 = (float)Math.sqrt(f6 * f6 + f5 * f5 + f4 * f4);
                f2 = this.gr[n7 * 3];
                f = this.gr[n7 * 3 + 1];
                float f13 = this.gr[n7 * 3 + 2];
                if (f3 < 1.0E-6f) {
                    f6 = f2;
                    f5 = f;
                    f4 = f13;
                    f3 = Math.max(1.0E-6f, (float)Math.sqrt(f6 * f6 + f5 * f5 + f4 * f4));
                }
                if (f6 * f2 + f5 * f + f4 * f13 < 0.0f) {
                    f3 = -f3;
                }
                this.gn[n7 * 3] = f6 / f3;
                this.gn[n7 * 3 + 1] = f5 / f3;
                this.gn[n7 * 3 + 2] = f4 / f3;
            }
        }
        by = (byte)(1 | (bl ? 2 : 0));
        n8 = 0;
        while (n8 + 1 < n) {
            n7 = 0;
            while (n7 + 1 < n2) {
                n4 = (n8 + 1) * n2 + n7 + 1;
                n6 = n8 * n2 + n7;
                f11 = this.gp[n4 * 3 + 1] - this.gp[n6 * 3 + 1];
                n3 = n8 * n2 + n7 + 1;
                n5 = (n8 + 1) * n2 + n7;
                f7 = this.gp[n3 * 3 + 2] - this.gp[n5 * 3 + 2];
                f10 = this.gp[n4 * 3 + 2] - this.gp[n6 * 3 + 2];
                f8 = this.gp[n3 * 3 + 1] - this.gp[n5 * 3 + 1];
                f6 = f11 * f7 - f10 * f8;
                f3 = this.gn[n6 * 3] + this.gn[n5 * 3] + this.gn[n4 * 3] + this.gn[n3 * 3];
                f9 = this.gp[n3 * 3] - this.gp[n5 * 3];
                f12 = this.gp[n4 * 3] - this.gp[n6 * 3];
                f5 = f10 * f9 - f12 * f7;
                f2 = this.gn[n6 * 3 + 1] + this.gn[n5 * 3 + 1] + this.gn[n4 * 3 + 1] + this.gn[n3 * 3 + 1];
                f4 = f12 * f8 - f11 * f9;
                f = this.gn[n6 * 3 + 2] + this.gn[n5 * 3 + 2] + this.gn[n4 * 3 + 2] + this.gn[n3 * 3 + 2];
                if (f6 * f3 + f5 * f2 + f4 * f >= 0.0f) {
                    this.emit(n6, n5, n4, n3, by);
                } else {
                    this.emit(n6, n3, n4, n5, by);
                }
                ++n7;
            }
            ++n8;
        }
    }

    private void emit(int n, int n2, int n3, int n4, byte by) {
        this.ensure(this.vertices + 4);
        this.passes[this.vertices / 4] = by;
        this.copy(n);
        this.copy(n2);
        this.copy(n3);
        this.copy(n4);
    }

    private void copy(int n) {
        int n2 = this.vertices++;
        System.arraycopy(this.gp, n * 3, this.pos, n2 * 3, 3);
        System.arraycopy(this.gn, n * 3, this.nrm, n2 * 3, 3);
        System.arraycopy(this.gu, n * 2, this.uv, n2 * 2, 2);
        this.colour[n2] = this.gc[n];
        this.light[n2] = this.gg[n];
    }

    private void ensure(int n) {
        if (n > this.colour.length) {
            int n2 = Math.max(n, this.colour.length * 2);
            this.pos = Arrays.copyOf(this.pos, n2 * 3);
            this.nrm = Arrays.copyOf(this.nrm, n2 * 3);
            this.uv = Arrays.copyOf(this.uv, n2 * 2);
            this.colour = Arrays.copyOf(this.colour, n2);
            this.light = Arrays.copyOf(this.light, n2);
            this.passes = Arrays.copyOf(this.passes, n2 / 4 + 1);
        }
    }

    private static float flicker(boolean bl, float f, int n) {
        if (!bl) {
            return 1.0f;
        }
        float f2 = (float)Math.sin(f * 7.3f + (float)n * 1.91f);
        float f3 = (float)Math.sin(f * 12.9f + (float)n * 0.73f);
        return 0.72f + 0.17f * f2 + 0.11f * f3;
    }

    private static int alphaOf(int n, float f) {
        int n2 = Math.round(WingGeometry.clamp01(f) * 255.0f);
        return n2 << 24 | n & 0xFFFFFF;
    }

    private static void orthonormal(Vector3f vector3f, Vector3f vector3f2) {
        float f = vector3f.dot((Vector3fc)vector3f2);
        vector3f.fma(-f, (Vector3fc)vector3f2);
        float f2 = vector3f.length();
        if (f2 < 1.0E-5f) {
            vector3f.set(0.0f, 0.0f, 1.0f);
        } else {
            vector3f.div(f2);
        }
    }

    private static void slerp(Vector3f vector3f, Vector3f vector3f2, float f, Vector3f vector3f3) {
        float f2 = Math.max(-1.0f, Math.min(1.0f, vector3f.dot((Vector3fc)vector3f2)));
        float f3 = (float)Math.acos(f2);
        if (f3 < 0.001f) {
            vector3f3.set((Vector3fc)vector3f).lerp((Vector3fc)vector3f2, f).normalize();
            return;
        }
        float f4 = (float)Math.sin(f3);
        float f5 = (float)Math.sin((1.0f - f) * f3) / f4;
        float f6 = (float)Math.sin(f * f3) / f4;
        vector3f3.set(vector3f.x * f5 + vector3f2.x * f6, vector3f.y * f5 + vector3f2.y * f6, vector3f.z * f5 + vector3f2.z * f6).normalize();
    }

    private static void put3(float[] fArray, int n, Vector3f vector3f) {
        fArray[n * 3] = vector3f.x;
        fArray[n * 3 + 1] = vector3f.y;
        fArray[n * 3 + 2] = vector3f.z;
    }

    private static Vector3f get(float[] fArray, int n, Vector3f vector3f) {
        return vector3f.set(fArray[n * 3], fArray[n * 3 + 1], fArray[n * 3 + 2]);
    }

    private static float ease(float f) {
        f = WingGeometry.clamp01(f);
        return f * f * (3.0f - 2.0f * f) * 0.5f + f * 0.5f;
    }

    static float clamp01(float f) {
        return f < 0.0f ? 0.0f : Math.min(f, 1.0f);
    }

    static float smooth(float f, float f2, float f3) {
        float f4 = WingGeometry.clamp01((f3 - f) / (f2 - f));
        return f4 * f4 * (3.0f - 2.0f * f4);
    }

    static float lerp(float f, float f2, float f3) {
        return f + (f2 - f) * f3;
    }

    static {
        int n;
        SERAPH = new Outline(new float[]{12.4f, 13.5f, 13.8f, 13.4f, 12.8f, 12.1f, 11.4f, 10.8f, 10.3f, 9.9f}, 3.3f, new float[]{9.8f, 9.9f, 10.0f, 10.0f, 10.0f, 9.9f, 9.8f, 9.7f, 9.5f, 9.3f, 9.0f}, 3.4f, new float[]{8.8f, 8.3f, 7.7f, 6.9f}, 3.4f, WingAtlas.SERAPH_PRIMARY, WingAtlas.SERAPH_P, WingAtlas.SERAPH_SECONDARY, WingAtlas.SERAPH_S, WingAtlas.SERAPH_TERTIAL, WingAtlas.SERAPH_T, WingAtlas.SERAPH_COVERT, WingAtlas.SERAPH_C, WingAtlas.SERAPH_DOWN, WingAtlas.SERAPH_D, 0.28f, 1.0f, 0.035f, 0.95f);
        RAVEN = new Outline(new float[]{12.6f, 14.0f, 14.5f, 14.2f, 13.5f, 12.6f, 11.7f, 10.9f, 10.3f, 9.9f}, 3.0f, new float[]{9.9f, 10.0f, 10.0f, 10.0f, 9.9f, 9.8f, 9.7f, 9.5f, 9.3f, 9.1f, 8.8f}, 3.2f, new float[]{8.6f, 8.0f, 7.4f, 6.6f}, 3.2f, WingAtlas.RAVEN_PRIMARY, WingAtlas.RAVEN_P, WingAtlas.RAVEN_SECONDARY, WingAtlas.RAVEN_S, WingAtlas.RAVEN_TERTIAL, WingAtlas.RAVEN_T, WingAtlas.RAVEN_COVERT, WingAtlas.RAVEN_C, WingAtlas.RAVEN_DOWN, WingAtlas.RAVEN_D, 0.62f, 1.35f, 0.03f, 0.6f);
        PHOENIX = new Outline(new float[]{15.8f, 17.0f, 16.8f, 16.0f, 15.0f, 14.0f, 13.0f, 12.2f, 11.5f, 11.0f}, 2.9f, new float[]{11.2f, 11.4f, 11.5f, 11.5f, 11.4f, 11.2f, 11.0f, 10.8f, 10.5f, 10.2f, 9.8f}, 3.1f, new float[]{10.2f, 9.6f, 8.8f, 7.8f}, 3.1f, WingAtlas.PHOENIX_PRIMARY, WingAtlas.PHOENIX_P, WingAtlas.PHOENIX_SECONDARY, WingAtlas.PHOENIX_S, WingAtlas.PHOENIX_TERTIAL, WingAtlas.PHOENIX_T, WingAtlas.PHOENIX_COVERT, WingAtlas.PHOENIX_C, WingAtlas.PHOENIX_DOWN, WingAtlas.PHOENIX_D, 0.3f, 1.15f, 0.03f, 1.7f);
        PRIMARY_AT = new float[10];
        SECONDARY_AT = new float[11];
        TERTIAL_AT = new float[]{0.94f, 0.8f, 0.64f, 0.48f};
        PRIMARY_OPEN = new float[]{6.0f, 12.0f, 19.0f, 27.0f, 35.0f, 43.0f, 51.0f, 59.0f, 67.0f, 75.0f};
        PRIMARY_FOLD = new float[]{0.0f, 0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 3.0f, 3.5f, 4.0f, 4.5f};
        SECONDARY_OPEN = new float[11];
        SECONDARY_FOLD = new float[11];
        TERTIAL_OPEN = new float[]{100.0f, 104.0f, 109.0f, 115.0f};
        TERTIAL_FOLD = new float[]{3.0f, 4.0f, 5.0f, 6.0f};
        for (n = 0; n < 10; ++n) {
            WingGeometry.PRIMARY_AT[n] = 3.0f - (float)n * 0.099999994f;
        }
        for (n = 0; n < 11; ++n) {
            WingGeometry.SECONDARY_AT[n] = 1.97f - (float)n * 0.089999996f;
            WingGeometry.SECONDARY_OPEN[n] = 99.0f + (float)(11 * n) / 10.0f;
            WingGeometry.SECONDARY_FOLD[n] = 3.0f + 0.5f * (float)n;
        }
        FINGER_ANGLE = new float[4];
        FINGER_LENGTH = new float[4];
        float[] fArray = WingAtlas.D_SHOULDER;
        float[] fArray2 = WingAtlas.D_ELBOW;
        float[] fArray3 = WingAtlas.D_WRIST;
        D_UPPER = (float)Math.hypot(fArray2[0] - fArray[0], fArray2[1] - fArray[1]);
        D_FORE = (float)Math.hypot(fArray3[0] - fArray2[0], fArray3[1] - fArray2[1]);
        D_UPPER_ANGLE = (float)Math.atan2(fArray2[1] - fArray[1], fArray2[0] - fArray[0]);
        float f = (float)Math.atan2(fArray3[1] - fArray2[1], fArray3[0] - fArray2[0]);
        D_ELBOW_FLEX = D_UPPER_ANGLE - f;
        for (int i = 0; i < 4; ++i) {
            float[] fArray4 = WingAtlas.D_TIPS[i];
            WingGeometry.FINGER_LENGTH[i] = (float)Math.hypot(fArray4[0] - fArray3[0], fArray4[1] - fArray3[1]);
            WingGeometry.FINGER_ANGLE[i] = (float)Math.atan2(fArray4[1] - fArray3[1], fArray4[0] - fArray3[0]) - f;
        }
        CLAW_SHAPE = new WingAtlas.FeatherShape(0.38f, 0.2f, 0.2f, 0.0f, 1.0f, 0.0f, 0.0f, 2.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0, 0);
    }

    private record Outline(float[] primaries, float primaryWidth, float[] secondaries, float secondaryWidth, float[] tertials, float tertialWidth, WingAtlas.Sprite primary, WingAtlas.FeatherShape primaryShape, WingAtlas.Sprite secondary, WingAtlas.FeatherShape secondaryShape, WingAtlas.Sprite tertial, WingAtlas.FeatherShape tertialShape, WingAtlas.Sprite covert, WingAtlas.FeatherShape covertShape, WingAtlas.Sprite down, WingAtlas.FeatherShape downShape, float sheen, float fan, float camber, float glow) {
    }
}

