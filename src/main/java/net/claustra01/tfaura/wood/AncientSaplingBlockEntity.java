package net.claustra01.tfaura.wood;

import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AncientSaplingBlockEntity extends TickCounterBlockEntity {
    public AncientSaplingBlockEntity(BlockPos pos, BlockState state) {
        super(TFAuraBlockEntities.TICK_COUNTER.get(), pos, state);
    }

    public static void reset(Level level, BlockPos pos) {
        level.getBlockEntity(pos, TFAuraBlockEntities.TICK_COUNTER.get()).ifPresent(TickCounterBlockEntity::resetCounter);
    }
}
