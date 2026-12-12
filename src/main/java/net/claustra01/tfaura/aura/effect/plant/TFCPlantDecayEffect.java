package net.claustra01.tfaura.aura.effect.plant;

import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.GoldenLeavesTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blockentities.TickingPlantBlockEntity;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.plant.TFCBambooSaplingBlock;
import net.dries007.tfc.common.blocks.plant.fruit.FruitTreeSaplingBlock;
import net.dries007.tfc.common.blocks.soil.IGrassBlock;
import net.dries007.tfc.common.blocks.wood.TFCSaplingBlock;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Aura deficits slow crops, reset saplings and kill grass or tagged TFC plants. Leaves become decayed leaves first so
 * the existing decayed leaf random tick removes them without producing resources.
 */
public class TFCPlantDecayEffect extends TFCPlantEffect {
    public static final ResourceLocation NAME = TerraFirmaAura.id("tfc_plant_decay");

    @Override
    public IDrainSpotEffect.ActiveType isActiveHere(Player player, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura) {
        return calcNegativeValues(player.level(), spot, spotAura)
            ? displayType(player, spot, NAME, NATURES_AURA_GRASS_DIE)
            : IDrainSpotEffect.ActiveType.INACTIVE;
    }

    @Override
    public ItemStack getDisplayIcon() {
        return new ItemStack(TFAuraWoodBlocks.DECAYED_LEAVES.get());
    }

    @Override
    public void update(Level level, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura, IAuraChunk.DrainSpot drainSpot) {
        if (level.isClientSide || !calcNegativeValues(level, spot, spotAura)) {
            return;
        }

        final RandomSource random = level.random;
        int attempts = randomAttempts(level);
        while (attempts-- >= 0) {
            final BlockPos target = findNearbyTarget(level, spot, random, this::isDecayTarget);
            if (target != null && !isInhibitedByPowder(level, target, NAME, NATURES_AURA_GRASS_DIE)) {
                decay(level, target, random);
            }
        }
    }

    @Override
    public ResourceLocation getName() {
        return NAME;
    }

    protected boolean isDecayTarget(BlockState state, BlockPos pos) {
        final Block block = state.getBlock();
        return block instanceof TFCSaplingBlock
            || block instanceof FruitTreeSaplingBlock
            || block instanceof TFCBambooSaplingBlock
            || block instanceof CropBlock
            || block instanceof IGrassBlock
            || isSupportedNatureBlock(state);
    }

    protected void decay(Level level, BlockPos pos, RandomSource random) {
        final BlockState state = level.getBlockState(pos);
        final Block block = state.getBlock();

        if (block instanceof IGrassBlock grass) {
            if (random.nextFloat() < grassDieChance()) {
                level.setBlockAndUpdate(pos, grass.getDirt());
            }
            return;
        }

        if (block instanceof CropBlock crop && level.getBlockEntity(pos) instanceof CropBlockEntity cropEntity) {
            final long now = Calendars.get(level).getTicks();
            cropEntity.setLastGrowthTick(now);
            final float growth = Math.max(0.0F, cropEntity.getGrowth() - cropDecayAmount());
            cropEntity.setGrowth(growth);

            if (random.nextFloat() < deadCropChance()) {
                crop.die(level, pos, state, growth >= 1.0F);
            } else {
                syncCropAge(level, pos, state, crop, growth);
            }
            return;
        }

        if (block instanceof CropBlock) {
            return;
        }

        if (block instanceof TFCSaplingBlock) {
            if (level.getBlockEntity(pos) instanceof TickCounterBlockEntity counter) {
                counter.resetCounter();
            }
            if (random.nextFloat() < saplingDisappearanceChance()) {
                level.destroyBlock(pos, false);
            }
            return;
        }

        if (block instanceof FruitTreeSaplingBlock) {
            TickingPlantBlockEntity.reset(level, pos);
            if (random.nextFloat() < saplingDisappearanceChance()) {
                level.destroyBlock(pos, false);
            }
            return;
        }

        if (block instanceof TFCBambooSaplingBlock) {
            if (random.nextFloat() < saplingDisappearanceChance()) {
                level.destroyBlock(pos, false);
            }
            return;
        }

        if (isLeafDecayTarget(state)) {
            level.setBlockAndUpdate(pos, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());
            return;
        }

        if (isSupportedNatureBlock(state) && random.nextFloat() < genericPlantDisappearanceChance(state)) {
            level.destroyBlock(pos, false);
        }
    }

    private void syncCropAge(Level level, BlockPos pos, BlockState state, CropBlock crop, float growth) {
        final int age = growth >= 1.0F ? crop.getMaxAge() : Mth.floor(growth * crop.getMaxAge());
        level.setBlockAndUpdate(pos, state.setValue(crop.getAgeProperty(), Mth.clamp(age, 0, crop.getMaxAge())));
    }

    protected float grassDieChance() {
        return switch (effectTier()) {
            case 2 -> 0.03F;
            case 3 -> Mth.clamp(0.25F * effectIntensity(), 0.25F, 0.85F);
            default -> 0.0F;
        };
    }

    protected float cropDecayAmount() {
        return switch (effectTier()) {
            case 1 -> 0.015F;
            case 2 -> Mth.clamp(0.05F * effectIntensity(), 0.03F, 0.12F);
            case 3 -> Mth.clamp(0.12F * effectIntensity(), 0.08F, 0.35F);
            default -> 0.0F;
        };
    }

    protected float deadCropChance() {
        return switch (effectTier()) {
            case 2 -> Mth.clamp(0.04F * effectIntensity(), 0.03F, 0.12F);
            case 3 -> Mth.clamp(0.18F * effectIntensity(), 0.12F, 0.75F);
            default -> 0.0F;
        };
    }

    protected float saplingDisappearanceChance() {
        return switch (effectTier()) {
            case 2 -> 0.02F;
            case 3 -> Mth.clamp(0.12F * effectIntensity(), 0.08F, 0.65F);
            default -> 0.0F;
        };
    }

    protected float genericPlantDisappearanceChance(BlockState state) {
        if (isLeafDecayTarget(state)) {
            return 0.0F;
        }
        if (state.is(BlockTags.SAPLINGS)) {
            return saplingDisappearanceChance();
        }
        return switch (effectTier()) {
            case 2 -> 0.02F;
            case 3 -> Mth.clamp(0.1F * effectIntensity(), 0.08F, 0.55F);
            default -> 0.0F;
        };
    }

    protected boolean isLeafDecayTarget(BlockState state) {
        return isSupportedNatureBlock(state)
            && (state.is(BlockTags.LEAVES)
                || state.is(GoldenLeavesTags.CONVERTIBLE)
                || state.is(TFCTags.Blocks.SEASONAL_LEAVES)
                || state.is(TFCTags.Blocks.FRUIT_TREE_LEAVES));
    }
}
