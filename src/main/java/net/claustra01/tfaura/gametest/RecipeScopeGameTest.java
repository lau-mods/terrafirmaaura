package net.claustra01.tfaura.gametest;

import com.google.gson.JsonParser;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.recipe.DisabledContent;
import net.claustra01.tfaura.recipe.RecipeScope;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RecipeScopeGameTest {
    private static final String RECIPE_DIR = "data/naturesaura/recipe/";
    private static final String DISABLED_CONDITION = "neoforge:false";
    private static final Set<String> SUPPLY_DEVICES = Set.of(
        "oak_generator", "animal_generator", "furnace_heater"
    );

    private RecipeScopeGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void naturesAuraRecipesAreFullyClassified(GameTestHelper helper) {
        final Map<String, RecipeScope.Entry> entries = RecipeScope.entries();
        final Set<String> baselineIds = ModTestResources.list("naturesaura", RECIPE_DIR).stream()
            .filter(path -> path.endsWith(".json"))
            .map(path -> path.substring(0, path.length() - ".json".length()))
            .collect(Collectors.toSet());
        helper.assertTrue(baselineIds.size() == 241,
            "Expected 241 Nature's Aura recipe resources but found " + baselineIds.size());
        helper.assertTrue(baselineIds.equals(entries.keySet()),
            "RecipeScope does not match the Nature's Aura recipe IDs. Missing: "
                + difference(baselineIds, entries.keySet()) + ", extra: " + difference(entries.keySet(), baselineIds));
        assertDocsMatch(helper, entries);

        for (Map.Entry<String, RecipeScope.Entry> entry : entries.entrySet()) {
            final String id = entry.getKey();
            final RecipeScope.Kind kind = entry.getValue().kind();
            helper.assertTrue(!entry.getValue().reason().isBlank(), "Missing classification reason for " + id);
            final boolean overridden = ModTestResources.find(TerraFirmaAura.MOD_ID, RECIPE_DIR + id + ".json") != null;
            switch (kind) {
                case KEEP, OUT_OF_SCOPE -> helper.assertTrue(!overridden,
                    "KEEP or OUT_OF_SCOPE recipe has a TFAura override: " + id);
                case DISABLE -> {
                    helper.assertTrue(overridden, "DISABLE recipe has no TFAura override: " + id);
                    helper.assertTrue(hasDisabledCondition(id), "DISABLE recipe does not use neoforge:false: " + id);
                    helper.assertTrue(helper.getLevel().getRecipeManager()
                        .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", id)).isEmpty(),
                        "DISABLE recipe is still loaded: " + id);
                }
                case REPLACE -> {
                    helper.assertTrue(overridden, "REPLACE recipe has no TFAura override: " + id);
                    final String baseline = ModTestResources.read("naturesaura", RECIPE_DIR + id + ".json");
                    final String replacement = ModTestResources.read(TerraFirmaAura.MOD_ID, RECIPE_DIR + id + ".json");
                    helper.assertTrue(!JsonParser.parseString(baseline).equals(JsonParser.parseString(replacement)),
                        "REPLACE recipe is identical to the Nature's Aura definition: " + id);
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void offeringTableChainIsUntouched(GameTestHelper helper) {
        for (Map.Entry<String, RecipeScope.Entry> entry : RecipeScope.entries().entrySet()) {
            if (entry.getValue().kind() == RecipeScope.Kind.OUT_OF_SCOPE) {
                helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, RECIPE_DIR + entry.getKey() + ".json") == null,
                    "Out-of-scope recipe is overridden: " + entry.getKey());
            }
        }

        for (String id : new String[]{
            "offering_table", "offering/sky_ingot", "sky_pickaxe", "depth_sword", "tree_ritual/conversion_catalyst",
            "altar/egg", "altar/water", "animal_spawner", "animal_spawner/cow", "blast_furnace_booster",
            "snow_creator", "weather_changer"
        }) {
            helper.assertTrue(RecipeScope.entries().get(id).kind() == RecipeScope.Kind.OUT_OF_SCOPE,
                "Offering Table recipe must remain outside TFAura scope: " + id);
            helper.assertTrue(helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", id)).isPresent(),
                "Nature's Aura recipe is missing: " + id);
        }

        for (String item : new String[]{
            "sky_pickaxe", "sky_chest", "depth_pickaxe", "depth_chest", "rf_converter", "spring",
            "animal_spawner", "blast_furnace_booster", "snow_creator", "weather_changer"
        }) {
            helper.assertTrue(!DisabledContent.items().contains(item(item)),
                "Out-of-scope content has a disabled marker: " + item);
        }

        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "data/minecraft/tags/block/small_flowers.json") == null,
            "TFAura overrides the vanilla small flower block tag");
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "data/minecraft/tags/item/small_flowers.json") == null,
            "TFAura overrides the vanilla small flower item tag");
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "data/naturesaura/tags/block/altar_wood.json") != null,
            "The altar wood tag was not extended for the in-scope altar");
        helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, "data/naturesaura/tags/block/altar_fancy_brick.json") != null,
            "The altar fancy brick tag was not extended for the in-scope altar");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void disabledRecipesAndTooltipsAreScoped(GameTestHelper helper) {
        for (Map.Entry<String, RecipeScope.Entry> entry : RecipeScope.entries().entrySet()) {
            if (entry.getValue().kind() != RecipeScope.Kind.DISABLE) {
                continue;
            }
            final String id = entry.getKey();
            helper.assertTrue(hasDisabledCondition(id), "DISABLE recipe does not use neoforge:false: " + id);
            helper.assertTrue(helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", id)).isEmpty(),
                "DISABLE recipe is still loaded: " + id);
        }

        helper.assertTrue(DisabledContent.items().size() == SUPPLY_DEVICES.size(),
            "Disabled tooltip device count does not match the DISABLE list");
        for (String device : SUPPLY_DEVICES) {
            helper.assertTrue(DisabledContent.items().contains(item(device)),
                "Missing disabled tooltip for " + device);
        }
        helper.assertTrue(!DisabledContent.items().contains(item("effect_powder")),
            "Mineral Amassing powder received a disabled marker");
        helper.assertTrue(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("naturesaura", "effect_powder")) != null,
            "Mineral Amassing effect powder was removed from the registry");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void dependencySystemsStayUnmodified(GameTestHelper helper) {
        final var dependencies = ModList.get().getModFileById(TerraFirmaAura.MOD_ID).getMods().getFirst().getDependencies();
        for (var dependency : dependencies) {
            final String id = dependency.getModId();
            helper.assertTrue(!id.equals("tfcoverdims") && !id.equals("overdims"),
                "TFAura declares a TFC Overdims dependency");
            helper.assertTrue(!id.equals("kubejs"), "TFAura declares a KubeJS dependency");
        }

        for (String forbidden : new String[]{
            "data/minecraft/dimension/overworld.json",
            "data/minecraft/dimension/the_nether.json",
            "data/minecraft/dimension/the_end.json",
            "data/minecraft/tags/worldgen/biome/is_overworld.json",
            "data/naturesaura/worldgen/biome/overworld.json",
            "data/tfc/calendar/calendar.json"
        }) {
            helper.assertTrue(ModTestResources.find(TerraFirmaAura.MOD_ID, forbidden) == null,
                "TFAura modifies the dimension, climate or calendar resource " + forbidden);
        }

        helper.assertTrue(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("naturesaura", "aura_bottle")) != null,
            "Nature's Aura aura management item is missing");

        final Path modRoot = ModTestResources.root(TerraFirmaAura.MOD_ID);
        try (var classes = Files.walk(modRoot)) {
            final var references = classes
                .filter(path -> path.toString().endsWith(".class"))
                .filter(path -> !modRoot.relativize(path).toString().replace('\\', '/').startsWith("net/claustra01/tfaura/gametest/"))
                .filter(RecipeScopeGameTest::referencesForbiddenMod)
                .map(path -> modRoot.relativize(path).toString())
                .toList();
            helper.assertTrue(references.isEmpty(),
                "TFAura classes reference Overdims or KubeJS: " + references);
        } catch (IOException e) {
            throw new IllegalStateException("Could not inspect TFAura classes", e);
        }
        helper.succeed();
    }

    private static boolean referencesForbiddenMod(Path classFile) {
        try {
            final String contents = new String(Files.readAllBytes(classFile), StandardCharsets.ISO_8859_1)
                .toLowerCase(Locale.ROOT);
            return contents.contains("net/claustra01/tfcoverdims")
                || contents.contains("net.claustra01.tfcoverdims")
                || contents.contains("kubejs");
        } catch (IOException e) {
            throw new IllegalStateException("Could not scan class " + classFile, e);
        }
    }

    private static Set<String> difference(Set<String> left, Set<String> right) {
        return left.stream().filter(id -> !right.contains(id)).collect(Collectors.toSet());
    }

    private static void assertDocsMatch(GameTestHelper helper, Map<String, RecipeScope.Entry> entries) {
        final Pattern row = Pattern.compile(
            "^\\| `naturesaura:([^`]+)` \\| (REPLACE|DISABLE|KEEP|OUT_OF_SCOPE) \\|.*$");
        Path directory = Path.of("").toAbsolutePath();
        while (directory != null) {
            final Path docs = directory.resolve("docs/recipe-scope.md");
            if (Files.exists(docs)) {
                final Map<String, String> documented = new LinkedHashMap<>();
                try {
                    for (String line : Files.readAllLines(docs, StandardCharsets.UTF_8)) {
                        final Matcher matcher = row.matcher(line);
                        if (matcher.matches()) {
                            helper.assertTrue(documented.put(matcher.group(1), matcher.group(2)) == null,
                                "Duplicate row in docs/recipe-scope.md: " + matcher.group(1));
                        }
                    }
                } catch (IOException e) {
                    throw new IllegalStateException("Could not read docs/recipe-scope.md", e);
                }
                helper.assertTrue(documented.keySet().equals(entries.keySet()),
                    "docs/recipe-scope.md does not match RecipeScope. Missing: "
                        + difference(entries.keySet(), documented.keySet())
                        + ", extra: " + difference(documented.keySet(), entries.keySet()));
                for (Map.Entry<String, RecipeScope.Entry> entry : entries.entrySet()) {
                    helper.assertTrue(entry.getValue().kind().name().equals(documented.get(entry.getKey())),
                        "docs/recipe-scope.md has the wrong class for " + entry.getKey());
                }
                return;
            }
            directory = directory.getParent();
        }
        helper.fail("docs/recipe-scope.md was not found above the GameTest working directory");
    }

    private static boolean hasDisabledCondition(String id) {
        final String json = ModTestResources.read(TerraFirmaAura.MOD_ID, RECIPE_DIR + id + ".json");
        return json.contains(DISABLED_CONDITION);
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", path));
    }
}
