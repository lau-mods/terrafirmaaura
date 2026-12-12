package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.registry.ModWoods;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.claustra01.tfaura.wood.AncientSaplingBlock;
import net.claustra01.tfaura.wood.AncientSaplingBlockEntity;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blocks.wood.LogBlock;
import net.dries007.tfc.common.blocks.wood.BranchDirection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AncientSaplingGameTest {
    private AncientSaplingGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void ancientSaplingGrowsAfterEightTfCDays(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final AncientSaplingBlock sapling = TFAuraWoodBlocks.ANCIENT_SAPLING.get();
        final BlockState saplingState = sapling.defaultBlockState();

        helper.assertTrue(sapling.getTicksToGrow() >= 8L * 24000L,
            "Ancient sapling grows before eight TFC days");

        final BlockPos grassPos = helper.absolutePos(new BlockPos(1, 1, 1));
        final BlockPos sandPos = helper.absolutePos(new BlockPos(2, 1, 2));
        clearArea(level, grassPos);
        clearArea(level, sandPos);
        level.setBlock(grassPos.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        level.setBlock(sandPos.below(), Blocks.SAND.defaultBlockState(), 3);
        helper.assertTrue(saplingState.canSurvive(level, grassPos), "Ancient sapling cannot survive on TFC soil");
        helper.assertTrue(!saplingState.canSurvive(level, sandPos), "Ancient sapling must reject sand");

        helper.assertTrue(TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get().getPotted() == sapling,
            "Potted ancient sapling does not contain the ancient sapling");

        level.setBlock(grassPos, saplingState, 3);
        sapling.setPlacedBy(level, grassPos, saplingState, null, net.minecraft.world.item.ItemStack.EMPTY);
        final AncientSaplingBlockEntity blockEntity = level
            .getBlockEntity(grassPos, TFAuraBlockEntities.TICK_COUNTER.get()).orElse(null);
        helper.assertTrue(blockEntity != null, "Ancient sapling is missing its growth counter");
        blockEntity.increaseCounter(8L * 24000L);
        helper.assertTrue(blockEntity.getTicksSinceUpdate() >= 8L * 24000L,
            "Ancient sapling growth counter did not advance");

        final CompoundTag saved = new CompoundTag();
        blockEntity.saveAdditional(saved, level.registryAccess());
        final AncientSaplingBlockEntity loaded = new AncientSaplingBlockEntity(grassPos, saplingState);
        loaded.loadAdditional(saved, level.registryAccess());
        helper.assertTrue(loaded.getLastUpdateTick() == blockEntity.getLastUpdateTick(),
            "Ancient sapling growth time was not saved");

        final boolean grown = ModWoods.ANCIENT.tree().growTree(level, level.getChunkSource().getGenerator(),
            grassPos, saplingState, RandomSource.create(1L));
        helper.assertTrue(grown, "Ancient sapling did not grow into a tree");
        helper.assertTrue(hasTrunk(level, grassPos, 10), "Grown tree is missing a downward ancient trunk");
        helper.assertTrue(level.getServer().registryAccess().registryOrThrow(Registries.PLACED_FEATURE).keySet().stream()
                .noneMatch(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID) && id.getPath().contains("tree")),
            "Ancient trees must not have a natural placed feature");
        helper.succeed();
    }

    private static void clearArea(ServerLevel level, BlockPos center) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 0; y <= 10; y++) {
                    level.setBlock(center.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static boolean hasTrunk(ServerLevel level, BlockPos center, int height) {
        for (int y = 0; y <= height; y++) {
            final BlockState state = level.getBlockState(center.above(y));
            if (state.getBlock() == TFAuraWoodBlocks.ANCIENT_LOG.get()
                && state.hasProperty(LogBlock.BRANCH_DIRECTION)
                && state.getValue(LogBlock.BRANCH_DIRECTION) == BranchDirection.DOWN) {
                return true;
            }
        }
        return false;
    }
}
