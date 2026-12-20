/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.class_332
 */
package dusk.cord;

import dusk.cord.Liquid;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_332;

public final class LobbyGlass {
    private static final Liquid scene = new Liquid();
    private static boolean requested;

    public static void lens(class_332 g, int x, int y, int width, int height) {
        requested = true;
        if (width > 255 || height > 255 || width < 23) {
            return;
        }
        g.method_51448().pushMatrix();
        g.method_51448().translate((float)x, (float)y);
        scene.draw(g, 0, width, height, 124);
        g.method_51448().popMatrix();
    }

    static {
        WorldRenderEvents.END_MAIN.register(context -> {
            scene.capture(requested);
            requested = false;
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> scene.release());
    }
}

