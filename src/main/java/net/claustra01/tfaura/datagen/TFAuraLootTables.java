package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.Set;

public class TFAuraLootTables extends BlockLootSubProvider {
    protected TFAuraLootTables(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
        for (AuraPlant plant : AuraPlant.VALUES) {
            dropSelf(TFAuraBlocks.plant(plant).get());
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Arrays.stream(AuraPlant.VALUES).map(plant -> (Block) TFAuraBlocks.plant(plant).get()).toList();
    }
}
