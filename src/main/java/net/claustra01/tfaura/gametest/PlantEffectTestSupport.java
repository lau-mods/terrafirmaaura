package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.entities.EntityEffectInhibitor;
import de.ellpeck.naturesaura.entities.ModEntities;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.soil.FarmlandBlock;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.climate.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

final class PlantEffectTestSupport {
    private static final int FAR_OFFSET = 10_000;
    private static final int[][] CROP_OFFSETS = {
        {0, 0}, {16, 0}, {-16, 0}, {0, 16}, {0, -16}, {32, 0}, {-32, 0}, {0, 32}, {0, -32}
    };

    record CropSpot(BlockPos pos, CropBlock crop) {
    }

    private PlantEffectTestSupport() {
    }

    static BlockPos spot(GameTestHelper helper, int x, int z) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = helper.absolutePos(new BlockPos(1, 1, 1)).offset(FAR_OFFSET + x, 0, FAR_OFFSET + z);
        level.getChunkAt(spot);
        level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, true);
        return spot;
    }

    static void release(GameTestHelper helper, BlockPos spot) {
        helper.getLevel().setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, false);
    }

    static void setAura(ServerLevel level, BlockPos spot, int delta) {
        final IAuraChunk auraChunk = IAuraChunk.getAuraChunk(level, spot);
        final int current = auraChunk.getDrainSpot(spot);
        if (current > 0) {
            auraChunk.drainAura(spot, current);
        } else if (current < 0) {
            auraChunk.storeAura(spot, -current);
        }

        if (delta > 0) {
            auraChunk.storeAura(spot, delta);
        } else if (delta < 0) {
            auraChunk.drainAura(spot, -delta);
        }
    }

    static void activatePowder(ServerLevel level, ResourceLocation effect, BlockPos pos) {
        final EntityEffectInhibitor powder = new EntityEffectInhibitor(ModEntities.EFFECT_INHIBITOR, level);
        powder.setInhibitedEffect(effect);
        powder.setColor(NaturesAuraAPI.EFFECT_POWDERS.getOrDefault(effect, 0));
        powder.setAmount(24);
        powder.setPos(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        level.addFreshEntity(powder);
        powder.tick();
    }

    static CropSpot findCropSpot(ServerLevel level) {
        final long calendarTick = Calendars.get(level).getTicks();
        for (Crop crop : Crop.values()) {
            final CropBlock block = (CropBlock) TFCBlocks.CROPS.get(crop).get();
            for (int[] offset : CROP_OFFSETS) {
                final int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, offset[0], offset[1]);
                final BlockPos pos = new BlockPos(offset[0], y, offset[1]);
                final int hydration = FarmlandBlock.getInstantHydration(level, pos.below(), calendarTick);
                final float temperature = Climate.getInstantTemperature(level, pos);
                if (block.getClimateRange().checkBoth(hydration, temperature, true)) {
                    level.getChunkAt(pos);
                    level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
                    for (int above = 1; above <= 4; above++) {
                        level.setBlockAndUpdate(pos.above(above), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    }
                    return new CropSpot(pos, block);
                }
            }
        }
        return null;
    }
}
