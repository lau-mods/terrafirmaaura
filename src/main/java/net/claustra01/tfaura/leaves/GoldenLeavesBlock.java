package net.claustra01.tfaura.leaves;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.util.registry.RegistryWood;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

/**
 * Golden leaves keep the TFC leaf support, fluid logging and movement rules. The stage advances on random ticks,
 * spreads to convertible leaves from stage two, and emits aura particles at the final stage.
 */
public class GoldenLeavesBlock extends TFCLeavesBlock {
    public static final int HIGHEST_STAGE = 3;
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, HIGHEST_STAGE);
    private static final int GOLD_COLOR = 15924992;
    private static final Set<String> CONVERTIBLE_NAMESPACES = Set.of("tfc", TerraFirmaAura.MOD_ID, "afc", "tfcoverdims");

    public GoldenLeavesBlock(ExtendedProperties properties, RegistryWood wood) {
        super(properties, wood, null, null);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STAGE);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STAGE) == HIGHEST_STAGE && random.nextFloat() >= 0.75F) {
            NaturesAuraAPI.instance().spawnMagicParticle(
                pos.getX() + random.nextFloat(),
                pos.getY() + random.nextFloat(),
                pos.getZ() + random.nextFloat(),
                0.0D,
                0.0D,
                0.0D,
                GOLD_COLOR,
                0.5F + random.nextFloat(),
                50,
                0.0F,
                false,
                true
            );
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        final BlockState current = level.getBlockState(pos);
        if (!current.is(this)) {
            return;
        }

        final int stage = current.getValue(STAGE);
        if (stage < HIGHEST_STAGE) {
            level.setBlockAndUpdate(pos, current.setValue(STAGE, stage + 1));
        }
        if (stage > 1) {
            final BlockPos target = pos.relative(Direction.getRandom(random));
            if (level.isLoaded(target)) {
                convert(level, target);
            }
        }
    }

    public static boolean convert(Level level, BlockPos pos) {
        final BlockState state = level.getBlockState(pos);
        if (!isConvertible(state)) {
            return false;
        }
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, convertState(state));
        }
        return true;
    }

    public static boolean isConvertible(BlockState state) {
        final Block block = state.getBlock();
        if (block instanceof GoldenLeavesBlock || block instanceof DecayedLeavesBlock) {
            return false;
        }
        return state.is(GoldenLeavesTags.CONVERTIBLE)
            || (state.is(BlockTags.LEAVES)
                && CONVERTIBLE_NAMESPACES.contains(BuiltInRegistries.BLOCK.getKey(block).getNamespace()));
    }

    private static BlockState convertState(BlockState source) {
        BlockState result = TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState();
        for (Property<?> property : result.getProperties()) {
            if (property != STAGE && source.hasProperty(property)) {
                result = copyProperty(source, result, property);
            }
        }
        return result.setValue(STAGE, 0);
    }

    private static <T extends Comparable<T>> BlockState copyProperty(BlockState source, BlockState target, Property<T> property) {
        return target.setValue(property, source.getValue(property));
    }
}
