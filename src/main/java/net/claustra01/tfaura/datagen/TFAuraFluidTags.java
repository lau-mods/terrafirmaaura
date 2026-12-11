package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TFAuraFluidTags extends FluidTagsProvider {
    private static final TagKey<Fluid> MOLTEN_METALS = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("tfc", "molten_metals"));

    public TFAuraFluidTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFileHelper) {
        super(output, lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            tag(MOLTEN_METALS).add(TFAuraFluids.METAL_FLUIDS.get(metal).getSource());
        }
    }
}
