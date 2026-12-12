package net.claustra01.tfaura;

import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TFAuraClient {
    private static final ResourceLocation MOLTEN_STILL = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_still");
    private static final ResourceLocation MOLTEN_FLOW = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_flow");
    private static final int ANCIENT_LEAF_COLOR = 15031191;
    private static final int GOLDEN_LEAF_COLOR = 15924992;

    private TFAuraClient() {
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            event.registerFluidType(new FluidRendererExtension(
                0xFF000000 | metal.color(),
                MOLTEN_STILL,
                MOLTEN_FLOW,
                null,
                null
            ), TFAuraFluids.METAL_FLUIDS.get(metal).getType());
        }
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> ANCIENT_LEAF_COLOR, TFAuraWoodBlocks.ANCIENT_LEAVES.get());
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null) {
                return GOLDEN_LEAF_COLOR;
            }
            final int foliage = BiomeColors.getAverageFoliageColor(level, pos);
            final float ratio = state.getValue(GoldenLeavesBlock.STAGE) / (float) GoldenLeavesBlock.HIGHEST_STAGE;
            return FastColor.ARGB32.lerp(ratio, foliage, GOLDEN_LEAF_COLOR);
        }, TFAuraWoodBlocks.GOLDEN_LEAVES.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> ANCIENT_LEAF_COLOR, TFAuraWoodBlocks.ANCIENT_LEAVES.get().asItem());
        event.register((stack, tintIndex) -> GOLDEN_LEAF_COLOR, TFAuraWoodBlocks.GOLDEN_LEAVES.get().asItem());
    }
}
