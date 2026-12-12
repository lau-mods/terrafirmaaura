package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MetalHeatingGameTest {
    private MetalHeatingGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void heatingConvertsFormsAtMeltingPoint(GameTestHelper helper) {
        final RecipeManager recipes = helper.getLevel().getRecipeManager();
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                final ItemStack input = new ItemStack(TFAuraItems.metal(metal, form).get());
                final List<RecipeHolder<HeatingRecipe>> matches = recipes.getAllRecipesFor(TFCRecipeTypes.HEATING.get())
                    .stream()
                    .filter(holder -> holder.value().matches(input))
                    .toList();
                helper.assertTrue(matches.size() == 1, "Expected one heating recipe for " + input.getItem() + " but found " + matches.size());

                final HeatingRecipe recipe = matches.getFirst().value();
                assertFloat(helper, recipe.getTemperature(), metal.meltingTemperature(), "heating temperature for " + input.getItem());
                final FluidStack molten = recipe.assembleFluid(input);
                helper.assertTrue(molten.getFluid() == TFAuraFluids.METAL_FLUIDS.get(metal).getSource(),
                    "Wrong molten fluid for " + input.getItem());
                helper.assertTrue(molten.getAmount() == form.fluidAmount(),
                    "Expected " + form.fluidAmount() + " mB for " + input.getItem() + " but found " + molten.getAmount());

                HeatCapability.setTemperature(input, metal.meltingTemperature() - 1.0F);
                helper.assertTrue(HeatCapability.getTemperature(input) < recipe.getTemperature(),
                    "Input was treated as melted below its melting point: " + input.getItem());
                HeatCapability.setTemperature(input, metal.meltingTemperature());
                helper.assertTrue(HeatCapability.getTemperature(input) >= recipe.getTemperature(),
                    "Input was not treated as melted at its melting point: " + input.getItem());
            }
        }
        helper.succeed();
    }

    private static void assertFloat(GameTestHelper helper, float actual, float expected, String label) {
        helper.assertTrue(Math.abs(actual - expected) < 1.0E-4F, "Expected " + expected + " but was " + actual + " for " + label);
    }
}
