package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.heat.HeatCapability;
import net.dries007.tfc.common.component.heat.HeatDefinition;
import net.dries007.tfc.util.data.FluidHeat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MetalRegistrationGameTest {
    private static final TagKey<Fluid> MOLTEN_METALS = TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath("tfc", "molten_metals"));

    private MetalRegistrationGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void metalFormsAndFluidsAreRegistered(GameTestHelper helper) {
        int registeredForms = 0;
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                final Item item = TFAuraItems.metal(metal, form).get();
                final ResourceLocation id = TerraFirmaAura.id("metal/" + form.path() + "/" + metal.getSerializedName());
                helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).equals(id), "Unexpected item id for " + id);
                helper.assertTrue(new ItemStack(item).getRarity() == metal.rarity(), "Unexpected rarity for " + id);

                final HeatDefinition heat = HeatCapability.getDefinition(new ItemStack(item));
                helper.assertTrue(heat != null, "Missing item heat definition for " + id);
                assertFloat(helper, heat.heatCapacity(), metal.heatCapacity(form), "heat capacity for " + id);
                assertFloat(helper, heat.forgingTemperature(), metal.forgingTemperature(), "forging temperature for " + id);
                assertFloat(helper, heat.weldingTemperature(), metal.weldingTemperature(), "welding temperature for " + id);

                final TagKey<Item> commonTag = form.itemTag(metal);
                helper.assertTrue(new ItemStack(item).is(commonTag), "Missing tag " + commonTag.location() + " for " + id);
                registeredForms++;
            }

            final String name = metal.getSerializedName();
            final Fluid source = TFAuraFluids.METAL_FLUIDS.get(metal).getSource();
            final Fluid flowing = TFAuraFluids.METAL_FLUIDS.get(metal).getFlowing();
            helper.assertTrue(BuiltInRegistries.FLUID.getKey(source).equals(ResourceLocation.fromNamespaceAndPath("tfc", "metal/" + name)),
                "Unexpected source fluid id for " + name);
            helper.assertTrue(BuiltInRegistries.FLUID.getKey(flowing).equals(ResourceLocation.fromNamespaceAndPath("tfc", "metal/flowing_" + name)),
                "Unexpected flowing fluid id for " + name);
            helper.assertTrue(source != flowing, "Source and flowing fluid are identical for " + name);
            helper.assertTrue(BuiltInRegistries.FLUID.getTag(MOLTEN_METALS)
                    .map(tag -> tag.stream().anyMatch(holder -> holder.value() == source))
                    .orElse(false),
                "Missing " + MOLTEN_METALS.location() + " entry for " + name);

            final Block fluidBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("tfc", "fluid/metal/" + name));
            helper.assertTrue(BuiltInRegistries.BLOCK.getKey(fluidBlock).equals(ResourceLocation.fromNamespaceAndPath("tfc", "fluid/metal/" + name)),
                "Missing fluid block for " + name);
            helper.assertTrue(fluidBlock.defaultBlockState().getFluidState().getType() == source,
                "Fluid block does not expose the source fluid for " + name);
            helper.assertTrue(fluidBlock.defaultBlockState().getFluidState().isSource(),
                "Fluid block default state is not a source for " + name);

            final FluidHeat fluidHeat = FluidHeat.MANAGER.get(TerraFirmaAura.id(name));
            helper.assertTrue(fluidHeat != null, "Missing fluid heat for " + name);
            helper.assertTrue(fluidHeat.fluid() == source, "Fluid heat points at the wrong fluid for " + name);
            assertFloat(helper, fluidHeat.meltTemperature(), metal.meltingTemperature(), "fluid melting temperature for " + name);
            assertFloat(helper, fluidHeat.specificHeatCapacity(), metal.specificHeatCapacity(), "fluid heat capacity for " + name);
        }

        helper.assertTrue(registeredForms == 20, "Expected 20 metal item forms, found " + registeredForms);

        final Set<ResourceLocation> expectedMetalItems = new HashSet<>();
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                expectedMetalItems.add(TerraFirmaAura.id("metal/" + form.path() + "/" + metal.getSerializedName()));
            }
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            expectedMetalItems.add(TerraFirmaAura.id("metal/" + part.path() + "/infused_iron"));
        }
        final Set<ResourceLocation> metalItems = BuiltInRegistries.ITEM.keySet().stream()
            .filter(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID) && id.getPath().startsWith("metal/"))
            .collect(Collectors.toSet());
        helper.assertTrue(metalItems.equals(expectedMetalItems),
            "Unexpected TerraFirmaAura metal item set: " + metalItems);

        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "infused_iron")),
            "Nature's Aura infused iron ingot is missing");
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "tainted_gold")),
            "Nature's Aura tainted gold ingot is missing");
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "sky_ingot")),
            "Nature's Aura sky ingot is missing");
        helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "depth_ingot")),
            "Nature's Aura depth ingot is missing");
        helper.succeed();
    }

    private static void assertFloat(GameTestHelper helper, float actual, float expected, String label) {
        helper.assertTrue(Math.abs(actual - expected) < 1.0E-4F, "Expected " + expected + " but was " + actual + " for " + label);
    }
}
