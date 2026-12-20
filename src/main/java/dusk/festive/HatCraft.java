/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 */
package dusk.festive;

import dusk.festive.HatDesign;
import dusk.festive.HatMotion;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

final class HatCraft {
    private static final int WHITE = -1;
    private static final int SANTA_RED = -2939345;
    private static final int ELF_GREEN = -13657531;
    private static final int ELF_RED = -2604225;
    private static final int GOLD = -736189;
    private static final int ICE = -1640705;
    private static final int FROST_FELT = -1806;
    private static final int ANTLER = -3695509;
    private static final int BAND = -6411467;
    private static final int NOSE = -1890771;
    private static final int NOSE_GLOW = -4709604;
    private static final int STRIPE = -724502;
    private static final float[] SANTA_LENGTHS = new float[]{1.9f, 1.85f, 1.75f, 1.65f, 1.55f, 1.45f};
    private static final float[] SANTA_WIDTHS = new float[]{4.0f, 3.45f, 2.85f, 2.25f, 1.7f, 1.2f};
    private static final float[] SANTA_SHARE = new float[]{0.02f, 0.07f, 0.13f, 0.2f, 0.26f, 0.32f};
    private static final float[] ELF_LENGTHS = new float[]{2.0f, 2.0f, 1.95f, 1.9f, 1.8f, 1.7f, 1.6f};
    private static final float[] ELF_WIDTHS = new float[]{3.9f, 3.3f, 2.7f, 2.15f, 1.6f, 1.1f, 0.7f};
    private static final float[] ELF_SHARE = new float[]{0.02f, 0.06f, 0.1f, 0.15f, 0.2f, 0.22f, 0.25f};
    private static final Matrix4f BASE = new Matrix4f();
    private static final Matrix4f T = new Matrix4f();
    private static final Matrix4f A = new Matrix4f();
    private static final Vector3f P = new Vector3f();
    private static final Vector3f N = new Vector3f();
    private static final float[][] CORNER = new float[4][3];

    private HatCraft() {
    }

    static void build(Mesh mesh, HatDesign hatDesign, float[] fArray, HatMotion hatMotion, int n) {
        float f = (fArray[0] + fArray[3]) / 2.0f;
        float f2 = (fArray[2] + fArray[5]) / 2.0f;
        float f3 = (fArray[3] - fArray[0]) / 2.0f;
        float f4 = (fArray[5] - fArray[2]) / 2.0f;
        float f5 = Math.max(0.8f, Math.min(1.45f, Math.min(f3, f4) / 4.5f));
        float f6 = f3 / f5;
        float f7 = f4 / f5;
        BASE.identity().translate(f, fArray[1], f2).scale(f5);
        int n2 = 0xFF000000 | n & 0xFFFFFF;
        switch (hatDesign) {
            case SANTA: {
                HatCraft.brim(mesh, f6, f7, -1, f5);
                HatCraft.cone(mesh, hatMotion, SANTA_LENGTHS, SANTA_WIDTHS, SANTA_SHARE, -2939345, f5);
                HatCraft.tip(mesh, 1.35f, -1, 0, f5);
                break;
            }
            case FROST: {
                HatCraft.brim(mesh, f6, f7, n2, f5);
                HatCraft.cone(mesh, hatMotion, SANTA_LENGTHS, SANTA_WIDTHS, SANTA_SHARE, -1806, f5);
                HatCraft.tip(mesh, 1.3f, -1640705, HatCraft.glow(n2), f5);
                break;
            }
            case ELF: {
                HatCraft.brim(mesh, f6, f7, -2604225, f5);
                HatCraft.cone(mesh, hatMotion, ELF_LENGTHS, ELF_WIDTHS, ELF_SHARE, -13657531, f5);
                HatCraft.tip(mesh, 0.85f, -736189, 0, f5);
                break;
            }
            case REINDEER: {
                HatCraft.reindeer(mesh, hatMotion, fArray, f6, f5);
                break;
            }
            case BEANIE: {
                HatCraft.beanie(mesh, hatMotion, f6, f7, n2, f5);
            }
        }
    }

