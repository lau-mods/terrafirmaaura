package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.metal.TFAuraMetal;
import net.dries007.tfc.common.blocks.MoltenFluidBlock;
import net.dries007.tfc.common.fluids.FluidHolder;
import net.dries007.tfc.common.fluids.MoltenFluid;
import net.dries007.tfc.util.registry.RegistrationHelpers;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class TFAuraFluids {
    private static final String TFC_NAMESPACE = "tfc";

    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, TFC_NAMESPACE);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, TFC_NAMESPACE);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TFC_NAMESPACE);

    public static final Map<TFAuraMetal, FluidHolder<BaseFlowingFluid>> METAL_FLUIDS = registerMetalFluids();
    public static final Map<TFAuraMetal, DeferredHolder<Block, LiquidBlock>> METAL_FLUID_BLOCKS = registerMetalFluidBlocks();

    private TFAuraFluids() {
    }

    private static Map<TFAuraMetal, FluidHolder<BaseFlowingFluid>> registerMetalFluids() {
        final Map<TFAuraMetal, FluidHolder<BaseFlowingFluid>> fluids = new EnumMap<>(TFAuraMetal.class);
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            fluids.put(metal, registerMoltenMetal(metal));
        }
        return Collections.unmodifiableMap(fluids);
    }

    private static Map<TFAuraMetal, DeferredHolder<Block, LiquidBlock>> registerMetalFluidBlocks() {
        final Map<TFAuraMetal, DeferredHolder<Block, LiquidBlock>> blocks = new EnumMap<>(TFAuraMetal.class);
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            blocks.put(metal, BLOCKS.register("fluid/metal/" + metal.getSerializedName(),
                () -> new MoltenFluidBlock(() -> METAL_FLUIDS.get(metal).getSource(), Block.Properties.ofFullCopy(Blocks.LAVA).noLootTable())));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static FluidHolder<BaseFlowingFluid> registerMoltenMetal(TFAuraMetal metal) {
        final String sourceName = "metal/" + metal.getSerializedName();
        final String flowingName = "metal/flowing_" + metal.getSerializedName();
        return RegistrationHelpers.registerFluid(FLUID_TYPES, FLUIDS, sourceName, sourceName, flowingName,
            properties -> properties
                .block(METAL_FLUID_BLOCKS.get(metal))
                .explosionResistance(100),
            () -> new FluidType(moltenFluidProperties()
                .descriptionId("fluid.tfc.metal." + metal.getSerializedName())
                .rarity(metal.rarity())),
            MoltenFluid.Source::new,
            MoltenFluid.Flowing::new);
    }

    private static FluidType.Properties moltenFluidProperties() {
        return FluidType.Properties.create()
            .adjacentPathType(PathType.LAVA)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
            .lightLevel(15)
            .density(3000)
            .viscosity(6000)
            .temperature(1300)
            .canConvertToSource(false)
            .canDrown(false)
            .canExtinguish(false)
            .canHydrate(false)
            .canPushEntity(false)
            .canSwim(false)
            .supportsBoating(false);
    }
}
