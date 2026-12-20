/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_12206
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_276
 *  net.minecraft.class_2902$class_2903
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3610
 *  net.minecraft.class_4184
 *  net.minecraft.class_5636
 *  net.minecraft.class_638
 *  net.minecraft.class_9909
 *  net.minecraft.class_9916
 *  net.minecraft.class_9925
 *  net.minecraft.class_9960
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryUtil
 */
package dusk.air;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import dusk.Atmosphere;
import dusk.air.Format;
import dusk.air.Powder;
import dusk.air.WeatherPipelines;
import dusk.air.WeatherSounds;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.OptionalInt;
import java.util.Random;
import net.minecraft.class_12206;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_2902;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3610;
import net.minecraft.class_4184;
import net.minecraft.class_5636;
import net.minecraft.class_638;
import net.minecraft.class_9909;
import net.minecraft.class_9916;
import net.minecraft.class_9925;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryUtil;

public final class WeatherParticles {
    private static final int CAPACITY = 2600;
    private static final int IMPACTS = 400;
    private static final int MAX_QUADS = 6200;
    private static final int RAIN = 0;
    private static final int SNOW = 1;
    private static final int FIRE = 2;
    private static final int RING = 3;
    private static final int SNOW_REST = 4;
    private static final int SPARK = 5;
    private static final int BOLT = 6;
    private static final int VERTEX;
    private static final int QUAD;
    private static final float TAU = (float)Math.PI * 2;
    private static final Random RANDOM;
    private static final Particle[] PARTICLES;
    private static final Impact[] IMPACT_POOL;
    private static final TerrainCache TERRAIN;
    private static final float[] WEIGHTS;
    private static final float[] GEOMETRY;
    private static final int[] COLORS;
    private static final long[] ORDER;
    private static final long[] SORTED;
    private static final int[] BUCKETS;
    private static final float[] LIGHTNING;
    private static class_638 lastLevel;
    private static long lastNanos;
    private static float time;
    private static float fade;
    private static float air;
    private static float size;
    private static float range;
    private static float wind;
    private static float intensity;
    private static float lit;
    private static float boltAge;
    private static float strikeAfter;
    private static float flash;
    private static double camX;
    private static double camY;
    private static double camZ;
    private static double boltX;
    private static double boltY;
    private static double boltZ;
    private static float forwardX;
    private static float forwardY;
    private static float forwardZ;
    private static int count;
    private static int impactCursor;
    private static int quads;
    private static int boltSegments;
    private static int flashCount;
    private static boolean initialized;
    private static boolean devStrike;
    private static ByteBuffer vertices;
    private static ByteBuffer staging;
    private static GpuBuffer vertexBuffer;
    private static GpuBuffer uniforms;
    private static String lastError;
    private static final Matrix4f levelView;
    private static boolean afterLevel;
    private static int waiting;
    private static GpuBufferSlice waitingFog;
    private static GpuBuffer projection;
    private static ByteBuffer projectionStaging;
    private static final Matrix4f levelProjection;

    private WeatherParticles() {
    }

    public static void capture(Matrix4fc matrix4fc, Matrix4fc matrix4fc2) {
        if (false) {
            return;
        }
        levelView.set(matrix4fc);
        levelProjection.set(matrix4fc2);
        afterLevel = false;
        waiting = 0;
        if (!afterLevel || Atmosphere.WEATHER.enabled()) {
            // empty if block
        }
    }

    public static void renderAfterLevel() {
        int n = waiting;
        waiting = 0;
        if (n == 0 || waitingFog == null || false) {
            return;
        }
        class_276 class_2762 = class_310.method_1551().method_1522();
        RenderSystem.setShaderFog((GpuBufferSlice)waitingFog);
        WeatherParticles.draw(class_2762, class_2762, n, null);
    }

    public static float flash() {
        return flash;
    }

    public static int precipitationCount() {
        int n = 0;
        for (int i = 0; i < count; ++i) {
            if (!WeatherParticles.PARTICLES[i].alive) continue;
            ++n;
        }
        return n;
    }

    public static int impactCount() {
        int n = 0;
        for (Impact impact : IMPACT_POOL) {
            if (!(impact.life > 0.0f)) continue;
            ++n;
        }
        return n;
    }

    public static int flashCount() {
        return flashCount;
    }

    public static String lastError() {
        return lastError;
    }

    public static void devFlash() {
        if (Boolean.getBoolean("soberair.dev")) {
            strikeAfter = 0.0f;
            devStrike = true;
        }
    }

