/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.fabricmc.loader.api.ModContainer
 */
package dev.sober;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.sober.module.Module;
import java.util.zip.DataFormatException;
import net.fabricmc.loader.api.ModContainer;

public final class ConfigSlots {
    public static final int COUNT = 5;
    public static final String FORMAT = "soberclient-config";
    public static final String PREFIX = "SC-";
    private static final String OLD_PREFIX = "YC-";

    private ConfigSlots() {
    }

    public static void reset() {
    }

    private static void ensureLoaded() {
    }

    private static void write() {
    }

    public static String name(int n) {
        return "";
    }

    public static boolean empty(int n) {
        return false;
    }

    public static int active() {
        return 0;
    }

    public static long savedAt(int n) {
        return 0L;
    }

    public static int firstEmpty() {
        return 0;
    }

    public static int enabledCount(int n) {
        return 0;
    }

    public static String unpack(String string) {
        return "";
    }

    public static void delete(int n) {
    }

    public static void rename(int n, String string) {
    }

    private static JsonElement clean(JsonElement jsonElement) {
        return null;
    }

    private static boolean sensitive(Module module) {
        return false;
    }

    public static void save(int n) {
    }

    public static boolean activate(int n) {
        return false;
    }

    public static boolean imported(int n) {
        return false;
    }

    public static String export(int n) {
        return "";
    }

    private static String version() {
        return "";
    }

    private static boolean flag(JsonObject jsonObject, String string) {
        return false;
    }

    private static int number(JsonObject jsonObject, String string, int n) {
        return 0;
    }

    private static long stamp(JsonObject jsonObject, String string) {
        return 0L;
    }

    private static String text(JsonObject jsonObject, String string) {
        return "";
    }

    private static String store(int n, JsonObject jsonObject, JsonElement jsonElement, String string, long l) {
        return "";
    }

    private static String decode(String string) throws DataFormatException {
        return "";
    }

    private static String importCode(int n, String string) {
        return "";
    }

    public static String importJson(int n, String string) {
        return "";
    }

    private static Module module(String string) {
        return null;
    }

    private static /* synthetic */ String lambda$version$2(ModContainer modContainer) {
        return "";
    }

    private static /* synthetic */ boolean lambda$activate$1(Module module) {
        return false;
    }

    private static /* synthetic */ boolean lambda$activate$0(boolean bl, Module module) {
        return false;
    }
}

