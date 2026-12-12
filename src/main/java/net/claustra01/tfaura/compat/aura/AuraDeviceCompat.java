package net.claustra01.tfaura.compat.aura;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.dries007.tfc.common.blocks.DecorationBlockHolder;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.Rock.BlockType;
import net.dries007.tfc.common.entities.TFCEntities;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/**
 * Extends the public Nature's Aura conversion and projectile tables with TFC content. Both the Botanist's Pickaxe
 * and the Swamp Homi read the conversion table, so a single registration covers mossification and its reverse.
 */
public final class AuraDeviceCompat {
    private static final int THROWN_JAVELIN_AURA = 30_000;
    private static final int GLOW_ARROW_AURA = 45_000;

    private AuraDeviceCompat() {
    }

    public static void register() {
        registerMossConversions();
        NaturesAuraAPI.PROJECTILE_GENERATIONS.put(TFCEntities.THROWN_JAVELIN.get(), THROWN_JAVELIN_AURA);
        NaturesAuraAPI.PROJECTILE_GENERATIONS.put(TFCEntities.GLOW_ARROW.get(), GLOW_ARROW_AURA);
    }

    private static void registerMossConversions() {
        for (Rock rock : Rock.VALUES) {
            registerRockMossPair(rock, BlockType.COBBLE, BlockType.MOSSY_COBBLE);
            registerRockMossPair(rock, BlockType.BRICKS, BlockType.MOSSY_BRICKS);
        }
    }

    private static void registerRockMossPair(Rock rock, BlockType cleanType, BlockType mossyType) {
        final Map<BlockType, TFCBlocks.Id<Block>> blocks = TFCBlocks.ROCK_BLOCKS.get(rock);
        if (blocks != null) {
            registerMossConversion(blocks.get(cleanType), blocks.get(mossyType));
        }

        final Map<BlockType, DecorationBlockHolder> decorations = TFCBlocks.ROCK_DECORATIONS.get(rock);
        if (decorations != null) {
            final DecorationBlockHolder clean = decorations.get(cleanType);
            final DecorationBlockHolder mossy = decorations.get(mossyType);
            if (clean != null && mossy != null) {
                registerMossConversion(clean.slab(), mossy.slab());
                registerMossConversion(clean.stair(), mossy.stair());
                registerMossConversion(clean.wall(), mossy.wall());
            }
        }
    }

    private static void registerMossConversion(TFCBlocks.Id<? extends Block> clean, TFCBlocks.Id<? extends Block> mossy) {
        if (clean == null || mossy == null) {
            return;
        }
        registerMossConversion(clean.get(), mossy.get());
    }

    private static void registerMossConversion(Block clean, Block mossy) {
        for (BlockState cleanState : clean.getStateDefinition().getPossibleStates()) {
            final BlockState mossyState = mossy.withPropertiesOf(cleanState);
            if (!NaturesAuraAPI.BOTANIST_PICKAXE_CONVERSIONS.containsKey(cleanState)) {
                NaturesAuraAPI.BOTANIST_PICKAXE_CONVERSIONS.put(cleanState, mossyState);
            }
        }
    }
}