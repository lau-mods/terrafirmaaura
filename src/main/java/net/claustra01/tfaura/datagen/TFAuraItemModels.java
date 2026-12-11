package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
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
                final ResourceLocation id = BuiltInRegistries.ITEM.getKey(TFAuraItems.metal(metal, form).get());
                getBuilder("item/" + id.getPath())
                    .parent(new ModelFile.UncheckedModelFile("item/generated"))
                    .texture("layer0", ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath()));
            }
        }
    }
}
