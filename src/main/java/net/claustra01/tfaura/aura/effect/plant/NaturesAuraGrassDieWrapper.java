package net.claustra01.tfaura.aura.effect.plant;

import de.ellpeck.naturesaura.ModConfig;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import de.ellpeck.naturesaura.api.aura.type.IAuraType;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Keeps Nature's Aura's grass die behavior for vanilla blocks but leaves TFC/TFAura plants to the TFC decay effect.
 */
public final class NaturesAuraGrassDieWrapper implements IDrainSpotEffect {
    public static final ResourceLocation NAME = ResourceLocation.fromNamespaceAndPath(NaturesAuraAPI.MOD_ID, "grass_die");
    private int amount;
    private int dist;

    @Override
    public ActiveType isActiveHere(Player player, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura) {
        if (!calcValues(player.level(), spot, spotAura)) {
            return ActiveType.INACTIVE;
        }
        if (player.distanceToSqr(spot.getX(), spot.getY(), spot.getZ()) > dist * dist) {
            return ActiveType.INACTIVE;
        }
        return ActiveType.ACTIVE;
    }

    @Override
    public ItemStack getDisplayIcon() {
        return new ItemStack(ModBlocks.DECAYED_LEAVES);
    }

    @Override
    public void update(Level level, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura, IAuraChunk.DrainSpot drainSpot) {
        if (!calcValues(level, spot, spotAura)) {
            return;
        }

        for (int i = amount / 2 + level.random.nextInt(amount / 2); i >= 0; i--) {
            final BlockPos target = BlockPos.containing(
                spot.getX() + level.random.nextGaussian() * dist,
                spot.getY() + level.random.nextGaussian() * dist,
                spot.getZ() + level.random.nextGaussian() * dist
            );
            if (target.distSqr(spot) > dist * dist || !level.isLoaded(target)) {
                continue;
            }

            final BlockState state = level.getBlockState(target);
            final Block block = state.getBlock();
            if (isTfcTarget(state)) {
                continue;
            }

            final BlockState replacement;
            if (block instanceof LeavesBlock) {
                replacement = ModBlocks.DECAYED_LEAVES.defaultBlockState();
            } else if (block instanceof GrassBlock) {
                replacement = Blocks.COARSE_DIRT.defaultBlockState();
            } else if (block instanceof BushBlock) {
                replacement = Blocks.AIR.defaultBlockState();
            } else if (block == ModBlocks.NETHER_GRASS) {
                replacement = Blocks.NETHERRACK.defaultBlockState();
            } else {
                continue;
            }
            level.setBlockAndUpdate(target, replacement);
        }
    }

    @Override
    public ResourceLocation getName() {
        return NAME;
    }

    public static boolean isTfcTarget(BlockState state) {
        return TFCPlantEffect.isTfcPlantBlock(state.getBlock());
    }

    @Override
    public boolean appliesHere(LevelChunk chunk, IAuraChunk auraChunk, IAuraType type) {
        return Boolean.TRUE.equals(ModConfig.instance.grassDieEffect.get())
            && (type.isSimilar(NaturesAuraAPI.TYPE_OVERWORLD) || type.isSimilar(NaturesAuraAPI.TYPE_NETHER));
    }

    private boolean calcValues(Level level, BlockPos spot, Integer spotAura) {
        if (spotAura >= 0) {
            return false;
        }

        final Pair<Integer, Integer> auraAndSpots = IAuraChunk.getAuraAndSpotAmountInArea(level, spot, 50);
        final int aura = auraAndSpots.getLeft();
        if (aura >= 0) {
            return false;
        }

        amount = Math.min(300, Mth.ceil(Math.abs(aura) / 100_000.0F / Math.max(1, auraAndSpots.getRight())));
        if (amount <= 1) {
            return false;
        }

        dist = Mth.clamp(Math.abs(aura) / 75_000, 5, 75);
        return true;
    }
}
