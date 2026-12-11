package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.stream.Stream;

public class TFAuraBlockLoot extends BlockLootSubProvider {
    public TFAuraBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(TFAuraWoodBlocks.ANCIENT_LOG.get());
        dropSelf(TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_WOOD.get());
        dropSelf(TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_PLANKS.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_STAIRS.get());
        add(TFAuraWoodBlocks.ANCIENT_SLAB.get(), createSlabItemTable(TFAuraWoodBlocks.ANCIENT_SLAB.get()));
        dropSelf(TFAuraWoodBlocks.ANCIENT_FENCE.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get());
        dropSelf(TFAuraWoodBlocks.ANCIENT_SAPLING.get());
        dropPottedContents(TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get());
        add(TFAuraWoodBlocks.ANCIENT_LEAVES.get(),
            createLeavesDrops(TFAuraWoodBlocks.ANCIENT_LEAVES.get(), TFAuraWoodBlocks.ANCIENT_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Stream.of(
            TFAuraWoodBlocks.ANCIENT_LOG.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get(),
            TFAuraWoodBlocks.ANCIENT_PLANKS.get(),
            TFAuraWoodBlocks.ANCIENT_STAIRS.get(),
            TFAuraWoodBlocks.ANCIENT_SLAB.get(),
            TFAuraWoodBlocks.ANCIENT_FENCE.get(),
            TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get(),
            TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get(),
            TFAuraWoodBlocks.ANCIENT_LEAVES.get(),
            TFAuraWoodBlocks.ANCIENT_SAPLING.get(),
            TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get()
        ).toList();
    }
}
