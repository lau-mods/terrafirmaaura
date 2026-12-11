package net.claustra01.tfaura.blockentity;

import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AuraPlantBlockEntity extends BlockEntity {
    private static final int GENERATED_AURA = 150_000;
    private static final String NATURAL_TAG = "natural";
    private static final String SUPPLIED_TAG = "supplied";

    private boolean natural;
    private boolean supplied;

    public AuraPlantBlockEntity(BlockPos pos, BlockState state) {
        super(TFAuraBlockEntities.AURA_PLANT.get(), pos, state);
    }

    public void markNaturallyGenerated() {
        natural = true;
        setChanged();
    }

    public boolean isNaturallyGenerated() {
        return natural;
    }

    public void serverTick() {
        if (!natural || supplied) {
            return;
        }
        supplied = true;
        setChanged();
        supplyAura();
    }

    private void supplyAura() {
        int remaining = GENERATED_AURA;
        while (remaining > 0) {
            final BlockPos spot = IAuraChunk.getLowestSpot(level, worldPosition, 35, worldPosition);
            final int stored = IAuraChunk.getAuraChunk(level, spot).storeAura(spot, remaining);
            if (stored <= 0) {
                return;
            }
            remaining -= stored;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(NATURAL_TAG, natural);
        tag.putBoolean(SUPPLIED_TAG, supplied);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        natural = tag.getBoolean(NATURAL_TAG);
        supplied = tag.getBoolean(SUPPLIED_TAG);
    }
}
