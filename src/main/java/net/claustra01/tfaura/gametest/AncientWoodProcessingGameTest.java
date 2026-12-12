package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.registry.ModWoods;
import net.claustra01.tfaura.wood.AncientLeavesBlock;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.claustra01.tfaura.wood.WoodTags;
import net.dries007.tfc.common.blocks.wood.BranchDirection;
import net.dries007.tfc.common.blocks.wood.LogBlock;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.common.recipes.AdvancedShapelessRecipe;
import net.dries007.tfc.util.AxeLoggingHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AncientWoodProcessingGameTest {
    private AncientWoodProcessingGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void woodProcessingAndFellingMatchTfc(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Block log = TFAuraWoodBlocks.ANCIENT_LOG.get();
        final BlockState logState = log.defaultBlockState();

        final ItemStack axe = new ItemStack(Items.IRON_AXE);
        final BlockHitResult hit = new BlockHitResult(Vec3.ZERO, net.minecraft.core.Direction.UP, BlockPos.ZERO, false);
        final BlockState stripped = log.getToolModifiedState(
            logState, new net.minecraft.world.item.context.UseOnContext(level, null, InteractionHand.MAIN_HAND, axe, hit),
            ItemAbilities.AXE_STRIP, false);
        helper.assertTrue(stripped != null, "Ancient log cannot be stripped");
        helper.assertTrue(stripped.getBlock() == TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            "Ancient log does not strip into the ancient stripped log");

        final BlockState natural = logState.setValue(LogBlock.BRANCH_DIRECTION, BranchDirection.DOWN);
        final BlockState placed = logState.setValue(LogBlock.BRANCH_DIRECTION, BranchDirection.NONE);
        helper.assertTrue(AxeLoggingHelper.isLoggingBlock(natural), "Natural trunk is not loggable");
        helper.assertTrue(!AxeLoggingHelper.isLoggingBlock(placed), "Hand-placed log must not trigger bulk felling");
        helper.assertTrue(logState.is(BlockTags.LOGS), "Ancient logs are missing from minecraft:logs");
        helper.assertTrue(logState.is(WoodTags.LOGS_THAT_LOG), "Ancient logs are missing from tfc:logs_that_log");

        helper.setBlock(0, 1, 0, natural);
        helper.setBlock(0, 2, 0, natural);
        final BlockPos bottom = helper.absolutePos(new BlockPos(0, 1, 0));
        final List<BlockPos> logs = AxeLoggingHelper.findLogs(level, bottom);
        helper.assertTrue(logs.size() == 2, "Expected a two block ancient trunk, found " + logs.size());
        helper.setBlock(0, 2, 0, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

        helper.assertTrue(TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState().is(BlockTags.LEAVES),
            "Ancient leaves are missing from minecraft:leaves");
        helper.assertTrue(TFAuraWoodBlocks.ANCIENT_LEAVES.get() instanceof AncientLeavesBlock,
            "Ancient leaves must use the TFC leaves behaviour");
        helper.assertTrue(TFCLeavesBlock.MAX_DECAY_DISTANCE >= 9, "TFC leaf support distance changed");

        assertSawRecipe(helper, level, "crafting/wood/lumber/ancient_from_logs", 8);
        assertSawRecipe(helper, level, "crafting/wood/lumber/ancient_from_planks", 4);
        assertSawRecipe(helper, level, "crafting/wood/lumber/ancient_from_slabs", 2);
        assertSawRecipe(helper, level, "crafting/wood/lumber/ancient_from_stairs", 3);

        assertShapedRecipe(helper, level, "crafting/wood/wood/ancient", TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(), 3);
        final ShapedRecipe woodRecipe = (ShapedRecipe) level.getRecipeManager()
            .byKey(TerraFirmaAura.id("crafting/wood/wood/ancient")).orElseThrow().value();
        final ItemStack ancientLog = new ItemStack(log);
        helper.assertTrue(woodRecipe.matches(CraftingInput.of(2, 2, List.of(ancientLog, ancientLog, ancientLog, ancientLog)), level),
            "Ancient Wood did not accept four Ancient Logs");
        final ItemStack strippedLog = new ItemStack(TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get());
        helper.assertFalse(woodRecipe.matches(CraftingInput.of(2, 2, List.of(ancientLog, ancientLog, ancientLog, strippedLog)), level),
            "Ancient Wood accepted a stripped log");
        assertShapedRecipe(helper, level, "crafting/wood/planks/ancient", TFAuraWoodBlocks.ANCIENT_PLANKS.get().asItem(), 1);
        assertShapedRecipe(helper, level, "crafting/wood/planks/ancient_stairs", TFAuraWoodBlocks.ANCIENT_STAIRS.get().asItem(), 8);
        assertShapedRecipe(helper, level, "crafting/wood/planks/ancient_slab", TFAuraWoodBlocks.ANCIENT_SLAB.get().asItem(), 6);
        assertShapedRecipe(helper, level, "crafting/wood/fence/ancient", TFAuraWoodBlocks.ANCIENT_FENCE.get().asItem(), 8);
        assertShapedRecipe(helper, level, "crafting/wood/log_fence/ancient", TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get().asItem(), 8);
        assertShapedRecipe(helper, level, "crafting/wood/fence_gate/ancient", TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get().asItem(), 2);

        helper.assertTrue(ModWoods.ANCIENT.ticksToGrow().get() > 0, "Ancient saplings must have a growth timer");
        helper.succeed();
    }

    private static void assertSawRecipe(GameTestHelper helper, ServerLevel level, String path, int count) {
        final RecipeManager manager = level.getRecipeManager();
        final RecipeHolder<?> holder = manager.byKey(TerraFirmaAura.id(path)).orElse(null);
        helper.assertTrue(holder != null, "Missing saw recipe " + path);
        helper.assertTrue(holder.value() instanceof AdvancedShapelessRecipe, "Saw recipe is not TFC shapeless: " + path);
        final AdvancedShapelessRecipe recipe = (AdvancedShapelessRecipe) holder.value();
        final ItemStack result = recipe.getResultItem(level.registryAccess());
        helper.assertTrue(result.getItem() == TFAuraWoodBlocks.ANCIENT_LUMBER.get(), "Unexpected lumber output for " + path);
        helper.assertTrue(result.getCount() == count, "Expected " + count + " lumber for " + path + " but found " + result.getCount());
        final Item saw = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "metal/saw/wrought_iron"));
        final boolean acceptsSaw = recipe.getIngredients().stream()
            .anyMatch(ingredient -> ingredient.test(new ItemStack(saw)));
        helper.assertTrue(acceptsSaw, "Saw recipe does not accept a saw: " + path);
    }

    private static void assertShapedRecipe(GameTestHelper helper, ServerLevel level, String path,
                                           net.minecraft.world.item.Item output, int count) {
        final RecipeHolder<?> holder = level.getRecipeManager().byKey(TerraFirmaAura.id(path)).orElse(null);
        helper.assertTrue(holder != null, "Missing crafting recipe " + path);
        final Recipe<?> recipe = holder.value();
        final ItemStack result = recipe.getResultItem(level.registryAccess());
        helper.assertTrue(result.getItem() == output, "Unexpected output for " + path);
        helper.assertTrue(result.getCount() == count, "Expected " + count + " for " + path + " but found " + result.getCount());
    }
}
