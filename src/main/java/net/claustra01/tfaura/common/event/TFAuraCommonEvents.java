package net.claustra01.tfaura.common.event;

import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.common.block.TFAuraGoldenLeavesBlock;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.crop.DoubleCropBlock;
import net.dries007.tfc.common.blocks.soil.IDirtBlock;
import net.dries007.tfc.common.blocks.soil.IGrassBlock;
import net.dries007.tfc.common.items.TFCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID)
public final class TFAuraCommonEvents {
    private static final float INFUSED_HOE_EXTRA_SEED_CHANCE = 0.25F;

    private TFAuraCommonEvents() {
    }

    @SubscribeEvent
    public static void onUseItemOnBlock(UseItemOnBlockEvent event) {
        if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_BEFORE_BLOCK) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (stack.is(ModItems.INFUSED_IRON_SHOVEL) && useInfusedShovelOnTFCSoil(event)) {
            event.cancelWithResult(ItemInteractionResult.SUCCESS);
            return;
        }

        if (!stack.is(ModItems.GOLD_FIBER) || !TFAuraGoldenLeavesBlock.isConvertibleLeaf(event.getLevel().getBlockState(event.getPos()))) {
            return;
        }

        if (TFAuraGoldenLeavesBlock.convert(event.getLevel(), event.getPos())) {
            Player player = event.getPlayer();
            if (!event.getLevel().isClientSide && (player == null || !player.getAbilities().instabuild)) {
                stack.shrink(1);
            }
            event.cancelWithResult(ItemInteractionResult.SUCCESS);
        }
    }

    @SubscribeEvent
    public static void onCropBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack tool = player.getMainHandItem();
        BlockState state = event.getState();
        if (player.getAbilities().instabuild || !tool.is(ModItems.INFUSED_IRON_HOE)
            || !(state.getBlock() instanceof CropBlock cropBlock)
            || state.getValue(cropBlock.getAgeProperty()) < cropBlock.getMaxAge()
            || state.hasProperty(DoubleCropBlock.PART) && state.getValue(DoubleCropBlock.PART) != DoubleCropBlock.Part.BOTTOM
            || level.random.nextFloat() >= INFUSED_HOE_EXTRA_SEED_CHANCE) {
            return;
        }

        Crop crop = findCultivatedCrop(state.getBlock());
        if (crop != null) {
            Block.popResource(level, event.getPos(), new ItemStack(TFCItems.CROP_SEEDS.get(crop).asItem()));
        }
    }

    private static boolean useInfusedShovelOnTFCSoil(UseItemOnBlockEvent event) {
        Player player = event.getPlayer();
        if (player == null) {
            return false;
        }

        Level level = event.getLevel();
        BlockPos clickedPos = event.getPos();
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.getBlock() instanceof IDirtBlock dirt && level.getBlockState(clickedPos.above()).isAir()) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(clickedPos, dirt.getGrass());
                damageTool(event, 5);
            }
            level.playSound(player, clickedPos, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        }

        int radius = player.isShiftKeyDown() ? 0 : 1;
        boolean flattened = false;
        UseOnContext originalContext = event.getUseOnContext();
        Direction face = event.getFace();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                BlockPos targetPos = clickedPos.offset(x, 0, z);
                BlockState targetState = level.getBlockState(targetPos);
                if (!(targetState.getBlock() instanceof IGrassBlock)
                    || face == Direction.DOWN
                    || !level.getBlockState(targetPos.above()).isAir()
                    || !player.mayUseItemAt(targetPos.relative(face), face, event.getItemStack())) {
                    continue;
                }

                BlockHitResult targetHit = new BlockHitResult(
                    originalContext.getClickLocation(),
                    face,
                    targetPos,
                    originalContext.isInside()
                );
                UseOnContext targetContext = new UseOnContext(player, event.getHand(), targetHit);
                BlockState pathState = targetState.getToolModifiedState(targetContext, ItemAbilities.SHOVEL_FLATTEN, false);
                if (pathState != null) {
                    if (!level.isClientSide) {
                        level.setBlock(targetPos, pathState, Block.UPDATE_ALL_IMMEDIATE);
                    }
                    flattened = true;
                }
            }
        }

        if (flattened) {
            if (!level.isClientSide) {
                damageTool(event, 1);
            }
            level.playSound(player, clickedPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return flattened;
    }

    private static void damageTool(UseItemOnBlockEvent event, int amount) {
        Player player = event.getPlayer();
        if (player != null && !player.getAbilities().instabuild) {
            event.getItemStack().hurtAndBreak(amount, player, LivingEntity.getSlotForHand(event.getHand()));
        }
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
