package com.timtom2016.create_flares.content;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record ArmAngles(float base, float lower, float upper, float head) {
    private static final double LOWER_ARM = 14 / 16.0;
    private static final double UPPER_ARM = 15 / 16.0;
    private static final double NOZZLE = 12.5 / 16;
    private static final double REST_FORWARD = 0.6;
    private static final double REST_UP = 1.2;
    private static final double MAX_FORWARD = 1.3;
    private static final double MAX_TILT = Math.toRadians(45);
    public static final ArmAngles REST = pose(new Vec3(0, -1, -REST_FORWARD), REST_FORWARD, REST_UP);

    public Vec3 getNozzle(BlockPos armPos) {
        double lowerArm = Math.toRadians(lower);
        double upperArm = Math.toRadians(lower + upper - 180);
        double claw = Math.toRadians(lower + upper + head + 135);
        double forward = LOWER_ARM * Math.cos(lowerArm) + UPPER_ARM * Math.cos(upperArm) + NOZZLE * Math.cos(claw);
        double up = LOWER_ARM * Math.sin(lowerArm) + UPPER_ARM * Math.sin(upperArm) + NOZZLE * Math.sin(claw);
        double direction = Math.toRadians(base - 180);
        return Vec3.atCenterOf(armPos).add(Math.sin(direction) * forward, 6 / 16.0 + up, Math.cos(direction) * forward);
    }

    public static ArmAngles hover(BlockPos armPos, Vec3 point) {
        Vec3 diff = fromShoulder(armPos, point);
        double distance = Math.max(diff.horizontalDistance(), 0.01);
        double forward = Math.min(distance, MAX_FORWARD);
        double lookUp = Math.min(diff.y, REST_UP - NOZZLE);
        double lookForward = Math.min(distance, forward + Math.tan(MAX_TILT) * (REST_UP - lookUp));
        return pose(new Vec3(diff.x * lookForward / distance, lookUp, diff.z * lookForward / distance), forward, REST_UP);
    }

    private static Vec3 fromShoulder(BlockPos armPos, Vec3 point) {
        return point.subtract(Vec3.atCenterOf(armPos).add(0, 6 / 16.0, 0));
    }

    private static ArmAngles pose(Vec3 target, double wristForward, double wristUp) {
        double pitch = Math.atan2(wristUp, wristForward);
        double length = Mth.clamp(Math.sqrt(wristForward * wristForward + wristUp * wristUp), 1 / 8.0, LOWER_ARM + UPPER_ARM);
        double lower = pitch + corner(LOWER_ARM, length, UPPER_ARM);
        double upper = corner(LOWER_ARM, UPPER_ARM, length);
        double claw = Math.atan2(target.y - Math.sin(pitch) * length, target.horizontalDistance() - Math.cos(pitch) * length);

        float base = (float) Math.toDegrees(Math.atan2(target.x, target.z)) + 180;
        return new ArmAngles(base, (float) Math.toDegrees(lower), (float) Math.toDegrees(upper),
                (float) -(Math.toDegrees(lower + upper - claw) + 135));
    }

    private static double corner(double a, double b, double opposite) {
        return Math.acos(Mth.clamp((a * a + b * b - opposite * opposite) / (2 * a * b), -1, 1));
    }
}