    public static void addPass(class_9909 class_99092, class_9960 class_99602, GpuBufferSlice gpuBufferSlice) {
        int n;
        if (false) {
            return;
        }
        class_310 class_3102 = class_310.method_1551();
        class_638 class_6382 = class_3102.field_1687;
        long l = System.nanoTime();
        float f = lastNanos == 0L ? 0.0f : Math.min(0.075f, (float)(l - lastNanos) / 1.0E9f);
        lastNanos = l;
        if (class_6382 != lastLevel) {
            WeatherParticles.reset();
            lastLevel = class_6382;
        }
        if (class_6382 == null) {
            return;
        }
        if (class_3102.method_1493()) {
            f = 0.0f;
        }
        Atmosphere atmosphere = Atmosphere.WEATHER;
        class_4184 class_41842 = class_3102.field_1773.method_19418();
        class_243 class_2432 = class_41842.method_71156();
        if (initialized) {
            class_243 class_2433 = new class_243(camX, camY, camZ);
            if (class_2432.method_1025(class_2433) > (double)(range * range)) {
                WeatherParticles.reset();
            }
        }
        camX = class_2432.field_1352;
        camY = class_2432.field_1351;
        camZ = class_2432.field_1350;
        Vector3fc vector3fc = class_41842.method_19335();
        forwardX = vector3fc.x();
        forwardY = vector3fc.y();
        forwardZ = vector3fc.z();
        time += f;
        if ((fade = WeatherParticles.approach(fade, atmosphere.enabled() ? 1.0f : 0.0f, f / 1.2f)) == 0.0f && !atmosphere.enabled()) {
            WeatherParticles.clearField();
            return;
        }
        float f2 = initialized ? 1.0f - (float)Math.exp(-f * 3.0f) : 1.0f;
        size += (atmosphere.size.floatValue() - size) * f2;
        range += (atmosphere.range.floatValue() - range) * f2;
        wind += (atmosphere.wind.floatValue() - wind) * f2;
        intensity += (atmosphere.intensity.floatValue() - intensity) * f2;
        air = WeatherParticles.approach(air, class_41842.method_19334() == class_5636.field_27888 ? 1.0f : 0.0f, f * 3.0f);
        float f3 = lit = class_6382.method_8597().comp_642() ? 0.3f + 0.7f * class_3532.method_15363((float)((Float)class_41842.method_75756().method_75689(class_12206.field_64346, class_41842.method_55437())).floatValue(), (float)0.0f, (float)1.0f) : 0.55f;
        int n2 = atmosphere.mode.is("Snow") ? 1 : (atmosphere.mode.is("Fire") ? 2 : 0);
        for (n = 0; n < 3; ++n) {
            int n3 = n;
            WEIGHTS[n3] = WEIGHTS[n3] + ((float)(n == n2 ? 1 : 0) - WEIGHTS[n]) * f2;
        }
        n = Math.clamp((long)Math.round(range * intensity * (float)(n2 == 0 ? 34 : (n2 == 1 ? 29 : 17))), 40, 2600);
        for (int i = count; i < n; ++i) {
            WeatherParticles.spawn(PARTICLES[i], class_6382, n2, true);
        }
        count = n;
        WeatherParticles.update(class_6382, n2, f);
        WeatherParticles.lightning(class_6382, atmosphere, n2, f);
        initialized = true;
        quads = 0;
        if (air > 0.001f) {
            WeatherParticles.build();
            Powder.draw(lastLevel, camX, camY, camZ, time, lit);
        }
        if (quads == 0) {
            return;
        }
        try {
            class_9925 class_99252;
            if (!RenderSystem.getDevice().precompilePipeline(WeatherPipelines.PARTICLES).isValid()) {
                WeatherParticles.report(new IllegalStateException("Weather particle shader compilation failed"));
                return;
            }
            WeatherParticles.pack();
            if (afterLevel) {
                waiting = quads;
                waitingFog = gpuBufferSlice;
                return;
            }
            class_9916 class_99162 = class_99092.method_61911("soberair_weather_particles");
            if (class_99602.field_53094 != null) {
                class_99602.field_53094 = class_99162.method_61933(class_99602.field_53094);
                class_99162.method_61928(class_99602.field_53091);
                class_99252 = class_99602.field_53094;
            } else {
                class_99252 = class_99602.field_53091 = class_99162.method_61933(class_99602.field_53091);
            }
            class_9925 class_99253 = class_99602.field_53091;
            int n4 = quads;
            class_99162.method_61929(() -> {
                RenderSystem.setShaderFog((GpuBufferSlice)gpuBufferSlice);
                WeatherParticles.draw((class_276)class_99252.get(), (class_276)class_99253.get(), n4, null);
            });
        }
        catch (Throwable throwable) {
            WeatherParticles.report(throwable);
        }
    }

