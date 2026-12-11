package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.dries007.tfc.common.component.heat.HeatDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

import java.util.concurrent.CompletableFuture;

public class TFAuraItemHeat extends JsonCodecProvider<HeatDefinition> {
    public TFAuraItemHeat(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFileHelper) {
        super(output, PackOutput.Target.DATA_PACK, "tfc/item_heat", PackType.SERVER_DATA, HeatDefinition.CODEC,
            lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void gather() {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                unconditional(TerraFirmaAura.id(metal.getSerializedName() + "/" + form.path()),
                    new HeatDefinition(
                        Ingredient.of(form.itemTag(metal)),
                        metal.heatCapacity(form),
                        metal.forgingTemperature(),
                        metal.weldingTemperature()
                    ));
            }
        }
    }
}
