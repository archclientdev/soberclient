/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntMap
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 *  net.minecraft.class_10192
 *  net.minecraft.class_1304
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1887
 *  net.minecraft.class_5321
 *  net.minecraft.class_6880
 *  net.minecraft.class_9304
 *  net.minecraft.class_9334
 */
package dev.sober.combat;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.class_10192;
import net.minecraft.class_1304;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9304;
import net.minecraft.class_9334;

public final class ItemUtils {
    private ItemUtils() {
    }

    private static class_9304 enchantments(class_1799 stack) {
        return stack.method_31574(class_1802.field_8598) ? (class_9304)stack.method_58694(class_9334.field_49643) : stack.method_58657();
    }

    public static boolean hasEnchantment(class_1799 stack, class_5321<class_1887> key) {
        if (stack.method_7960()) {
            return false;
        }
        class_9304 component = ItemUtils.enchantments(stack);
        if (component == null) {
            return false;
        }
        for (Object2IntMap.Entry entry : component.method_57539()) {
            if (!((class_6880)entry.getKey()).method_40225(key)) continue;
            return true;
        }
        return false;
    }

    public static boolean hasExactEnchantmentLevel(class_1799 stack, class_5321<class_1887> key, int level) {
        if (stack.method_7960()) {
            return false;
        }
        class_9304 component = ItemUtils.enchantments(stack);
        if (component == null) {
            return false;
        }
        for (Object2IntMap.Entry entry : component.method_57539()) {
            if (!((class_6880)entry.getKey()).method_40225(key) || entry.getIntValue() != level) continue;
            return true;
        }
        return false;
    }

    public static void copyEnchantments(class_1799 stack, Object2IntMap<class_6880<class_1887>> destination) {
        destination.clear();
        if (stack.method_7960()) {
            return;
        }
        class_9304 component = ItemUtils.enchantments(stack);
        if (component != null) {
            for (Object2IntMap.Entry entry : component.method_57539()) {
                destination.put((Object)((class_6880)entry.getKey()), entry.getIntValue());
            }
        }
    }

    public static boolean isChestArmor(class_1792 item) {
        class_10192 component = (class_10192)item.method_7854().method_58694(class_9334.field_54196);
        return component != null && component.comp_3174() == class_1304.field_6174 && item != class_1802.field_8833;
    }
}

