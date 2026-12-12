package net.claustra01.tfaura.compat.botanist;

import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.TerraFirmaAura;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.crop.DoubleCropBlock;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.items.TFCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Adds TFC soil and crop behavior to Nature's Aura's Botanist tools without replacing the tools themselves.
 */
@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID)
public final class BotanistEventHandler {
    private static final int GRASSIFY_DURABILITY = 5;
    private static final int PAVE_DURABILITY = 1;

    private BotanistEventHandler() {
    }

    @SubscribeEvent
    public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK
            || !event.getItemStack().is(ModItems.INFUSED_IRON_SHOVEL)) {
            return;
        }

        final Player player = event.getPlayer();
        if (player == null) {
            return;
        }
        final Level level = event.getLevel();
        final BlockPos clickedPos = event.getPos();
        final BlockState clickedState = level.getBlockState(clickedPos);
        final boolean grassify = grassFor(clickedState.getBlock()) != null;
        if (!grassify && pathFor(clickedState.getBlock()) == null) {
            return;
        }

        final int radius = player.isShiftKeyDown() ? 0 : 1;
        final Direction face = event.getFace();
        final int durabilityCost = grassify ? GRASSIFY_DURABILITY : PAVE_DURABILITY;
        int converted = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                final BlockPos targetPos = clickedPos.offset(x, 0, z);
                final BlockState targetState = level.getBlockState(targetPos);
                final BlockState convertedState = grassify ? grassFor(targetState.getBlock()) : pathFor(targetState.getBlock());
                if (convertedState == null || !level.getBlockState(targetPos.above()).isAir()) {
                    continue;
                }
                if (!grassify && (face == Direction.DOWN
                    || !player.mayUseItemAt(targetPos.relative(face), face, event.getItemStack()))) {
                    continue;
                }

                if (!level.isClientSide) {
                    if (grassify) {
                        level.setBlockAndUpdate(targetPos, convertedState);
                    } else {
                        level.setBlock(targetPos, convertedState, Block.UPDATE_ALL_IMMEDIATE);
                    }
                }
                converted++;
            }
        }

        if (converted == 0) {
            return;
        }
        if (!level.isClientSide) {
            final ItemStack stack = event.getItemStack();
            if (!player.isCreative()) {
                stack.hurtAndBreak(durabilityCost, player, LivingEntity.getSlotForHand(event.getHand()));
            }
        }
        level.playSound(player, clickedPos, grassify ? SoundEvents.GRASS_PLACE : SoundEvents.SHOVEL_FLATTEN,
            SoundSource.BLOCKS, 1.0F, 1.0F);
        event.cancelWithResult(ItemInteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || player.isCreative()
            || !event.getTool().is(ModItems.INFUSED_IRON_HOE)) {
            return;
        }

        final BlockState state = event.getState();
        if (!(state.getBlock() instanceof CropBlock cropBlock)
            || (state.hasProperty(DoubleCropBlock.PART)
                && state.getValue(DoubleCropBlock.PART) != DoubleCropBlock.Part.BOTTOM)
            || state.getValue(cropBlock.getAgeProperty()) < cropBlock.getMaxAge()) {
            return;
        }

        final Crop crop = findCultivatedCrop(state.getBlock());
        if (crop == null || event.getLevel().getRandom().nextInt(4) != 0) {
            return;
        }

        final ItemEntity seed = new ItemEntity(event.getLevel(),
            event.getPos().getX() + 0.5,
            event.getPos().getY() + 0.5,
            event.getPos().getZ() + 0.5,
            new ItemStack(TFCItems.CROP_SEEDS.get(crop).asItem()));
        seed.setDefaultPickUpDelay();
        event.getDrops().add(seed);
    }

    private static BlockState grassFor(Block block) {
        for (SoilBlockType.Variant variant : SoilBlockType.Variant.values()) {
            if (soil(SoilBlockType.DIRT, variant) == block) {
                return soil(SoilBlockType.GRASS, variant).defaultBlockState();
            }
        }
        return null;
    }

    private static BlockState pathFor(Block block) {
        for (SoilBlockType.Variant variant : SoilBlockType.Variant.values()) {
            if (soil(SoilBlockType.GRASS, variant) == block) {
                return soil(SoilBlockType.GRASS_PATH, variant).defaultBlockState();
            }
        }
        return null;
    }

    private static Block soil(SoilBlockType type, SoilBlockType.Variant variant) {
        return TFCBlocks.SOIL.get(type).get(variant).get();
    }

    private static Crop findCultivatedCrop(Block block) {
        for (Crop crop : Crop.values()) {
            if (TFCBlocks.CROPS.get(crop).get() == block) {
                return crop;
            }
        }
        return null;
    }
}