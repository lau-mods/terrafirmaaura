package net.claustra01.tfaura.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.recipe.RecipeScope;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.registry.TFAuraCreativeTab;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.blocks.wood.Wood.BlockType;
import net.dries007.tfc.common.component.item.ItemContainerInfo;
import net.dries007.tfc.common.component.size.ItemSizeManager;
import net.dries007.tfc.common.component.size.Size;
import net.dries007.tfc.common.component.size.Weight;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.items.VesselItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ItemSizeGameTest {
    private static final Map<ResourceLocation, ExpectedSize> EXPECTED_TFAURA_ITEMS = expectedTfauraItems();
    private static final Set<String> OUT_OF_SCOPE_ITEMS = RecipeScope.entries().entrySet().stream()
        .filter(entry -> entry.getValue().kind() == RecipeScope.Kind.OUT_OF_SCOPE)
        .map(entry -> "naturesaura:" + entry.getKey().substring(entry.getKey().lastIndexOf('/') + 1))
        .collect(Collectors.toUnmodifiableSet());

    private ItemSizeGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void itemSizesMatchTfcEquivalents(GameTestHelper helper) {
        final Set<ResourceLocation> registered = BuiltInRegistries.ITEM.keySet().stream()
            .filter(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID))
            .collect(Collectors.toCollection(HashSet::new));
        helper.assertTrue(registered.equals(EXPECTED_TFAURA_ITEMS.keySet()),
            "TFAura item size expectations do not cover every registered item: " + registered);

        for (Map.Entry<ResourceLocation, ExpectedSize> entry : EXPECTED_TFAURA_ITEMS.entrySet()) {
            assertSize(helper, entry.getKey(), entry.getValue().size(), entry.getValue().weight());
        }

        assertSize(helper, "naturesaura:gold_fiber", Size.SMALL, Weight.VERY_LIGHT);
        assertSize(helper, "naturesaura:tainted_gold", Size.LARGE, Weight.MEDIUM);
        assertSize(helper, "naturesaura:ancient_stick", Size.NORMAL, Weight.LIGHT);
        assertSize(helper, "naturesaura:infused_iron_axe", Size.VERY_LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "naturesaura:infused_iron_sword", Size.VERY_LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "naturesaura:infused_iron_pickaxe", Size.VERY_LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "naturesaura:infused_iron_chest", Size.LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "naturesaura:nature_altar", Size.LARGE, Weight.LIGHT);
        assertSize(helper, "naturesaura:aura_cache", Size.NORMAL, Weight.HEAVY);
        assertSize(helper, "naturesaura:aura_bloom", Size.TINY, Weight.VERY_LIGHT);

        for (BlockType form : List.of(BlockType.LOG, BlockType.STRIPPED_LOG, BlockType.WOOD, BlockType.STRIPPED_WOOD,
            BlockType.PLANKS, BlockType.STAIRS, BlockType.SLAB, BlockType.FENCE, BlockType.LOG_FENCE,
            BlockType.FENCE_GATE, BlockType.LEAVES, BlockType.SAPLING)) {
            final ItemStack oak = new ItemStack(TFCBlocks.WOODS.get(Wood.OAK).get(form).get());
            final var size = ItemSizeManager.get(oak);
            assertSize(helper, "tfaura:wood/" + form.name().toLowerCase(Locale.ROOT) + "/ancient", size.getSize(oak), size.getWeight(oak));
        }
        assertSize(helper, "tfc:wood/lumber/oak", Size.VERY_SMALL, Weight.VERY_LIGHT);
        assertSize(helper, "tfc:metal/ingot/wrought_iron", Size.LARGE, Weight.MEDIUM);
        assertSize(helper, "tfc:metal/rod/wrought_iron", Size.NORMAL, Weight.LIGHT);
        assertSize(helper, "tfc:rock/raw/granite_slab", Size.SMALL, Weight.VERY_LIGHT);
        assertSize(helper, "tfc:metal/pickaxe/wrought_iron", Size.VERY_LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "tfc:metal/helmet/wrought_iron", Size.LARGE, Weight.VERY_HEAVY);

        assertStackSize(helper, "tfaura:plant/aura_bloom", 64);
        assertStackSize(helper, "tfaura:wood/lumber/ancient", 32);
        assertStackSize(helper, "tfaura:metal/ingot/infused_iron", 16);
        assertStackSize(helper, "naturesaura:infused_iron_pickaxe", 1);

        final VesselItem vessel = (VesselItem) TFCItems.VESSEL.asItem();
        final ItemContainerInfo vesselInfo = vessel.containerInfo();
        helper.assertTrue(vesselInfo.canContainItem(stack("tfaura:plant/aura_bloom")),
            "A small vessel must accept tiny plant items");
        helper.assertFalse(vesselInfo.canContainItem(stack("tfaura:wood/lumber/ancient")),
            "A small vessel must reject normal lumber");
        helper.assertFalse(vesselInfo.canContainItem(stack("tfaura:metal/ingot/infused_iron")),
            "A small vessel must reject large ingots");

        assertSize(helper, "naturesaura:sky_ingot", Size.LARGE, Weight.MEDIUM);
        assertSize(helper, "naturesaura:depth_pickaxe", Size.VERY_LARGE, Weight.VERY_HEAVY);
        assertSize(helper, "naturesaura:offering_table", Size.SMALL, Weight.LIGHT);
        assertSize(helper, "naturesaura:rf_converter", Size.SMALL, Weight.LIGHT);
        assertSize(helper, "naturesaura:spring", Size.SMALL, Weight.LIGHT);

        assertItemSizeDefinitions(helper);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void creativeTabAndLanguagesAreComplete(GameTestHelper helper) {
        final CreativeModeTab tab = TFAuraCreativeTab.MAIN.get();
        helper.assertTrue(tab.getIconItem().is(TFAuraWoodBlocks.ANCIENT_LUMBER.get()),
            "The TFAura creative tab icon must be Ancient Lumber");
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(
            FeatureFlags.DEFAULT_FLAGS, true, helper.getLevel().registryAccess()));

        final Map<Item, Integer> counts = new HashMap<>();
        for (ItemStack stack : tab.getDisplayItems()) {
            counts.merge(stack.getItem(), 1, Integer::sum);
        }
        helper.assertTrue(counts.size() == EXPECTED_TFAURA_ITEMS.size(),
            "The TFAura creative tab must contain every registered item exactly once: " + counts.size());
        for (ResourceLocation id : EXPECTED_TFAURA_ITEMS.keySet()) {
            final Item item = item(id);
            helper.assertTrue(counts.getOrDefault(item, 0) == 1, "Creative tab count is wrong for " + id);
            helper.assertFalse(id.getPath().contains("brilliant_grass"), "Brilliant Grass must not be registered");
        }

        assertTranslations(helper, "en_us");
        assertTranslations(helper, "ja_jp");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void resourcesResolveAndMatchFeatures(GameTestHelper helper) {
        parseAllJson(helper, "assets/tfaura");
        parseAllJson(helper, "data/tfaura");

        for (ResourceLocation id : EXPECTED_TFAURA_ITEMS.keySet()) {
            helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "assets/tfaura/models/item/" + id.getPath() + ".json") != null,
                "Missing item model for " + id);
            assertItemModel(helper, id.getPath(), new HashSet<>());
        }
        for (var entry : TFAuraWoodBlocks.BLOCKS.getEntries()) {
            final ResourceLocation id = entry.getId();
            helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "assets/tfaura/blockstates/" + id.getPath() + ".json") != null,
                "Missing blockstate for " + id);
            assertBlockState(helper, id.getPath(), new HashSet<>());
        }
        for (var entry : TFAuraBlocks.BLOCKS.getEntries()) {
            final ResourceLocation id = entry.getId();
            assertBlockState(helper, id.getPath(), new HashSet<>());
        }

        for (AuraPlant plant : AuraPlant.VALUES) {
            assertGeneratedItemSprite(helper, plant.path(), "item/" + plant.path());
        }
        assertGeneratedItemSprite(helper, "wood/sapling/ancient", "item/wood/sapling/ancient");

        assertRenderType(helper, "block/plant/aura_bloom", "minecraft:cutout");
        assertRenderType(helper, "block/plant/aura_cactus", "minecraft:cutout");
        assertRenderType(helper, "block/plant/aura_mushroom", "minecraft:cutout");
        assertRenderType(helper, "block/plant/crimson_aura_mushroom", "minecraft:cutout");
        assertRenderType(helper, "block/plant/warped_aura_mushroom", "minecraft:cutout");
        assertRenderType(helper, "wood/sapling/ancient", "minecraft:cutout");
        assertRenderType(helper, "wood/potted_sapling/ancient", "minecraft:cutout");
        assertRenderType(helper, "wood/leaves/ancient", "minecraft:cutout_mipped");
        assertRenderType(helper, "wood/leaves/golden", "minecraft:cutout_mipped");
        assertRenderType(helper, "wood/leaves/decayed", "minecraft:cutout_mipped");

        for (String path : ModTestResources.list(TerraFirmaAura.MOD_ID, "assets/tfaura")) {
            helper.assertFalse(path.contains("brilliant_grass"), "Stale Brilliant Grass asset: " + path);
        }
        for (String path : ModTestResources.list(TerraFirmaAura.MOD_ID, "data/tfaura")) {
            helper.assertFalse(path.contains("brilliant_grass"), "Stale Brilliant Grass data: " + path);
        }
        helper.succeed();
    }

    private static void assertSize(GameTestHelper helper, String id, Size size, Weight weight) {
        assertSize(helper, ResourceLocation.parse(id), size, weight);
    }

    private static void assertSize(GameTestHelper helper, ResourceLocation id, Size size, Weight weight) {
        final Item item = item(id);
        final ItemStack stack = new ItemStack(item);
        helper.assertTrue(ItemSizeManager.get(stack).getSize(stack) == size, "Unexpected size for " + id);
        helper.assertTrue(ItemSizeManager.get(stack).getWeight(stack) == weight, "Unexpected weight for " + id);
    }

    private static void assertStackSize(GameTestHelper helper, String id, int expected) {
        final ItemStack stack = stack(id);
        helper.assertTrue(stack.getMaxStackSize() == expected,
            "Unexpected stack limit for " + id + ": " + stack.getMaxStackSize());
    }

    private static void assertItemSizeDefinitions(GameTestHelper helper) {
        final List<String> files = ModTestResources.list(TerraFirmaAura.MOD_ID, "data/tfaura/tfc/item_size");
        helper.assertFalse(files.isEmpty(), "No TFAura item size definitions were generated");
        final List<JsonObject> tfcDefinitions = tfcItemSizeDefinitions(helper);

        final Set<String> defined = new HashSet<>();
        for (String file : files) {
            final JsonObject root = readJson(helper, "data/tfaura/tfc/item_size/" + file);
            final String sizeName = root.get("size").getAsString().toUpperCase(Locale.ROOT);
            final String weightName = root.get("weight").getAsString().toUpperCase(Locale.ROOT);
            helper.assertTrue(enumExists(Size.class, sizeName), "Unknown size in " + file);
            helper.assertTrue(enumExists(Weight.class, weightName), "Unknown weight in " + file);
            for (String item : itemNames(root.get("ingredient"))) {
                helper.assertTrue(defined.add(item), "Duplicate TFAura item size definition for " + item);
                helper.assertFalse(isOutOfScope(item), "Out-of-scope item received a TFAura item size: " + item);
                helper.assertTrue(BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(item)).isPresent(),
                    "Item size references a missing item: " + item);
                for (JsonObject tfcDefinition : tfcDefinitions) {
                    helper.assertFalse(matchesIngredient(helper, tfcDefinition.get("ingredient"), item),
                        "TFAura item size duplicates a TFC definition for " + item);
                }
            }
        }
    }

    private static List<JsonObject> tfcItemSizeDefinitions(GameTestHelper helper) {
        final List<String> files = ModTestResources.list("tfc", "data/tfc/tfc/item_size");
        helper.assertFalse(files.isEmpty(), "TFC item size definitions were not found");
        final List<JsonObject> definitions = new ArrayList<>();
        for (String file : files) {
            definitions.add(readJson(helper, "tfc", "data/tfc/tfc/item_size/" + file));
        }
        return definitions;
    }

    private static boolean matchesIngredient(GameTestHelper helper, JsonElement ingredient, String itemId) {
        if (ingredient.isJsonArray()) {
            for (JsonElement child : ingredient.getAsJsonArray()) {
                if (matchesIngredient(helper, child, itemId)) {
                    return true;
                }
            }
            return false;
        }
        if (ingredient.isJsonObject()) {
            final JsonObject object = ingredient.getAsJsonObject();
            if (object.has("item")) {
                return object.get("item").getAsString().equals(itemId);
            }
            if (object.has("tag")) {
                final TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(object.get("tag").getAsString()));
                return stack(itemId).is(tag);
            }
            if (object.has("type")) {
                final String type = object.get("type").getAsString();
                if (type.equals("neoforge:difference")) {
                    return matchesIngredient(helper, object.get("base"), itemId)
                        && !matchesIngredient(helper, object.get("subtracted"), itemId);
                }
                helper.fail("Unsupported TFC item size ingredient type: " + type);
                return false;
            }
        }
        helper.fail("Unsupported TFC item size ingredient: " + ingredient);
        return false;
    }

    private static void assertTranslations(GameTestHelper helper, String language) {
        final JsonObject lang = readJson(helper, "assets/tfaura/lang/" + language + ".json");
        assertTranslated(helper, lang, "itemGroup.tfaura");
        assertTranslated(helper, lang, "effect.tfaura.tfc_plant_boost");
        assertTranslated(helper, lang, "effect.tfaura.tfc_plant_decay");
        assertTranslated(helper, lang, "item.naturesaura.effect_powder.tfaura:tfc_plant_boost");
        assertTranslated(helper, lang, "item.naturesaura.effect_powder.tfaura:tfc_plant_decay");
        for (ResourceLocation id : EXPECTED_TFAURA_ITEMS.keySet()) {
            assertTranslated(helper, lang, item(id).getDescriptionId());
        }
        for (var entry : TFAuraWoodBlocks.BLOCKS.getEntries()) {
            assertTranslated(helper, lang, entry.get().getDescriptionId());
        }
        for (var entry : TFAuraBlocks.BLOCKS.getEntries()) {
            assertTranslated(helper, lang, entry.get().getDescriptionId());
        }
        helper.assertFalse(lang.has("block.tfaura.plant.brilliant_grass"),
            language + " must not translate Brilliant Grass");
    }

    private static void assertTranslated(GameTestHelper helper, JsonObject lang, String key) {
        helper.assertTrue(lang.has(key) && !lang.get(key).getAsString().isBlank(), "Missing translation " + key);
    }

    private static void parseAllJson(GameTestHelper helper, String directory) {
        for (String file : ModTestResources.list(TerraFirmaAura.MOD_ID, directory)) {
            if (!file.endsWith(".json")) {
                continue;
            }
            readJson(helper, directory + "/" + file);
        }
    }

    private static void assertGeneratedItemSprite(GameTestHelper helper, String itemPath, String texturePath) {
        final JsonObject model = readJson(helper, "assets/tfaura/models/item/" + itemPath + ".json");
        helper.assertTrue("minecraft:item/generated".equals(model.get("parent").getAsString()),
            "Item sprite model must use minecraft:item/generated: " + itemPath);
        final String texture = model.getAsJsonObject("textures").get("layer0").getAsString();
        helper.assertTrue(texture.equals(TerraFirmaAura.MOD_ID + ":" + texturePath),
            "Item sprite must use an independent item texture: " + itemPath);
        assertTexture(helper, texture);
    }

    private static void assertItemModel(GameTestHelper helper, String modelPath, Set<String> visited) {
        final String path = "assets/tfaura/models/item/" + modelPath + ".json";
        if (!visited.add(path)) {
            return;
        }
        final JsonObject model = readJson(helper, path);
        resolveModel(helper, model, visited);
    }

    private static void assertBlockState(GameTestHelper helper, String blockPath, Set<String> visited) {
        final JsonObject state = readJson(helper, "assets/tfaura/blockstates/" + blockPath + ".json");
        for (String model : allStrings(state, "model")) {
            if (model.startsWith(TerraFirmaAura.MOD_ID + ":")) {
                assertModel(helper, model.substring(TerraFirmaAura.MOD_ID.length() + 1), visited);
            }
        }
    }

    private static void assertModel(GameTestHelper helper, String modelPath, Set<String> visited) {
        final String path = "assets/tfaura/models/" + modelPath + ".json";
        if (!visited.add(path)) {
            return;
        }
        final JsonObject model = readJson(helper, path);
        resolveModel(helper, model, visited);
    }

    private static void resolveModel(GameTestHelper helper, JsonObject model, Set<String> visited) {
        if (model.has("parent")) {
            final String parent = model.get("parent").getAsString();
            if (parent.startsWith(TerraFirmaAura.MOD_ID + ":")) {
                assertModel(helper, parent.substring(TerraFirmaAura.MOD_ID.length() + 1), visited);
            }
        }
        if (model.has("textures")) {
            for (Map.Entry<String, JsonElement> texture : model.getAsJsonObject("textures").entrySet()) {
                final String value = texture.getValue().getAsString();
                if (value.startsWith(TerraFirmaAura.MOD_ID + ":")) {
                    assertTexture(helper, value);
                }
            }
        }
    }

    private static void assertTexture(GameTestHelper helper, String texture) {
        final String path = texture.substring(TerraFirmaAura.MOD_ID.length() + 1);
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "assets/tfaura/textures/" + path + ".png") != null,
            "Missing texture " + texture);
    }

    private static void assertRenderType(GameTestHelper helper, String modelPath, String expected) {
        final JsonObject model = readJson(helper, "assets/tfaura/models/" + modelPath + ".json");
        helper.assertTrue(model.has("render_type") && model.get("render_type").getAsString().equals(expected),
            "Unexpected render type for " + modelPath);
    }

    private static List<String> itemNames(JsonElement ingredient) {
        final List<String> items = new ArrayList<>();
        collectItemNames(ingredient, items);
        return items;
    }

    private static void collectItemNames(JsonElement element, List<String> items) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectItemNames(child, items);
            }
        } else if (element.isJsonObject()) {
            final JsonObject object = element.getAsJsonObject();
            if (object.has("item")) {
                items.add(object.get("item").getAsString());
            } else if (object.has("tag")) {
                items.add(object.get("tag").getAsString());
            }
        }
    }

    private static List<String> allStrings(JsonElement element, String key) {
        final List<String> values = new ArrayList<>();
        collectStrings(element, key, values);
        return values;
    }

    private static void collectStrings(JsonElement element, String key, List<String> values) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectStrings(child, key, values);
            }
        } else if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                if (entry.getKey().equals(key) && entry.getValue().isJsonPrimitive()) {
                    values.add(entry.getValue().getAsString());
                } else {
                    collectStrings(entry.getValue(), key, values);
                }
            }
        }
    }

    private static boolean enumExists(Class<? extends Enum<?>> type, String name) {
        for (Enum<?> value : type.getEnumConstants()) {
            if (value.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOutOfScope(String id) {
        return OUT_OF_SCOPE_ITEMS.contains(id);
    }

    private static JsonObject readJson(GameTestHelper helper, String path) {
        return readJson(helper, TerraFirmaAura.MOD_ID, path);
    }

    private static JsonObject readJson(GameTestHelper helper, String modId, String path) {
        return JsonParser.parseString(ModTestResources.read(modId, path)).getAsJsonObject();
    }

    private static Item item(String id) {
        return item(ResourceLocation.parse(id));
    }

    private static Item item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.getOptional(id)
            .orElseThrow(() -> new IllegalStateException("Missing item " + id));
    }

    private static ItemStack stack(String id) {
        return new ItemStack(item(id));
    }

    private static Map<ResourceLocation, ExpectedSize> expectedTfauraItems() {
        final Map<ResourceLocation, ExpectedSize> expected = new HashMap<>();
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_LOG.get().asItem(), Size.VERY_LARGE, Weight.MEDIUM);
        expectedItem(expected, TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get().asItem(), Size.VERY_LARGE, Weight.MEDIUM);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(), Size.VERY_LARGE, Weight.MEDIUM);
        expectedItem(expected, TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get().asItem(), Size.VERY_LARGE, Weight.MEDIUM);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_PLANKS.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_STAIRS.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_FENCE.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_LEAVES.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.GOLDEN_LEAVES.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.DECAYED_LEAVES.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_SAPLING.get().asItem(), Size.SMALL, Weight.LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_SLAB.get().asItem(), Size.SMALL, Weight.VERY_LIGHT);
        expectedItem(expected, TFAuraWoodBlocks.ANCIENT_LUMBER.get(), Size.NORMAL, Weight.LIGHT);

        for (AuraPlant plant : AuraPlant.VALUES) {
            expectedItem(expected, TFAuraBlocks.plant(plant).get().asItem(), Size.TINY, Weight.VERY_LIGHT);
        }
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                expectedItem(expected, TFAuraItems.metal(metal, form).get(),
                    form == MetalForm.ROD ? Size.NORMAL : Size.LARGE,
                    form == MetalForm.ROD ? Weight.LIGHT : Weight.MEDIUM);
            }
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            expectedItem(expected, TFAuraItems.infusedIronPart(part).get(), Size.VERY_SMALL, Weight.VERY_LIGHT);
        }
        return expected;
    }

    private static void expectedItem(Map<ResourceLocation, ExpectedSize> expected, ItemLike item, Size size, Weight weight) {
        expected.put(BuiltInRegistries.ITEM.getKey(item.asItem()), new ExpectedSize(size, weight));
    }

    private record ExpectedSize(Size size, Weight weight) {
    }
}
