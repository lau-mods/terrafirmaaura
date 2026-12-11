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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BrilliantGrassGameTest {
    private BrilliantGrassGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void brilliantGrassAssetsAreAbsent(GameTestHelper helper) {
        for (ResourceLocation id : BuiltInRegistries.BLOCK.keySet()) {
            helper.assertTrue(!isBrilliantGrass(id), "Brilliant Grass block is registered: " + id);
        }
        for (ResourceLocation id : BuiltInRegistries.ITEM.keySet()) {
            helper.assertTrue(!id.getNamespace().equals(TerraFirmaAura.MOD_ID) || !id.getPath().contains("fiber"),
                "TFAura registers a fiber item: " + id);
            helper.assertTrue(!isBrilliantGrass(id), "Brilliant Grass item is registered: " + id);
        }
        helper.getLevel().registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).keySet().forEach(id ->
            helper.assertTrue(!isBrilliantGrass(id), "Brilliant Grass feature is registered: " + id));

        helper.getLevel().getRecipeManager().getRecipeIds()
            .filter(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID))
            .forEach(id -> helper.assertTrue(!id.getPath().contains("brilliant") && !id.getPath().contains("fiber"),
                "TFAura registers a Brilliant Grass or fiber recipe: " + id));

        for (String path : new String[]{
            "data/tfaura/tags/block/brilliant_grass.json",
            "data/tfaura/tags/item/brilliant_grass.json",
            "data/tfaura/loot_table/blocks/plant/brilliant_grass.json",
            "assets/tfaura/blockstates/plant/brilliant_grass.json",
            "assets/tfaura/models/block/plant/brilliant_grass.json",
            "assets/tfaura/models/item/plant/brilliant_grass.json",
            "data/tfaura/worldgen/configured_feature/plant/brilliant_grass.json",
            "data/tfaura/worldgen/placed_feature/plant/brilliant_grass.json",
            "data/tfaura/recipe/plant/brilliant_grass.json"
        }) {
            helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, path) == null,
                "Brilliant Grass resource remains: " + path);
        }
        for (String language : new String[]{"en_us", "ja_jp"}) {
            final String lang = ModTestResources.read(TerraFirmaAura.MOD_ID, "assets/tfaura/lang/" + language + ".json");
            helper.assertTrue(!lang.toLowerCase().contains("brilliant"), "Brilliant Grass translation remains in " + language);
            helper.assertTrue(!lang.toLowerCase().contains("fiber"), "Fiber translation remains in " + language);
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void externalFiberWorksWithTfauraRecipes(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final Item fiber = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "gold_fiber"));
        helper.assertTrue(fiber == ModItems.GOLD_FIBER, "The Nature's Aura gold fiber item was replaced");
        helper.assertTrue(BuiltInRegistries.ITEM.get(TerraFirmaAura.id("gold_fiber")) == Items.AIR,
            "TFAura registers its own gold fiber item");
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID,
            "data/naturesaura/recipe/gold_fiber.json") == null, "TFAura overrides the Nature's Aura fiber recipe");
        for (RecipeHolder<?> holder : level.getRecipeManager().getOrderedRecipes()) {
            if (!holder.id().getNamespace().equals(TerraFirmaAura.MOD_ID)) {
                continue;
            }
            helper.assertTrue(!holder.value().getResultItem(level.registryAccess()).is(fiber),
                "TFAura adds a gold fiber recipe: " + holder.id());
        }

        final BlockPos pos = helper.absolutePos(new BlockPos(0, 0, 0));
        level.setBlockAndUpdate(pos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());
        final ItemStack held = new ItemStack(fiber);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        final PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(
            player,
            InteractionHand.MAIN_HAND,
            pos,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
        );
        GoldenLeafEvents.onRightClickBlock(event);
        helper.assertTrue(event.isCanceled(), "External gold fiber did not convert Ancient Leaves");
        helper.assertTrue(held.getCount() == 0, "External gold fiber was not consumed");
        helper.assertTrue(level.getBlockState(pos).is(TFAuraWoodBlocks.GOLDEN_LEAVES.get()),
            "Ancient Leaves did not become Golden Leaves");
        helper.assertTrue(level.getBlockState(pos).getValue(GoldenLeavesBlock.STAGE) == 0,
            "Golden Leaves did not start at stage zero");

        final ItemStack brickInput = new ItemStack(BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "rock/bricks/granite")));
        final CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(fiber), brickInput));
        final RecipeHolder<CraftingRecipe> brick = level.getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null);
        helper.assertTrue(brick != null, "Gold Brick is not craftable with Nature's Aura fiber");
        helper.assertTrue(brick.value().assemble(input, level.registryAccess()).is(
            BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "gold_brick"))),
            "Gold Brick uses the wrong output");
        helper.succeed();
    }

    private static boolean isBrilliantGrass(ResourceLocation id) {
        return id.getNamespace().equals(TerraFirmaAura.MOD_ID) && id.getPath().contains("brilliant_grass");
    }
}