    private static void brim(Mesh mesh, float f, float f2, int n, float f3) {
        HatCraft.box(mesh, BASE, -f - 0.45f, -1.5f, -f2 - 0.45f, f + 0.45f, 1.0f, f2 + 0.45f, n, 0, 0, f3);
    }

    private static void cone(Mesh mesh, HatMotion hatMotion, float[] fArray, float[] fArray2, float[] fArray3, int n, float f) {
        T.set((Matrix4fc)BASE).translate(0.0f, -1.5f, 0.0f);
        for (int i = 0; i < fArray.length; ++i) {
            T.rotateX(-hatMotion.leanZ * fArray3[i]).rotateZ(hatMotion.leanX * fArray3[i]);
            float f2 = fArray2[i];
            float f3 = fArray[i];
            HatCraft.box(mesh, T, -f2, -f3, -f2, f2, 0.35f, f2, n, 0, i + 1, f);
            T.translate(0.0f, -f3, 0.0f);
        }
    }

    private static void tip(Mesh mesh, float f, int n, int n2, float f2) {
        HatCraft.box(mesh, T, -f, -f * 1.3f, -f, f, f * 0.7f, f, n, n2, 11, f2);
    }

    private static void reindeer(Mesh mesh, HatMotion hatMotion, float[] fArray, float f, float f2) {
        HatCraft.box(mesh, BASE, -f - 0.6f, -0.6f, -0.7f, f + 0.6f, 0.0f, 0.7f, -6411467, 0, 0, f2);
        HatCraft.box(mesh, BASE, f, 0.0f, -0.7f, f + 0.6f, 3.2f, 0.7f, -6411467, 0, 1, f2);
        HatCraft.box(mesh, BASE, -f - 0.6f, 0.0f, -0.7f, -f, 3.2f, 0.7f, -6411467, 0, 2, f2);
        float f3 = (float)Math.sin(hatMotion.time * 1.7f) * 0.03f;
        for (int i = -1; i <= 1; i += 2) {
            A.set((Matrix4fc)BASE).translate((float)i * 2.3f, -0.6f, 0.0f).rotateX(-hatMotion.leanZ * 0.6f - 0.12f + f3).rotateZ((float)i * (0.3f + hatMotion.leanX * 0.5f));
            float[] fArray2 = new float[]{2.4f, 2.15f, 1.9f};
            float[] fArray3 = new float[]{0.7f, 0.6f, 0.52f};
            for (int j = 0; j < 3; ++j) {
                HatCraft.box(mesh, A, -fArray3[j], -fArray2[j], -fArray3[j], fArray3[j], 0.3f, fArray3[j], -3695509, 0, 3 + j, f2);
                if (j == 0 || j == 1) {
                    T.set((Matrix4fc)A).translate(0.0f, -fArray2[j] * 0.8f, 0.0f);
                    if (j == 0) {
                        T.rotateX(1.0f).rotateZ((float)i * 0.35f);
                    } else {
                        T.rotateZ((float)(-i) * 0.75f);
                    }
                    float f4 = j == 0 ? 2.1f : 1.75f;
                    float f5 = j == 0 ? 0.5f : 0.44f;
                    HatCraft.box(mesh, T, -f5, -f4, -f5, f5, 0.2f, f5, -3695509, 0, 7 + j, f2);
                }
                A.translate(0.0f, -fArray2[j], 0.0f).rotateZ((float)i * 0.22f);
            }
        }
        T.identity().translate((fArray[0] + fArray[3]) / 2.0f, -2.6f, fArray[2]).scale(f2);
        HatCraft.box(mesh, T, -0.75f, -0.75f, -1.2f, 0.75f, 0.75f, 0.05f, -1890771, -4709604, 9, f2);
    }

