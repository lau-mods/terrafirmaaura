package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.blockentity.AuraPlantBlockEntity;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlantAuraGameTest {
    private static final int GENERATED_AURA = 150_000;
    private static final int MEASURE_RADIUS = 64;

    private PlantAuraGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 200)
    public static void naturalPlantsSupplyAuraOnce(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0));
        final BlockPos featureCenter = new BlockPos(base.getX(), 64, base.getZ());
        final BlockPos center = featureCenter.above();
        drainAura(level, center);

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                level.setBlockAndUpdate(featureCenter.offset(dx, 0, dz), Blocks.DIRT.defaultBlockState());
                for (int dy = 1; dy <= 3; dy++) {
                    level.setBlockAndUpdate(featureCenter.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }

        final AuraPlant naturalPlant = AuraPlant.AURA_BLOOM;
        final ConfiguredFeature<?, ?> feature = level.registryAccess()
            .lookupOrThrow(Registries.CONFIGURED_FEATURE)
            .getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, TerraFirmaAura.id(naturalPlant.patchPath())))
            .value();
        final Block naturalBlock = TFAuraBlocks.plant(naturalPlant).get();

        final List<AuraPlantBlockEntity> natural = new ArrayList<>();
        for (int seed = 0; seed < 100 && natural.isEmpty(); seed++) {
            feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), featureCenter);
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    if (level.getBlockEntity(featureCenter.offset(dx, 1, dz)) instanceof AuraPlantBlockEntity plant
                        && level.getBlockState(featureCenter.offset(dx, 1, dz)).is(naturalBlock)
                        && !natural.contains(plant)) {
                        natural.add(plant);
                    }
                }
            }
        }
        helper.assertTrue(!natural.isEmpty(), "The aura plant feature did not generate a plant");
        for (AuraPlantBlockEntity plant : natural) {
            helper.assertTrue(plant.isNaturallyGenerated(), "A generated plant was not marked as natural");
        }

        final BlockPos handSupport = featureCenter.offset(0, 0, 8);
        level.setBlockAndUpdate(handSupport, Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(handSupport.above(), naturalBlock.defaultBlockState());
        final AuraPlantBlockEntity handPlaced = (AuraPlantBlockEntity) level.getBlockEntity(handSupport.above());
        helper.assertTrue(!handPlaced.isNaturallyGenerated(), "A hand-placed plant was marked as naturally generated");

        final int beforeFirstTicks = sumAura(level, center);
        helper.runAfterDelay(2, () -> {
            final int afterFirstTicks = sumAura(level, center);
            helper.assertTrue(afterFirstTicks - beforeFirstTicks == natural.size() * GENERATED_AURA,
                "Generated plants did not supply 150,000 aura each on their first tick");

            helper.runAfterDelay(2, () -> {
                helper.assertTrue(sumAura(level, center) == afterFirstTicks,
                    "Generated plants supplied aura again after their first tick");

                final AuraPlantBlockEntity processed = natural.getFirst();
                final BlockPos processedPos = processed.getBlockPos();
                final BlockState processedState = processed.getBlockState();
                final CompoundTag saved = processed.saveWithFullMetadata(level.registryAccess());
                helper.assertTrue(saved.getBoolean("natural") && saved.getBoolean("supplied"),
                    "The processed plant did not save its natural and supplied flags");

                level.setBlockAndUpdate(processedPos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(processedPos, processedState);
                final AuraPlantBlockEntity reloaded = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
                reloaded.setLevel(level);
                reloaded.loadWithComponents(saved, level.registryAccess());
                final int beforeReloadTick = sumAura(level, center);
                reloaded.serverTick();
                helper.assertTrue(sumAura(level, center) == beforeReloadTick,
                    "A processed plant supplied aura after reloading");

                level.setBlockAndUpdate(processedPos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(processedPos.below(), Blocks.DIRT.defaultBlockState());
                place(level, player, naturalBlock, processedPos.below());
                final AuraPlantBlockEntity replaced = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
                helper.assertTrue(replaced != null && !replaced.isNaturallyGenerated(),
                    "A re-placed plant was marked as naturally generated");
                final int beforeReplaceTick = sumAura(level, center);
                replaced.serverTick();
                helper.assertTrue(sumAura(level, center) == beforeReplaceTick, "A re-placed plant supplied aura");
                helper.succeed();
            });
        });
    }

    private static int sumAura(ServerLevel level, BlockPos center) {
        final int[] total = {0};
        IAuraChunk.getSpotsInArea(level, center, MEASURE_RADIUS, (pos, amount) -> total[0] += amount);
        return total[0];
    }

    private static void drainAura(ServerLevel level, BlockPos center) {
        IAuraChunk.getSpotsInArea(level, center, MEASURE_RADIUS, (pos, amount) ->
            IAuraChunk.getAuraChunk(level, pos).drainAura(pos, amount, true, true));
    }

    private static void place(ServerLevel level, Player player, Block block, BlockPos support) {
        final ItemStack stack = new ItemStack(block.asItem());
        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(support), Direction.UP, support, false);
        stack.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit));
    }
}
