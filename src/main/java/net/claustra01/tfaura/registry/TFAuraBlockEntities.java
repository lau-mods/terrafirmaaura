package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.blockentity.AncientLeavesBlockEntity;
import net.claustra01.tfaura.blockentity.AuraPlantBlockEntity;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.wood.AncientSaplingBlockEntity;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Arrays;

public final class TFAuraBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TerraFirmaAura.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AncientSaplingBlockEntity>> TICK_COUNTER =
        BLOCK_ENTITIES.register("tick_counter",
            () -> BlockEntityType.Builder.of(AncientSaplingBlockEntity::new, TFAuraWoodBlocks.ANCIENT_SAPLING.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AncientLeavesBlockEntity>> ANCIENT_LEAVES =
        BLOCK_ENTITIES.register("ancient_leaves",
            () -> BlockEntityType.Builder.of(AncientLeavesBlockEntity::new, TFAuraWoodBlocks.ANCIENT_LEAVES.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AuraPlantBlockEntity>> AURA_PLANT =
        BLOCK_ENTITIES.register("aura_plant", () -> BlockEntityType.Builder.of(
            AuraPlantBlockEntity::new,
            Arrays.stream(AuraPlant.VALUES).map(plant -> TFAuraBlocks.plant(plant).get()).toArray(Block[]::new)
        ).build(null));

    private TFAuraBlockEntities() {
    }
}
