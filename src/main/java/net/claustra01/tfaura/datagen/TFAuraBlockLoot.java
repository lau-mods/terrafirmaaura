package net.claustra01.tfaura.datagen;

import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.Tags;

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

        add(TFAuraWoodBlocks.ANCIENT_LEAVES.get(), leafDrops(TFAuraWoodBlocks.ANCIENT_LEAVES.get()));
        add(TFAuraWoodBlocks.DECAYED_LEAVES.get(), leafDrops(TFAuraWoodBlocks.DECAYED_LEAVES.get()));
        add(TFAuraWoodBlocks.GOLDEN_LEAVES.get(), leafDrops(TFAuraWoodBlocks.GOLDEN_LEAVES.get())
            .withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ModItems.GOLD_LEAF)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(TFAuraWoodBlocks.GOLDEN_LEAVES.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(GoldenLeavesBlock.STAGE, GoldenLeavesBlock.HIGHEST_STAGE)))
                    .when(LootItemRandomChanceCondition.randomChance(0.75F))
                    .when(ExplosionCondition.survivesExplosion()))));
    }

    private LootTable.Builder leafDrops(Block leaf) {
        return LootTable.lootTable()
            .withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(leaf).when(
                    MatchTool.toolMatches(ItemPredicate.Builder.item().of(Tags.Items.TOOLS_SHEAR)).or(hasSilkTouch()))));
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
            TFAuraWoodBlocks.GOLDEN_LEAVES.get(),
            TFAuraWoodBlocks.DECAYED_LEAVES.get(),
            TFAuraWoodBlocks.ANCIENT_SAPLING.get(),
            TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get()
        ).toList();
    }
}
