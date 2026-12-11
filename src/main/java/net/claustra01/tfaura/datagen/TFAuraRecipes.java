package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.recipes.WeldingRecipe;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TFAuraRecipes extends RecipeProvider {
    private static final List<ForgeRule> FORGE_RULES = List.of(ForgeRule.HIT_LAST, ForgeRule.HIT_SECOND_LAST, ForgeRule.HIT_THIRD_LAST);

    public TFAuraRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final String name = metal.getSerializedName();
            final Ingredient ingot = Ingredient.of(MetalForm.INGOT.itemTag(metal));
            final Ingredient doubleIngot = Ingredient.of(MetalForm.DOUBLE_INGOT.itemTag(metal));
            final Ingredient sheet = Ingredient.of(MetalForm.SHEET.itemTag(metal));

            output.accept(TerraFirmaAura.id("anvil/metal/rod/" + name), new AnvilRecipe(
                ingot,
                metal.anvilTier(),
                FORGE_RULES,
                false,
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.ROD).get(), 2)
            ), null);
            output.accept(TerraFirmaAura.id("anvil/metal/sheet/" + name), new AnvilRecipe(
                doubleIngot,
                metal.anvilTier(),
                FORGE_RULES,
                false,
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.SHEET).get())
            ), null);
            output.accept(TerraFirmaAura.id("welding/metal/double_ingot/" + name), new WeldingRecipe(
                ingot,
                ingot,
                metal.weldingTier(),
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.DOUBLE_INGOT).get()),
                WeldingRecipe.Behavior.IGNORE
            ), null);
            output.accept(TerraFirmaAura.id("welding/metal/double_sheet/" + name), new WeldingRecipe(
                sheet,
                sheet,
                metal.weldingTier(),
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.DOUBLE_SHEET).get()),
                WeldingRecipe.Behavior.IGNORE
            ), null);

            for (MetalForm form : MetalForm.values()) {
                output.accept(TerraFirmaAura.id("heating/metal/" + form.path() + "/" + name), new HeatingRecipe(
                    Ingredient.of(form.itemTag(metal)),
                    ItemStackProvider.empty(),
                    new FluidStack(TFAuraFluids.METAL_FLUIDS.get(metal).getSource(), form.fluidAmount()),
                    metal.meltingTemperature(),
                    false
                ), null);
            }
        }
    }
}
