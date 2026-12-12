package net.claustra01.tfaura.aura.effect.plant;

import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import net.claustra01.tfaura.TerraFirmaAura;
import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blockentities.TickingPlantBlockEntity;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.crop.DefaultCropBlock;
import net.dries007.tfc.common.blocks.plant.TFCBambooSaplingBlock;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeSaplingBlock;
import net.dries007.tfc.common.blocks.soil.IDirtBlock;
import net.dries007.tfc.common.blocks.soil.IGrassBlock;
import net.dries007.tfc.common.blocks.wood.TFCSaplingBlock;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Surplus aura advances TFC saplings, fruit saplings, bamboo saplings, crops, grass and tagged TFC plants. Vanilla
 * plants keep using Nature's Aura's own plant boost, and the golden and decayed leaves are never targets.
 */
public class TFCPlantBoostEffect extends TFCPlantEffect {
    public static final ResourceLocation NAME = TerraFirmaAura.id("tfc_plant_boost");

    @Override
    public IDrainSpotEffect.ActiveType isActiveHere(Player player, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura) {
        return calcPositiveValues(player.level(), spot, spotAura)
            ? displayType(player, spot, NAME, NATURES_AURA_PLANT_BOOST)
            : IDrainSpotEffect.ActiveType.INACTIVE;
    }

    @Override
    public ItemStack getDisplayIcon() {
        return new ItemStack(Items.WHEAT_SEEDS);
    }

    @Override
    public void update(Level level, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura, IAuraChunk.DrainSpot drainSpot) {
        if (!(level instanceof ServerLevel serverLevel) || !calcPositiveValues(level, spot, spotAura)) {
            return;
        }

        final RandomSource random = level.random;
        int attempts = randomAttempts(level);
        while (attempts-- >= 0) {
            final BlockPos target = findNearbyTarget(level, spot, random, (state, pos) -> isBoostTarget(level, state, pos));
            if (target != null && !isInhibitedByPowder(level, target, NAME, NATURES_AURA_PLANT_BOOST)
                && boost(serverLevel, target, spot, random)) {
                drainAura(level, target, spot, auraCost());
            }
        }
    }

    @Override
    public ResourceLocation getName() {
        return NAME;
    }

    private boolean isBoostTarget(Level level, BlockState state, BlockPos pos) {
        final Block block = state.getBlock();
        if (block instanceof TFCSaplingBlock || block instanceof FruitTreeSaplingBlock || block instanceof TFCBambooSaplingBlock) {
            return true;
        }
        if (block instanceof CropBlock && level.getBlockEntity(pos) instanceof CropBlockEntity) {
            return true;
        }
        if (block instanceof IGrassBlock) {
            return true;
        }
        if (block instanceof IDirtBlock) {
            return effectTier() >= 2 && canBecomeGrass(level, state, pos);
        }
        return isSupportedNatureBlock(state);
    }

    protected boolean boost(ServerLevel level, BlockPos pos, BlockPos spot, RandomSource random) {
        final BlockState state = level.getBlockState(pos);
        final Block block = state.getBlock();

        if (block instanceof TFCSaplingBlock) {
            if (level.getBlockEntity(pos) instanceof TickCounterBlockEntity counter) {
                counter.increaseCounter(saplingBoostTicks());
            }
            return runRandomTicks(level, pos, state, random, saplingRandomTickAttempts());
        }

        if (block instanceof FruitTreeSaplingBlock) {
            TickingPlantBlockEntity.addTicks(level, pos, saplingBoostTicks());
            return runRandomTicks(level, pos, state, random, Math.max(1, stagedRandomTickAttempts()));
        }

        if (block instanceof TFCBambooSaplingBlock) {
            return runRandomTicks(level, pos, state, random, stagedRandomTickAttempts());
        }

        if (block instanceof CropBlock crop && level.getBlockEntity(pos) instanceof CropBlockEntity cropEntity) {
            return boostCrop(level, pos, state, crop, cropEntity);
        }

        if (block instanceof CropBlock) {
            return false;
        }

        if (block instanceof IGrassBlock) {
            return runRandomTicks(level, pos, state, random, stagedRandomTickAttempts() + 1);
        }

        if (effectTier() >= 2 && block instanceof IDirtBlock dirt && canBecomeGrass(level, state, pos)) {
            return level.setBlockAndUpdate(pos, dirt.getGrass());
        }

        if (isSupportedNatureBlock(state)) {
            return runRandomTicks(level, pos, state, random, stagedRandomTickAttempts());
        }

        return false;
    }

