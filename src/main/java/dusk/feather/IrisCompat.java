/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  org.jspecify.annotations.Nullable
 */
package dusk.feather;

import dusk.Wardrobe;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

final class IrisCompat {
    private static final @Nullable Object IRIS;
    private static final @Nullable MethodHandle SHADOW_PASS;

    private IrisCompat() {
    }

    static boolean drawing() {
        if (IRIS == null || SHADOW_PASS == null) {
            return false;
        }
        try {
            return SHADOW_PASS.invoke(IRIS);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    static {
        Object object = null;
        MethodHandle methodHandle = null;
        if (FabricLoader.getInstance().isModLoaded("iris")) {
            try {
                Class<?> clazz = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                methodHandle = MethodHandles.publicLookup().findVirtual(clazz, "isRenderingShadowPass", MethodType.methodType(Boolean.TYPE));
            }
            catch (LinkageError | ReflectiveOperationException throwable) {
                Wardrobe.LOGGER.warn("Sober could not ask Iris whether it draws its shadows", throwable);
                object = null;
                methodHandle = null;
            }
        }
        IRIS = object;
        SHADOW_PASS = methodHandle;
    }
}

