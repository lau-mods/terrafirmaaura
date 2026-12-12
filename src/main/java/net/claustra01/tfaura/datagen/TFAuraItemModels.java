package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class TFAuraItemModels extends ItemModelProvider {
    public TFAuraItemModels(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                generated(BuiltInRegistries.ITEM.getKey(TFAuraItems.metal(metal, form).get()));
            }
        }

        generated(BuiltInRegistries.BLOCK.getKey(TFAuraWoodBlocks.ANCIENT_LOG.get()));
        generated(BuiltInRegistries.BLOCK.getKey(TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get()));
        generated(BuiltInRegistries.BLOCK.getKey(TFAuraWoodBlocks.ANCIENT_WOOD.get()));
        generated(BuiltInRegistries.BLOCK.getKey(TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get()));
        blockItem(TFAuraWoodBlocks.ANCIENT_PLANKS.get());
        blockItem(TFAuraWoodBlocks.ANCIENT_STAIRS.get());
        blockItem(TFAuraWoodBlocks.ANCIENT_SLAB.get());
        blockItem(TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get());
        blockItem(TFAuraWoodBlocks.ANCIENT_LEAVES.get());
        blockItem(TFAuraWoodBlocks.GOLDEN_LEAVES.get());
        blockItem(TFAuraWoodBlocks.DECAYED_LEAVES.get());
        getBuilder("item/wood/fence/ancient")
            .parent(new ModelFile.UncheckedModelFile(modLoc("wood/fence/ancient_inventory")));
        getBuilder("item/wood/log_fence/ancient")
            .parent(new ModelFile.UncheckedModelFile(modLoc("wood/log_fence/ancient_inventory")));
        getBuilder("item/wood/sapling/ancient")
            .parent(new ModelFile.UncheckedModelFile("item/generated"))
            .texture("layer0", TerraFirmaAura.id("item/wood/sapling/ancient"));
        getBuilder("item/wood/lumber/ancient")
            .parent(new ModelFile.UncheckedModelFile("item/generated"))
            .texture("layer0", TerraFirmaAura.id("item/wood/lumber/ancient"));

        for (AuraPlant plant : AuraPlant.VALUES) {
            getBuilder("item/" + plant.path())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/" + plant.path()));
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            generated(BuiltInRegistries.ITEM.getKey(TFAuraItems.infusedIronPart(part).get()));
        }
    }

    private void blockItem(net.minecraft.world.level.block.Block block) {
        final ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        getBuilder("item/" + id.getPath())
            .parent(new ModelFile.UncheckedModelFile(id.getNamespace() + ":" + id.getPath()));
    }

    private void generated(ResourceLocation id) {
        getBuilder("item/" + id.getPath())
            .parent(new ModelFile.UncheckedModelFile("item/generated"))
            .texture("layer0", ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath()));
    }
}
