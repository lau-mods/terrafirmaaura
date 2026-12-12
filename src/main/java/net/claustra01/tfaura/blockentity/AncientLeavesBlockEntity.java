package net.claustra01.tfaura.blockentity;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.container.NaturalAuraContainer;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds aura for one ancient leaf. The container starts full when the leaf is placed, persists its stored aura, and
 * the leaf turns into decayed leaves only after the stored aura reaches zero.
 */
public class AncientLeavesBlockEntity extends BlockEntity {
    public static final int AURA_CAPACITY = 2_000;
    public static final int AURA_TRANSFER = 500;
    public static final int AURA_COLOR = 13_522_057;

    private final NaturalAuraContainer container = new NaturalAuraContainer(
        NaturesAuraAPI.TYPE_OVERWORLD,
        AURA_CAPACITY,
        AURA_TRANSFER
    ) {
        @Override
        public int getAuraColor() {
            return AURA_COLOR;
        }

        @Override
        public int storeAura(int amountToStore, boolean simulate) {
            final int stored = super.storeAura(amountToStore, simulate);
            if (stored > 0 && !simulate) {
                markAuraChanged();
            }
            return stored;
        }

        @Override
        public int drainAura(int amountToDrain, boolean simulate) {
            final int drained = super.drainAura(amountToDrain, simulate);
            if (drained > 0 && !simulate) {
                markAuraChanged();
            }
            return drained;
        }
    };

    public AncientLeavesBlockEntity(BlockPos pos, BlockState state) {
        super(TFAuraBlockEntities.ANCIENT_LEAVES.get(), pos, state);
    }

    public NaturalAuraContainer getAuraContainer() {
        return container;
    }

    public void serverTick() {
        if (container.getStoredAura() <= 0) {
            level.setBlockAndUpdate(worldPosition, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());
        }
    }

    private void markAuraChanged() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        container.writeNBT(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        container.readNBT(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
