package net.claustra01.tfaura.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.claustra01.tfaura.recipe.RecipePatches;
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
    private static final List<String> DISABLED_RECIPES = List.of(
        "altar/gold_powder",
        "ancient_bark", "ancient_planks", "ancient_planks_from_bark", "ancient_slab", "ancient_stairs", "ancient_stick",
        "animal_generator", "animal_spawner", "blast_furnace_booster", "oak_generator", "snow_creator", "weather_changer",
        "tree_ritual/furnace_heater", "tree_ritual/ore_spawn_powder",
        "animal_spawner/armadillo", "animal_spawner/axolotl", "animal_spawner/bat", "animal_spawner/bee",
        "animal_spawner/blaze", "animal_spawner/bogged", "animal_spawner/breeze", "animal_spawner/camel",
        "animal_spawner/cat", "animal_spawner/cave_spider", "animal_spawner/chicken", "animal_spawner/cow",
        "animal_spawner/creeper", "animal_spawner/dolphin", "animal_spawner/donkey", "animal_spawner/enderman",
        "animal_spawner/endermite", "animal_spawner/fox", "animal_spawner/frog", "animal_spawner/ghast",
        "animal_spawner/glow_squid", "animal_spawner/goat", "animal_spawner/guardian", "animal_spawner/hoglin",
        "animal_spawner/horse", "animal_spawner/husk", "animal_spawner/llama", "animal_spawner/magma_cube",
        "animal_spawner/mooshroom", "animal_spawner/mule", "animal_spawner/ocelot", "animal_spawner/panda",
        "animal_spawner/parrot", "animal_spawner/phantom", "animal_spawner/pig", "animal_spawner/piglin",
        "animal_spawner/piglin_brute", "animal_spawner/polar_bear", "animal_spawner/rabbit", "animal_spawner/sheep_black",
        "animal_spawner/sheep_blue", "animal_spawner/sheep_brown", "animal_spawner/sheep_cyan",
        "animal_spawner/sheep_gray", "animal_spawner/sheep_green", "animal_spawner/sheep_light_blue",
        "animal_spawner/sheep_light_gray", "animal_spawner/sheep_lime", "animal_spawner/sheep_magenta",
        "animal_spawner/sheep_orange", "animal_spawner/sheep_pink", "animal_spawner/sheep_purple",
        "animal_spawner/sheep_red", "animal_spawner/sheep_white", "animal_spawner/sheep_yellow",
        "animal_spawner/shulker", "animal_spawner/silverfish", "animal_spawner/skeleton", "animal_spawner/slime",
        "animal_spawner/sniffer", "animal_spawner/spider", "animal_spawner/squid", "animal_spawner/stray",
        "animal_spawner/strider", "animal_spawner/tadpole", "animal_spawner/turtle", "animal_spawner/witch",
        "animal_spawner/wither_skeleton", "animal_spawner/wolf", "animal_spawner/zoglin", "animal_spawner/zombie",
        "animal_spawner/zombified_piglin"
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
        for (String path : DISABLED_RECIPES) {
            save(cache, path, disabled.deepCopy(), writes);
        }

        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private void save(CachedOutput cache, String path, JsonObject recipe, List<CompletableFuture<?>> writes) {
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
