package net.claustra01.tfaura;

import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.dries007.tfc.client.extensions.FluidRendererExtension;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TFAuraClient {
    private static final ResourceLocation MOLTEN_STILL = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_still");
    private static final ResourceLocation MOLTEN_FLOW = ResourceLocation.fromNamespaceAndPath("tfc", "block/molten_flow");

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
}
