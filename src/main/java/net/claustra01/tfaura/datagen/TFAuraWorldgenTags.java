package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TFAuraWorldgenTags extends TagsProvider<PlacedFeature> {
    private static final TagKey<PlacedFeature> LAND_PLANTS = TagKey.create(Registries.PLACED_FEATURE,
        ResourceLocation.fromNamespaceAndPath("tfc", "feature/land_plants"));

    public TFAuraWorldgenTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFileHelper) {
        super(output, Registries.PLACED_FEATURE, lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (AuraPlant plant : AuraPlant.VALUES) {
            if (!plant.isNether()) {
                tag(LAND_PLANTS).add(ResourceKey.create(Registries.PLACED_FEATURE, TerraFirmaAura.id(plant.patchPath())));
            }
        }
    }
}
