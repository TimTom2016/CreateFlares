package com.timtom2016.create_flares.content;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.timtom2016.create_flares.AdvancementHelper;
import com.timtom2016.create_flares.Config;
import com.timtom2016.create_flares.CreateFlares;
import com.timtom2016.create_flares.ModTags;
import net.createmod.catnip.lang.Lang;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FlareStackBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    private static final int BURN_INTERVAL = 20;
    public SmartFluidTankBehaviour tank;

    public FlareStackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(BURN_INTERVAL - 1);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, Config.TANK_CAPACITY.get()).forbidExtraction();
        tank.getPrimaryHandler().setValidator(FlareStackBlockEntity::canBurn);
        behaviours.add(tank);
    }

    private static boolean canBurn(FluidStack stack) {
        return switch (Config.DENIED_FLUIDS.get()) {
            case ALL -> false;
            case TAG -> !stack.is(ModTags.NOT_BURNABLE);
            case NONE -> true;
        };
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && (!level.isClientSide || isVirtual()) && isBurning()) {
            FluidStack drained = tank.getPrimaryHandler().drain(Config.BURN_PER_TICK.get() * BURN_INTERVAL, IFluidHandler.FluidAction.EXECUTE);
            ItemStack bucket = FluidUtil.getFilledBucket(drained);
            AdvancementHelper.forNearbyPlayers(level, worldPosition, player -> CreateFlares.FLUID_BURNED.get().trigger(player, bucket));
            SootCollectorBlockEntity collector = getSootCollector();
            if (collector != null && !level.isClientSide)
                collector.addSoot(drained.getAmount());
        }
    }

    private @Nullable SootCollectorBlockEntity getSootCollector() {
        assert level != null;
        BlockEntity entity = level.getBlockEntity(worldPosition.above(2));
        if (entity instanceof SootCollectorBlockEntity collector) {
            return collector;
        }
        return null;
    }


    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, tank.getCapability());
        if (isBurning())
            Lang.builder(CreateFlares.MODID)
                    .translate("goggles.burning", Config.BURN_PER_TICK.get())
                    .style(ChatFormatting.GOLD)
                    .forGoggles(tooltip, 1);
        return true;
    }

    public boolean isBurning() {
        return !tank.getPrimaryHandler().isEmpty();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 1, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && isBurning()) {
            spawnParticles();
            playSounds();
        }
    }

    private void spawnParticles() {
        RandomSource random = level.random;
        boolean hasCollector = getSootCollector() != null;
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + (hasCollector ? 2.75 : 2);
        double z = worldPosition.getZ() + 0.5;

        if (random.nextInt(4) == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = 0.125 + random.nextDouble() * 0.125;
            level.addParticle(ParticleTypes.FLAME,
                    x + Math.cos(angle) * radius, y + (random.nextDouble() - 0.5) * 0.125, z + Math.sin(angle) * radius,
                    0, 0.03125, 0);
        }

        if (Config.SHOW_SMOKE.get() && random.nextFloat() < (hasCollector ? 0.05f : 0.11f)) {
            int count = random.nextInt(2) + 2;
            for (int i = 0; i < count; i++)
                level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                        x + (random.nextDouble() - 0.5) * 0.3, y + 0.1 + random.nextDouble() * 0.5, z + (random.nextDouble() - 0.5) * 0.3,
                        0, 0.07, 0);
        }
    }

    private void playSounds() {
        RandomSource random = level.random;
        float volume = Config.SOUND_VOLUME.get().floatValue();
        if (volume > 0 && random.nextInt(40) == 0)
            level.playLocalSound(worldPosition.above(), CreateFlares.FLARE_ROAR.get(), SoundSource.BLOCKS,
                    volume * (0.5f + random.nextFloat()), random.nextFloat() * 0.7f + 0.6f, false);
    }


}
