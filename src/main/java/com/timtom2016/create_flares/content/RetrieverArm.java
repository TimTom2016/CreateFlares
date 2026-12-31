package com.timtom2016.create_flares.content;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RetrieverArm {
    private final BlockPos pos;
    private final LerpedFloat base = joint(ArmAngles.REST.base());
    private final LerpedFloat lower = joint(ArmAngles.REST.lower());
    private final LerpedFloat upper = joint(ArmAngles.REST.upper());
    private final LerpedFloat head = joint(ArmAngles.REST.head());
    private @Nullable Vec3 target;
    private ArmAngles targetAngles = ArmAngles.REST;

    public RetrieverArm(BlockPos pos) {
        this.pos = pos;
    }

    public void aimAt(@Nullable Vec3 target) {
        this.target = target;
        targetAngles = target == null ? ArmAngles.REST : ArmAngles.hover(pos, target);
    }

    public @Nullable Vec3 getTarget() {
        return target;
    }

    public boolean isAboveTarget() {
        return Math.abs(AngleHelper.getShortestAngleDiff(base.getValue(), targetAngles.base())) < 5;
    }

    public void tick(float kineticSpeed) {
        double speed = Mth.clamp(Math.abs(kineticSpeed) / 256, 0.1, 0.5);
        chase(base, target == null ? base.getValue() : targetAngles.base(), speed);
        chase(lower, targetAngles.lower(), speed);
        chase(upper, targetAngles.upper(), speed);
        chase(head, targetAngles.head(), speed);
    }

    public ArmAngles getAngles(float partialTicks) {
        return new ArmAngles(base.getValue(partialTicks), lower.getValue(partialTicks),
                upper.getValue(partialTicks), head.getValue(partialTicks));
    }

    public Vec3 getNozzle(float partialTicks) {
        return getAngles(partialTicks).getNozzle(pos);
    }

    private static LerpedFloat joint(float angle) {
        return LerpedFloat.angular().startWithValue(angle);
    }

    private static void chase(LerpedFloat joint, float angle, double speed) {
        joint.chase(angle, speed, LerpedFloat.Chaser.EXP);
        joint.tickChaser();
    }
}