    private static void update(class_638 class_6382, int n, float f) {
        float f2 = class_3532.method_15362((double)(time * 0.045f + 0.4f)) * wind;
        float f3 = class_3532.method_15374((double)(time * 0.036f + 1.3f)) * wind;
        for (int i = 0; i < count; ++i) {
            Particle particle = PARTICLES[i];
            if (!particle.alive) {
                particle.age -= f;
                if (!(particle.age <= 0.0f) || !(f > 0.0f)) continue;
                WeatherParticles.spawn(particle, class_6382, n, true);
                continue;
            }
            if (particle.kind != n && WEIGHTS[particle.kind] < 0.06f) {
                WeatherParticles.spawn(particle, class_6382, n, true);
                continue;
            }
            particle.age += f;
            double d = particle.y;
            if (particle.kind == 1) {
                particle.vx = f2 * 1.2f + class_3532.method_15374((double)(time * 1.6f + particle.seed * 24.0f)) * 0.38f;
                particle.vz = f3 * 1.2f + class_3532.method_15362((double)(time * 1.2f + particle.seed * 32.0f)) * 0.32f;
                particle.vy = -(0.8f + particle.seed * 0.85f);
            } else {
                particle.vx = f2 * (particle.kind == 0 ? 2.1f : 1.3f);
                particle.vz = f3 * (particle.kind == 0 ? 2.1f : 1.3f);
                particle.vy = particle.kind == 0 ? -(12.0f + particle.seed * 7.0f) : -(6.0f + particle.seed * 6.0f);
            }
            particle.x += (double)(particle.vx * f);
            particle.y += (double)(particle.vy * f);
            particle.z += (double)(particle.vz * f);
            double d2 = particle.x - camX;
            double d3 = particle.z - camZ;
            if (d2 * d2 + d3 * d3 > (double)(range * range) || particle.y < camY - 11.0 || particle.y > camY + 17.0) {
                WeatherParticles.spawn(particle, class_6382, n, false);
                continue;
            }
            float f4 = WeatherParticles.top(particle, class_6382);
            if (!Float.isFinite(f4)) {
                particle.alive = false;
                particle.age = 0.4f;
                continue;
            }
            if (!(particle.y <= (double)f4)) continue;
            if (d >= (double)(f4 - 2.0f) && (double)f4 >= camY - 11.0 && (double)f4 <= camY + 16.0) {
                float f5 = TERRAIN.exact(class_6382, particle.x, f4, particle.z);
                if (particle.y > (double)f5) continue;
                if (d >= (double)f5) {
                    WeatherParticles.land(particle, f5);
                }
            }
            WeatherParticles.spawn(particle, class_6382, n, false);
        }
        for (Impact impact : IMPACT_POOL) {
            if (!(impact.life > 0.0f)) continue;
            impact.age += f;
            if (!(impact.age >= impact.life)) continue;
            impact.life = 0.0f;
        }
    }

    private static void spawn(Particle particle, class_638 class_6382, int n, boolean bl) {
        particle.kind = n;
        particle.seed = RANDOM.nextFloat();
        float f = RANDOM.nextFloat() * ((float)Math.PI * 2);
        float f2 = 1.3f + RANDOM.nextFloat() * Math.max(1.0f, range - 1.3f);
        particle.x = camX + (double)(class_3532.method_15362((double)f) * f2);
        particle.z = camZ + (double)(class_3532.method_15374((double)f) * f2);
        particle.y = camY + (double)(bl ? -10.0f + RANDOM.nextFloat() * 25.0f : 12.0f + RANDOM.nextFloat() * 3.0f);
        float f3 = WeatherParticles.top(particle, class_6382);
        boolean bl2 = particle.alive = Float.isFinite(f3) && particle.y > (double)f3 + 0.04;
        particle.age = particle.alive ? (bl && !initialized ? 0.5f : 0.0f) : 0.18f + RANDOM.nextFloat() * 0.4f;
        particle.vx = 0.0f;
        particle.vz = 0.0f;
        float f4 = particle.vy = n == 1 ? -1.2f : -14.0f;
        particle.radius = n == 0 ? 0.008f + particle.seed * 0.008f : (n == 1 ? 0.035f + particle.seed * 0.05f : 0.018f + particle.seed * 0.024f);
    }

    private static void land(Particle particle, float f) {
        double d = particle.x - camX;
        double d2 = particle.z - camZ;
        if (d * d + d2 * d2 > (double)Math.min(range * range, 529.0f)) {
            return;
        }
        Impact impact = IMPACT_POOL[impactCursor++ % 400];
        impact.x = particle.x;
        impact.y = (double)f + 0.018;
        impact.z = particle.z;
        impact.kind = particle.kind;
        impact.seed = particle.seed;
        impact.age = 0.0f;
        impact.life = impact.kind == 1 ? 1.8f : (impact.kind == 2 ? 0.95f : 0.65f);
    }

