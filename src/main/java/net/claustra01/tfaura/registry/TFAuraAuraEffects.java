package net.claustra01.tfaura.registry;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.chunk.effect.PlantBoostEffect;
import net.claustra01.tfaura.aura.effect.animal.TFCAnimalBreedingEffect;
import net.claustra01.tfaura.aura.effect.animal.TFCAngerEffect;
import net.claustra01.tfaura.aura.effect.plant.NaturesAuraGrassDieWrapper;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantBoostEffect;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantDecayEffect;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public final class TFAuraAuraEffects {
    private TFAuraAuraEffects() {
    }

    public static void register() {
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCAnimalBreedingEffect.NAME, TFCAnimalBreedingEffect::new);
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCAngerEffect.NAME, TFCAngerEffect::new);
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCPlantBoostEffect.NAME, TFCPlantBoostEffect::new);
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCPlantDecayEffect.NAME, TFCPlantDecayEffect::new);
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(NaturesAuraGrassDieWrapper.NAME, NaturesAuraGrassDieWrapper::new);
        NaturesAuraAPI.EFFECT_POWDERS.put(TFCPlantBoostEffect.NAME, 0x7BE65A);
        NaturesAuraAPI.EFFECT_POWDERS.put(TFCPlantDecayEffect.NAME, 0x72624D);

        for (Block block : BuiltInRegistries.BLOCK) {
            if (TFCPlantEffect.isTfcPlantBlock(block)) {
                PlantBoostEffect.EXCEPTIONS.add(block);
            }
        }
    }
}
