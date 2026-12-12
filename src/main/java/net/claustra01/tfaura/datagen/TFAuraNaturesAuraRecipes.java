package net.claustra01.tfaura.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.claustra01.tfaura.recipe.RecipePatches;
import net.claustra01.tfaura.recipe.RecipeScope;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Writes the Nature's Aura recipes that TerraFirmaAura replaces or disables.
 * The unchanged fields are copied from the Nature's Aura jar so KEEP and OUT_OF_SCOPE recipes stay untouched.
 */
public class TFAuraNaturesAuraRecipes implements DataProvider {
    private static final List<String> IN_SCOPE_RITUALS = List.of(
        "ancient_sapling", "crushing_catalyst", "eye", "nature_altar", "nether_grass_powder",
        "token_anger", "token_fear", "token_joy", "token_sorrow"
    );
    private final PackOutput.PathProvider recipes;

    public TFAuraNaturesAuraRecipes(PackOutput output) {
        this.recipes = output.createPathProvider(PackOutput.Target.DATA_PACK, "recipe");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        final List<CompletableFuture<?>> writes = new ArrayList<>();

        for (String name : IN_SCOPE_RITUALS) {
            final JsonObject recipe = readRecipe("tree_ritual/" + name);
            RecipePatches.applyRitual(recipe, name);
            save(cache, "tree_ritual/" + name, recipe, writes);
        }

        RecipePatches.RECIPES.forEach((path, patch) -> {
            final JsonObject recipe = readRecipe(path);
            RecipePatches.apply(recipe, patch);
            save(cache, path, recipe, writes);
        });

        save(cache, "gold_powder", goldPowder(), writes);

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
        RecipeScope.entries().forEach((path, entry) -> {
            if (entry.kind() == RecipeScope.Kind.DISABLE) {
                save(cache, path, disabled.deepCopy(), writes);
            }
        });

        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private void save(CachedOutput cache, String path, JsonObject recipe, List<CompletableFuture<?>> writes) {
        final RecipeScope.Entry entry = RecipeScope.entries().get(path);
        if (entry == null || entry.kind() == RecipeScope.Kind.KEEP || entry.kind() == RecipeScope.Kind.OUT_OF_SCOPE) {
            throw new IllegalStateException("Cannot override Nature's Aura recipe outside TFAura scope: " + path);
        }
        final Path target = recipes.json(ResourceLocation.fromNamespaceAndPath("naturesaura", path));
        writes.add(DataProvider.saveStable(cache, recipe, target));
    }

    private JsonObject readRecipe(String path) {
        final String resource = "data/naturesaura/recipe/" + path + ".json";
        final Path file = ModList.get().getModFileById("naturesaura").getFile()
            .getSecureJar().getRootPath().resolve(resource);
        try (InputStream stream = Files.newInputStream(file)) {
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Missing Nature's Aura recipe resource: " + resource, e);
        }
    }

    private static JsonObject goldPowder() {
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", "naturesaura:gold_leaf");
        final JsonObject result = new JsonObject();
        result.addProperty("id", "naturesaura:gold_powder");
        result.addProperty("count", 2);
        final JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "tfc:quern");
        recipe.add("ingredient", ingredient);
        recipe.add("result", result);
        return recipe;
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
        return shaped(ingot, block, 1, new String[]{"III", "III", "III"});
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
