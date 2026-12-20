/*
 * Decompiled with CFR 0.152.
 */
package dusk.feather;

final class WingPose {
    float raise;
    float stroke;
    float twist;
    float sweep;
    float fold;
    float elbowBend;
    float wristBend;
    float fan;
    float curl;
    float lagRaise;
    float lagStroke;
    float ruffle;
    float flutter;
    float billow;
    float clock;

    WingPose() {
    }

    void set(WingPose wingPose) {
        this.raise = wingPose.raise;
        this.stroke = wingPose.stroke;
        this.twist = wingPose.twist;
        this.sweep = wingPose.sweep;
        this.fold = wingPose.fold;
        this.elbowBend = wingPose.elbowBend;
        this.wristBend = wingPose.wristBend;
        this.fan = wingPose.fan;
        this.curl = wingPose.curl;
        this.lagRaise = wingPose.lagRaise;
        this.lagStroke = wingPose.lagStroke;
        this.ruffle = wingPose.ruffle;
        this.flutter = wingPose.flutter;
        this.billow = wingPose.billow;
        this.clock = wingPose.clock;
    }
}

