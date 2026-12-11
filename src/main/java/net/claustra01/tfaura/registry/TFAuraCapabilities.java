package net.claustra01.tfaura.registry;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.claustra01.tfaura.TerraFirmaAura;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class TFAuraCapabilities {
    private TFAuraCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            NaturesAuraAPI.AURA_CONTAINER_BLOCK_CAPABILITY,
            TFAuraBlockEntities.ANCIENT_LEAVES.get(),
            (blockEntity, side) -> blockEntity.getAuraContainer()
        );
    }
}
