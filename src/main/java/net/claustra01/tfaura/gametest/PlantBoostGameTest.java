package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.ModConfig;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import de.ellpeck.naturesaura.chunk.effect.PlantBoostEffect;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantBoostEffect;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blockentities.TickingPlantBlockEntity;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.blocks.plant.fruit.FruitBlocks;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.function.BiPredicate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlantBoostGameTest {
    private PlantBoostGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void plantBoostThresholdsAndCosts(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 0, 0);
        final TestBoost effect = new TestBoost();

        try {
            PlantEffectTestSupport.setAura(level, spot, 0);
            helper.assertTrue(!effect.calc(level, spot, 0), "Neutral aura activated plant boost");
            helper.assertTrue(!effect.calc(level, spot, 249_999), "Below threshold aura activated plant boost");

            assertValues(helper, level, spot, effect, 250_000, 1, 4, 0.25F, 1, 2_500, 4);
            assertValues(helper, level, spot, effect, 599_999, 1, 5, 0.599999F, 1, 2_500, 8);
            assertValues(helper, level, spot, effect, 600_000, 2, 6, 0.6F, 3, 4_000, 8);
            assertValues(helper, level, spot, effect, 999_999, 2, 9, 0.999999F, 3, 4_000, 13);
            assertValues(helper, level, spot, effect, 1_000_000, 3, 10, 1.0F, 8, 5_500, 13);
            assertValues(helper, level, spot, effect, 3_000_000, 3, 30, 2.0F, 10, 5_500, 38);
            assertValues(helper, level, spot, effect, 20_000_000, 3, 45, 2.0F, 10, 5_500, 160);

            PlantEffectTestSupport.setAura(level, spot, -250_000);
            helper.assertTrue(!effect.calc(level, spot, -250_000), "Negative aura activated plant boost");

            PlantEffectTestSupport.setAura(level, spot, 250_000);
            final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.moveTo(spot.getX() + 0.5D + 3.0D, spot.getY(), spot.getZ() + 0.5D);
            helper.assertTrue(effect.isActiveHere(player, level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), spot, 250_000)
                == IDrainSpotEffect.ActiveType.ACTIVE, "Plant boost was not active inside its radius");
            player.moveTo(spot.getX() + 0.5D + 5.0D, spot.getY(), spot.getZ() + 0.5D);
            helper.assertTrue(effect.isActiveHere(player, level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), spot, 250_000)
                == IDrainSpotEffect.ActiveType.INACTIVE, "Plant boost stayed active outside its radius");

            final TestBoost successful = new TestBoost();
            successful.target = spot.above();
            successful.success = true;
            successful.calc(level, spot, 250_000);
            final IAuraChunk aura = IAuraChunk.getAuraChunk(level, spot);
            final var chunk = level.getChunkAt(spot);
            final int beforeSuccess = aura.getDrainSpot(spot);
            player.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
            final boolean originalSetting = ModConfig.instance.plantBoostEffect.get();
            try {
                ModConfig.instance.plantBoostEffect.set(false);
                helper.assertTrue(successful.isActiveHere(player, chunk, aura, spot, 250_000)
                    == IDrainSpotEffect.ActiveType.INACTIVE, "Disabled plant boost was displayed as active");
                successful.update(level, chunk, aura, spot, 250_000, aura.getActualDrainSpot(spot, false));
                helper.assertTrue(aura.getDrainSpot(spot) == beforeSuccess, "Disabled plant boost consumed aura");
            } finally {
                ModConfig.instance.plantBoostEffect.set(originalSetting);
            }
            successful.update(level, chunk, aura, spot, 250_000, aura.getActualDrainSpot(spot, false));
            helper.assertTrue(beforeSuccess - aura.getDrainSpot(spot) == 2_500,
                "A successful tier 1 boost did not consume 2500 aura");

            final TestBoost failed = new TestBoost();
            failed.success = false;
            failed.calc(level, spot, 600_000);
            final int beforeFailure = IAuraChunk.getAuraChunk(level, spot).getDrainSpot(spot);
            failed.update(level, level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), spot, 600_000,
                IAuraChunk.getAuraChunk(level, spot).getActualDrainSpot(spot, false));
            helper.assertTrue(IAuraChunk.getAuraChunk(level, spot).getDrainSpot(spot) == beforeFailure,
                "A failed boost consumed aura");

            PlantEffectTestSupport.setAura(level, spot, 250_000);
            PlantEffectTestSupport.activatePowder(level, TFCPlantBoostEffect.NAME, spot);
            player.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
            helper.assertTrue(effect.isActiveHere(player, level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), spot, 250_000)
                == IDrainSpotEffect.ActiveType.INHIBITED, "Effect Powder did not inhibit the plant boost display");
        } finally {
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void plantBoostAdvancesTfcPlants(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 100, 0);
        final long calendarBefore = Calendars.get(level).getTicks();
        PlantEffectTestSupport.CropSpot cropSpot = null;

        try {
            final BlockState dirt = soil(SoilBlockType.DIRT);
            final int[] deltas = {250_000, 600_000, 1_000_000};
            final long[] expectedTicks = {6_000L, 14_400L, 24_000L};

            for (int tier = 0; tier < deltas.length; tier++) {
                PlantEffectTestSupport.setAura(level, spot, deltas[tier]);
                final ExposedBoost effect = new ExposedBoost();
                helper.assertTrue(effect.calc(level, spot, deltas[tier]), "Sapling tier " + (tier + 1) + " did not activate");
                final BlockPos saplingPos = spot.offset(0, 2, tier * 2);
                level.setBlockAndUpdate(saplingPos.below(), dirt);
                level.setBlockAndUpdate(saplingPos, TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.SAPLING).get().defaultBlockState());
                TickCounterBlockEntity.reset(level, saplingPos);
                final TickCounterBlockEntity counter = level.getBlockEntity(saplingPos, net.dries007.tfc.common.blockentities.TFCBlockEntities.TICK_COUNTER.get()).orElseThrow();
                final long before = counter.getLastUpdateTick();
                if (tier == 0) {
                    // The target is in range of the 24-powder stack, but the aura spot is outside it.
                    PlantEffectTestSupport.activatePowder(level, TFCPlantBoostEffect.NAME, saplingPos.above(23));
                    final var hooks = NaturesAuraAPI.instance();
                    helper.assertTrue(hooks.isEffectPowderActive(level, saplingPos, TFCPlantBoostEffect.NAME)
                        && !hooks.isEffectPowderActive(level, spot, TFCPlantBoostEffect.NAME),
                        "Powder must cover the sapling but not the aura spot");
                    assertPowderPreventsUpdate(helper, level, spot, saplingPos);
                    helper.assertTrue(counter.getLastUpdateTick() == before, "Powdered sapling counter advanced");
                }
                effect.applyBoost(level, saplingPos, spot, RandomSource.create(41L + tier));
                helper.assertTrue(before - counter.getLastUpdateTick() == expectedTicks[tier],
                    "Tier " + (tier + 1) + " advanced the sapling counter by " + (before - counter.getLastUpdateTick()));
            }

            final ExposedBoost controlEffect = new ExposedBoost();
            PlantEffectTestSupport.setAura(level, spot, 600_000);
            helper.assertTrue(controlEffect.calc(level, spot, 600_000), "The control tier did not activate");
            final BlockPos controlSapling = spot.offset(0, 0, 6).above();
            level.setBlockAndUpdate(controlSapling.below(), dirt);
            level.setBlockAndUpdate(controlSapling, TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.SAPLING).get().defaultBlockState());
            TickCounterBlockEntity.reset(level, controlSapling);
            final TickCounterBlockEntity controlCounter = level.getBlockEntity(controlSapling, net.dries007.tfc.common.blockentities.TFCBlockEntities.TICK_COUNTER.get()).orElseThrow();
            final long controlBefore = controlCounter.getLastUpdateTick();
            helper.assertTrue(controlBefore == controlCounter.getLastUpdateTick(), "The unboosted sapling control moved");

            final ExposedBoost fruitEffect = new ExposedBoost();
            helper.assertTrue(fruitEffect.calc(level, spot, 600_000), "The fruit tree tier did not activate");
            final BlockPos fruitPos = spot.offset(0, 0, 8).above();
            level.setBlockAndUpdate(fruitPos.below(), dirt);
            level.setBlockAndUpdate(fruitPos, TFCBlocks.FRUIT_TREE_SAPLINGS.get(FruitBlocks.Tree.CHERRY).get().defaultBlockState());
            TickingPlantBlockEntity.reset(level, fruitPos);
            final TickingPlantBlockEntity fruitEntity = level.getBlockEntity(fruitPos, net.dries007.tfc.common.blockentities.TFCBlockEntities.TICK_COUNTING_PLANT.get()).orElseThrow();
            final long fruitBefore = fruitEntity.getLastUpdateTick();
            fruitEffect.applyBoost(level, fruitPos, spot, RandomSource.create(51L));
            helper.assertTrue(fruitBefore - fruitEntity.getLastUpdateTick() == 14_400L,
                "The fruit tree sapling did not receive the tier 2 tick amount");

            final BlockPos controlFruit = spot.offset(0, 0, 10).above();
            level.setBlockAndUpdate(controlFruit.below(), dirt);
            level.setBlockAndUpdate(controlFruit, TFCBlocks.FRUIT_TREE_SAPLINGS.get(FruitBlocks.Tree.CHERRY).get().defaultBlockState());
            TickingPlantBlockEntity.reset(level, controlFruit);
            final TickingPlantBlockEntity controlFruitEntity = level.getBlockEntity(controlFruit, net.dries007.tfc.common.blockentities.TFCBlockEntities.TICK_COUNTING_PLANT.get()).orElseThrow();
            final long controlFruitBefore = controlFruitEntity.getLastUpdateTick();
            helper.assertTrue(controlFruitBefore == controlFruitEntity.getLastUpdateTick(), "The unboosted fruit tree control moved");

            final ExposedBoost bambooEffect = new ExposedBoost();
            PlantEffectTestSupport.setAura(level, spot, 250_000);
            helper.assertTrue(bambooEffect.calc(level, spot, 250_000), "The bamboo tier did not activate");
            final BlockPos bambooPos = spot.offset(0, 0, 12).above();
            level.setBlockAndUpdate(bambooPos.below(), dirt);
            level.setBlockAndUpdate(bambooPos.above(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(bambooPos, TFCBlocks.PLANTS.get(Plant.GOLDEN_BAMBOO_SAPLING).get().defaultBlockState());
            helper.assertTrue(bambooEffect.applyBoost(level, bambooPos, spot, RandomSource.create(bambooGrowSeed())),
                "The seeded bamboo random tick did not grow the sapling");
            helper.assertTrue(level.getBlockState(bambooPos).is(TFCBlocks.PLANTS.get(Plant.GOLDEN_BAMBOO).get()),
                "The seeded bamboo random tick did not place a bamboo stalk");

            final BlockPos controlBamboo = spot.offset(0, 0, 14).above();
            level.setBlockAndUpdate(controlBamboo.below(), dirt);
            level.setBlockAndUpdate(controlBamboo, TFCBlocks.PLANTS.get(Plant.GOLDEN_BAMBOO_SAPLING).get().defaultBlockState());
            helper.assertTrue(level.getBlockState(controlBamboo).is(TFCBlocks.PLANTS.get(Plant.GOLDEN_BAMBOO_SAPLING).get()),
                "The unboosted bamboo control changed");

            final ExposedBoost cropEffect = new ExposedBoost();
            helper.assertTrue(cropEffect.calc(level, spot, 250_000), "The crop tier did not activate");
            cropSpot = PlantEffectTestSupport.findCropSpot(level);
            helper.assertTrue(cropSpot != null, "No climate-compatible crop location was found");
            final BlockPos cropPos = cropSpot.pos();
            final CropBlock crop = cropSpot.crop();
            level.setBlockAndUpdate(cropPos.below(), soil(SoilBlockType.FARMLAND));
            level.setBlockAndUpdate(cropPos, crop.defaultBlockState());
            final CropBlockEntity cropEntity = level.getBlockEntity(cropPos, net.dries007.tfc.common.blockentities.TFCBlockEntities.CROP.get()).orElseThrow();
            cropEntity.setGrowth(0.0F);
            cropEntity.setYield(0.0F);
            cropEntity.setLastGrowthTick(Calendars.get(level).getTicks());
            final long now = Calendars.get(level).getTicks();
            PlantEffectTestSupport.activatePowder(level, PlantBoostEffect.NAME, cropPos);
            final var hooks = NaturesAuraAPI.instance();
            helper.assertTrue(hooks.isEffectPowderActive(level, cropPos, PlantBoostEffect.NAME)
                && !hooks.isEffectPowderActive(level, cropPos, TFCPlantBoostEffect.NAME),
                "The crop must be covered by Nature's Aura powder alone");
            final IAuraChunk cropAura = IAuraChunk.getAuraChunk(level, cropPos);
            final int originalCropAura = cropAura.getDrainSpot(cropPos);
            try {
                PlantEffectTestSupport.setAura(level, cropPos, 250_000);
                assertPowderPreventsUpdate(helper, level, cropPos, cropPos);
                helper.assertTrue(cropEntity.getGrowth() == 0.0F && cropEntity.getYield() == 0.0F
                    && cropEntity.getLastGrowthTick() == now, "Powdered crop growth data changed");
            } finally {
                PlantEffectTestSupport.setAura(level, cropPos, originalCropAura);
            }
            final long adjusted = cropEffect.adjustCropGrowthTime(cropEntity, now);
            helper.assertTrue(adjusted == now - 6_000L,
                "The crop growth time was not moved back by the tier 1 window");
            helper.assertTrue(cropEffect.cropTicks() == 6_000L, "Tier 1 did not use the minimum crop growth window");
            level.random.setSeed(61L);
            cropEffect.applyBoost(level, cropPos, spot, RandomSource.create(61L));
            helper.assertTrue(cropEntity.getGrowth() > 0.0F, "The crop did not grow from the boost");
            helper.assertTrue(cropEntity.getYield() > 0.0F, "The crop yield was not updated");
            final BlockState cropState = level.getBlockState(cropPos);
            if (cropState.is(crop)) {
                final int expectedAge = cropEntity.getGrowth() >= 1.0F
                    ? crop.getMaxAge()
                    : Mth.floor(cropEntity.getGrowth() * crop.getMaxAge());
                helper.assertTrue(cropState.getValue(crop.getAgeProperty()) == expectedAge,
                    "The crop age did not match its growth");
            }
            helper.assertTrue(Calendars.get(level).getTicks() == calendarBefore, "The plant boost advanced the Calendar");
        } finally {
            if (cropSpot != null) {
                PlantEffectTestSupport.release(helper, cropSpot.pos());
            }
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    private static long bambooGrowSeed() {
        for (long seed = 0; ; seed++) {
            if (RandomSource.create(seed).nextInt(3) == 0) {
                return seed;
            }
        }
    }


    @GameTest(template = "empty3x3x3")
    public static void plantBoostGrassifiesAndSeparatesTargets(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 200, 0);
        final ExposedBoost effect = new ExposedBoost();
        PlantEffectTestSupport.setAura(level, spot, 600_000);
        effect.calc(level, spot, 600_000);

        try {
            final BlockPos dirtPos = spot.above();
            level.setBlockAndUpdate(dirtPos, soil(SoilBlockType.DIRT));
            level.setBlockAndUpdate(dirtPos.offset(1, 0, 0), soil(SoilBlockType.GRASS));
            helper.assertTrue(effect.applyBoost(level, dirtPos, spot, level.random), "Eligible dirt was not grassified");
            helper.assertTrue(level.getBlockState(dirtPos).getBlock() instanceof net.dries007.tfc.common.blocks.soil.IGrassBlock,
                "Eligible dirt did not become grass");

            final BlockPos isolatedDirt = spot.offset(0, 0, 2).above();
            level.setBlockAndUpdate(isolatedDirt, soil(SoilBlockType.DIRT));
            helper.assertTrue(!effect.applyBoost(level, isolatedDirt, spot, level.random),
                "Dirt without adjacent grass was grassified");
            helper.assertTrue(level.getBlockState(isolatedDirt).is(soil(SoilBlockType.DIRT).getBlock()),
                "Dirt without adjacent grass changed");

            final BlockPos goldenPos = spot.offset(0, 0, 3).above();
            level.setBlockAndUpdate(goldenPos, TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState());
            helper.assertTrue(!effect.applyBoost(level, goldenPos, spot, level.random), "Golden leaves were boosted");
            helper.assertTrue(level.getBlockState(goldenPos).is(TFAuraWoodBlocks.GOLDEN_LEAVES.get()),
                "Golden leaves changed");

            final BlockPos decayedPos = spot.offset(0, 0, 4).above();
            level.setBlockAndUpdate(decayedPos, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());
            helper.assertTrue(!effect.applyBoost(level, decayedPos, spot, level.random), "Decayed leaves were boosted");
            helper.assertTrue(level.getBlockState(decayedPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()),
                "Decayed leaves changed");

            final BlockPos vanillaPos = spot.offset(0, 0, 5).above();
            level.setBlockAndUpdate(vanillaPos.below(), Blocks.DIRT.defaultBlockState());
            level.setBlockAndUpdate(vanillaPos, Blocks.OAK_SAPLING.defaultBlockState());
            helper.assertTrue(!effect.supported(Blocks.OAK_SAPLING.defaultBlockState()),
                "A vanilla sapling was classified as a TFC plant");
            helper.assertTrue(effect.supported(TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.SAPLING).get().defaultBlockState()),
                "A TFC sapling was not classified as a TFC plant");
            helper.assertTrue(PlantBoostEffect.EXCEPTIONS.contains(TFCBlocks.CROPS.get(Crop.WHEAT).get()),
                "Nature's Aura plant boost still handles TFC crops");
            helper.assertTrue(!PlantBoostEffect.EXCEPTIONS.contains(Blocks.WHEAT),
                "Nature's Aura plant boost lost vanilla wheat");
            helper.assertTrue(!effect.applyBoost(level, vanillaPos, spot, level.random), "A vanilla sapling was boosted");
            helper.assertTrue(level.getBlockState(vanillaPos).is(Blocks.OAK_SAPLING), "A vanilla sapling changed");
        } finally {
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    private static void assertValues(GameTestHelper helper, ServerLevel level, BlockPos spot, TestBoost effect,
                                     int delta, int tier, int dist, float intensity, int staged, int cost, int amount) {
        PlantEffectTestSupport.setAura(level, spot, delta);
        helper.assertTrue(effect.calc(level, spot, delta), "Positive aura did not activate plant boost at " + delta);
        helper.assertTrue(effect.amount() == amount, "Unexpected scan count " + effect.amount() + " at " + delta);
        helper.assertTrue(effect.dist() == dist, "Unexpected scan distance " + effect.dist() + " at " + delta);
        helper.assertTrue(effect.tier() == tier, "Unexpected tier " + effect.tier() + " at " + delta);
        helper.assertTrue(Math.abs(effect.intensity() - intensity) < 0.0001F,
            "Unexpected intensity " + effect.intensity() + " at " + delta);
        helper.assertTrue(effect.staged() == staged, "Unexpected random tick attempts " + effect.staged() + " at " + delta);
        helper.assertTrue(effect.cost() == cost, "Unexpected aura cost " + effect.cost() + " at " + delta);
    }

    private static void assertPowderPreventsUpdate(GameTestHelper helper, ServerLevel level, BlockPos spot, BlockPos target) {
        final TestBoost effect = new TestBoost();
        final IAuraChunk aura = IAuraChunk.getAuraChunk(level, spot);
        final int before = aura.getDrainSpot(spot);
        final BlockState state = level.getBlockState(target);
        helper.assertTrue(effect.calc(level, spot, before), "Powder test is below the aura threshold");
        effect.target = target;
        effect.update(level, level.getChunkAt(spot), aura, spot, before, aura.getActualDrainSpot(spot, false));
        helper.assertTrue(level.getBlockState(target).equals(state), "Powdered plant block state changed");
        helper.assertTrue(aura.getDrainSpot(spot) == before, "Powdered plant consumed aura");
    }

    private static BlockState soil(SoilBlockType type) {
        return TFCBlocks.SOIL.get(type).get(SoilBlockType.Variant.MOLLISOL).get().defaultBlockState();
    }

    private static class ExposedBoost extends TFCPlantBoostEffect {
        boolean calc(ServerLevel level, BlockPos spot, int aura) {
            return calcPositiveValues(level, spot, aura);
        }

        boolean applyBoost(ServerLevel level, BlockPos pos, BlockPos spot, RandomSource random) {
            return boost(level, pos, spot, random);
        }

        @Override
        protected long adjustCropGrowthTime(CropBlockEntity cropEntity, long now) {
            return super.adjustCropGrowthTime(cropEntity, now);
        }

        private boolean supported(BlockState state) {
            return isSupportedNatureBlock(state);
        }

        private long cropTicks() {
            return cropBoostTicks();
        }
    }

    private static final class TestBoost extends TFCPlantBoostEffect {
        private BlockPos target;
        private Boolean success;

        @Override
        protected int randomAttempts(net.minecraft.world.level.Level level) {
            return 0;
        }

        @Override
        protected BlockPos findNearbyTarget(net.minecraft.world.level.Level level, BlockPos spot, RandomSource random,
                                            BiPredicate<BlockState, BlockPos> predicate) {
            return target;
        }

        @Override
        protected boolean boost(ServerLevel level, BlockPos pos, BlockPos spot, RandomSource random) {
            return success == null ? super.boost(level, pos, spot, random) : success;
        }

        private boolean calc(ServerLevel level, BlockPos spot, int aura) {
            return calcPositiveValues(level, spot, aura);
        }

        private int amount() {
            return amount;
        }

        private int dist() {
            return dist;
        }

        private int tier() {
            return effectTier();
        }

        private float intensity() {
            return effectIntensity();
        }

        private int staged() {
            return stagedRandomTickAttempts();
        }

        private int cost() {
            return auraCost();
        }
    }
}
