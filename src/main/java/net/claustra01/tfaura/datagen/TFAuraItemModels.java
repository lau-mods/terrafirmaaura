package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraItems;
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
        for (AuraPlant plant : AuraPlant.VALUES) {
            getBuilder("item/" + plant.path())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", modLoc("item/" + plant.path()));
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            generated(BuiltInRegistries.ITEM.getKey(TFAuraItems.infusedIronPart(part).get()));
        }
    }

    private void generated(ResourceLocation id) {
        getBuilder("item/" + id.getPath())
            .parent(new ModelFile.UncheckedModelFile("item/generated"))
            .texture("layer0", ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath()));
    }
}
