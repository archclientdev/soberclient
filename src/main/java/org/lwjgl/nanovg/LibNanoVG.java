/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.system.Configuration
 *  org.lwjgl.system.Library
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.system.MemoryUtil$MemoryAllocator
 *  org.lwjgl.system.Platform
 */
package org.lwjgl.nanovg;

import org.lwjgl.system.Configuration;
import org.lwjgl.system.Library;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;

final class LibNanoVG {
    private LibNanoVG() {
    }

    static void initialize() {
    }

    private static native void setupMalloc(long var0, long var2, long var4, long var6, long var8, long var10);

    static {
        String libName = Platform.mapLibraryNameBundled((String)"lwjgl_nanovg");
        Library.loadSystem(System::load, System::loadLibrary, LibNanoVG.class, (String)"org.lwjgl.nanovg", (String)libName);
        MemoryUtil.MemoryAllocator allocator = MemoryUtil.getAllocator((boolean)((Boolean)Configuration.DEBUG_MEMORY_ALLOCATOR_INTERNAL.get((Object)true)));
        LibNanoVG.setupMalloc(allocator.getMalloc(), allocator.getCalloc(), allocator.getRealloc(), allocator.getFree(), allocator.getAlignedAlloc(), allocator.getAlignedFree());
    }
}