    private static void build() {
        float f;
        float f2;
        float f3;
        float f4;
        float f5;
        float f6 = WeatherParticles.smooth(fade) * air;
        for (int i = 0; i < count; ++i) {
            Particle particle = PARTICLES[i];
            if (!particle.alive) continue;
            float f7 = (float)(particle.x - camX);
            float f8 = (float)(particle.y - camY);
            f5 = (float)(particle.z - camZ);
            f4 = (float)Math.sqrt(f7 * f7 + f8 * f8 + f5 * f5);
            f3 = 1.0f - WeatherParticles.smoothstep(range * 0.76f, range, (float)Math.sqrt(f7 * f7 + f5 * f5));
            f2 = f6 * WEIGHTS[particle.kind] * f3 * WeatherParticles.smoothstep(0.65f, 1.6f, f4) * WeatherParticles.smoothstep(0.0f, particle.kind == 0 ? 0.12f : 0.35f, particle.age);
            if (f2 < 0.002f) continue;
            if (particle.kind == 0) {
                WeatherParticles.emit(f7, f8, f5, particle.radius * size, 0, (0.12f + particle.seed * 0.17f) * size, particle.seed, 0.0f, -particle.vx, -particle.vy, -particle.vz, 0.0f, 0.64f, 0.79f, 0.91f, f2 * 0.52f, 0.36f, 0.62f, 0.91f, f2 * 0.07f);
                continue;
            }
            if (particle.kind == 1) {
                WeatherParticles.emit(f7, f8, f5, particle.radius * size, 1, time * (0.35f + particle.seed * 0.6f) + particle.seed * ((float)Math.PI * 2), particle.seed, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.9f, 0.95f, 1.0f, f2 * 0.87f, 0.5f, 0.69f, 1.0f, f2 * 0.055f);
                continue;
            }
            WeatherParticles.emit(f7, f8, f5, particle.radius * size, 2, (0.18f + particle.seed * 0.24f) * size, particle.seed, 0.0f, -particle.vx, -particle.vy, -particle.vz, 0.0f, 1.0f, 0.78f, 0.36f, f2 * 0.85f, 1.0f, 0.22f, 0.035f, f2 * 0.7f);
        }
        for (Impact impact : IMPACT_POOL) {
            if (impact.life <= 0.0f) continue;
            f5 = (float)(impact.x - camX);
            f4 = (float)(impact.y - camY);
            f3 = (float)(impact.z - camZ);
            f2 = impact.age / impact.life;
            f = f6 * WEIGHTS[impact.kind] * (1.0f - WeatherParticles.smoothstep(range * 0.72f, range, (float)Math.sqrt(f5 * f5 + f3 * f3)));
            if (impact.kind == 0) {
                WeatherParticles.emit(f5, f4, f3, (0.04f + f2 * 0.34f) * size, 3, f2, impact.seed, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.65f, 0.83f, 0.94f, f * (1.0f - f2) * 0.38f, 0.5f, 0.74f, 1.0f, f * (1.0f - f2) * 0.045f);
                if (!(impact.age < 0.35f)) continue;
                WeatherParticles.spray(impact, f5, f4, f3, f, false);
                continue;
            }
            if (impact.kind == 1) {
                WeatherParticles.emit(f5, f4, f3, (0.04f + impact.seed * 0.04f) * size * (1.0f - f2 * 0.55f), 4, f2, impact.seed, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.93f, 0.97f, 1.0f, f * (1.0f - f2) * 0.78f, 0.6f, 0.78f, 1.0f, 0.0f);
                continue;
            }
            WeatherParticles.emit(f5, f4, f3, (0.1f + f2 * 0.46f) * size, 3, f2, impact.seed, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.63f, 0.18f, f * (1.0f - f2) * 0.3f, 1.0f, 0.19f, 0.018f, f * (1.0f - f2) * 0.7f);
            WeatherParticles.spray(impact, f5, f4, f3, f, true);
        }
        if (boltAge < 0.6f && flash > 0.001f) {
            for (int i = 0; i < boltSegments; ++i) {
                int n = i * 7;
                float f9 = LIGHTNING[n];
                float f10 = LIGHTNING[n + 1];
                f5 = LIGHTNING[n + 2];
                f4 = LIGHTNING[n + 3] - f9;
                f3 = LIGHTNING[n + 4] - f10;
                f2 = LIGHTNING[n + 5] - f5;
                f = (float)Math.sqrt(f4 * f4 + f3 * f3 + f2 * f2);
                WeatherParticles.emit((float)(boltX - camX) + f9 + f4 * 0.5f, (float)(boltY - camY) + f10 + f3 * 0.5f, (float)(boltZ - camZ) + f5 + f2 * 0.5f, LIGHTNING[n + 6], 6, f * 0.53f, (float)i * 0.03f, 0.0f, f4, f3, f2, 0.0f, 0.88f, 0.94f, 1.0f, f6 * flash, 0.37f, 0.58f, 1.0f, f6 * flash * 0.88f);
            }
        }
    }

    private static void spray(Impact impact, float f, float f2, float f3, float f4, boolean bl) {
        int n = bl ? 5 : 3;
        for (int i = 0; i < n; ++i) {
            float f5 = impact.age;
            float f6 = impact.seed * 28.0f + (float)i * ((float)Math.PI * 2) / (float)n;
            float f7 = (bl ? 0.7f : 0.32f) + impact.seed * 0.35f;
            float f8 = (bl ? 2.1f : 1.2f) - (bl ? 4.2f : 7.2f) * f5;
            float f9 = (bl ? 2.1f : 1.2f) * f5 - (bl ? 2.1f : 3.6f) * f5 * f5;
            if (f9 <= 0.0f) continue;
            float f10 = f4 * (1.0f - f5 / (bl ? 0.95f : 0.35f));
            WeatherParticles.emit(f + class_3532.method_15362((double)f6) * f7 * f5, f2 + f9, f3 + class_3532.method_15374((double)f6) * f7 * f5, (bl ? 0.018f : 0.01f) * size, bl ? 5 : 0, bl ? 0.027f : 0.018f, impact.seed, 0.0f, class_3532.method_15362((double)f6) * f7, f8, class_3532.method_15374((double)f6) * f7, 0.0f, bl ? 1.0f : 0.73f, bl ? 0.8f : 0.87f, bl ? 0.36f : 1.0f, f10 * 0.7f, bl ? 1.0f : 0.5f, bl ? 0.23f : 0.72f, bl ? 0.035f : 1.0f, f10 * (bl ? 0.6f : 0.02f));
        }
    }