    private static void beanie(Mesh mesh, HatMotion hatMotion, float f, float f2, int n, float f3) {
        int n2 = HatCraft.darker(n, 0.82f);
        HatCraft.box(mesh, BASE, -f - 0.3f, -2.2f, -f2 - 0.3f, f + 0.3f, -1.2f, f2 + 0.3f, n, 0, 0, f3);
        HatCraft.box(mesh, BASE, -f - 0.3f, -1.2f, -f2 - 0.3f, f + 0.3f, -0.45f, f2 + 0.3f, -724502, 0, 1, f3);
        HatCraft.box(mesh, BASE, -f - 0.3f, -0.45f, -f2 - 0.3f, f + 0.3f, 0.25f, f2 + 0.3f, n, 0, 2, f3);
        HatCraft.box(mesh, BASE, -f - 0.62f, 0.25f, -f2 - 0.62f, f + 0.62f, 1.9f, f2 + 0.62f, n2, 0, 3, f3);
        HatCraft.box(mesh, BASE, -f + 0.8f, -2.85f, -f2 + 0.8f, f - 0.8f, -2.2f, f2 - 0.8f, n, 0, 4, f3);
        T.set((Matrix4fc)BASE).translate(0.0f, -2.85f, 0.0f).rotateX(-hatMotion.leanZ * 0.9f).rotateZ(hatMotion.leanX * 0.9f);
        float f4 = 1.55f;
        float f5 = hatMotion.bob;
        HatCraft.box(mesh, T, -f4, -2.0f * f4 + 0.2f + f5, -f4, f4, 0.2f + f5, f4, -724502, 0, 5, f3);
    }

