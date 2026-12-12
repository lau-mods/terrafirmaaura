package net.claustra01.tfaura.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.claustra01.tfaura.blockentity.AuraPlantBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * Places aura plants in small patches. Nether plants roll the one in ten chance and search for matching nylium
 * within the original vertical range; overworld plants rely on the TFC climate placement for their biome and height.
 */
public class AuraPlantFeature extends Feature<AuraPlantFeature.Configuration> {
    public AuraPlantFeature(Codec<Configuration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Configuration> context) {
        final WorldGenLevel level = context.level();
        final RandomSource random = context.random();
        final BlockPos origin = context.origin();
        final Configuration config = context.config();

        if (config.chance() > 1 && random.nextInt(config.chance()) != 0) {
            return false;
        }

        int x = origin.getX();
        int z = origin.getZ();
        if (config.nether()) {
            x += random.nextInt(16);
            z += random.nextInt(16);
        }

        boolean placed = false;
        for (int tries = Mth.nextInt(random, 3, 8); tries > 0; tries--) {
            final int patchX = x + Mth.nextInt(random, -5, 5);
            final int patchZ = z + Mth.nextInt(random, -5, 5);
            if (config.nether()) {
                final int y = Mth.nextInt(random, 0, 128);
                for (int offset = 0; offset < 64; offset++) {
                    if (tryPlace(level, random, new BlockPos(patchX, y - offset, patchZ), config)) {
                        placed = true;
                        break;
                    }
                    if (tryPlace(level, random, new BlockPos(patchX, y + offset, patchZ), config)) {
                        placed = true;
                        break;
                    }
                }
            } else {
                final BlockPos surface = new BlockPos(patchX,
                    level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, patchX, patchZ), patchZ);
                if (tryPlace(level, random, surface, config)) {
                    placed = true;
                }
            }
        }
        return placed;
    }

    private static boolean tryPlace(WorldGenLevel level, RandomSource random, BlockPos pos, Configuration config) {
        if (!level.isEmptyBlock(pos)) {
            return false;
        }
        final BlockState state = config.block().getState(random, pos);
        if (!state.canSurvive(level, pos) || !level.setBlock(pos, state, Block.UPDATE_CLIENTS)) {
            return false;
        }
        if (level.getBlockEntity(pos) instanceof AuraPlantBlockEntity plant) {
            plant.markNaturallyGenerated();
        }
        return true;
    }

    public record Configuration(BlockStateProvider block, boolean nether, int chance) implements FeatureConfiguration {
        public static final Codec<Configuration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("block").forGetter(Configuration::block),
            Codec.BOOL.optionalFieldOf("nether", false).forGetter(Configuration::nether),
            Codec.INT.optionalFieldOf("chance", 1).forGetter(Configuration::chance)
        ).apply(instance, Configuration::new));
    }
}
