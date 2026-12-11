package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.GoldenLeavesTags;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.registry.TFAuraTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.claustra01.tfaura.wood.WoodTags;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TFAuraBlockTags extends BlockTagsProvider {
    private static final Plant[] TFC_ABSORBER_FLOWERS = {
        Plant.GOLDENROD, Plant.ROSE, Plant.ALLIUM, Plant.ANTHURIUM, Plant.BLOOD_LILY, Plant.BLUE_GINGER,
        Plant.BLUE_ORCHID, Plant.BUTTERCUP, Plant.BUTTERFLY_MILKWEED, Plant.BLACK_ORCHID, Plant.CALENDULA,
        Plant.CORNFLOWER, Plant.DANDELION, Plant.DESERT_FLAME, Plant.EDELWEISS, Plant.FIELD_HORSETAIL,
        Plant.GRAPE_HYACINTH, Plant.HELICONIA, Plant.HEATHER, Plant.HOUSTONIA, Plant.NASTURTIUM,
        Plant.OXEYE_DAISY, Plant.POPPY, Plant.PULSATILLA, Plant.SILVER_SPURFLOWER, Plant.SNAPDRAGON_PINK,
        Plant.SNAPDRAGON_RED, Plant.SNAPDRAGON_WHITE, Plant.SNAPDRAGON_YELLOW, Plant.TRILLIUM,
        Plant.TROPICAL_MILKWEED, Plant.TULIP_ORANGE, Plant.TULIP_RED, Plant.TULIP_PINK, Plant.TULIP_WHITE,
        Plant.YELLOW_SAXIFRAGE
    };

    public TFAuraBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                           ExistingFileHelper existingFileHelper) {
        super(output, lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.LOGS).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get()
        );
        tag(BlockTags.LOGS_THAT_BURN).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get()
        );
        tag(WoodTags.LOGS_THAT_LOG).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get()
        );
        tag(WoodTags.ANCIENT_LOGS).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get()
        );
        tag(BlockTags.PLANKS).add(TFAuraWoodBlocks.ANCIENT_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(TFAuraWoodBlocks.ANCIENT_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS).add(TFAuraWoodBlocks.ANCIENT_SLAB.get());
        tag(BlockTags.WOODEN_FENCES).add(TFAuraWoodBlocks.ANCIENT_FENCE.get(), TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get());
        tag(BlockTags.LEAVES).add(
            TFAuraWoodBlocks.ANCIENT_LEAVES.get(),
            TFAuraWoodBlocks.GOLDEN_LEAVES.get(),
            TFAuraWoodBlocks.DECAYED_LEAVES.get()
        );
        tag(BlockTags.MINEABLE_WITH_HOE).add(
            TFAuraWoodBlocks.ANCIENT_LEAVES.get(),
            TFAuraWoodBlocks.GOLDEN_LEAVES.get(),
            TFAuraWoodBlocks.DECAYED_LEAVES.get()
        );
        tag(GoldenLeavesTags.CONVERTIBLE)
            .add(TFAuraWoodBlocks.ANCIENT_LEAVES.get())
            .addOptionalTag(TFCTags.Blocks.SEASONAL_LEAVES.location())
            .addOptionalTag(TFCTags.Blocks.FRUIT_TREE_LEAVES.location())
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arborfirmacraft", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arbor_firmacraft", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("afc", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("beneath", "leaves"));
        tag(BlockTags.MINEABLE_WITH_AXE).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.ANCIENT_PLANKS.get(),
            TFAuraWoodBlocks.ANCIENT_STAIRS.get(),
            TFAuraWoodBlocks.ANCIENT_SLAB.get(),
            TFAuraWoodBlocks.ANCIENT_FENCE.get(),
            TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get(),
            TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get()
        );

        final var flowers = tag(TFAuraTags.Blocks.ABSORBER_FLOWERS);
        for (Plant plant : TFC_ABSORBER_FLOWERS) {
            flowers.add(TFCBlocks.PLANTS.get(plant).get());
        }
        flowers.add(
            TFAuraBlocks.plant(AuraPlant.AURA_BLOOM).get(),
            TFAuraBlocks.plant(AuraPlant.AURA_MUSHROOM).get(),
            TFAuraBlocks.plant(AuraPlant.CRIMSON_AURA_MUSHROOM).get(),
            TFAuraBlocks.plant(AuraPlant.WARPED_AURA_MUSHROOM).get()
        );

        tag(TFAuraTags.Blocks.AURA_NATURE_EFFECTS)
            .addOptionalTag(TFCTags.Blocks.NATURAL_REGROWING_PLANTS.location())
            .addOptionalTag(TFCTags.Blocks.SPREADING_BUSHES.location())
            .addOptionalTag(TFCTags.Blocks.LIVING_SPREADING_BUSHES.location())
            .addOptionalTag(TFCTags.Blocks.THORNY_BUSHES.location())
            .addOptionalTag(TFCTags.Blocks.FRUIT_TREE_SAPLING.location())
            .addOptionalTag(TFCTags.Blocks.BAMBOO_SAPLING.location())
            .addOptionalTag(TFCTags.Blocks.GRASS.location())
            .addTag(BlockTags.SAPLINGS)
            .addTag(BlockTags.FLOWERS)
            .addTag(BlockTags.SMALL_FLOWERS)
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("beneath", "plants"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("beneath", "saplings"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("beneath", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arborfirmacraft", "plants"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arborfirmacraft", "saplings"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arborfirmacraft", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arbor_firmacraft", "plants"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arbor_firmacraft", "saplings"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arbor_firmacraft", "leaves"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("afc", "plants"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("afc", "saplings"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("afc", "leaves"));
    }
}