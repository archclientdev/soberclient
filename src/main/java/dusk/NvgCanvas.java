/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  org.joml.Matrix3x2fStack
 *  org.lwjgl.opengl.GL33C
 *  org.lwjgl.system.MemoryUtil
 */
package dusk;

import dev.sober.SoberClient;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;

final class NvgCanvas {
    private static final int RING = 3;
    static long vg;
    static boolean broken;
    static int sans;
    static int sansBold;
    static int mono;
    private static boolean cjk;
    private static final List<ByteBuffer> fontData;
    private static final GlState state;
    private static int serial;
    private final String label;
    private int fbo;
    private int color;
    private int depth;
    private int width;
    private int height;
    private final int[] pbo = new int[3];
    private final int[] pboW = new int[3];
    private final int[] pboH = new int[3];
    private int frame;
    private class_1011 image;
    private class_1043 texture;
    private class_2960 id;
    private int texW;
    private int texH;
    private boolean ready;

    NvgCanvas(String string) {
        this.label = string;
    }

    static boolean available() {
        if (vg != 0L) {
            return true;
        }
        if (broken) {
            return false;
        }
        state.save();
        try {
            GL33C.glActiveTexture((int)33984);
            GL33C.glBindSampler((int)0, (int)0);
            vg = NanoVGGL3.nvgCreate(3);
            if (vg == 0L) {
                throw new IllegalStateException("nvgCreate returned null");
            }
            sansBold = NvgCanvas.font("geist-semibold", "/assets/sober/font/geist-semibold.ttf");
            sans = NvgCanvas.font("geist-medium", "/assets/sober/font/geist-medium.ttf");
            mono = NvgCanvas.font("robotomono-medium", "/assets/sober/font/robotomono-medium.ttf");
            if (sansBold < 0 || sans < 0 || mono < 0) {
                throw new IllegalStateException("Spotify overlay fonts are missing");
            }
            int n = NvgCanvas.systemFont("segoeui", "segoeui.ttf", 0);
            if (n >= 0) {
                NvgCanvas.fallback(n);
            }
            boolean bl = true;
            return bl;
        }
        catch (Throwable throwable) {
            broken = true;
            if (vg != 0L) {
                try {
                    NanoVGGL3.nvgDelete(vg);
                }
                catch (Throwable throwable2) {
                    // empty catch block
                }
            }
            vg = 0L;
            SoberClient.LOG.warn("NanoVG could not start, the Spotify overlay uses the plain style", throwable);
            boolean bl = false;
            return bl;
        }
        finally {
            state.restore();
        }
    }

    static void needCjk(String string) {
        if (!cjk && string != null) {
            for (int i = 0; i < string.length(); ++i) {
                int n;
                int n2;
                char c = string.charAt(i);
                if (!(c >= '\u2e80' && c <= '\u9fff' || c >= '\uac00' && c <= '\ud7af' || c >= '\uf900' && c <= '\ufaff') && (c < '\uff00' || c > '\uffef')) continue;
                cjk = true;
                int n3 = NvgCanvas.systemFont("yahei", "msyh.ttc", 0);
                if (n3 >= 0) {
                    NvgCanvas.fallback(n3);
                }
                if ((n2 = NvgCanvas.systemFont("malgun", "malgun.ttf", 0)) >= 0) {
                    NvgCanvas.fallback(n2);
                }
                if ((n = NvgCanvas.systemFont("yugothic", "YuGothM.ttc", 0)) >= 0) {
                    NvgCanvas.fallback(n);
                }
                return;
            }
        }
    }

