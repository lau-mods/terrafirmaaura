package net.claustra01.tfaura.worldgen.tree;

import net.claustra01.tfaura.TerraFirmaAura;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class AncientTrees {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANCIENT =
        ResourceKey.create(Registries.CONFIGURED_FEATURE, TerraFirmaAura.id("tree/ancient"));

    private AncientTrees() {
    }
}
