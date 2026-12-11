package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.claustra01.tfaura.wood.WoodTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TFAuraBlockTags extends BlockTagsProvider {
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
        tag(BlockTags.LEAVES).add(TFAuraWoodBlocks.ANCIENT_LEAVES.get());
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
    }
}
