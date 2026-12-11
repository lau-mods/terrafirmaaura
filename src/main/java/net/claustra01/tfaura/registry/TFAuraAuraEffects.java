package net.claustra01.tfaura.registry;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.claustra01.tfaura.aura.effect.animal.TFCAnimalBreedingEffect;
import net.claustra01.tfaura.aura.effect.animal.TFCAngerEffect;

public final class TFAuraAuraEffects {
    private TFAuraAuraEffects() {
    }

    public static void register() {
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCAnimalBreedingEffect.NAME, TFCAnimalBreedingEffect::new);
        NaturesAuraAPI.DRAIN_SPOT_EFFECTS.put(TFCAngerEffect.NAME, TFCAngerEffect::new);
    }
}
