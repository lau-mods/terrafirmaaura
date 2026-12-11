package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.component.heat.HeatDefinition;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InfusedIronRecyclingGameTest {
    private InfusedIronRecyclingGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void equipmentHeatingUsesMetalAndDurability(GameTestHelper helper) {
        for (InfusedIronPart part : InfusedIronPart.values()) {
            final ItemStack input = new ItemStack(TFAuraItems.infusedIronPart(part).get());
            final RecipeHolder<HeatingRecipe> holder = heatingRecipe(helper, input);
            final HeatingRecipe recipe = holder.value();
            assertFluid(helper, part.fluidAmount(), recipe.assembleFluid(input), part + " via " + holder.id());
            assertHeat(helper, input, part.heatCapacity(), part.toString());
        }

        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            final Item item = BuiltInRegistries.ITEM.get(equipment.id());
            final ItemStack input = new ItemStack(item);
            final RecipeHolder<HeatingRecipe> holder = heatingRecipe(helper, input);
            final HeatingRecipe recipe = holder.value();

            final ItemStack full = input.copy();
            full.setDamageValue(0);
            final FluidStack fullFluid = recipe.assembleFluid(full);
            assertFluid(helper, equipment.fluidAmount(), fullFluid, equipment + " via " + holder.id());

            final ItemStack half = input.copy();
            half.setDamageValue(half.getMaxDamage() / 2);
            final FluidStack halfFluid = recipe.assembleFluid(half);
            assertFluid(helper, scaledAmount(equipment.fluidAmount(), half), halfFluid, equipment + " via " + holder.id());

            final ItemStack nearlyBroken = input.copy();
            nearlyBroken.setDamageValue(nearlyBroken.getMaxDamage() - 1);
            final FluidStack brokenFluid = recipe.assembleFluid(nearlyBroken);
            assertFluid(helper, scaledAmount(equipment.fluidAmount(), nearlyBroken), brokenFluid, equipment + " via " + holder.id());

            helper.assertTrue(halfFluid.getAmount() < fullFluid.getAmount(),
                "Damaged equipment did not return less metal for " + equipment);
            assertHeat(helper, input, equipment.heatCapacity(), equipment.toString());
            assertNoMetalGain(helper, equipment);
        }
        helper.succeed();
    }

    private static RecipeHolder<HeatingRecipe> heatingRecipe(GameTestHelper helper, ItemStack input) {
        final List<RecipeHolder<HeatingRecipe>> matches = helper.getLevel().getRecipeManager()
            .getAllRecipesFor(TFCRecipeTypes.HEATING.get())
            .stream()
            .filter(holder -> holder.value().matches(input))
            .toList();
        helper.assertTrue(matches.size() == 1, "Expected one heating recipe for " + input.getItem() + " but found " + matches.size());
        final RecipeHolder<HeatingRecipe> holder = matches.getFirst();
        helper.assertTrue(!holder.value().getDisplayOutputFluid().isEmpty(),
            "Heating recipe " + holder.id() + " has no fluid output for " + input.getItem());
        helper.assertTrue(holder.value().getTemperature() == TFAuraMetal.INFUSED_IRON.meltingTemperature(),
            "Unexpected melting temperature for " + input.getItem());
        return holder;
    }

    private static void assertFluid(GameTestHelper helper, int amount, FluidStack fluid, String label) {
        if (amount == 0) {
            helper.assertTrue(fluid.isEmpty(), "Heating " + label + " produced " + fluid.getAmount() + " mB instead of nothing");
        } else {
            helper.assertTrue(fluid.getFluid() == TFAuraFluids.METAL_FLUIDS.get(TFAuraMetal.INFUSED_IRON).getSource(),
                "Heating " + label + " produced " + BuiltInRegistries.FLUID.getKey(fluid.getFluid())
                    + " instead of " + BuiltInRegistries.FLUID.getKey(TFAuraFluids.METAL_FLUIDS.get(TFAuraMetal.INFUSED_IRON).getSource()));
        }
        helper.assertTrue(fluid.getAmount() == amount,
            "Expected " + amount + " mB but found " + fluid.getAmount() + " for " + label);
    }

    private static void assertHeat(GameTestHelper helper, ItemStack input, float heatCapacity, String label) {
        final HeatDefinition heat = HeatCapability.getDefinition(input);
        helper.assertTrue(heat != null, "Missing item heat definition for " + label);
        helper.assertTrue(Math.abs(heat.heatCapacity() - heatCapacity) < 1.0E-4F,
            "Unexpected heat capacity for " + label);
        helper.assertTrue(Math.abs(heat.forgingTemperature() - TFAuraMetal.INFUSED_IRON.forgingTemperature()) < 1.0E-4F,
            "Unexpected forging temperature for " + label);
        helper.assertTrue(Math.abs(heat.weldingTemperature() - TFAuraMetal.INFUSED_IRON.weldingTemperature()) < 1.0E-4F,
            "Unexpected welding temperature for " + label);
    }

    private static int scaledAmount(int amount, ItemStack input) {
        return Mth.floor(amount * (1.0F - input.getDamageValue() / (float) input.getMaxDamage()));
    }

    private static void assertNoMetalGain(GameTestHelper helper, InfusedIronEquipment equipment) {
        final int inputMetal = equipment.part().fluidAmount()
            + (equipment.isArmor() ? equipment.weldingSheet().fluidAmount() : 0);
        helper.assertTrue(equipment.fluidAmount() == inputMetal,
            "Equipment heating does not match the metal used to make " + equipment);
    }
}
