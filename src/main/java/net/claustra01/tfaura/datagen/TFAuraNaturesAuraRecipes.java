package net.claustra01.tfaura.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Writes the Nature's Aura recipes whose sapling or metal references are replaced by TerraFirmaAura content.
 * Recipes are read from the Nature's Aura jar so the untouched fields stay identical to the dependency.
 */
public class TFAuraNaturesAuraRecipes implements DataProvider {
    private static final List<String> TREE_RITUALS = List.of(
        "ancient_sapling", "animal_powder", "break_prevention", "cache_powder", "conversion_catalyst",
        "crushing_catalyst", "eye", "eye_improved", "furnace_heater", "nature_altar", "nether_grass_powder",
        "ore_spawn_powder", "plant_powder", "token_anger", "token_fear", "token_joy", "token_sorrow"
    );
    private static final List<String> DISABLED_ANCIENT_WOOD_RECIPES = List.of(
        "ancient_bark", "ancient_planks", "ancient_planks_from_bark", "ancient_slab", "ancient_stairs", "ancient_stick"
    );

    private final PackOutput.PathProvider recipes;

    public TFAuraNaturesAuraRecipes(PackOutput output) {
        this.recipes = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        final List<CompletableFuture<?>> writes = new ArrayList<>();

        for (String name : TREE_RITUALS) {
            final JsonObject recipe = readRecipe("tree_ritual/" + name);
            recipe.add("sapling", saplingTag());
            final JsonArray ingredients = recipe.getAsJsonArray("ingredients");
            for (int i = 0; i < ingredients.size(); i++) {
                final JsonElement ingredient = ingredients.get(i);
                if (ingredient.isJsonObject()
                    && ingredient.getAsJsonObject().has("item")
                    && ingredient.getAsJsonObject().get("item").getAsString().equals("minecraft:oak_sapling")) {
                    ingredients.set(i, saplingTag());
                }
            }
            if (name.equals("ancient_sapling")) {
                final JsonObject output = new JsonObject();
                output.addProperty("id", "tfaura:wood/sapling/ancient");
                output.addProperty("count", 2);
                recipe.add("output", output);
            }
            save(cache, "tree_ritual/" + name, recipe, writes);
        }

        save(cache, "altar/infused_iron", altar("item", "tfc:metal/ingot/wrought_iron",
            "tfaura:metal/ingot/infused_iron", 15000, 80), writes);
        save(cache, "altar/tainted_gold", altar("item", "tfc:metal/ingot/gold",
            "tfaura:metal/ingot/tainted_gold", 3000, 300), writes);
        save(cache, "altar/infused_iron_block", altar("tag", "c:storage_blocks/wrought_iron",
            "naturesaura:infused_iron_block", 135000, 700), writes);
        save(cache, "altar/tainted_gold_block", altar("tag", "c:storage_blocks/gold",
            "naturesaura:tainted_gold_block", 27000, 2625), writes);

        save(cache, "infused_iron_block", compression("tfaura:metal/ingot/infused_iron", "naturesaura:infused_iron_block"), writes);
        save(cache, "tainted_gold_block", compression("tfaura:metal/ingot/tainted_gold", "naturesaura:tainted_gold_block"), writes);
        save(cache, "infused_iron", decompression("naturesaura:infused_iron_block", "tfaura:metal/ingot/infused_iron"), writes);
        save(cache, "tainted_gold", decompression("naturesaura:tainted_gold_block", "tfaura:metal/ingot/tainted_gold"), writes);

        final JsonObject disabled = JsonParser.parseString(
            "{\"neoforge:conditions\":[{\"type\":\"neoforge:false\"}]}").getAsJsonObject();
        for (String name : DISABLED_ANCIENT_WOOD_RECIPES) {
            save(cache, name, disabled.deepCopy(), writes);
        }

        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private void save(CachedOutput cache, String path, JsonObject recipe, List<CompletableFuture<?>> writes) {
        final Path target = recipes.json(ResourceLocation.fromNamespaceAndPath("naturesaura", path));
        writes.add(DataProvider.saveStable(cache, recipe, target));
    }

    private JsonObject readRecipe(String path) {
        final String resource = "data/naturesaura/recipe/" + path + ".json";
        final InputStream stream = getClass().getClassLoader().getResourceAsStream(resource);
        if (stream == null) {
            throw new IllegalStateException("Missing Nature's Aura recipe resource: " + resource);
        }
        return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static JsonObject saplingTag() {
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("tag", "tfaura:tree_ritual_saplings");
        return ingredient;
    }

    private static JsonObject altar(String inputKey, String input, String output, int aura, int time) {
        final JsonObject inputObject = new JsonObject();
        inputObject.addProperty(inputKey, input);
        final JsonObject result = new JsonObject();
        result.addProperty("id", output);
        final JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "naturesaura:altar");
        recipe.add("input", inputObject);
        recipe.add("output", result);
        recipe.addProperty("aura", aura);
        recipe.addProperty("time", time);
        return recipe;
    }

    private static JsonObject compression(String ingot, String block) {
        final JsonObject recipe = shaped(ingot, block, 1, new String[]{"III", "III", "III"});
        return recipe;
    }

    private static JsonObject decompression(String block, String ingot) {
        return shaped(block, ingot, 9, new String[]{"I"});
    }

    private static JsonObject shaped(String input, String output, int count, String[] pattern) {
        final JsonObject key = new JsonObject();
        final JsonObject inputEntry = new JsonObject();
        inputEntry.addProperty("item", input);
        key.add("I", inputEntry);
        final JsonObject result = new JsonObject();
        result.addProperty("id", output);
        if (count != 1) {
            result.addProperty("count", count);
        }
        final JsonArray patternArray = new JsonArray();
        for (String line : pattern) {
            patternArray.add(line);
        }
        final JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.add("pattern", patternArray);
        recipe.add("key", key);
        recipe.add("result", result);
        return recipe;
    }

    @Override
    public String getName() {
        return "TerraFirmaAura Nature's Aura recipe overrides";
    }
}
