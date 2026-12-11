package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class TFAuraBlockStates extends BlockStateProvider {
    public TFAuraBlockStates(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (AuraPlant plant : AuraPlant.VALUES) {
            simpleBlock(TFAuraBlocks.plant(plant).get(),
                models().getBuilder("block/" + plant.path())
                    .parent(new ModelFile.UncheckedModelFile("minecraft:block/cross"))
                    .texture("cross", modLoc("block/" + plant.path()))
                    .renderType("cutout"));
        }
    }
}
