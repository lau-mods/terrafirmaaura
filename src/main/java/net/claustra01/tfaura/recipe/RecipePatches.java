package net.claustra01.tfaura.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.Map;

/** Material substitutions applied to Nature's Aura recipe JSON by datagen and verified by GameTest. */
public final class RecipePatches {
    public static final Map<String, Patch> RECIPES = Map.ofEntries(
        Map.entry("altar/egg", patch(refs("minecraft:apple", "tfc:food/red_apple"), refs())),
        Map.entry("altar/infused_stone", patch(refs("minecraft:stone", "#c:stones/raw"), refs())),
        Map.entry("altar/sand", patch(refs("minecraft:cobblestone", "#c:cobblestones/normal"), refs())),
        Map.entry("altar/water", patch(refs("minecraft:glass_bottle", "#tfc:glass_bottles"), refs())),
        Map.entry("animal_container", patch(
            refs("minecraft:wheat", "tfc:food/wheat_grain", "minecraft:wheat_seeds", "tfc:seeds/wheat"), refs())),
        Map.entry("aura_cache", patch(refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron"), refs())),
        Map.entry("aura_timer", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron", "minecraft:smooth_stone", "#c:stones/smooth"),
            refs())),
        Map.entry("bottle_two_the_rebottling", patch(
            refs("minecraft:glass_bottle", "#tfc:glass_bottles"), refs("minecraft:planks", "minecraft:wooden_buttons"))),
        Map.entry("calling_spirit", patch(refs(
            "naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron",
            "naturesaura:tainted_gold", "tfaura:metal/ingot/tainted_gold",
            "minecraft:diamond", "#c:gems/diamond"), refs())),
        Map.entry("farming_stencil", patch(
            refs("minecraft:dirt", "#tfc:dirt"), refs("minecraft:planks", "tfc:lumber"))),
        Map.entry("flower_generator", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron"), refs("minecraft:planks", "tfc:lumber"))),
        Map.entry("gold_brick", patch(refs("minecraft:stone_bricks", "#tfaura:tfc_stone_bricks"), refs())),
        Map.entry("grated_chute", patch(refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron"), refs())),
        Map.entry("hopper_upgrade", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron"),
            refs("c:ingots/iron", "c:ingots/wrought_iron"))),
        Map.entry("item_distributor", patch(refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron"), refs())),
        Map.entry("moss_generator", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron",
                "minecraft:mossy_cobblestone", "#c:cobblestones/mossy"), refs())),
        Map.entry("pickup_stopper", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron",
                "minecraft:cobblestone", "#c:cobblestones/normal"), refs())),
        Map.entry("placer", patch(
            refs("naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron",
                "minecraft:cobblestone", "#c:cobblestones/normal"), refs())),
        Map.entry("projectile_generator", patch(refs("naturesaura:tainted_gold", "tfaura:metal/ingot/tainted_gold"), refs())),
        Map.entry("range_visualizer", patch(refs(
            "naturesaura:infused_iron", "tfaura:metal/ingot/infused_iron",
            "naturesaura:ancient_planks", "tfaura:wood/lumber/ancient",
            "naturesaura:ancient_stick", "tfaura:wood/lumber/ancient"), refs())),
        Map.entry("slime_split_generator", patch(refs("naturesaura:tainted_gold", "tfaura:metal/ingot/tainted_gold"), refs()))
    );
    public static final Map<String, Patch> RITUALS = Map.ofEntries(
        Map.entry("ancient_sapling", patch(refs(
            "minecraft:oak_sapling", "#tfaura:tree_ritual_saplings",
            "minecraft:dandelion", "#minecraft:small_flowers",
            "minecraft:poppy", "#minecraft:small_flowers",
            "minecraft:wheat_seeds", "#c:seeds",
            "minecraft:sugar_cane", "#tfaura:tree_ritual_sugarcanes"), refs())),
        Map.entry("eye", patch(refs("minecraft:gold_ingot", "#c:ingots/gold"), refs())),
        Map.entry("nature_altar", patch(refs("minecraft:stone", "#c:stones", "minecraft:gold_ingot", "#c:ingots/gold"), refs())),
        Map.entry("nether_grass_powder", patch(refs("minecraft:short_grass", "#minecraft:small_flowers"), refs())),
        Map.entry("token_anger", patch(refs("minecraft:magma_block", "#tfaura:tree_ritual_magma_rocks"), refs())),
        Map.entry("token_joy", patch(refs(
            "minecraft:apple", "#c:foods/fruit",
            "minecraft:torch", "tfc:torch",
            "minecraft:iron_ingot", "#c:ingots/wrought_iron"), refs())),
        Map.entry("token_sorrow", patch(refs(
            "minecraft:beef", "#c:foods/raw_meat",
            "minecraft:mutton", "#c:foods/raw_meat",
            "minecraft:chicken", "#c:foods/raw_meat",
            "minecraft:porkchop", "#c:foods/raw_meat",
            "minecraft:glass", "tfc:poured_glass"), refs("minecraft:fishes", "c:foods/fish"))),
        Map.entry("crushing_catalyst", patch(refs(), refs())),
        Map.entry("token_fear", patch(refs(), refs()))
    );

    private RecipePatches() {
    }

    public static void apply(JsonElement element, Patch patch) {
        if (element.isJsonObject()) {
            final JsonObject object = element.getAsJsonObject();
            if (object.has("item") && patch.items().containsKey(object.get("item").getAsString())) {
                final String replacement = patch.items().get(object.get("item").getAsString());
                object.remove("item");
                addReference(object, replacement);
                return;
            }
            if (object.has("tag") && patch.tags().containsKey(object.get("tag").getAsString())) {
                object.addProperty("tag", patch.tags().get(object.get("tag").getAsString()));
                return;
            }
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                apply(entry.getValue(), patch);
            }
        } else if (element.isJsonArray()) {
            final JsonArray array = element.getAsJsonArray();
            for (JsonElement child : array) {
                apply(child, patch);
            }
        }
    }

    public static void applyRitual(JsonObject recipe, String name) {
        apply(recipe, RITUALS.get(name));
        if (name.equals("token_sorrow")) {
            // The reference recipe uses one raw-meat tag ingredient, not four identical alternatives.
            final JsonArray ingredients = recipe.getAsJsonArray("ingredients");
            final JsonArray alternatives = ingredients.get(3).getAsJsonArray();
            ingredients.set(3, alternatives.get(0));
        }
        final JsonObject sapling = new JsonObject();
        sapling.addProperty("tag", "tfaura:tree_ritual_saplings");
        recipe.add("sapling", sapling);
        if (name.equals("ancient_sapling")) {
            final JsonObject output = new JsonObject();
            output.addProperty("id", "tfaura:wood/sapling/ancient");
            output.addProperty("count", 2);
            recipe.add("output", output);
        }
    }

    private static void addReference(JsonObject object, String reference) {
        if (reference.startsWith("#")) {
            object.addProperty("tag", reference.substring(1));
        } else {
            object.addProperty("item", reference);
        }
    }

    public static Map<String, String> refs(String... pairs) {
        final Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return Map.copyOf(map);
    }

    public static Patch patch(Map<String, String> items, Map<String, String> tags) {
        return new Patch(items, tags);
    }

    public record Patch(Map<String, String> items, Map<String, String> tags) {
    }
}
