package com.timtom2016.create_flares.mixin;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ArmInteractionPoint.class)
public interface ArmInteractionPointAccessor {
    @Invoker("getInteractionPositionVector")
    Vec3 create_flares$getPosition();
}
