package net.claustra01.tfaura.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.ellpeck.naturesaura.recipes.AltarRecipe;
import de.ellpeck.naturesaura.recipes.TreeRitualRecipe;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.recipe.RecipePatches;
import net.claustra01.tfaura.recipe.RecipeScope;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.recipes.QuernRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GoldPowderBrickGameTest {
    private static final String RECIPE_DIR = "data/naturesaura/recipe/";

    private GoldPowderBrickGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void goldPowderAndBrickUseTfcMaterials(GameTestHelper helper) {
        final var level = helper.getLevel();
        final Item leaf = item("naturesaura", "gold_leaf");
        final Item powder = item("naturesaura", "gold_powder");
        final Item fiber = item("naturesaura", "gold_fiber");
        final Item brick = item("naturesaura", "gold_brick");

        final RecipeHolder<?> powderHolder = level.getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "gold_powder")).orElse(null);
        helper.assertTrue(powderHolder != null, "Missing the TFC quern gold powder recipe");
        helper.assertTrue(powderHolder.value() instanceof QuernRecipe, "Gold powder is not a TFC quern recipe");
        final QuernRecipe quern = (QuernRecipe) powderHolder.value();
        final ItemStack leafStack = new ItemStack(leaf);
        helper.assertTrue(quern.matches(leafStack), "The quern rejects gold leaves");
        final ItemStack ground = quern.assemble(leafStack);
        helper.assertTrue(ground.is(powder), "The quern did not produce gold powder");
        helper.assertTrue(ground.getCount() == 2, "The quern must produce two gold powder");

        helper.assertTrue(level.getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "altar/gold_powder")).isEmpty(),
            "The old Natural Altar gold powder recipe is still loaded");

        for (Rock rock : Rock.VALUES) {
            final ItemStack stoneBrick = new ItemStack(rock.getBlock(Rock.BlockType.BRICKS).get());
            assertBrick(helper, fiber, brick, stoneBrick, true);
        }
        assertBrick(helper, fiber, brick, new ItemStack(rockBrick(Rock.BlockType.CRACKED_BRICKS)), false);
        assertBrick(helper, fiber, brick, new ItemStack(rockBrick(Rock.BlockType.MOSSY_BRICKS)), false);
        assertBrick(helper, fiber, brick, new ItemStack(rockBrick(Rock.BlockType.CHISELED)), false);
        assertBrick(helper, fiber, brick, new ItemStack(Items.STONE_BRICKS), false);
        assertBrick(helper, fiber, brick, new ItemStack(item("tfc", "fire_bricks")), false);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void replacementRecipesUseAvailableTfcMaterials(GameTestHelper helper) {
        final var level = helper.getLevel();
        final Item lumber = item("tfc", "wood/lumber/oak");

        for (Map.Entry<String, RecipeScope.Entry> entry : RecipeScope.entries().entrySet()) {
            if (entry.getValue().kind() != RecipeScope.Kind.REPLACE) {
                continue;
            }
            assertReplacementMatchesBaseline(helper, entry.getKey());
        }

        final ItemStack bottle = craft(helper, 2, 1, List.of(
            new ItemStack(item("tfc", "silica_glass_bottle")),
            new ItemStack(Items.OAK_BUTTON)
        ));
        helper.assertTrue(bottle.is(item("naturesaura", "bottle_two_the_rebottling")),
            "Bottle and Cork does not accept TFC glass bottles and wooden buttons");

        final ItemStack stencil = craft(helper, 3, 3, List.of(
            new ItemStack(lumber), new ItemStack(item("naturesaura", "infused_iron_hoe")), new ItemStack(lumber),
            new ItemStack(lumber), new ItemStack(item("tfc", "dirt/entisol")), new ItemStack(lumber),
            new ItemStack(lumber), new ItemStack(lumber), new ItemStack(lumber)
        ));
        helper.assertTrue(stencil.is(item("naturesaura", "farming_stencil")),
            "Farming Stencil does not accept TFC lumber and dirt");

        final ItemStack cache = craft(helper, 3, 3, List.of(
            new ItemStack(item("naturesaura", "infused_stone")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("naturesaura", "infused_stone")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(Items.BUCKET),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("naturesaura", "infused_stone")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("naturesaura", "infused_stone"))
        ));
        helper.assertTrue(cache.is(item("naturesaura", "aura_cache")),
            "Aura Cache does not accept TFAura infused iron");

        final ItemStack moss = craft(helper, 3, 3, List.of(
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("tfc", "rock/mossy_cobble/granite")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("tfc", "rock/mossy_cobble/granite")),
            new ItemStack(item("naturesaura", "token_joy")),
            new ItemStack(item("tfc", "rock/mossy_cobble/granite")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron")),
            new ItemStack(item("tfc", "rock/mossy_cobble/granite")),
            new ItemStack(item("tfaura", "metal/ingot/infused_iron"))
        ));
        helper.assertTrue(moss.is(item("naturesaura", "moss_generator")),
            "Moss Generator does not use the TFC mossy cobblestone tag");

        assertTag(helper, "c:stones/raw", item("tfc", "rock/raw/granite"));
        assertTag(helper, "c:cobblestones/normal", item("tfc", "rock/cobble/granite"));
        assertTag(helper, "c:cobblestones/mossy", item("tfc", "rock/mossy_cobble/granite"));
        assertTag(helper, "c:stones/smooth", item("tfc", "rock/smooth/granite"));
        assertTag(helper, "c:gems/diamond", Items.DIAMOND);
        assertTag(helper, "c:ingots/gold", item("tfc", "metal/ingot/gold"));
        assertTag(helper, "c:ingots/wrought_iron", item("tfc", "metal/ingot/wrought_iron"));
        assertTag(helper, "c:foods/fruit", item("tfc", "food/red_apple"));
        assertTag(helper, "c:foods/raw_meat", Items.BEEF);
        assertTag(helper, "c:foods/fish", Items.COD);
        assertTag(helper, "c:seeds", item("tfc", "seeds/wheat"));
        assertTag(helper, "minecraft:small_flowers", Items.DANDELION);
        assertTag(helper, "minecraft:wooden_buttons", Items.OAK_BUTTON);
        assertTag(helper, "tfc:glass_bottles", item("tfc", "silica_glass_bottle"));
        assertTag(helper, "tfc:lumber", lumber);
        assertTag(helper, "tfc:dirt", item("tfc", "dirt/entisol"));
        assertTag(helper, "tfaura:tfc_stone_bricks", item("tfc", "rock/bricks/granite"));
        assertTag(helper, "tfaura:tree_ritual_saplings", item("tfc", "wood/sapling/oak"));
        assertTag(helper, "tfaura:tree_ritual_sugarcanes", item("tfc", "food/sugarcane"));
        assertTag(helper, "tfaura:tree_ritual_magma_rocks", item("tfc", "rock/magma/granite"));

        final RecipeHolder<?> altarHolder = level.getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "altar/infused_stone")).orElse(null);
        helper.assertTrue(altarHolder != null && altarHolder.value() instanceof AltarRecipe,
            "Missing the TFC-material altar recipe");
        final AltarRecipe altar = (AltarRecipe) altarHolder.value();
        helper.assertTrue(altar.input.test(new ItemStack(item("tfc", "rock/raw/granite"))),
            "Infused Stone does not accept TFC raw rock");
        helper.assertTrue(altar.output.is(item("naturesaura", "infused_stone")),
            "Infused Stone altar output changed");
        helper.assertTrue(altar.aura == 7500 && altar.time == 40,
            "Infused Stone altar cost or time changed");

        assertRitual(helper, "eye", 1, item("tfc", "metal/ingot/gold"));
        assertRitual(helper, "nature_altar", 0, item("tfc", "rock/raw/granite"));
        assertRitual(helper, "nature_altar", 4, item("tfc", "metal/ingot/gold"));
        assertRitual(helper, "token_joy", 3, item("tfc", "food/red_apple"));
        assertRitual(helper, "token_joy", 4, item("tfc", "torch"));
        assertRitual(helper, "token_joy", 5, item("tfc", "metal/ingot/wrought_iron"));
        assertRitual(helper, "token_sorrow", 3, Items.BEEF);
        assertRitual(helper, "token_sorrow", 4, item("tfc", "poured_glass"));
        assertRitual(helper, "token_sorrow", 5, Items.COD);
        helper.succeed();
    }

    private static void assertReplacementMatchesBaseline(GameTestHelper helper, String id) {
        final String replacementPath = RECIPE_DIR + id + ".json";
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, replacementPath) != null,
            "Missing REPLACE override for " + id);
        final JsonObject baseline = JsonParser.parseString(ModTestResources.read("naturesaura", replacementPath))
            .getAsJsonObject();
        final JsonObject replacement = JsonParser.parseString(ModTestResources.read(TerraFirmaAura.MOD_ID, replacementPath))
            .getAsJsonObject();

        assertSame(helper, baseline.get("time"), replacement.get("time"), "time", id);
        assertSame(helper, baseline.get("aura"), replacement.get("aura"), "aura", id);
        assertMaterialsResolve(helper, replacement, id);

        if (RecipePatches.RECIPES.containsKey(id) || id.startsWith("tree_ritual/")) {
            final JsonObject expected = baseline.deepCopy();
            if (id.startsWith("tree_ritual/")) {
                RecipePatches.applyRitual(expected, id.substring("tree_ritual/".length()));
            } else {
                RecipePatches.apply(expected, RecipePatches.RECIPES.get(id));
            }
            helper.assertTrue(expected.equals(replacement),
                "REPLACE recipe does not match the intended material substitution: " + id);
            return;
        }
        assertManualReplacement(helper, id, baseline, replacement);
    }

    private static void assertManualReplacement(GameTestHelper helper, String id, JsonObject baseline,
                                                JsonObject replacement) {
        switch (id) {
            case "altar/infused_iron" -> assertAltarReplacement(helper, replacement,
                "item", "tfc:metal/ingot/wrought_iron", "tfaura:metal/ingot/infused_iron");
            case "altar/tainted_gold" -> assertAltarReplacement(helper, replacement,
                "item", "tfc:metal/ingot/gold", "tfaura:metal/ingot/tainted_gold");
            case "altar/infused_iron_block" -> assertAltarReplacement(helper, replacement,
                "tag", "c:storage_blocks/wrought_iron", "naturesaura:infused_iron_block");
            case "altar/tainted_gold_block" -> assertAltarReplacement(helper, replacement,
                "tag", "c:storage_blocks/gold", "naturesaura:tainted_gold_block");
            case "infused_iron_block" -> assertShapedReplacement(helper, replacement,
                "tfaura:metal/ingot/infused_iron", "naturesaura:infused_iron_block", 1);
            case "tainted_gold_block" -> assertShapedReplacement(helper, replacement,
                "tfaura:metal/ingot/tainted_gold", "naturesaura:tainted_gold_block", 1);
            case "infused_iron" -> assertShapedReplacement(helper, replacement,
                "naturesaura:infused_iron_block", "tfaura:metal/ingot/infused_iron", 9);
            case "tainted_gold" -> assertShapedReplacement(helper, replacement,
                "naturesaura:tainted_gold_block", "tfaura:metal/ingot/tainted_gold", 9);
            case "gold_powder" -> {
                helper.assertTrue("tfc:quern".equals(replacement.get("type").getAsString()),
                    "Gold powder is not a TFC quern recipe");
                helper.assertTrue(replacement.getAsJsonObject("ingredient").equals(
                        baseline.getAsJsonObject("key").getAsJsonObject("L")),
                    "Gold powder ingredient differs from the source");
                helper.assertTrue(replacement.getAsJsonObject("result").equals(baseline.getAsJsonObject("result")),
                    "Gold powder output or count differs from the source");
            }
            default -> assertEquipmentReplacement(helper, id, baseline, replacement);
        }
    }

    private static void assertAltarReplacement(GameTestHelper helper, JsonObject replacement, String key,
                                               String input, String output) {
        helper.assertTrue(input.equals(replacement.getAsJsonObject("input").get(key).getAsString()),
            "Unexpected altar input for " + output);
        helper.assertTrue(output.equals(replacement.getAsJsonObject("output").get("id").getAsString()),
            "Unexpected altar output");
    }

    private static void assertShapedReplacement(GameTestHelper helper, JsonObject replacement, String input,
                                                String output, int count) {
        helper.assertTrue(input.equals(
                replacement.getAsJsonObject("key").getAsJsonObject("I").get("item").getAsString()),
            "Unexpected shaped input for " + output);
        final JsonObject result = replacement.getAsJsonObject("result");
        helper.assertTrue(output.equals(result.get("id").getAsString()), "Unexpected shaped output");
        helper.assertTrue(result.has("count") ? result.get("count").getAsInt() == count : count == 1,
            "Unexpected shaped output count for " + output);
    }

    private static void assertEquipmentReplacement(GameTestHelper helper, String id, JsonObject baseline,
                                                   JsonObject replacement) {
        final String part = switch (id) {
            case "infused_pickaxe" -> "pickaxe_head";
            case "infused_axe" -> "axe_head";
            case "infused_shovel" -> "shovel_head";
            case "infused_hoe" -> "hoe_head";
            case "infused_sword" -> "sword_blade";
            case "infused_helmet" -> "unfinished_helmet";
            case "infused_chest" -> "unfinished_chestplate";
            case "infused_pants" -> "unfinished_greaves";
            case "infused_shoes" -> "unfinished_boots";
            default -> throw new IllegalStateException("Unhandled REPLACE recipe: " + id);
        };
        if (id.equals("infused_helmet") || id.equals("infused_chest")
            || id.equals("infused_pants") || id.equals("infused_shoes")) {
            helper.assertTrue(replacement.toString().contains("neoforge:false"),
                "Direct armor recipe is not disabled: " + id);
            return;
        }
        helper.assertTrue("tfc:advanced_shaped_crafting".equals(replacement.get("type").getAsString()),
            "Tool is not assembled by TFC crafting: " + id);
        final JsonObject key = replacement.getAsJsonObject("key");
        helper.assertTrue(("tfaura:metal/" + part + "/infused_iron").equals(key.getAsJsonObject("X").get("item").getAsString()),
            "Unexpected tool head for " + id);
        helper.assertTrue("c:rods/wooden".equals(key.getAsJsonObject("S").get("tag").getAsString()),
            "Tool does not use the wooden rod tag: " + id);
        helper.assertTrue(baseline.getAsJsonObject("result").get("id").getAsString().equals(
                replacement.getAsJsonObject("result").getAsJsonObject("stack").get("id").getAsString()),
            "Tool output differs from the source: " + id);
    }

    private static void assertMaterialsResolve(GameTestHelper helper, JsonElement element, String id) {
        if (element.isJsonObject()) {
            final JsonObject object = element.getAsJsonObject();
            if (object.has("item")) {
                helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.tryParse(
                    object.get("item").getAsString())), "Unknown item in REPLACE recipe " + id);
            }
            if (object.has("tag")) {
                final TagKey<Item> tag = ItemTags.create(ResourceLocation.parse(object.get("tag").getAsString()));
                helper.assertTrue(BuiltInRegistries.ITEM.getTag(tag).map(set -> set.size() > 0).orElse(false),
                    "Empty or unknown tag in REPLACE recipe " + id + ": " + tag.location());
            }
            object.entrySet().forEach(entry -> assertMaterialsResolve(helper, entry.getValue(), id));
        } else if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(child -> assertMaterialsResolve(helper, child, id));
        }
    }

    private static void assertSame(GameTestHelper helper, JsonElement baseline, JsonElement replacement,
                                   String field, String id) {
        helper.assertTrue(baseline == null ? replacement == null : baseline.equals(replacement),
            "REPLACE recipe changed " + field + ": " + id);
    }

    private static void assertBrick(GameTestHelper helper, Item fiber, Item brick, ItemStack stoneBrick, boolean expected) {
        final ItemStack[] items = {new ItemStack(fiber), stoneBrick};
        final CraftingInput input = CraftingInput.of(2, 1, List.of(items));
        final Optional<RecipeHolder<CraftingRecipe>> match = helper.getLevel().getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        final boolean crafted = match.isPresent()
            && match.get().value().getResultItem(helper.getLevel().registryAccess()).is(brick);
        helper.assertTrue(crafted == expected, "Unexpected gold brick result for " + stoneBrick.getItem());
    }

    private static ItemStack craft(GameTestHelper helper, int width, int height, List<ItemStack> items) {
        final CraftingInput input = CraftingInput.of(width, height, items);
        final RecipeHolder<CraftingRecipe> holder = helper.getLevel().getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel()).orElse(null);
        helper.assertTrue(holder != null, "Missing crafting recipe for " + items);
        return holder.value().assemble(input, helper.getLevel().registryAccess());
    }

    private static void assertTag(GameTestHelper helper, String tagName, Item member) {
        final TagKey<Item> tag = ItemTags.create(ResourceLocation.parse(tagName));
        helper.assertTrue(new ItemStack(member).is(tag), "Tag " + tagName + " does not contain " + member);
    }

    private static void assertRitual(GameTestHelper helper, String path, int index, Item member) {
        final RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "tree_ritual/" + path)).orElse(null);
        helper.assertTrue(holder != null && holder.value() instanceof TreeRitualRecipe,
            "Missing tree ritual " + path);
        final TreeRitualRecipe recipe = (TreeRitualRecipe) holder.value();
        helper.assertTrue(recipe.ingredients.get(index).test(new ItemStack(member)),
            "Tree ritual " + path + " does not accept " + member);
    }

    private static Item rockBrick(Rock.BlockType type) {
        return Rock.GRANITE.getBlock(type).get().asItem();
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
