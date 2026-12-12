package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.RecipeHelpers;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.dries007.tfc.common.recipes.WeldingRecipe;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Collection;
import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MetalForgingGameTest {
    private static final List<ForgeRule> EXPECTED_RULES = List.of(ForgeRule.HIT_LAST, ForgeRule.HIT_SECOND_LAST, ForgeRule.HIT_THIRD_LAST);

    private MetalForgingGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void forgingAndWeldingRespectTierAndTemperature(GameTestHelper helper) {
        final Level level = helper.getLevel();
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final ItemStack ingot = new ItemStack(TFAuraItems.metal(metal, MetalForm.INGOT).get());
            final ItemStack doubleIngot = new ItemStack(TFAuraItems.metal(metal, MetalForm.DOUBLE_INGOT).get());
            final ItemStack sheet = new ItemStack(TFAuraItems.metal(metal, MetalForm.SHEET).get());

            final List<RecipeHolder<AnvilRecipe>> rodRecipes = AnvilRecipe.getAll(level, ingot, metal.anvilTier()).stream()
                .filter(holder -> holder.value().getResultItem(level.registryAccess()).getItem() == TFAuraItems.metal(metal, MetalForm.ROD).get())
                .toList();
            helper.assertTrue(rodRecipes.size() == 1, "Expected one rod anvil recipe for " + metal + " but found " + rodRecipes.size());
            final AnvilRecipe rodRecipe = rodRecipes.getFirst().value();
            helper.assertTrue(rodRecipe.getRules().equals(EXPECTED_RULES), "Unexpected forging rules for " + metal);
            helper.assertTrue(rodRecipe.getMinTier() == metal.anvilTier(), "Unexpected anvil tier for " + metal);
            assertResult(helper, rodRecipe.getResultItem(level.registryAccess()), TFAuraItems.metal(metal, MetalForm.ROD).get(), 2, metal);
            helper.assertTrue(AnvilRecipe.getAll(level, ingot, metal.anvilTier() - 1).stream().noneMatch(holder -> holder.value() == rodRecipe),
                "Rod recipe was available on a too low anvil tier for " + metal);

            final List<RecipeHolder<AnvilRecipe>> sheetRecipes = AnvilRecipe.getAll(level, doubleIngot, metal.anvilTier()).stream()
                .filter(holder -> holder.value().getResultItem(level.registryAccess()).getItem() == TFAuraItems.metal(metal, MetalForm.SHEET).get())
                .toList();
            helper.assertTrue(sheetRecipes.size() == 1, "Expected one sheet anvil recipe for " + metal + " but found " + sheetRecipes.size());
            final AnvilRecipe sheetRecipe = sheetRecipes.getFirst().value();
            helper.assertTrue(sheetRecipe.getRules().equals(EXPECTED_RULES), "Unexpected forging rules for " + metal);
            assertResult(helper, sheetRecipe.getResultItem(level.registryAccess()), TFAuraItems.metal(metal, MetalForm.SHEET).get(), 1, metal);
            helper.assertTrue(AnvilRecipe.getAll(level, doubleIngot, metal.anvilTier() - 1).stream().noneMatch(holder -> holder.value() == sheetRecipe),
                "Sheet recipe was available on a too low anvil tier for " + metal);

            final Collection<RecipeHolder<WeldingRecipe>> weldingRecipes = RecipeHelpers.getRecipes(level, TFCRecipeTypes.WELDING);
            assertWelding(helper, weldingRecipes, metal, ingot, TFAuraItems.metal(metal, MetalForm.DOUBLE_INGOT).get(), 1);
            assertWelding(helper, weldingRecipes, metal, sheet, TFAuraItems.metal(metal, MetalForm.DOUBLE_SHEET).get(), 1);

            helper.assertTrue(MetalForm.ROD.fluidAmount() * 2 == MetalForm.INGOT.fluidAmount(),
                "Rod forging does not preserve metal volume for " + metal);
            helper.assertTrue(MetalForm.SHEET.fluidAmount() == MetalForm.DOUBLE_INGOT.fluidAmount(),
                "Sheet forging does not preserve metal volume for " + metal);
            helper.assertTrue(MetalForm.DOUBLE_INGOT.fluidAmount() == MetalForm.INGOT.fluidAmount() * 2,
                "Double ingot welding does not preserve metal volume for " + metal);
            helper.assertTrue(MetalForm.DOUBLE_SHEET.fluidAmount() == MetalForm.SHEET.fluidAmount() * 2,
                "Double sheet welding does not preserve metal volume for " + metal);

            assertFloat(helper, HeatCapability.getDefinition(ingot).weldingTemperature(), metal.weldingTemperature(),
                "welding temperature for " + metal);
        }
        helper.succeed();
    }

    private static void assertWelding(GameTestHelper helper, Collection<RecipeHolder<WeldingRecipe>> recipes, TFAuraMetal metal,
                                      ItemStack input, Item expected, int expectedCount) {
        final List<WeldingRecipe> matches = recipes.stream()
            .map(RecipeHolder::value)
            .filter(recipe -> recipe.getResultItem(helper.getLevel().registryAccess()).getItem() == expected)
            .toList();
        helper.assertTrue(matches.size() == 1, "Expected one welding recipe for " + expected + " but found " + matches.size());
        final WeldingRecipe recipe = matches.getFirst();
        helper.assertTrue(recipe.getFirstInput().test(input) && recipe.getSecondInput().test(input),
            "Welding recipe does not accept the matching inputs for " + metal);
        assertResult(helper, recipe.getResultItem(helper.getLevel().registryAccess()), expected, expectedCount, metal);
        helper.assertTrue(recipe.getTier() == metal.weldingTier(), "Unexpected welding tier for " + metal);
        helper.assertTrue(recipe.isCorrectTier(metal.weldingTier()), "Welding recipe rejects its own tier for " + metal);
        if (metal.weldingTier() > 0) {
            helper.assertTrue(!recipe.isCorrectTier(metal.weldingTier() - 1), "Welding recipe bypasses the anvil tier for " + metal);
        }
    }

    private static void assertResult(GameTestHelper helper, ItemStack result, Item expected, int count, TFAuraMetal metal) {
        helper.assertTrue(result.getItem() == expected, "Unexpected output for " + metal);
        helper.assertTrue(result.getCount() == count, "Expected " + count + " output items for " + metal + " but found " + result.getCount());
    }

    private static void assertFloat(GameTestHelper helper, float actual, float expected, String label) {
        helper.assertTrue(Math.abs(actual - expected) < 1.0E-4F, "Expected " + expected + " but was " + actual + " for " + label);
    }
}
