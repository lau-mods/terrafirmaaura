package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.block.AuraPlantBlock;
import net.claustra01.tfaura.plant.AuraPlant;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class TFAuraBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TerraFirmaAura.MOD_ID);

    public static final Map<AuraPlant, DeferredBlock<Block>> PLANTS = registerPlants();

    private TFAuraBlocks() {
    }

    public static DeferredBlock<Block> plant(AuraPlant plant) {
        return PLANTS.get(plant);
    }

    private static Map<AuraPlant, DeferredBlock<Block>> registerPlants() {
        final Map<AuraPlant, DeferredBlock<Block>> plants = new EnumMap<>(AuraPlant.class);
        for (AuraPlant plant : AuraPlant.VALUES) {
            plants.put(plant, BLOCKS.register(plant.path(), () -> new AuraPlantBlock(
                AuraPlantBlock.defaultProperties(),
                plant
            )));
        }
        return Collections.unmodifiableMap(plants);
    }
}
