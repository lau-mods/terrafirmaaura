package net.claustra01.tfaura.wood;

import net.claustra01.tfaura.registry.ModWoods;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCSaplingBlock;
import net.dries007.tfc.util.Helpers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AncientSaplingBlock extends TFCSaplingBlock {
    public AncientSaplingBlock(ExtendedProperties properties) {
        super(ModWoods.ANCIENT.tree(), properties, ModWoods.ANCIENT.ticksToGrow(), false);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        AncientSaplingBlockEntity.reset(level, pos);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return Helpers.isBlock(state, TFCTags.Blocks.TREE_GROWS_ON);
    }
}
