package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DecayedLeavesGameTest {
    private DecayedLeavesGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void decayedLeavesVanishWithoutResources(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos origin = helper.absolutePos(new BlockPos(0, 0, 0));

        helper.assertTrue(TFAuraWoodBlocks.ANCIENT_LEAVES.get().getFallenLeaves() == null,
            "Ancient leaves generate fallen leaves");
        helper.assertTrue(TFAuraWoodBlocks.ANCIENT_LEAVES.get().getFallenTwig() == null,
            "Ancient leaves generate twigs");
        helper.assertTrue(TFAuraWoodBlocks.GOLDEN_LEAVES.get().getFallenLeaves() == null,
            "Golden leaves generate fallen leaves");
        helper.assertTrue(TFAuraWoodBlocks.GOLDEN_LEAVES.get().getFallenTwig() == null,
            "Golden leaves generate twigs");
        helper.assertTrue(TFAuraWoodBlocks.DECAYED_LEAVES.get().getFallenLeaves() == null,
            "Decayed leaves generate fallen leaves");
        helper.assertTrue(TFAuraWoodBlocks.DECAYED_LEAVES.get().getFallenTwig() == null,
            "Decayed leaves generate twigs");

        final BlockPos ancientLogPos = origin.offset(0, 0, 0);
        final BlockPos ancientLeafPos = ancientLogPos.above();
        level.setBlockAndUpdate(ancientLogPos, TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
        level.setBlockAndUpdate(ancientLeafPos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());

        final BlockPos goldenLogPos = origin.offset(3, 0, 0);
        final BlockPos goldenLeafPos = goldenLogPos.above();
        level.setBlockAndUpdate(goldenLogPos, TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
        level.setBlockAndUpdate(goldenLeafPos, TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState()
            .setValue(GoldenLeavesBlock.STAGE, 1));

        final BlockPos decayedPos = origin.offset(6, 0, 0);
        level.setBlockAndUpdate(decayedPos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(decayedPos, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());

        level.removeBlock(ancientLogPos, false);
        level.removeBlock(goldenLogPos, false);

        helper.runAfterDelay(3, () -> {
            removeUnsupportedLeaf(level, ancientLeafPos);
            removeUnsupportedLeaf(level, goldenLeafPos);
            helper.assertTrue(level.getBlockState(ancientLeafPos).isAir(),
                "Ancient leaves stayed after their log support was removed");
            helper.assertTrue(level.getBlockState(goldenLeafPos).isAir(),
                "Golden leaves stayed after their log support was removed");

            level.getBlockState(decayedPos).randomTick(level, decayedPos, RandomSource.create(0));
            helper.assertTrue(level.getBlockState(decayedPos).isAir(), "Decayed leaves did not vanish on a random tick");

            final AABB area = new AABB(ancientLogPos).minmax(new AABB(decayedPos)).inflate(2.0D);
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, area).isEmpty(),
                "Decaying leaves produced item resources");

            final Block decayed = TFAuraWoodBlocks.DECAYED_LEAVES.get();
            final BlockState decayedState = decayed.defaultBlockState();
            final BlockPos lootPos = decayedPos.above();
            final LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, BuiltInRegistries.BLOCK.getKey(decayed).withPrefix("blocks/")));
            helper.assertTrue(countItems(table, lootParams(level, lootPos, decayedState, ItemStack.EMPTY), 1) == 0,
                "Decayed leaves dropped themselves without shears");
            helper.assertTrue(countItems(table, lootParams(level, lootPos, decayedState, new ItemStack(Items.SHEARS)), 1) == 1,
                "Decayed leaves did not drop themselves when sheared");
            helper.succeed();
        });
    }

    private static void removeUnsupportedLeaf(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        for (int seed = 0; seed < 20 && !state.isAir(); seed++) {
            state.randomTick(level, pos, RandomSource.create(seed));
            state = level.getBlockState(pos);
        }
    }

    private static LootParams lootParams(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        return new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.BLOCK_STATE, state)
            .withParameter(LootContextParams.TOOL, tool)
            .create(LootContextParamSets.BLOCK);
    }

    private static int countItems(LootTable table, LootParams params, int seeds) {
        int count = 0;
        for (int seed = 0; seed < seeds; seed++) {
            for (ItemStack stack : table.getRandomItems(params, RandomSource.create(seed))) {
                if (stack.is(TFAuraWoodBlocks.DECAYED_LEAVES.get().asItem())) {
                    count++;
                }
            }
        }
        return count;
    }
}