    private static int glow(int n) {
        int n2 = n >> 16 & 0xFF;
        int n3 = n >> 8 & 0xFF;
        int n4 = n & 0xFF;
        n2 = (int)((float)n2 + (float)(255 - n2) * 0.25f);
        n3 = (int)((float)n3 + (float)(255 - n3) * 0.25f);
        n4 = (int)((float)n4 + (float)(255 - n4) * 0.25f);
        return 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    private static int darker(int n, float f) {
        int n2 = (int)((float)(n >> 16 & 0xFF) * f);
        int n3 = (int)((float)(n >> 8 & 0xFF) * f);
        int n4 = (int)((float)(n & 0xFF) * f);
        return n & 0xFF000000 | n2 << 16 | n3 << 8 | n4;
    }

    private static void box(Mesh mesh, Matrix4f matrix4f, float f, float f2, float f3, float f4, float f5, float f6, int n, int n2, int n3, float f7) {
        HatCraft.face(mesh, matrix4f, n, n2, n3, f7, -1.0f, 0.0f, 0.0f, f, f2, f3, f, f5, f3, f, f5, f6, f, f2, f6);
        HatCraft.face(mesh, matrix4f, n, n2, n3 + 1, f7, 1.0f, 0.0f, 0.0f, f4, f2, f6, f4, f5, f6, f4, f5, f3, f4, f2, f3);
        HatCraft.face(mesh, matrix4f, n, n2, n3 + 2, f7, 0.0f, -1.0f, 0.0f, f, f2, f6, f4, f2, f6, f4, f2, f3, f, f2, f3);
        HatCraft.face(mesh, matrix4f, n, n2, n3 + 3, f7, 0.0f, 1.0f, 0.0f, f, f5, f3, f4, f5, f3, f4, f5, f6, f, f5, f6);
        HatCraft.face(mesh, matrix4f, n, n2, n3 + 4, f7, 0.0f, 0.0f, -1.0f, f4, f2, f3, f4, f5, f3, f, f5, f3, f, f2, f3);
        HatCraft.face(mesh, matrix4f, n, n2, n3 + 5, f7, 0.0f, 0.0f, 1.0f, f, f2, f6, f, f5, f6, f4, f5, f6, f4, f2, f6);
    }

    private static void face(Mesh mesh, Matrix4f matrix4f, int n, int n2, int n3, float f, float f2, float f3, float f4, float ... fArray) {
        for (int i = 0; i < 4; ++i) {
            HatCraft.CORNER[i][0] = fArray[i * 3];
            HatCraft.CORNER[i][1] = fArray[i * 3 + 1];
            HatCraft.CORNER[i][2] = fArray[i * 3 + 2];
        }
        float f5 = HatCraft.distance(CORNER[0], CORNER[1]) * f / 16.0f;
        float f6 = HatCraft.distance(CORNER[1], CORNER[2]) * f / 16.0f;
        float f7 = (float)(n3 * 5 % 7) / 16.0f;
        float f8 = (float)(n3 * 3 % 7) / 16.0f;
        f6 = Math.min(f6, 1.0f - f7);
        f5 = Math.min(f5, 1.0f - f8);
        float[][] fArrayArray = new float[][]{{f7, f8}, {f7, f8 + f5}, {f7 + f6, f8 + f5}, {f7 + f6, f8}};
        matrix4f.transformDirection(N.set(f2, f3, f4)).normalize();
        for (int i = 0; i < 4; ++i) {
            matrix4f.transformPosition(P.set(CORNER[i][0], CORNER[i][1], CORNER[i][2]));
            mesh.vertex(P, N, fArrayArray[i][0], fArrayArray[i][1], n, n2);
            if (n2 >>> 24 <= 2) continue;
            mesh.glows = true;
        }
    }

    private static float distance(float[] fArray, float[] fArray2) {
        float f = fArray[0] - fArray2[0];
        float f2 = fArray[1] - fArray2[1];
        float f3 = fArray[2] - fArray2[2];
        return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
    }

    static final class Mesh {
        private static final int MAX = 1920;
        final float[] position = new float[5760];
        final float[] normal = new float[5760];
        final float[] uv = new float[3840];
        final int[] colour = new int[1920];
        final int[] glow = new int[1920];
        int vertices;
        boolean glows;

        Mesh() {
        }

        void clear() {
            this.vertices = 0;
            this.glows = false;
        }

        void emit(class_4587.class_4665 class_46652, class_4588 class_45882, int n, int n2) {
            for (int i = 0; i < this.vertices; ++i) {
                class_45882.method_56824(class_46652, this.position[i * 3] / 16.0f, this.position[i * 3 + 1] / 16.0f, this.position[i * 3 + 2] / 16.0f).method_39415(this.colour[i]).method_22913(this.uv[i * 2], this.uv[i * 2 + 1]).method_22922(n2).method_60803(n).method_60831(class_46652, this.normal[i * 3], this.normal[i * 3 + 1], this.normal[i * 3 + 2]);
            }
        }

        void emitGlow(class_4587.class_4665 class_46652, class_4588 class_45882, int n) {
            for (int i = 0; i < this.vertices; i += 4) {
                if (this.glow[i] >>> 24 <= 2) continue;
                for (int j = i; j < i + 4; ++j) {
                    class_45882.method_56824(class_46652, this.position[j * 3] / 16.0f, this.position[j * 3 + 1] / 16.0f, this.position[j * 3 + 2] / 16.0f).method_39415(this.glow[j]).method_22913(this.uv[j * 2], this.uv[j * 2 + 1]).method_22922(0).method_60803(n).method_60831(class_46652, this.normal[j * 3], this.normal[j * 3 + 1], this.normal[j * 3 + 2]);
                }
            }
        }

        private void vertex(Vector3f vector3f, Vector3f vector3f2, float f, float f2, int n, int n2) {
            if (this.vertices >= 1920) {
                return;
            }
            int n3 = this.vertices++;
            this.position[n3 * 3] = vector3f.x;
            this.position[n3 * 3 + 1] = vector3f.y;
            this.position[n3 * 3 + 2] = vector3f.z;
            this.normal[n3 * 3] = vector3f2.x;
            this.normal[n3 * 3 + 1] = vector3f2.y;
            this.normal[n3 * 3 + 2] = vector3f2.z;
            this.uv[n3 * 2] = f;
            this.uv[n3 * 2 + 1] = f2;
            this.colour[n3] = n;
            this.glow[n3] = n2;
        }
    }
}

