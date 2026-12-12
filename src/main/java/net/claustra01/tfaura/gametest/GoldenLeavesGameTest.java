package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.event.GoldenLeafEvents;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GoldenLeavesGameTest {
    private GoldenLeavesGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void goldenFiberConvertsAndPropagates(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos origin = helper.absolutePos(new BlockPos(0, 0, 0));
        final Block golden = TFAuraWoodBlocks.GOLDEN_LEAVES.get();
        final Block tfcOakLeaves = BuiltInRegistries.BLOCK.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "wood/leaves/oak"));

        final BlockPos oakPos = origin.offset(1, 0, 0);
        final BlockPos ancientPos = origin.offset(2, 0, 0);
        final BlockPos stonePos = origin.offset(3, 0, 0);
        final BlockPos decayedPos = origin.offset(4, 0, 0);
        final BlockPos goldenPos = origin.offset(5, 0, 0);

        level.setBlockAndUpdate(oakPos, tfcOakLeaves.defaultBlockState());
        level.setBlockAndUpdate(ancientPos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());
        level.setBlockAndUpdate(stonePos, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(decayedPos, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());
        level.setBlockAndUpdate(goldenPos, golden.defaultBlockState());

        final ItemStack fiber = new ItemStack(ModItems.GOLD_FIBER);
        useFiber(helper, player, oakPos, fiber, true);
        assertGolden(helper, level, oakPos, 0);
        helper.assertTrue(fiber.getCount() == 0, "Using gold fiber did not consume one item");

        fiber.setCount(1);
        useFiber(helper, player, ancientPos, fiber, true);
        assertGolden(helper, level, ancientPos, 0);
        helper.assertTrue(fiber.getCount() == 0, "Using gold fiber on ancient leaves did not consume one item");

        fiber.setCount(1);
        useFiber(helper, player, stonePos, fiber, false);
        helper.assertTrue(level.getBlockState(stonePos).is(Blocks.STONE), "Gold fiber converted stone");
        helper.assertTrue(fiber.getCount() == 1, "Gold fiber was consumed on stone");

        fiber.setCount(1);
        useFiber(helper, player, decayedPos, fiber, true);
        helper.assertTrue(level.getBlockState(decayedPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()),
            "Gold fiber converted decayed leaves");
        helper.assertTrue(fiber.getCount() == 1, "Gold fiber was consumed on decayed leaves");
        assertNatureAuraFiberLeavesBlockUnchanged(helper, level, player, decayedPos,
            TFAuraWoodBlocks.DECAYED_LEAVES.get());

        fiber.setCount(1);
        useFiber(helper, player, goldenPos, fiber, true);
        helper.assertTrue(level.getBlockState(goldenPos).is(golden), "Gold fiber converted golden leaves again");
        helper.assertTrue(fiber.getCount() == 1, "Gold fiber was consumed on golden leaves");
        assertNatureAuraFiberLeavesBlockUnchanged(helper, level, player, goldenPos, golden);

        final BlockPos stagePos = origin.offset(0, 2, 0);
        level.setBlockAndUpdate(stagePos, golden.defaultBlockState()
            .setValue(GoldenLeavesBlock.PERSISTENT, true));
        for (int expectedStage = 1; expectedStage <= GoldenLeavesBlock.HIGHEST_STAGE; expectedStage++) {
            randomTick(level, stagePos, expectedStage);
            final BlockState state = level.getBlockState(stagePos);
            helper.assertTrue(state.is(golden), "Golden leaves disappeared while growing");
            helper.assertTrue(state.getValue(GoldenLeavesBlock.STAGE) == expectedStage,
                "Golden leaves stage did not advance to " + expectedStage);
        }

        final BlockPos spreadCenter = origin.offset(0, 4, 0);
        final BlockPos spreadTarget = spreadCenter.east();
        level.setBlockAndUpdate(spreadTarget, tfcOakLeaves.defaultBlockState());
        level.setBlockAndUpdate(spreadCenter, golden.defaultBlockState()
            .setValue(GoldenLeavesBlock.STAGE, 2)
            .setValue(GoldenLeavesBlock.PERSISTENT, true));
        for (int seed = 0; seed < 300 && !level.getBlockState(spreadTarget).is(golden); seed++) {
            randomTick(level, spreadCenter, seed);
        }
        assertGolden(helper, level, spreadTarget, 0);

        assertNoSpread(helper, level, origin.offset(0, 6, 0), tfcOakLeaves, 0);
        assertNoSpread(helper, level, origin.offset(0, 8, 0), tfcOakLeaves, 1);

        final LootTable goldenLoot = level.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, TerraFirmaAura.id("blocks/wood/leaves/golden")));

        final BlockState stageTwo = golden.defaultBlockState()
            .setValue(GoldenLeavesBlock.STAGE, 2)
            .setValue(GoldenLeavesBlock.PERSISTENT, true);
        final int stageTwoGold = countItems(goldenLoot,
            lootParams(level, stagePos, stageTwo, ItemStack.EMPTY), ModItems.GOLD_LEAF, 200);
        helper.assertTrue(stageTwoGold == 0, "Stage two golden leaves dropped gold leaves: " + stageTwoGold);

        final BlockState stageThree = golden.defaultBlockState()
            .setValue(GoldenLeavesBlock.STAGE, GoldenLeavesBlock.HIGHEST_STAGE)
            .setValue(GoldenLeavesBlock.PERSISTENT, true);
        final int stageThreeGold = countItems(goldenLoot,
            lootParams(level, stagePos, stageThree, ItemStack.EMPTY), ModItems.GOLD_LEAF, 200);
        helper.assertTrue(stageThreeGold > 100 && stageThreeGold < 200,
            "Stage three golden leaves did not drop gold leaves at 75 percent: " + stageThreeGold);

        assertLeafToolRule(helper, level, TFAuraWoodBlocks.ANCIENT_LEAVES.get(), stagePos);
        assertLeafToolRule(helper, level, TFAuraWoodBlocks.GOLDEN_LEAVES.get(), stagePos);
        assertLeafToolRule(helper, level, TFAuraWoodBlocks.DECAYED_LEAVES.get(), stagePos);
        helper.succeed();
    }

    private static void assertNatureAuraFiberLeavesBlockUnchanged(GameTestHelper helper, ServerLevel level, Player player,
                                                                   BlockPos pos, Block expected) {
        final ItemStack fiber = new ItemStack(ModItems.GOLD_FIBER);
        fiber.useOn(new UseOnContext(
            level,
            player,
            InteractionHand.MAIN_HAND,
            fiber,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
        ));
        helper.assertTrue(fiber.getCount() == 1, "Nature's Aura gold fiber was consumed on " + expected);
        helper.assertTrue(level.getBlockState(pos).is(expected),
            "Nature's Aura gold fiber changed " + expected);
    }

    private static void assertNoSpread(GameTestHelper helper, ServerLevel level, BlockPos center, Block tfcOakLeaves, int stage) {
        for (int seed = 0; seed < 6; seed++) {
            level.setBlockAndUpdate(center, TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState()
                .setValue(GoldenLeavesBlock.STAGE, stage)
                .setValue(GoldenLeavesBlock.PERSISTENT, true));
            for (Direction direction : Direction.values()) {
                level.setBlockAndUpdate(center.relative(direction), tfcOakLeaves.defaultBlockState());
            }
            randomTick(level, center, seed);
            for (Direction direction : Direction.values()) {
                helper.assertTrue(level.getBlockState(center.relative(direction)).is(tfcOakLeaves),
                    "A stage " + stage + " golden leaf spread to " + direction);
            }
        }
    }

    private static void useFiber(GameTestHelper helper, Player player, BlockPos pos, ItemStack fiber, boolean expectHandled) {
        player.setItemInHand(InteractionHand.MAIN_HAND, fiber);
        final PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(
            player,
            InteractionHand.MAIN_HAND,
            pos,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
        );
        GoldenLeafEvents.onRightClickBlock(event);
        helper.assertTrue(event.isCanceled() == expectHandled,
            "Unexpected gold fiber handling result for " + pos);
    }

    private static void assertGolden(GameTestHelper helper, ServerLevel level, BlockPos pos, int stage) {
        final BlockState state = level.getBlockState(pos);
        helper.assertTrue(state.is(TFAuraWoodBlocks.GOLDEN_LEAVES.get()), "Leaves at " + pos + " did not become golden");
        helper.assertTrue(state.getValue(GoldenLeavesBlock.STAGE) == stage,
            "Golden leaves at " + pos + " have an unexpected stage");
    }

    private static void randomTick(ServerLevel level, BlockPos pos, long seed) {
        level.getBlockState(pos).randomTick(level, pos, RandomSource.create(seed));
    }

    private static void assertLeafToolRule(GameTestHelper helper, ServerLevel level, Block leaf, BlockPos pos) {
        final LootTable table = level.getServer().reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, BuiltInRegistries.BLOCK.getKey(leaf).withPrefix("blocks/")));
        final BlockState state = leaf.defaultBlockState();
        helper.assertTrue(countItems(table, lootParams(level, pos, state, ItemStack.EMPTY), leaf.asItem(), 1) == 0,
            "Leaves dropped themselves without shears or silk touch");
        helper.assertTrue(countItems(table, lootParams(level, pos, state, new ItemStack(Items.SHEARS)), leaf.asItem(), 1) == 1,
            "Leaves did not drop themselves when sheared");
        final ItemStack tfcShears = new ItemStack(BuiltInRegistries.ITEM.getOptional(
            ResourceLocation.fromNamespaceAndPath("tfc", "metal/shears/copper")).orElseThrow());
        helper.assertTrue(countItems(table, lootParams(level, pos, state, tfcShears), leaf.asItem(), 1) == 1,
            "Leaves did not drop themselves when sheared with TFC copper shears");

        final ItemStack silkTouch = new ItemStack(Items.DIAMOND_PICKAXE);
        final var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        silkTouch.enchant(enchantments.getOrThrow(Enchantments.SILK_TOUCH), 1);
        helper.assertTrue(countItems(table, lootParams(level, pos, state, silkTouch), leaf.asItem(), 1) == 1,
            "Leaves did not drop themselves with silk touch");
    }

    private static LootParams lootParams(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        return new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.BLOCK_STATE, state)
            .withParameter(LootContextParams.TOOL, tool)
            .create(LootContextParamSets.BLOCK);
    }

    private static int countItems(LootTable table, LootParams params, Item item, int rolls) {
        int count = 0;
        final RandomSource random = RandomSource.create(123456789L);
        for (int roll = 0; roll < rolls; roll++) {
            for (ItemStack stack : table.getRandomItems(params, random)) {
                if (stack.is(item)) {
                    count++;
                }
            }
        }
        return count;
    }
}
