/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_11659
 *  net.minecraft.class_3883
 *  net.minecraft.class_3887
 *  net.minecraft.class_4587
 *  net.minecraft.class_591
 */
package dev.sober.render;

import dev.sober.modules.CustomAccessories;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_591;

public class AccessoryFeature
extends class_3887<class_10055, class_591> {
    public AccessoryFeature(class_3883<class_10055, class_591> context) {
        super(context);
    }

    public void method_4199(class_4587 matrices, class_11659 queue, int light, class_10055 state, float limbAngle, float limbDistance) {
        CustomAccessories.render((class_591)this.method_17165(), state, matrices, queue, light, limbAngle, limbDistance);
    }
}

