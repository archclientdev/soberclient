/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.system.APIUtil
 *  org.lwjgl.system.CallbackI
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.system.NativeType
 *  org.lwjgl.system.libffi.FFICIF
 *  org.lwjgl.system.libffi.FFIType
 *  org.lwjgl.system.libffi.LibFFI
 */
package org.lwjgl.nanovg;

import org.lwjgl.system.APIUtil;
import org.lwjgl.system.CallbackI;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.NativeType;
import org.lwjgl.system.libffi.FFICIF;
import org.lwjgl.system.libffi.FFIType;
import org.lwjgl.system.libffi.LibFFI;

@FunctionalInterface
@NativeType(value="UIhandler")
public interface UIHandlerI
extends CallbackI {
    public static final FFICIF CIF = APIUtil.apiCreateCIF((int)LibFFI.FFI_DEFAULT_ABI, (FFIType)LibFFI.ffi_type_void, (FFIType[])new FFIType[]{LibFFI.ffi_type_sint32, LibFFI.ffi_type_uint32});

    default public FFICIF getCallInterface() {
        return CIF;
    }

    default public void callback(long ret, long args) {
        this.invoke(MemoryUtil.memGetInt((long)MemoryUtil.memGetAddress((long)args)), MemoryUtil.memGetInt((long)MemoryUtil.memGetAddress((long)(args + (long)POINTER_SIZE))));
    }

    public void invoke(int var1, @NativeType(value="UIevent") int var2);
}

