package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.dries007.tfc.util.data.FluidHeat;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

import java.util.concurrent.CompletableFuture;

public class TFAuraFluidHeat extends JsonCodecProvider<FluidHeat> {
    public TFAuraFluidHeat(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFileHelper) {
        super(output, PackOutput.Target.DATA_PACK, "tfc/fluid_heat", PackType.SERVER_DATA, FluidHeat.CODEC,
            lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void gather() {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            unconditional(TerraFirmaAura.id(metal.getSerializedName()), new FluidHeat(
                TFAuraFluids.METAL_FLUIDS.get(metal).getSource(),
                metal.meltingTemperature(),
                metal.specificHeatCapacity()
            ));
        }
    }
}
