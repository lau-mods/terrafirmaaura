package net.claustra01.tfaura.leaves;

import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.util.registry.RegistryWood;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Leaves left behind by a depleted ancient leaf. They keep the TFC leaf rules but vanish on a random tick without
 * producing any resource.
 */
public class DecayedLeavesBlock extends TFCLeavesBlock {
    public DecayedLeavesBlock(ExtendedProperties properties, RegistryWood wood) {
        super(properties, wood, null, null);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }
}
