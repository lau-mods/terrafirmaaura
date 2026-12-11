package net.claustra01.tfaura.event;

import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.DecayedLeavesBlock;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Nature's Aura's gold fiber only recognizes vanilla leaves. TFC leaves need the same fiber use to reach the
 * convertible tag, so the server handles the block before the item's own use runs.
 */
@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class GoldenLeafEvents {
    private GoldenLeafEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) {
            return;
        }

        final ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.GOLD_FIBER)) {
            return;
        }

        final BlockState state = event.getLevel().getBlockState(event.getPos());
        if (state.getBlock() instanceof GoldenLeavesBlock || state.getBlock() instanceof DecayedLeavesBlock) {
            stopItemUse(event);
            return;
        }
        if (!GoldenLeavesBlock.convert(event.getLevel(), event.getPos())) {
            return;
        }

        stack.shrink(1);
        stopItemUse(event);
    }

    private static void stopItemUse(PlayerInteractEvent.RightClickBlock event) {
        event.setUseItem(TriState.FALSE);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