    private static void lightning(class_638 class_6382, Atmosphere atmosphere, int n, float f) {
        boolean bl;
        boltAge += f;
        boolean bl2 = bl = atmosphere.enabled() && n == 0 && atmosphere.storm.enabled() && atmosphere.lightning.floatValue() > 0.0f;
        if (!bl) {
            flash = 0.0f;
            boltAge = 10.0f;
            devStrike = false;
            return;
        }
        if ((strikeAfter -= f) <= 0.0f && fade > 0.7f && air > 0.5f) {
            float f2 = (float)Math.atan2(forwardZ, forwardX) + (devStrike ? 0.16f : (RANDOM.nextFloat() - 0.5f) * 1.6f);
            float f3 = devStrike ? 30.0f : 18.0f + RANDOM.nextFloat() * 25.0f;
            devStrike = false;
            boltX = camX + (double)(class_3532.method_15362((double)f2) * f3);
            float f4 = TERRAIN.height(class_6382, boltX, boltZ = camZ + (double)(class_3532.method_15374((double)f2) * f3), time);
            if (Float.isFinite(f4)) {
                boltY = f4;
                WeatherParticles.makeBolt();
                boltAge = 0.0f;
                ++flashCount;
                WeatherSounds.thunder(Math.sqrt((boltX - camX) * (boltX - camX) + (boltY - camY) * (boltY - camY) + (boltZ - camZ) * (boltZ - camZ)));
            }
            strikeAfter = (5.5f + RANDOM.nextFloat() * 9.5f) / (0.65f + intensity * 0.35f);
        }
        flash = (float)(Math.exp(-boltAge * 13.0f) + 0.6 * Math.exp(-Math.pow(((double)boltAge - 0.13) / 0.03, 2.0)) + 0.28 * Math.exp(-Math.pow(((double)boltAge - 0.255) / 0.035, 2.0))) * WeatherParticles.smooth(fade) * atmosphere.lightning.floatValue();
        if (boltAge >= 0.6f) {
            flash = 0.0f;
        }
    }

    private static void makeBolt() {
        boltSegments = 0;
        float f = Math.max(32.0f, (float)(camY - boltY) + 34.0f + RANDOM.nextFloat() * 16.0f);
        float f2 = 0.0f;
        float f3 = 0.0f;
        float f4 = 0.0f;
        for (int i = 0; i < 22; ++i) {
            float f5 = f * (float)(i + 1) / 22.0f;
            float f6 = f2 + (RANDOM.nextFloat() - 0.5f) * 3.0f;
            float f7 = f4 + (RANDOM.nextFloat() - 0.5f) * 3.0f;
            float f8 = 0.073f + (1.0f - (float)i / 22.0f) * 0.047f;
            float f9 = (f2 + f6) * 0.5f + (RANDOM.nextFloat() - 0.5f) * 0.42f;
            float f10 = (f3 + f5) * 0.5f;
            float f11 = (f4 + f7) * 0.5f + (RANDOM.nextFloat() - 0.5f) * 0.42f;
            WeatherParticles.segment(f2, f3, f4, f9, f10, f11, f8);
            WeatherParticles.segment(f9, f10, f11, f6, f5, f7, f8);
            if (i > 4 && i < 19 && RANDOM.nextFloat() < 0.34f) {
                float f12 = f6;
                float f13 = f5;
                float f14 = f7;
                float f15 = RANDOM.nextFloat() * ((float)Math.PI * 2);
                int n = 3 + RANDOM.nextInt(4);
                for (int j = 0; j < n; ++j) {
                    float f16 = f12 + class_3532.method_15362((double)f15) * (1.2f + RANDOM.nextFloat() * 1.3f);
                    float f17 = f13 - 1.2f - RANDOM.nextFloat() * 1.5f;
                    float f18 = f14 + class_3532.method_15374((double)f15) * (1.2f + RANDOM.nextFloat() * 1.3f);
                    WeatherParticles.segment(f12, f13, f14, f16, f17, f18, 0.045f * (1.0f - (float)j / (float)n) + 0.014f);
                    f12 = f16;
                    f13 = f17;
                    f14 = f18;
                    f15 += (RANDOM.nextFloat() - 0.5f) * 0.7f;
                }
            }
            f2 = f6;
            f3 = f5;
            f4 = f7;
        }
    }

    private static void segment(float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        if (boltSegments == LIGHTNING.length / 7) {
            return;
        }
        int n = boltSegments++ * 7;
        WeatherParticles.LIGHTNING[n] = f;
        WeatherParticles.LIGHTNING[n + 1] = f2;
        WeatherParticles.LIGHTNING[n + 2] = f3;
        WeatherParticles.LIGHTNING[n + 3] = f4;
        WeatherParticles.LIGHTNING[n + 4] = f5;
        WeatherParticles.LIGHTNING[n + 5] = f6;
        WeatherParticles.LIGHTNING[n + 6] = f7;
    }

