package net.claustra01.tfaura.client.tooltip;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.recipe.DisabledContent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, value = Dist.CLIENT)
public final class DisabledTooltip {
    private DisabledTooltip() {
    }

    @SubscribeEvent
    public static void addDisabledTooltip(ItemTooltipEvent event) {
        if (DisabledContent.isDisabled(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.tfaura.disabled").withStyle(ChatFormatting.RED));
        }
    }
}
