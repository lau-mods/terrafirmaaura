package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.registry.TFAuraTags;
import net.claustra01.tfaura.ritual.TreeRitualTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.claustra01.tfaura.wood.WoodTags;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TFAuraItemTags extends ItemTagsProvider {
    public TFAuraItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                          CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookup, blockTags, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MetalForm form : MetalForm.values()) {
            for (TFAuraMetal metal : TFAuraMetal.VALUES) {
                tag(form.itemTag(metal)).add(TFAuraItems.metal(metal, form).get());
                tag(form.parentItemTag()).addTag(form.itemTag(metal));
            }
        }

        tag(ItemTags.LOGS).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get().asItem()
        );
        tag(ItemTags.LOGS_THAT_BURN).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get().asItem()
        );
        tag(WoodTags.LOGS_THAT_LOG_ITEM).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get().asItem()
        );
        tag(WoodTags.ANCIENT_LOGS_ITEM).add(
            TFAuraWoodBlocks.ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get().asItem(),
            TFAuraWoodBlocks.ANCIENT_WOOD.get().asItem(),
            TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get().asItem()
        );
        tag(WoodTags.LUMBER).add(TFAuraWoodBlocks.ANCIENT_LUMBER.get());
        tag(ItemTags.PLANKS).add(TFAuraWoodBlocks.ANCIENT_PLANKS.get().asItem());
        tag(ItemTags.WOODEN_STAIRS).add(TFAuraWoodBlocks.ANCIENT_STAIRS.get().asItem());
        tag(ItemTags.WOODEN_SLABS).add(TFAuraWoodBlocks.ANCIENT_SLAB.get().asItem());
        tag(ItemTags.WOODEN_FENCES).add(
            TFAuraWoodBlocks.ANCIENT_FENCE.get().asItem(),
            TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get().asItem()
        );
        tag(ItemTags.FENCE_GATES).add(TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get().asItem());
        tag(ItemTags.LEAVES).add(
            TFAuraWoodBlocks.ANCIENT_LEAVES.get().asItem(),
            TFAuraWoodBlocks.GOLDEN_LEAVES.get().asItem(),
            TFAuraWoodBlocks.DECAYED_LEAVES.get().asItem()
        );

        final List<Item> ritualSaplings = new ArrayList<>();
        for (Wood wood : Wood.VALUES) {
            final Item sapling = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("tfc", "wood/sapling/" + wood.getSerializedName()));
            if (sapling != null) {
                ritualSaplings.add(sapling);
            }
        }
        ritualSaplings.add(TFAuraWoodBlocks.ANCIENT_SAPLING.get().asItem());
        tag(TreeRitualTags.SAPLINGS).add(ritualSaplings.toArray(Item[]::new));

        final var stoneBricks = tag(TFAuraTags.Items.TFC_STONE_BRICKS);
        for (Rock rock : Rock.VALUES) {
            stoneBricks.add(rock.getBlock(Rock.BlockType.BRICKS).get().asItem());
        }
        tag(TreeRitualTags.SUGARCANES).add(BuiltInRegistries.ITEM.get(
            ResourceLocation.fromNamespaceAndPath("tfc", "food/sugarcane")));
        final var magmaRocks = tag(TreeRitualTags.MAGMA_ROCKS);
        magmaRocks.add(Items.MAGMA_BLOCK);
        for (String rock : List.of("rhyolite", "gabbro", "diorite", "basalt", "andesite", "granite", "dacite")) {
            magmaRocks.add(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "rock/magma/" + rock)));
        }
    }
}
