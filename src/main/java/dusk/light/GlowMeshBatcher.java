/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_12247$class_12337
 *  net.minecraft.class_1921
 *  net.minecraft.class_287
 *  net.minecraft.class_290
 *  net.minecraft.class_4588
 *  net.minecraft.class_9799
 *  net.minecraft.class_9801
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.jspecify.annotations.Nullable
 */
package dusk.light;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.light.Pipelines;
import dusk.lighthooks.M1677;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.class_12247;
import net.minecraft.class_1921;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_4588;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;

final class GlowMeshBatcher {
    private final String name;
    private final class_9799 bytes = new class_9799(65536);
    private final List<Run> runs = new ArrayList<Run>();
    private @Nullable class_287 builder;
    private int builderSlot;
    private @Nullable class_1921 builderType;
    private int vertices;
    private GpuBuffer vertexBuffer;

    GlowMeshBatcher(String string) {
        this.name = string;
    }

    class_4588 consumer(int n, class_1921 class_19212) {
        if (this.builder != null && this.builderSlot == n && this.builderType == class_19212) {
            return this.builder;
        }
        this.endRun();
        this.builder = new class_287(this.bytes, VertexFormat.class_5596.field_27382, class_290.field_1585);
        this.builderSlot = n;
        this.builderType = class_19212;
        return this.builder;
    }

    boolean isEmpty() {
        this.endRun();
        return this.runs.isEmpty();
    }

    boolean has(int n) {
        this.endRun();
        for (Run run : this.runs) {
            if (run.slot != n) continue;
            return true;
        }
        return false;
    }

    private void endRun() {
        class_287 class_2872 = this.builder;
        if (class_2872 == null) {
            return;
        }
        this.builder = null;
        class_9801 class_98012 = class_2872.method_60794();
        if (class_98012 != null && this.builderType != null) {
            int n = class_98012.method_60822().comp_750();
            this.runs.add(new Run(this.builderSlot, this.builderType, this.vertices, n, class_98012));
            this.vertices += n;
        } else if (class_98012 != null) {
            class_98012.close();
        }
        this.builderType = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(GpuTextureView gpuTextureView, GpuTextureView gpuTextureView2, boolean bl) {
        this.endRun();
        try {
            Run run2;
            if (this.runs.isEmpty()) {
                if (bl) {
                    RenderSystem.getDevice().createCommandEncoder().clearColorTexture(gpuTextureView.texture(), 0);
                }
                return;
            }
            GpuDevice gpuDevice = RenderSystem.getDevice();
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            int n = class_290.field_1585.getVertexSize();
            this.ensureBuffer(gpuDevice, (long)this.vertices * (long)n);
            int n2 = 0;
            for (Run run2 : this.runs) {
                commandEncoder.writeToBuffer(this.vertexBuffer.slice((long)run2.firstVertex * (long)n, (long)run2.vertexCount * (long)n), run2.mesh.method_60818());
                n2 = Math.max(n2, run2.vertexCount / 4);
            }
            RenderSystem.class_5590 class_55902 = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)VertexFormat.class_5596.field_27382);
            run2 = class_55902.method_68274(n2 * 6);
            Matrix4f matrix4f = new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix());
            GpuBufferSlice[] gpuBufferSliceArray = new GpuBufferSlice[128];
            class_12247.class_12337[] class_12337Array = new class_12247.class_12337[this.runs.size()];
            for (int i = 0; i < this.runs.size(); ++i) {
                Run run3 = this.runs.get(i);
                if (gpuBufferSliceArray[run3.slot] == null) {
                    gpuBufferSliceArray[run3.slot] = RenderSystem.getDynamicUniforms().method_71106((Matrix4fc)matrix4f, (Vector4fc)new Vector4f((float)run3.slot / 255.0f, 0.0f, 0.0f, 1.0f), (Vector3fc)new Vector3f(), (Matrix4fc)new Matrix4f());
                }
                class_12337Array[i] = (class_12247.class_12337)((M1677)run3.outline).soberGlow$setup().method_75926().get("Sampler0");
            }
            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober Item Glow mask (" + this.name + ")", gpuTextureView, bl ? OptionalInt.of(0) : OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
                renderPass.setPipeline(Pipelines.RADIANCE_MASK);
                RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
                renderPass.setVertexBuffer(0, this.vertexBuffer);
                renderPass.setIndexBuffer((GpuBuffer)run2, class_55902.method_31924());
                for (int i = 0; i < this.runs.size(); ++i) {
                    Run run4 = this.runs.get(i);
                    class_12247.class_12337 class_123372 = class_12337Array[i];
                    if (class_123372 == null) continue;
                    renderPass.setUniform("DynamicTransforms", gpuBufferSliceArray[run4.slot]);
                    renderPass.bindTexture("Sampler0", class_123372.comp_5226(), class_123372.comp_5227());
                    renderPass.drawIndexed(run4.firstVertex, 0, run4.vertexCount / 4 * 6, 1);
                }
            }
        }
        finally {
            this.reset();
        }
    }

    void reset() {
        this.endRun();
        for (Run run : this.runs) {
            run.mesh.close();
        }
        this.runs.clear();
        this.vertices = 0;
    }

    private void ensureBuffer(GpuDevice gpuDevice, long l) {
        long l2;
        if (this.vertexBuffer != null && this.vertexBuffer.size() >= l) {
            return;
        }
        for (l2 = 65536L; l2 < l; l2 <<= 1) {
        }
        if (this.vertexBuffer != null) {
            this.vertexBuffer.close();
        }
        this.vertexBuffer = gpuDevice.createBuffer(() -> "Sober Item Glow mask vertices (" + this.name + ")", 40, l2);
    }

    private record Run(int slot, class_1921 outline, int firstVertex, int vertexCount, class_9801 mesh) {
    }
}

