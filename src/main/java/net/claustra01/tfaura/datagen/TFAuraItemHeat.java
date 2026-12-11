package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.heat.HeatDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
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
        for (InfusedIronPart part : InfusedIronPart.values()) {
            unconditional(TerraFirmaAura.id("infused_iron/" + part.path()),
                new HeatDefinition(
                    Ingredient.of(TFAuraItems.infusedIronPart(part).get()),
                    part.heatCapacity(),
                    TFAuraMetal.INFUSED_IRON.forgingTemperature(),
                    TFAuraMetal.INFUSED_IRON.weldingTemperature()
                ));
        }
        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            unconditional(TerraFirmaAura.id("equipment/" + equipment.recipePath()),
                new HeatDefinition(
                    Ingredient.of(BuiltInRegistries.ITEM.get(equipment.id())),
                    equipment.heatCapacity(),
                    TFAuraMetal.INFUSED_IRON.forgingTemperature(),
                    TFAuraMetal.INFUSED_IRON.weldingTemperature()
                ));
        }
    }
}
