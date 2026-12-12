package net.claustra01.tfaura.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.claustra01.tfaura.blockentity.AuraPlantBlockEntity;
import net.claustra01.tfaura.plant.AuraPlant;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AuraPlantBlock extends BushBlock implements EntityBlock {
    private static final MapCodec<AuraPlantBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(AuraPlant.CODEC.fieldOf("plant").forGetter(block -> block.plant))
            .apply(instance, AuraPlantBlock::new));

    private final AuraPlant plant;

    public AuraPlantBlock(AuraPlant plant) {
        super(Properties.of()
            .mapColor(plant.mapColor())
            .lightLevel(state -> plant.lightLevel())
            .noCollission()
            .noOcclusion()
            .speedFactor(0.8F)
            .instabreak()
            .sound(SoundType.GRASS));
        this.plant = plant;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return plant.canSurviveOn(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return plant.shape();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (plant.damagesEntities()) {
            entity.hurt(level.damageSources().cactus(), 1.0F);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuraPlantBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof AuraPlantBlockEntity plantEntity) {
                plantEntity.serverTick();
            }
        };
    }
}
