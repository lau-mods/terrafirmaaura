package net.claustra01.tfaura.wood;

import net.claustra01.tfaura.blockentity.AncientLeavesBlockEntity;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCLeavesBlock;
import net.dries007.tfc.util.registry.RegistryWood;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class AncientLeavesBlock extends TFCLeavesBlock implements EntityBlock {
    public AncientLeavesBlock(ExtendedProperties properties, RegistryWood wood) {
        super(properties, wood, null, null);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AncientLeavesBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != TFAuraBlockEntities.ANCIENT_LEAVES.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof AncientLeavesBlockEntity leaves) {
                leaves.serverTick();
            }
        };
    }
}
