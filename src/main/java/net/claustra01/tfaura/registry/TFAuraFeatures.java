package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.worldgen.AuraPlantFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TFAuraFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
        DeferredRegister.create(Registries.FEATURE, TerraFirmaAura.MOD_ID);

    public static final DeferredHolder<Feature<?>, AuraPlantFeature> AURA_PLANT =
        FEATURES.register("aura_plant", () -> new AuraPlantFeature(AuraPlantFeature.Configuration.CODEC));

    private TFAuraFeatures() {
    }
}