    static void emit(float f, float f2, float f3, float f4, int n, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16, float f17, float f18, float f19) {
        float f20;
        if (quads == 6200 || f15 < 0.002f && f19 < 0.002f) {
            return;
        }
        if (n == 0 || n == 1 || n == 4 || n == 3 && f7 < 0.5f) {
            f12 *= lit;
            f13 *= lit;
            f14 *= lit;
            f16 *= lit;
            f17 *= lit;
            f18 *= lit;
        }
        if ((f20 = f * forwardX + f2 * forwardY + f3 * forwardZ) < -Math.max(f5, f4) - 0.5f) {
            return;
        }
        int n2 = quads * 12;
        WeatherParticles.GEOMETRY[n2] = f;
        WeatherParticles.GEOMETRY[n2 + 1] = f2;
        WeatherParticles.GEOMETRY[n2 + 2] = f3;
        WeatherParticles.GEOMETRY[n2 + 3] = f4;
        WeatherParticles.GEOMETRY[n2 + 4] = n;
        WeatherParticles.GEOMETRY[n2 + 5] = f5;
        WeatherParticles.GEOMETRY[n2 + 6] = f6;
        WeatherParticles.GEOMETRY[n2 + 7] = f7;
        WeatherParticles.GEOMETRY[n2 + 8] = f8;
        WeatherParticles.GEOMETRY[n2 + 9] = f9;
        WeatherParticles.GEOMETRY[n2 + 10] = f10;
        WeatherParticles.GEOMETRY[n2 + 11] = f11;
        WeatherParticles.COLORS[WeatherParticles.quads * 2] = WeatherParticles.rgba(f12, f13, f14, f15);
        WeatherParticles.COLORS[WeatherParticles.quads * 2 + 1] = WeatherParticles.rgba(f16, f17, f18, f19);
        WeatherParticles.ORDER[WeatherParticles.quads] = (long)Float.floatToRawIntBits(Math.max(0.0f, f20)) << 32 | (long)quads;
        ++quads;
    }

    private static int rgba(float f, float f2, float f3, float f4) {
        return WeatherParticles.channel(f) | WeatherParticles.channel(f2) << 8 | WeatherParticles.channel(f3) << 16 | WeatherParticles.channel(f4) << 24;
    }

    private static int channel(float f) {
        return (int)(Math.min(1.0f, Math.max(0.0f, f)) * 255.0f + 0.5f);
    }

    private static void pack() {
        int n = quads * QUAD;
        if (vertices == null || vertices.capacity() < n) {
            int n2 = Math.min(6200 * QUAD, Math.max(n, vertices == null ? 1024 * QUAD : vertices.capacity() * 2));
            vertices = vertices == null ? MemoryUtil.memAlloc((int)n2) : MemoryUtil.memRealloc((ByteBuffer)vertices, (int)n2);
        }
        long[] lArray = WeatherParticles.sortByDepth(quads);
        long l = MemoryUtil.memAddress((ByteBuffer)vertices);
        for (int i = 0; i < quads; ++i) {
            int n3;
            int n4 = (int)lArray[quads - 1 - i];
            long l2 = l + (long)i * (long)QUAD;
            for (n3 = 0; n3 < 12; ++n3) {
                MemoryUtil.memPutFloat((long)(l2 + (long)n3 * 4L), (float)GEOMETRY[n4 * 12 + n3]);
            }
            MemoryUtil.memPutInt((long)(l2 + 48L), (int)COLORS[n4 * 2]);
            MemoryUtil.memPutInt((long)(l2 + 52L), (int)COLORS[n4 * 2 + 1]);
            for (n3 = 1; n3 < 4; ++n3) {
                MemoryUtil.memCopy((long)l2, (long)(l2 + (long)VERTEX * (long)n3), (long)VERTEX);
            }
        }
        vertices.clear().limit(n);
    }

    private static long[] sortByDepth(int n) {
        long[] lArray = ORDER;
        long[] lArray2 = SORTED;
        for (int i = 40; i < 64; i += 8) {
            int n2;
            int n3;
            Arrays.fill(BUCKETS, 0);
            for (n3 = 0; n3 < n; ++n3) {
                int n4 = (int)(lArray[n3] >>> i) & 0xFF;
                BUCKETS[n4] = BUCKETS[n4] + 1;
            }
            n3 = 0;
            for (n2 = 0; n2 < 256; ++n2) {
                int n5 = BUCKETS[n2];
                WeatherParticles.BUCKETS[n2] = n3;
                n3 += n5;
            }
            for (n2 = 0; n2 < n; ++n2) {
                long l = lArray[n2];
                int n6 = (int)(l >>> i) & 0xFF;
                int n7 = BUCKETS[n6];
                BUCKETS[n6] = n7 + 1;
                lArray2[n7] = l;
            }
            long[] lArray3 = lArray;
            lArray = lArray2;
            lArray2 = lArray3;
        }
        return lArray;
    }

