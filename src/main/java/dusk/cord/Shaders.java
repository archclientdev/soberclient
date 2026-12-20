/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_10789
 *  net.minecraft.class_2561
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_5636
 *  net.minecraft.class_6367
 */
package dusk.cord;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.sober.SoberClient;
import dev.sober.module.Category;
import dev.sober.module.Module;
import dev.sober.setting.EnumSetting;
import dev.sober.setting.Setting;
import dusk.cord.ClearView;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.OptionalInt;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_10789;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5636;
import net.minecraft.class_6367;

public final class Shaders
extends Module
implements ClientModInitializer {
    private final Setting<Look> look;
    private final Path state = FabricLoader.getInstance().getConfigDir().resolve("sober-lumen.properties");
    private final RenderPipeline[] variants = new RenderPipeline[6];
    private class_6367 copy;
    private boolean ready;

    public Shaders() {
        super("Shaders", "Lumen lighting, contact shadows and block detail.", Category.VISUALS);
        this.look = this.add(new EnumSetting<Look>("Look", "Natural daylight, warm Amber or cool Alpine", Look.Natural));
        this.look.onChanged(value -> this.save());
    }

    public void onInitializeClient() {
        SoberClient.MODULES.add(this);
        if (Files.isRegularFile(this.state, new LinkOption[0])) {
            try (InputStream in = Files.newInputStream(this.state, new OpenOption[0]);){
                Properties p = new Properties();
                p.load(in);
                this.look.set(Look.valueOf(p.getProperty("look", "Natural")));
                this.setEnabledSilently(Boolean.parseBoolean(p.getProperty("nativeEnabled", "false")));
            }
            catch (Exception e) {
                System.err.println("Lumen settings: " + String.valueOf(e));
            }
        }
        this.ready = true;
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> this.release());
        WorldRenderEvents.END_MAIN.register(context -> {
            if (!this.isActive()) {
                return;
            }
            class_310 mc = class_310.method_1551();
            try {
                this.render(mc);
            }
            catch (RuntimeException e) {
                this.setEnabled(false);
                e.printStackTrace();
                mc.field_1705.method_1758((class_2561)class_2561.method_43470((String)"Lumen disabled after a render error. Check the log."), false);
            }
        });
    }

    @Override
    public void onEnable() {
        this.save();
    }

    @Override
    public void onDisable() {
        this.release();
        this.save();
    }

    private void release() {
        if (this.copy != null) {
            this.copy.method_1238();
            this.copy = null;
        }
    }

    private void save() {
        if (!this.ready) {
            return;
        }
        Properties p = new Properties();
        p.setProperty("look", this.look.get().name());
        p.setProperty("nativeEnabled", Boolean.toString(this.isActive()));
        try (OutputStream out = Files.newOutputStream(this.state, new OpenOption[0]);){
            p.store(out, "Sober Lumen");
        }
        catch (IOException e) {
            System.err.println("Lumen settings: " + String.valueOf(e));
        }
    }

    private RenderPipeline pipeline(boolean underwater) {
        int index = this.look.get().ordinal() + (underwater ? 3 : 0);
        if (this.variants[index] == null) {
            this.variants[index] = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"sobercord", (String)("lumen_" + index))).withVertexShader("core/screenquad").withFragmentShader(class_2960.method_60655((String)"sobercord", (String)"core/lumen")).withShaderDefine("LOOK", index % 3).withShaderDefine("SUBMERGED", underwater ? 1 : 0).withUniform("Projection", class_10789.field_60031).withSampler("Scene").withSampler("Depth").withDepthWrite(false).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withCull(false).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
        }
        return this.variants[index];
    }

    private void render(class_310 mc) {
        RenderPipeline pipe;
        class_276 target = mc.method_1522();
        if (target.field_1482 <= 0 || target.field_1481 <= 0 || target.method_71640() == null) {
            return;
        }
        GpuDevice device = RenderSystem.getDevice();
        if (!device.precompilePipeline(pipe = this.pipeline(!ClearView.on() && mc.field_1773.method_19418().method_19334() == class_5636.field_27886)).isValid()) {
            throw new IllegalStateException("Lumen compile failed");
        }
        if (this.copy == null) {
            this.copy = new class_6367("Lumen scene", target.field_1482, target.field_1481, false);
        } else if (this.copy.field_1482 != target.field_1482 || this.copy.field_1481 != target.field_1481) {
            this.copy.method_1234(target.field_1482, target.field_1481);
        }
        CommandEncoder encoder = device.createCommandEncoder();
        encoder.copyTextureToTexture(target.method_30277(), this.copy.method_30277(), 0, 0, 0, 0, 0, target.field_1482, target.field_1481);
        try (RenderPass pass = encoder.createRenderPass(() -> "Lumen", target.method_71639(), OptionalInt.empty());){
            pass.setPipeline(pipe);
            RenderSystem.bindDefaultUniforms((RenderPass)pass);
            pass.bindTexture("Scene", this.copy.method_71639(), RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
            pass.bindTexture("Depth", target.method_71640(), RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
            pass.draw(0, 3);
        }
    }

    public static enum Look {
        Natural,
        Amber,
        Alpine;

    }
}

