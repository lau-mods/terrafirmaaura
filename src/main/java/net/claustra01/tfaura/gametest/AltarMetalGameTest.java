package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import de.ellpeck.naturesaura.recipes.AltarRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

@net.neoforged.neoforge.gametest.GameTestHolder(TerraFirmaAura.MOD_ID)
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
public final class AltarMetalGameTest {
    private AltarMetalGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void altarConvertsTfcMetalsToTfauraIngots(GameTestHelper helper) {
        final Item wroughtIron = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "metal/ingot/wrought_iron"));
        final Item gold = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "metal/ingot/gold"));

        assertAltar(helper, "altar/infused_iron", new ItemStack(wroughtIron),
            TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, MetalForm.INGOT).get(), 15000, 80);
        assertAltar(helper, "altar/tainted_gold", new ItemStack(gold),
            TFAuraItems.metal(TFAuraMetal.TAINTED_GOLD, MetalForm.INGOT).get(), 3000, 300);

        final Item wroughtIronBlock = BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "metal/block/wrought_iron"));
        final Item goldBlock = BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "metal/block/gold"));

        assertAltar(helper, "altar/infused_iron_block", new ItemStack(wroughtIronBlock), null, 135000, 700);
        assertAltar(helper, "altar/tainted_gold_block", new ItemStack(goldBlock), null, 27000, 2625);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void compressionAndDecompressionRoundTripTfauraMetals(GameTestHelper helper) {
        assertCompression(helper, "infused_iron_block", "naturesaura:infused_iron_block", TFAuraMetal.INFUSED_IRON);
        assertDecompression(helper, "infused_iron", "naturesaura:infused_iron_block", TFAuraMetal.INFUSED_IRON);
        assertCompression(helper, "tainted_gold_block", "naturesaura:tainted_gold_block", TFAuraMetal.TAINTED_GOLD);
        assertDecompression(helper, "tainted_gold", "naturesaura:tainted_gold_block", TFAuraMetal.TAINTED_GOLD);
        helper.succeed();
    }

    private static void assertAltar(GameTestHelper helper, String path, ItemStack input, Item expectedOutput,
                                    int aura, int time) {
        final RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", path)).orElse(null);
        helper.assertTrue(holder != null, "Missing altar recipe " + path);
        helper.assertTrue(holder.value() instanceof AltarRecipe, "Unexpected altar recipe type for " + path);
        final AltarRecipe recipe = (AltarRecipe) holder.value();
        helper.assertTrue(recipe.input.test(input), "Altar recipe does not accept " + input.getItem() + " for " + path);
        helper.assertTrue(recipe.aura == aura, "Unexpected aura cost for " + path);
        helper.assertTrue(recipe.time == time, "Unexpected processing time for " + path);
        if (expectedOutput != null) {
            helper.assertTrue(recipe.output.getItem() == expectedOutput,
                "Altar recipe does not output the TerraFirmaAura ingot for " + path);
            helper.assertTrue(recipe.output.getCount() == 1, "Altar recipe must output exactly one ingot for " + path);
        }
    }

    private static void assertCompression(GameTestHelper helper, String path, String blockId, TFAuraMetal metal) {
        final RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", path)).orElse(null);
        helper.assertTrue(holder != null, "Missing compression recipe " + path);
        final ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(result.getItem() == BuiltInRegistries.ITEM.get(ResourceLocation.parse(blockId)),
            "Compression does not output the Nature's Aura block for " + path);
        final Item ingot = TFAuraItems.metal(metal, MetalForm.INGOT).get();
        helper.assertTrue(hasIngredient(holder.value(), ingot), "Compression does not consume the TFAura ingot for " + path);
    }

    private static void assertDecompression(GameTestHelper helper, String path, String blockId, TFAuraMetal metal) {
        final RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", path)).orElse(null);
        helper.assertTrue(holder != null, "Missing decompression recipe " + path);
        final ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(result.getItem() == TFAuraItems.metal(metal, MetalForm.INGOT).get(),
            "Decompression does not return the TFAura ingot for " + path);
        helper.assertTrue(result.getCount() == 9, "Decompression must return nine ingots for " + path);
        helper.assertTrue(hasIngredient(holder.value(), BuiltInRegistries.ITEM.get(ResourceLocation.parse(blockId))),
            "Decompression does not consume the Nature's Aura block for " + path);
    }

    private static boolean hasIngredient(Recipe<?> recipe, Item item) {
        return recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(new ItemStack(item)));
    }
}