    private static void draw(class_276 class_2762, class_276 class_2763, int n, GpuTextureView gpuTextureView) {
        try {
            RenderPipeline renderPipeline;
            GpuTextureView gpuTextureView2 = class_2762.method_71639();
            GpuTextureView gpuTextureView3 = class_2763.method_71640();
            if (gpuTextureView2 == null || gpuTextureView3 == null) {
                return;
            }
            GpuDevice gpuDevice = RenderSystem.getDevice();
            RenderPipeline renderPipeline2 = renderPipeline = gpuTextureView != null ? WeatherPipelines.PARTICLES_MASKED : WeatherPipelines.PARTICLES;
            if (!gpuDevice.precompilePipeline(renderPipeline).isValid()) {
                return;
            }
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            int n2 = n * QUAD;
            if (uniforms == null || uniforms.isClosed()) {
                uniforms = gpuDevice.createBuffer(() -> "Sober weather uniforms", 136, 48L);
                if (staging == null) {
                    staging = MemoryUtil.memAlloc((int)48);
                }
            }
            if (vertexBuffer == null || vertexBuffer.isClosed() || vertexBuffer.size() < (long)n2) {
                long l;
                if (vertexBuffer != null) {
                    vertexBuffer.close();
                }
                for (l = 65536L; l < (long)n2; l <<= 1) {
                }
                vertexBuffer = gpuDevice.createBuffer(() -> "Sober weather vertices", 40, Math.min(6200L * (long)QUAD, l));
            }
            commandEncoder.writeToBuffer(vertexBuffer.slice(0L, (long)n2), vertices);
            commandEncoder.writeToBuffer(uniforms.slice(), Std140Builder.intoBuffer((ByteBuffer)staging.clear()).putVec4(0.05f, class_310.method_1551().field_1773.method_32796(), 0.14f, 0.0f).putVec4((float)gpuTextureView2.getWidth(0), (float)gpuTextureView2.getHeight(0), time, flash).putVec4(0.0f, 0.0f, 0.0f, 0.0f).get());
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().method_71106((Matrix4fc)(afterLevel ? levelView : RenderSystem.getModelViewMatrix()), (Vector4fc)new Vector4f(1.0f), (Vector3fc)new Vector3f(), (Matrix4fc)new Matrix4f());
            if (afterLevel) {
                if (projection == null || projection.isClosed()) {
                    projection = gpuDevice.createBuffer(() -> "Sober weather projection", 136, 64L);
                    if (projectionStaging == null) {
                        projectionStaging = MemoryUtil.memAlloc((int)64);
                    }
                }
                commandEncoder.writeToBuffer(projection.slice(), Std140Builder.intoBuffer((ByteBuffer)projectionStaging.clear()).putMat4f((Matrix4fc)levelProjection).get());
            }
            RenderSystem.class_5590 class_55902 = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)VertexFormat.class_5596.field_27382);
            GpuBuffer gpuBuffer = class_55902.method_68274(n * 6);
            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Sober custom weather", gpuTextureView2, OptionalInt.empty());){
                renderPass.setPipeline(renderPipeline);
                RenderSystem.bindDefaultUniforms((RenderPass)renderPass);
                if (afterLevel) {
                    renderPass.setUniform("Projection", projection);
                    renderPass.setUniform("Fog", waitingFog);
                }
                if (gpuTextureView != null) {
                    renderPass.bindTexture("HandMaskSampler", gpuTextureView, RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
                }
                renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                renderPass.setUniform("SoberWeatherParticles", uniforms);
                renderPass.bindTexture("DepthSampler", gpuTextureView3, RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
                renderPass.setVertexBuffer(0, vertexBuffer);
                renderPass.setIndexBuffer(gpuBuffer, class_55902.method_31924());
                renderPass.drawIndexed(0, 0, n * 6, 1);
            }
        }
        catch (Throwable throwable) {
            WeatherParticles.report(throwable);
        }
    }

    private static void report(Throwable throwable) {
        if (!throwable.toString().equals(lastError)) {
            lastError = throwable.toString();
            Atmosphere.LOGGER.error("Custom weather rendering failed", throwable);
        }
    }

    private static void clearField() {
        Powder.reset();
        count = 0;
        initialized = false;
        flash = 0.0f;
        boltAge = 10.0f;
        for (Impact impact : IMPACT_POOL) {
            impact.life = 0.0f;
        }
    }

    private static void reset() {
        WeatherParticles.clearField();
        TERRAIN.clear();
        Arrays.fill(WEIGHTS, 0.0f);
        for (Particle particle : PARTICLES) {
            particle.topUntil = 0.0f;
        }
        fade = 0.0f;
        air = 1.0f;
        time = 0.0f;
        strikeAfter = 3.5f;
        boltSegments = 0;
        flashCount = 0;
        devStrike = false;
    }

    public static void close() {
        WeatherParticles.reset();
        lastLevel = null;
        lastNanos = 0L;
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
        if (uniforms != null) {
            uniforms.close();
            uniforms = null;
        }
        if (vertices != null) {
            MemoryUtil.memFree((Buffer)vertices);
            vertices = null;
        }
        if (staging != null) {
            MemoryUtil.memFree((Buffer)staging);
            staging = null;
        }
        if (projection != null) {
            projection.close();
            projection = null;
        }
        if (projectionStaging != null) {
            MemoryUtil.memFree((Buffer)projectionStaging);
            projectionStaging = null;
        }
        waiting = 0;
        lastError = null;
    }

    private static float approach(float f, float f2, float f3) {
        return f < f2 ? Math.min(f2, f + f3) : Math.max(f2, f - f3);
    }

    private static float smooth(float f) {
        return f * f * (3.0f - 2.0f * f);
    }

    private static float smoothstep(float f, float f2, float f3) {
        return WeatherParticles.smooth(Math.clamp((f3 - f) / (f2 - f), 0.0f, 1.0f));
    }

    private static float top(Particle particle, class_638 class_6382) {
        int n = class_3532.method_15357((double)particle.x);
        int n2 = class_3532.method_15357((double)particle.z);
        if (n != particle.cellX || n2 != particle.cellZ || time >= particle.topUntil) {
            particle.cellX = n;
            particle.cellZ = n2;
            particle.top = TERRAIN.read(class_6382, n, n2, time);
            particle.topUntil = time + 0.35f + particle.seed * 0.23f;
        }
        return particle.top;
    }

    static {
        int n;
        VERTEX = Format.AMBIENCE_VERTEX_SIZE;
        QUAD = VERTEX * 4;
        RANDOM = new Random(1985171525L);
        PARTICLES = new Particle[2600];
        IMPACT_POOL = new Impact[400];
        TERRAIN = new TerrainCache();
        WEIGHTS = new float[3];
        GEOMETRY = new float[74400];
        COLORS = new int[12400];
        ORDER = new long[6200];
        SORTED = new long[6200];
        BUCKETS = new int[256];
        LIGHTNING = new float[1120];
        air = 1.0f;
        size = 1.0f;
        range = 24.0f;
        wind = 0.5f;
        intensity = 1.0f;
        lit = 1.0f;
        boltAge = 10.0f;
        strikeAfter = 3.5f;
        levelView = new Matrix4f();
        levelProjection = new Matrix4f();
        for (n = 0; n < 2600; ++n) {
            WeatherParticles.PARTICLES[n] = new Particle();
        }
        for (n = 0; n < 400; ++n) {
            WeatherParticles.IMPACT_POOL[n] = new Impact();
        }
    }

    private static final class Particle {
        double x;
        double y;
        double z;
        float vx;
        float vy;
        float vz;
        float radius;
        float age;
        float seed;
        int kind;
        boolean alive;
        int cellX = Integer.MIN_VALUE;
        int cellZ;
        float top;
        float topUntil;

        private Particle() {
        }
    }

    private static final class Impact {
        double x;
        double y;
        double z;
        float age;
        float life;
        float seed;
        int kind;

        private Impact() {
        }
    }

    private static final class TerrainCache {
        private static final int CACHE = 8192;
        private final long[] keys = new long[8192];
        private final float[] heights = new float[8192];
        private final float[] expires = new float[8192];
        private final class_2338.class_2339 pos = new class_2338.class_2339();

        private TerrainCache() {
        }

        void clear() {
            Arrays.fill(this.keys, Long.MIN_VALUE);
            Arrays.fill(this.expires, 0.0f);
        }

        float height(class_638 class_6382, double d, double d2, float f) {
            long l;
            int n;
            int n2 = class_3532.method_15357((double)d);
            int n3 = (n2 * 73428767 ^ (n = class_3532.method_15357((double)d2)) * 912931) & 0x1FFF;
            if (this.keys[n3] == (l = (long)n2 << 32 ^ (long)n & 0xFFFFFFFFL) && f < this.expires[n3]) {
                return this.heights[n3];
            }
            return this.read(class_6382, n2, n, f);
        }

        float read(class_638 class_6382, int n, int n2, float f) {
            long l = (long)n << 32 ^ (long)n2 & 0xFFFFFFFFL;
            int n3 = (n * 73428767 ^ n2 * 912931) & 0x1FFF;
            this.pos.method_10103(n, class_3532.method_15357((double)camY), n2);
            float f2 = class_6382.method_22340((class_2338)this.pos) ? (float)class_6382.method_8624(class_2902.class_2903.field_13197, n, n2) : Float.NaN;
            this.keys[n3] = l;
            this.heights[n3] = f2;
            this.expires[n3] = f + 0.35f + (float)(n3 % 13) * 0.019f;
            return f2;
        }

        float exact(class_638 class_6382, double d, float f, double d2) {
            int n = class_3532.method_15357((double)d);
            int n2 = class_3532.method_15357((double)d2);
            int n3 = class_3532.method_15375((float)f) - 1;
            int n4 = 0;
            while (n4 < 3) {
                this.pos.method_10103(n, n3, n2);
                class_2680 class_26802 = class_6382.method_8320((class_2338)this.pos);
                class_3610 class_36102 = class_26802.method_26227();
                float f2 = class_36102.method_15769() ? Float.NEGATIVE_INFINITY : (float)n3 + class_36102.method_15763((class_1922)class_6382, (class_2338)this.pos);
                class_265 class_2652 = class_26802.method_26218((class_1922)class_6382, (class_2338)this.pos);
                if (!class_2652.method_1110()) {
                    double d3 = d - (double)n;
                    double d4 = d2 - (double)n2;
                    for (class_238 class_2383 : class_2652.method_1090()) {
                        if (!(d3 >= class_2383.field_1323) || !(d3 <= class_2383.field_1320) || !(d4 >= class_2383.field_1321) || !(d4 <= class_2383.field_1324)) continue;
                        f2 = Math.max(f2, (float)((double)n3 + class_2383.field_1325));
                    }
                }
                if (Float.isFinite(f2)) {
                    return f2;
                }
                ++n4;
                --n3;
            }
            return f - 1.0f;
        }
    }
}