    private boolean boostCrop(ServerLevel level, BlockPos pos, BlockState state, CropBlock crop, CropBlockEntity cropEntity) {
        final float beforeGrowth = cropEntity.getGrowth();
        final BlockState beforeState = level.getBlockState(pos);
        final long now = Calendars.get(level).getTicks();
        adjustCropGrowthTime(cropEntity, now);
        crop.growthTick(level, pos, state, cropEntity);

        final BlockState afterState = level.getBlockState(pos);
        if (cropEntity.getGrowth() > beforeGrowth || !afterState.equals(beforeState)) {
            return true;
        }

        if (crop instanceof DefaultCropBlock && crop.getGrowthLimit(level, pos, state) > 0.0F && cropEntity.getGrowth() < 1.0F) {
            final float boostedGrowth = Math.min(1.0F, cropEntity.getGrowth() + directCropBoost());
            cropEntity.setGrowth(boostedGrowth);
            cropEntity.setYield(Math.max(cropEntity.getYield(), boostedGrowth * 0.5F));
            final int age = boostedGrowth >= 1.0F ? crop.getMaxAge() : Mth.floor(boostedGrowth * crop.getMaxAge());
            level.setBlockAndUpdate(pos, state.setValue(crop.getAgeProperty(), Mth.clamp(age, 0, crop.getMaxAge())));
            return true;
        }

        return false;
    }

    protected long adjustCropGrowthTime(CropBlockEntity cropEntity, long now) {
        final long adjusted = Math.min(cropEntity.getLastGrowthTick(), now - cropBoostTicks());
        cropEntity.setLastGrowthTick(adjusted);
        return adjusted;
    }

    private boolean runRandomTicks(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, int attempts) {        for (int i = 0; i < attempts && level.getBlockState(pos).getBlock() == state.getBlock(); i++) {
            level.getBlockState(pos).randomTick(level, pos, random);
        }
        return !level.getBlockState(pos).equals(state);
    }

    protected boolean canBecomeGrass(Level level, BlockState state, BlockPos pos) {
        if (!(state.getBlock() instanceof IDirtBlock dirt)) {
            return false;
        }

        final BlockState grassState = dirt.getGrass();
        if (!(grassState.getBlock() instanceof IGrassBlock grass) || !grass.canPropagate(grassState, level, pos)) {
            return false;
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(pos.relative(direction)).getBlock() instanceof IGrassBlock) {
                return true;
            }
        }

        return level.getBlockState(pos.above()).getBlock() instanceof IGrassBlock;
    }

    protected long saplingBoostTicks() {
        return Mth.clamp((long) (24_000L * effectIntensity()), 6_000L, 240_000L);
    }

    protected long cropBoostTicks() {
        return Mth.clamp((long) (18_000L * effectIntensity()), 6_000L, 336_000L);
    }

    protected int saplingRandomTickAttempts() {
        return Mth.clamp(stagedRandomTickAttempts() + effectTier(), 1, 12);
    }

    protected float directCropBoost() {
        return Mth.clamp(0.04F * effectIntensity(), 0.02F, 0.35F);
    }

    protected int auraCost() {
        return switch (effectTier()) {
            case 1 -> 2_500;
            case 2 -> 4_000;
            case 3 -> 5_500;
            default -> 0;
        };
    }
}