    private static void fallback(int n) {
        NanoVG.nvgAddFallbackFontId(vg, sans, n);
        NanoVG.nvgAddFallbackFontId(vg, sansBold, n);
        NanoVG.nvgAddFallbackFontId(vg, mono, n);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static int font(String string, String string2) {
        try (InputStream inputStream = NvgCanvas.class.getResourceAsStream(string2);){
            if (inputStream == null) {
                int n2 = -1;
                return n2;
            }
            byte[] byArray = inputStream.readAllBytes();
            ByteBuffer byteBuffer = MemoryUtil.memAlloc((int)byArray.length).put(byArray).flip();
            fontData.add(byteBuffer);
            int n = NanoVG.nvgCreateFontMem(vg, string, byteBuffer, false);
            return n;
        }
        catch (Exception exception) {
            return -1;
        }
    }

    private static int systemFont(String string, String string2, int n) {
        try {
            int n2;
            String string3 = System.getenv("WINDIR");
            Path path = Path.of(string3 == null ? "C:\\Windows" : string3, "Fonts", string2);
            if (!Files.isRegularFile(path, new LinkOption[0])) {
                return -1;
            }
            byte[] byArray = Files.readAllBytes(path);
            ByteBuffer byteBuffer = MemoryUtil.memAlloc((int)byArray.length).put(byArray).flip();
            int n3 = n2 = string2.endsWith(".ttc") ? NanoVG.nvgCreateFontMemAtIndex(vg, string, byteBuffer, false, n) : NanoVG.nvgCreateFontMem(vg, string, byteBuffer, false);
            if (n2 < 0) {
                MemoryUtil.memFree((Buffer)byteBuffer);
            } else {
                fontData.add(byteBuffer);
            }
            return n2;
        }
        catch (Throwable throwable) {
            return -1;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    boolean render(int n, int n2, float f, Painter painter) {
        boolean bl;
        block15: {
            if (n <= 0 || n2 <= 0 || !NvgCanvas.available()) {
                return false;
            }
            if (this.image == null || this.texW != n || this.texH != n2) {
                this.recreateTexture(n, n2);
            }
            bl = false;
            state.save();
            try {
                this.ensureTarget(n, n2);
                GL33C.glBindFramebuffer((int)36160, (int)this.fbo);
                GL33C.glViewport((int)0, (int)0, (int)n, (int)n2);
                GL33C.glDisable((int)3089);
                GL33C.glDisable((int)2929);
                GL33C.glDisable((int)3058);
                GL33C.glColorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
                GL33C.glStencilMask((int)255);
                GL33C.glClearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
                GL33C.glClearStencil((int)0);
                GL33C.glClear((int)17408);
                GL33C.glActiveTexture((int)33984);
                GL33C.glBindSampler((int)0, (int)0);
                GL33C.glBindBuffer((int)35052, (int)0);
                float f2 = (float)n / f;
                float f3 = (float)n2 / f;
                NanoVG.nvgBeginFrame(vg, f2, f3, f);
                try {
                    painter.paint(vg, f2, f3);
                }
                finally {
                    NanoVG.nvgEndFrame(vg);
                }
                int n3 = this.frame % 3;
                GL33C.glBindBuffer((int)35051, (int)this.pbo[n3]);
                GL33C.glPixelStorei((int)3333, (int)4);
                GL33C.glPixelStorei((int)3330, (int)0);
                GL33C.glPixelStorei((int)3332, (int)0);
                GL33C.glPixelStorei((int)3331, (int)0);
                GL33C.glReadBuffer((int)36064);
                GL33C.glReadPixels((int)0, (int)0, (int)n, (int)n2, (int)6408, (int)5121, (long)0L);
                this.pboW[n3] = n;
                this.pboH[n3] = n2;
                ++this.frame;
                int n4 = this.frame % 3;
                if (this.pboW[n4] != n || this.pboH[n4] != n2) break block15;
                GL33C.glBindBuffer((int)35051, (int)this.pbo[n4]);
                ByteBuffer byteBuffer = GL33C.glMapBufferRange((int)35051, (long)0L, (long)((long)n * (long)n2 * 4L), (int)1);
                if (byteBuffer == null) break block15;
                try {
                    this.copy(byteBuffer, n, n2);
                    bl = true;
                }
                finally {
                    GL33C.glUnmapBuffer((int)35051);
                }
            }
            catch (Throwable throwable) {
                broken = true;
                SoberClient.LOG.warn("NanoVG drawing failed, the Spotify overlay uses the plain style", throwable);
                boolean bl2 = false;
                return bl2;
            }
            finally {
                state.restore();
            }
        }
        if (bl) {
            this.texture.method_4524();
            this.ready = true;
        }
        return this.ready;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(class_332 class_3322, float f, float f2, float f3, float f4) {
        if (this.ready && this.id != null) {
            Matrix3x2fStack matrix3x2fStack = class_3322.method_51448();
            matrix3x2fStack.pushMatrix();
            try {
                matrix3x2fStack.translate(f, f2);
                matrix3x2fStack.scale(f3 / (float)this.texW, f4 / (float)this.texH);
                class_3322.method_25293(class_10799.field_56883, this.id, 0, 0, 0.0f, 0.0f, this.texW, this.texH, this.texW, this.texH, this.texW, this.texH, -1);
            }
            finally {
                matrix3x2fStack.popMatrix();
            }
        }
    }

    private void copy(ByteBuffer byteBuffer, int n, int n2) {
        for (int i = 0; i < n2; ++i) {
            int n3 = (n2 - 1 - i) * n * 4;
            for (int j = 0; j < n; ++j) {
                int n4 = n3 + j * 4;
                int n5 = byteBuffer.get(n4 + 3) & 0xFF;
                if (n5 == 0) {
                    this.image.method_61941(j, i, 0);
                    continue;
                }
                int n6 = byteBuffer.get(n4) & 0xFF;
                int n7 = byteBuffer.get(n4 + 1) & 0xFF;
                int n8 = byteBuffer.get(n4 + 2) & 0xFF;
                if (n5 < 255) {
                    n6 = Math.min(255, (n6 * 255 + n5 / 2) / n5);
                    n7 = Math.min(255, (n7 * 255 + n5 / 2) / n5);
                    n8 = Math.min(255, (n8 * 255 + n5 / 2) / n5);
                }
                this.image.method_61941(j, i, n5 << 24 | n6 << 16 | n7 << 8 | n8);
            }
        }
    }

    private void recreateTexture(int n, int n2) {
        class_310 class_3102 = class_310.method_1551();
        if (this.id != null) {
            class_3102.method_1531().method_4615(this.id);
        }
        this.image = new class_1011(n, n2, false);
        this.texture = new class_1043(() -> "sober " + this.label, this.image);
        this.id = class_2960.method_60655((String)"soberbeats", (String)("canvas/" + this.label + "_" + serial++));
        class_3102.method_1531().method_4616(this.id, (class_1044)this.texture);
        this.texW = n;
        this.texH = n2;
        this.ready = false;
        this.frame = 0;
        for (int i = 0; i < 3; ++i) {
            this.pboW[i] = 0;
            this.pboH[i] = 0;
        }
    }

    private void ensureTarget(int n, int n2) {
        int n3;
        if (this.fbo == 0) {
            this.fbo = GL33C.glGenFramebuffers();
            this.color = GL33C.glGenTextures();
            this.depth = GL33C.glGenRenderbuffers();
            for (n3 = 0; n3 < 3; ++n3) {
                this.pbo[n3] = GL33C.glGenBuffers();
            }
        }
        if (this.width != n || this.height != n2) {
            this.width = n;
            this.height = n2;
            GL33C.glBindTexture((int)3553, (int)this.color);
            GL33C.glTexImage2D((int)3553, (int)0, (int)32856, (int)n, (int)n2, (int)0, (int)6408, (int)5121, (ByteBuffer)null);
            GL33C.glTexParameteri((int)3553, (int)10241, (int)9728);
            GL33C.glTexParameteri((int)3553, (int)10240, (int)9728);
            GL33C.glBindTexture((int)3553, (int)0);
            GL33C.glBindRenderbuffer((int)36161, (int)this.depth);
            GL33C.glRenderbufferStorage((int)36161, (int)35056, (int)n, (int)n2);
            GL33C.glBindRenderbuffer((int)36161, (int)0);
            GL33C.glBindFramebuffer((int)36160, (int)this.fbo);
            GL33C.glFramebufferTexture2D((int)36160, (int)36064, (int)3553, (int)this.color, (int)0);
            GL33C.glFramebufferRenderbuffer((int)36160, (int)33306, (int)36161, (int)this.depth);
            n3 = GL33C.glCheckFramebufferStatus((int)36160);
            if (n3 != 36053) {
                throw new IllegalStateException("Spotify canvas framebuffer incomplete: " + n3);
            }
            for (int i = 0; i < 3; ++i) {
                GL33C.glBindBuffer((int)35051, (int)this.pbo[i]);
                GL33C.glBufferData((int)35051, (long)((long)n * (long)n2 * 4L), (int)35041);
                this.pboW[i] = 0;
                this.pboH[i] = 0;
            }
            GL33C.glBindBuffer((int)35051, (int)0);
        }
    }

    static {
        fontData = new ArrayList<ByteBuffer>();
        state = new GlState();
    }

    private static final class GlState {
        int drawFbo;
        int readFbo;
        final int[] viewport = new int[4];
        final int[] scissorBox = new int[4];
        int program;
        int vao;
        int arrayBuffer;
        int packBuffer;
        int unpackBuffer;
        int uniformBuffer;
        int ubo0;
        long ubo0Start;
        long ubo0Size;
        int activeTexture;
        int texture0;
        int sampler0;
        boolean blend;
        boolean cull;
        boolean depthTest;
        boolean stencilTest;
        boolean scissorTest;
        boolean logicOp;
        int blendSrcRgb;
        int blendDstRgb;
        int blendSrcAlpha;
        int blendDstAlpha;
        int blendEqRgb;
        int blendEqAlpha;
        final int[] colorMask = new int[4];
        boolean depthMask;
        int cullMode;
        int frontFace;
        int stencilWriteMask;
        int stencilFunc;
        int stencilRef;
        int stencilValueMask;
        int stencilFail;
        int stencilPassDepthFail;
        int stencilPassDepthPass;
        final float[] clearColor = new float[4];
        int clearStencil;
        int unpackAlignment;
        int unpackRowLength;
        int unpackSkipPixels;
        int unpackSkipRows;
        int packAlignment;
        int packRowLength;
        int packSkipPixels;
        int packSkipRows;

        private GlState() {
        }

        void save() {
            this.drawFbo = GL33C.glGetInteger((int)36006);
            this.readFbo = GL33C.glGetInteger((int)36010);
            GL33C.glGetIntegerv((int)2978, (int[])this.viewport);
            GL33C.glGetIntegerv((int)3088, (int[])this.scissorBox);
            this.program = GL33C.glGetInteger((int)35725);
            this.vao = GL33C.glGetInteger((int)34229);
            this.arrayBuffer = GL33C.glGetInteger((int)34964);
            this.packBuffer = GL33C.glGetInteger((int)35053);
            this.unpackBuffer = GL33C.glGetInteger((int)35055);
            this.uniformBuffer = GL33C.glGetInteger((int)35368);
            this.ubo0 = GL33C.glGetIntegeri((int)35368, (int)0);
            this.ubo0Start = GL33C.glGetInteger64i((int)35369, (int)0);
            this.ubo0Size = GL33C.glGetInteger64i((int)35370, (int)0);
            this.activeTexture = GL33C.glGetInteger((int)34016);
            GL33C.glActiveTexture((int)33984);
            this.texture0 = GL33C.glGetInteger((int)32873);
            this.sampler0 = GL33C.glGetInteger((int)35097);
            GL33C.glActiveTexture((int)this.activeTexture);
            this.blend = GL33C.glIsEnabled((int)3042);
            this.cull = GL33C.glIsEnabled((int)2884);
            this.depthTest = GL33C.glIsEnabled((int)2929);
            this.stencilTest = GL33C.glIsEnabled((int)2960);
            this.scissorTest = GL33C.glIsEnabled((int)3089);
            this.logicOp = GL33C.glIsEnabled((int)3058);
            this.blendSrcRgb = GL33C.glGetInteger((int)32969);
            this.blendDstRgb = GL33C.glGetInteger((int)32968);
            this.blendSrcAlpha = GL33C.glGetInteger((int)32971);
            this.blendDstAlpha = GL33C.glGetInteger((int)32970);
            this.blendEqRgb = GL33C.glGetInteger((int)32777);
            this.blendEqAlpha = GL33C.glGetInteger((int)34877);
            GL33C.glGetIntegerv((int)3107, (int[])this.colorMask);
            this.depthMask = GL33C.glGetInteger((int)2930) != 0;
            this.cullMode = GL33C.glGetInteger((int)2885);
            this.frontFace = GL33C.glGetInteger((int)2886);
            this.stencilWriteMask = GL33C.glGetInteger((int)2968);
            this.stencilFunc = GL33C.glGetInteger((int)2962);
            this.stencilRef = GL33C.glGetInteger((int)2967);
            this.stencilValueMask = GL33C.glGetInteger((int)2963);
            this.stencilFail = GL33C.glGetInteger((int)2964);
            this.stencilPassDepthFail = GL33C.glGetInteger((int)2965);
            this.stencilPassDepthPass = GL33C.glGetInteger((int)2966);
            GL33C.glGetFloatv((int)3106, (float[])this.clearColor);
            this.clearStencil = GL33C.glGetInteger((int)2961);
            this.unpackAlignment = GL33C.glGetInteger((int)3317);
            this.unpackRowLength = GL33C.glGetInteger((int)3314);
            this.unpackSkipPixels = GL33C.glGetInteger((int)3316);
            this.unpackSkipRows = GL33C.glGetInteger((int)3315);
            this.packAlignment = GL33C.glGetInteger((int)3333);
            this.packRowLength = GL33C.glGetInteger((int)3330);
            this.packSkipPixels = GL33C.glGetInteger((int)3332);
            this.packSkipRows = GL33C.glGetInteger((int)3331);
        }

        void restore() {
            GL33C.glBindFramebuffer((int)36009, (int)this.drawFbo);
            GL33C.glBindFramebuffer((int)36008, (int)this.readFbo);
            GL33C.glViewport((int)this.viewport[0], (int)this.viewport[1], (int)this.viewport[2], (int)this.viewport[3]);
            GL33C.glScissor((int)this.scissorBox[0], (int)this.scissorBox[1], (int)this.scissorBox[2], (int)this.scissorBox[3]);
            GL33C.glUseProgram((int)this.program);
            GL33C.glBindVertexArray((int)this.vao);
            GL33C.glBindBuffer((int)34962, (int)this.arrayBuffer);
            GL33C.glBindBuffer((int)35051, (int)this.packBuffer);
            GL33C.glBindBuffer((int)35052, (int)this.unpackBuffer);
            if (this.ubo0 != 0 && this.ubo0Size > 0L) {
                GL33C.glBindBufferRange((int)35345, (int)0, (int)this.ubo0, (long)this.ubo0Start, (long)this.ubo0Size);
            } else {
                GL33C.glBindBufferBase((int)35345, (int)0, (int)this.ubo0);
            }
            GL33C.glBindBuffer((int)35345, (int)this.uniformBuffer);
            GL33C.glActiveTexture((int)33984);
            GL33C.glBindTexture((int)3553, (int)this.texture0);
            GL33C.glBindSampler((int)0, (int)this.sampler0);
            GL33C.glActiveTexture((int)this.activeTexture);
            GlState.toggle(3042, this.blend);
            GlState.toggle(2884, this.cull);
            GlState.toggle(2929, this.depthTest);
            GlState.toggle(2960, this.stencilTest);
            GlState.toggle(3089, this.scissorTest);
            GlState.toggle(3058, this.logicOp);
            GL33C.glBlendFuncSeparate((int)this.blendSrcRgb, (int)this.blendDstRgb, (int)this.blendSrcAlpha, (int)this.blendDstAlpha);
            GL33C.glBlendEquationSeparate((int)this.blendEqRgb, (int)this.blendEqAlpha);
            GL33C.glColorMask((this.colorMask[0] != 0 ? 1 : 0) != 0, (this.colorMask[1] != 0 ? 1 : 0) != 0, (this.colorMask[2] != 0 ? 1 : 0) != 0, (this.colorMask[3] != 0 ? 1 : 0) != 0);
            GL33C.glDepthMask((boolean)this.depthMask);
            GL33C.glCullFace((int)this.cullMode);
            GL33C.glFrontFace((int)this.frontFace);
            GL33C.glStencilMask((int)this.stencilWriteMask);
            GL33C.glStencilFunc((int)this.stencilFunc, (int)this.stencilRef, (int)this.stencilValueMask);
            GL33C.glStencilOp((int)this.stencilFail, (int)this.stencilPassDepthFail, (int)this.stencilPassDepthPass);
            GL33C.glClearColor((float)this.clearColor[0], (float)this.clearColor[1], (float)this.clearColor[2], (float)this.clearColor[3]);
            GL33C.glClearStencil((int)this.clearStencil);
            GL33C.glPixelStorei((int)3317, (int)this.unpackAlignment);
            GL33C.glPixelStorei((int)3314, (int)this.unpackRowLength);
            GL33C.glPixelStorei((int)3316, (int)this.unpackSkipPixels);
            GL33C.glPixelStorei((int)3315, (int)this.unpackSkipRows);
            GL33C.glPixelStorei((int)3333, (int)this.packAlignment);
            GL33C.glPixelStorei((int)3330, (int)this.packRowLength);
            GL33C.glPixelStorei((int)3332, (int)this.packSkipPixels);
            GL33C.glPixelStorei((int)3331, (int)this.packSkipRows);
        }

        private static void toggle(int n, boolean bl) {
            if (bl) {
                GL33C.glEnable((int)n);
            } else {
                GL33C.glDisable((int)n);
            }
        }
    }

    static interface Painter {
        public void paint(long var1, float var3, float var4);
    }
}

