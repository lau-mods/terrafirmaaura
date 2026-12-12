package net.claustra01.tfaura.gametest;

import com.mojang.datafixers.util.Pair;
import de.ellpeck.naturesaura.ModConfig;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.plant.NaturesAuraGrassDieWrapper;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantDecayEffect;
import net.claustra01.tfaura.registry.TFAuraTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlantDecayGameTest {
    private PlantDecayGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void plantDecayThresholdsAndTargets(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 300, 0);
        final ExposedDecay effect = new ExposedDecay();

        try {
            PlantEffectTestSupport.setAura(level, spot, 250_000);
            helper.assertTrue(!effect.calc(level, spot, 250_000), "Positive aura activated plant decay");
            PlantEffectTestSupport.setAura(level, spot, 0);
            helper.assertTrue(!effect.calc(level, spot, 0), "Neutral aura activated plant decay");
            helper.assertTrue(!effect.calc(level, spot, -249_999), "Below threshold aura activated plant decay");

            assertValues(helper, level, spot, effect, -250_000, 1, 4, 0.25F, 1, 0.015F, 0.0F, 0.0F, 0.0F, 0.0F);
            assertValues(helper, level, spot, effect, -599_999, 1, 8, 0.599999F, 1, 0.015F, 0.0F, 0.0F, 0.0F, 0.0F);
            assertValues(helper, level, spot, effect, -600_000, 2, 8, 0.6F, 3, 0.03F, 0.03F, 0.03F, 0.02F, 0.02F);
            assertValues(helper, level, spot, effect, -999_999, 2, 14, 0.999999F, 3,
                Mth.clamp(0.05F * 0.999999F, 0.03F, 0.12F), Mth.clamp(0.04F * 0.999999F, 0.03F, 0.12F),
                0.03F, 0.02F, 0.02F);
            assertValues(helper, level, spot, effect, -1_000_000, 3, 14, 1.0F, 8, 0.12F, 0.18F, 0.25F, 0.12F, 0.1F);
            assertValues(helper, level, spot, effect, -20_000_000, 3, 85, 2.0F, 10, 0.24F, 0.36F, 0.5F, 0.24F, 0.2F);

            final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D);
            helper.assertTrue(effect.isActiveHere(player, level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), spot, -1_000_000)
                == IDrainSpotEffect.ActiveType.ACTIVE, "Plant decay was not active for a negative spot");

            final BlockPos stonePos = spot.above();
            level.setBlockAndUpdate(stonePos, Blocks.STONE.defaultBlockState());
            effect.decay(level, stonePos, level.random);
            helper.assertTrue(level.getBlockState(stonePos).is(Blocks.STONE), "Plant decay changed stone");

            final BlockPos orePos = spot.offset(0, 0, 1).above();
            level.setBlockAndUpdate(orePos, Blocks.IRON_ORE.defaultBlockState());
            effect.decay(level, orePos, level.random);
            helper.assertTrue(level.getBlockState(orePos).is(Blocks.IRON_ORE), "Plant decay changed an ore");

            final BlockPos furnacePos = spot.offset(0, 0, 2).above();
            level.setBlockAndUpdate(furnacePos, Blocks.FURNACE.defaultBlockState());
            effect.decay(level, furnacePos, level.random);
            helper.assertTrue(level.getBlockState(furnacePos).is(Blocks.FURNACE), "Plant decay changed a device");
            helper.assertTrue(!effect.isTarget(Blocks.STONE.defaultBlockState(), stonePos), "Stone was classified as a plant");
        } finally {
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void plantDecayWithersTfcPlants(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 400, 0);
        final CropBlock crop = (CropBlock) TFCBlocks.CROPS.get(Crop.WHEAT).get();
        final long calendarBefore = Calendars.get(level).getTicks();

        try {
            PlantEffectTestSupport.setAura(level, spot, -250_000);
            final ExposedDecay mild = new ExposedDecay();
            helper.assertTrue(mild.calc(level, spot, -250_000), "Tier 1 decay did not activate");

            final BlockPos mildSaplingPos = spot.above();
            final TickCounterBlockEntity mildSapling = placeSapling(level, mildSaplingPos);
            mildSapling.setLastUpdateTick(Calendars.get(level).getTicks() - 1_000L);
            mild.decay(level, mildSaplingPos, RandomSource.create(0));
            helper.assertTrue(mildSapling.getLastUpdateTick() == Calendars.get(level).getTicks(),
                "Tier 1 decay did not reset the sapling counter");

            final BlockPos mildCropPos = spot.offset(0, 0, 1).above();
            final CropBlockEntity mildCrop = placeCrop(level, mildCropPos, crop, 0.5F);
            mild.decay(level, mildCropPos, RandomSource.create(0));
            assertCrop(helper, level, mildCropPos, crop, mildCrop, 0.485F);

            final BlockPos controlSaplingPos = spot.offset(0, 0, 2).above();
            final TickCounterBlockEntity controlSapling = placeSapling(level, controlSaplingPos);
            controlSapling.setLastUpdateTick(Calendars.get(level).getTicks() - 1_000L);
            final long controlSaplingTick = controlSapling.getLastUpdateTick();
            final BlockPos controlCropPos = spot.offset(0, 0, 3).above();
            final CropBlockEntity controlCrop = placeCrop(level, controlCropPos, crop, 0.5F);

            PlantEffectTestSupport.setAura(level, spot, -600_000);
            final ExposedDecay medium = new ExposedDecay();
            helper.assertTrue(medium.calc(level, spot, -600_000), "Tier 2 decay did not activate");
            final float mediumDecay = medium.cropDecay();
            final float mediumDeath = medium.deadCrop();

            final BlockPos mediumCropPos = spot.offset(0, 0, 4).above();
            final CropBlockEntity mediumCrop = placeCrop(level, mediumCropPos, crop, 0.5F);
            medium.decay(level, mediumCropPos, RandomSource.create(seedFor(mediumDeath, false)));
            assertCrop(helper, level, mediumCropPos, crop, mediumCrop, 0.5F - mediumDecay);

            final BlockPos mediumDeadCropPos = spot.offset(0, 0, 5).above();
            placeCrop(level, mediumDeadCropPos, crop, 0.5F);
            medium.decay(level, mediumDeadCropPos, RandomSource.create(seedFor(mediumDeath, true)));
            helper.assertTrue(level.getBlockState(mediumDeadCropPos).is(TFCBlocks.DEAD_CROPS.get(Crop.WHEAT).get()),
                "Tier 2 decay did not convert the crop to a dead crop");
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(mediumDeadCropPos).inflate(2.0D)).isEmpty(),
                "Tier 2 crop decay produced item loot");

            final BlockPos mediumSaplingPos = spot.offset(0, 0, 6).above();
            final TickCounterBlockEntity mediumSapling = placeSapling(level, mediumSaplingPos);
            mediumSapling.setLastUpdateTick(Calendars.get(level).getTicks() - 1_000L);
            medium.decay(level, mediumSaplingPos, RandomSource.create(seedFor(0.02F, false)));
            helper.assertTrue(mediumSapling.getLastUpdateTick() == Calendars.get(level).getTicks(),
                "Tier 2 decay did not reset the surviving sapling");

            final BlockPos mediumGoneSaplingPos = spot.offset(0, 0, 7).above();
            placeSapling(level, mediumGoneSaplingPos);
            medium.decay(level, mediumGoneSaplingPos, RandomSource.create(seedFor(0.02F, true)));
            helper.assertTrue(level.getBlockState(mediumGoneSaplingPos).isAir(), "Tier 2 decay did not remove the sapling");

            final BlockPos mediumGrassPos = spot.offset(0, 0, 8).above();
            level.setBlockAndUpdate(mediumGrassPos, soil(SoilBlockType.GRASS));
            medium.decay(level, mediumGrassPos, RandomSource.create(seedFor(0.03F, true)));
            helper.assertTrue(level.getBlockState(mediumGrassPos).is(soil(SoilBlockType.DIRT).getBlock()),
                "Tier 2 decay did not turn grass into dirt");

            PlantEffectTestSupport.setAura(level, spot, -1_000_000);
            final ExposedDecay strong = new ExposedDecay();
            helper.assertTrue(strong.calc(level, spot, -1_000_000), "Tier 3 decay did not activate");
            final float strongDecay = strong.cropDecay();
            final float strongDeath = strong.deadCrop();

            final BlockPos strongCropPos = spot.offset(0, 0, 9).above();
            final CropBlockEntity strongCrop = placeCrop(level, strongCropPos, crop, 0.5F);
            strong.decay(level, strongCropPos, RandomSource.create(seedFor(strongDeath, false)));
            assertCrop(helper, level, strongCropPos, crop, strongCrop, 0.5F - strongDecay);

            final BlockPos strongDeadCropPos = spot.offset(0, 0, 10).above();
            placeCrop(level, strongDeadCropPos, crop, 0.5F);
            strong.decay(level, strongDeadCropPos, RandomSource.create(seedFor(strongDeath, true)));
            helper.assertTrue(level.getBlockState(strongDeadCropPos).is(TFCBlocks.DEAD_CROPS.get(Crop.WHEAT).get()),
                "Tier 3 decay did not convert the crop to a dead crop");
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(strongDeadCropPos).inflate(2.0D)).isEmpty(),
                "Tier 3 crop decay produced item loot");

            final BlockPos strongSaplingPos = spot.offset(0, 0, 11).above();
            final TickCounterBlockEntity strongSapling = placeSapling(level, strongSaplingPos);
            strongSapling.setLastUpdateTick(Calendars.get(level).getTicks() - 1_000L);
            strong.decay(level, strongSaplingPos, RandomSource.create(seedFor(strong.saplingChance(), false)));
            helper.assertTrue(strongSapling.getLastUpdateTick() == Calendars.get(level).getTicks(),
                "Tier 3 decay did not reset the surviving sapling");

            final BlockPos strongGrassPos = spot.offset(0, 0, 12).above();
            level.setBlockAndUpdate(strongGrassPos, soil(SoilBlockType.GRASS));
            strong.decay(level, strongGrassPos, RandomSource.create(seedFor(strong.grassDie(), true)));
            helper.assertTrue(level.getBlockState(strongGrassPos).is(soil(SoilBlockType.DIRT).getBlock()),
                "Tier 3 decay did not turn grass into dirt");

            final BlockPos strongPlantPos = spot.offset(0, 0, 13).above();
            level.setBlockAndUpdate(strongPlantPos.below(), soil(SoilBlockType.DIRT));
            level.setBlockAndUpdate(strongPlantPos, TFCBlocks.PLANTS.get(Plant.GOLDENROD).get().defaultBlockState());
            final float plantChance = strong.genericChance(TFCBlocks.PLANTS.get(Plant.GOLDENROD).get().defaultBlockState());
            strong.decay(level, strongPlantPos, RandomSource.create(seedFor(plantChance, true)));
            helper.assertTrue(level.getBlockState(strongPlantPos).isAir(), "Tier 3 decay did not remove the plant");
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(strongPlantPos).inflate(2.0D)).isEmpty(),
                "Tier 3 plant decay produced item loot");

            helper.assertTrue(controlSapling.getLastUpdateTick() == controlSaplingTick, "The unboosted sapling control moved");
            helper.assertTrue(Math.abs(controlCrop.getGrowth() - 0.5F) < 0.0001F, "The unboosted crop control changed");
            helper.assertTrue(Calendars.get(level).getTicks() == calendarBefore, "Plant decay advanced the Calendar");
        } finally {
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void plantDecayHonorsPowderAndConfig(GameTestHelper helper) {
        assertPowderProtectsPlants(helper, PlantEffectTestSupport.spot(helper, 3_000, 0), TFCPlantDecayEffect.NAME);
        assertPowderProtectsPlants(helper, PlantEffectTestSupport.spot(helper, 3_300, 0), NaturesAuraGrassDieWrapper.NAME);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void explicitAuraPlantTagWorksAcrossNamespaces(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 4_500, 0);
        final BlockPos pos = spot.above();
        final Block sapling = Blocks.OAK_SAPLING;
        final ExposedDecay decay = new ExposedDecay();
        final var boost = new PlantBoostGameTest.ExposedBoost();
        final var registry = BuiltInRegistries.BLOCK;
        final var tags = registry.getTags().collect(Collectors.toMap(Pair::getFirst, pair -> pair.getSecond().stream().toList()));
        final var tag = TFAuraTags.Blocks.AURA_NATURE_EFFECTS;
        final var extendedTags = new HashMap<>(tags);
        extendedTags.put(tag, Stream.concat(tags.get(tag).stream(), Stream.of(sapling.builtInRegistryHolder())).toList());

        try {
            level.setBlockAndUpdate(spot, Blocks.DIRT.defaultBlockState());
            level.setBlockAndUpdate(pos, sapling.defaultBlockState());
            helper.assertTrue(!decay.isTarget(level.getBlockState(pos), pos) && !decay.isTarget(Blocks.DANDELION.defaultBlockState(), pos),
                "Untagged vanilla plants became decay targets");
            registry.bindTags(extendedTags);
            helper.assertTrue(decay.isTarget(level.getBlockState(pos), pos), "The tagged vanilla sapling was not a decay target");

            PlantEffectTestSupport.setAura(level, spot, 250_000);
            helper.assertTrue(boost.calc(level, spot, 250_000), "The boost control did not activate");
            long growthSeed = 0;
            while (RandomSource.create(growthSeed).nextInt(7) != 0) {
                growthSeed++;
            }
            helper.assertTrue(boost.applyBoost(level, pos, spot, RandomSource.create(growthSeed))
                && level.getBlockState(pos).getValue(SaplingBlock.STAGE) == 1, "The tagged vanilla sapling was not boosted");

            PlantEffectTestSupport.setAura(level, spot, -1_000_000);
            helper.assertTrue(decay.calc(level, spot, -1_000_000), "The decay control did not activate");
            decay.decay(level, pos, RandomSource.create(seedFor(decay.saplingChance(), true)));
            helper.assertTrue(level.getBlockState(pos).isAir(), "The tagged vanilla sapling was not withered");
        } finally {
            registry.bindTags(tags);
            PlantEffectTestSupport.setAura(level, spot, 0);
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    private static void assertPowderProtectsPlants(GameTestHelper helper, BlockPos spot, ResourceLocation powder) {
        final ServerLevel level = helper.getLevel();
        final int delta = -1_000_000;
        final BlockPos cropPos = spot.above(2);
        final BlockPos saplingPos = cropPos.south();
        final BlockPos grassPos = cropPos.south(2);
        final BlockPos leavesPos = cropPos.south(3);
        final List<BlockPos> targets = List.of(cropPos, saplingPos, grassPos, leavesPos);
        final CropBlock wheat = (CropBlock) TFCBlocks.CROPS.get(Crop.WHEAT).get();
        final FixedTargetDecay effect = new FixedTargetDecay();
        final boolean originalSetting = ModConfig.instance.grassDieEffect.get();
        try {
            PlantEffectTestSupport.setAura(level, spot, delta);
            helper.assertTrue(IAuraChunk.getAuraAndSpotAmountInArea(level, spot, 50).getLeft() == 0,
                "Powder test must have exactly one million aura deficit");
            final IAuraChunk aura = IAuraChunk.getAuraChunk(level, spot);
            final var chunk = level.getChunkAt(spot);
            final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.moveTo(cropPos.getX() + 0.5, cropPos.getY(), cropPos.getZ() + 0.5);

            for (boolean protectedByPowder : new boolean[]{false, true}) {
                final CropBlockEntity crop = placeCrop(level, cropPos, wheat, 0.5F);
                final TickCounterBlockEntity sapling = placeSapling(level, saplingPos);
                sapling.setLastUpdateTick(Calendars.get(level).getTicks() - 1_000L);
                final long saplingTick = sapling.getLastUpdateTick();
                level.setBlockAndUpdate(grassPos, soil(SoilBlockType.GRASS));
                level.setBlockAndUpdate(leavesPos.below(), TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
                level.setBlockAndUpdate(leavesPos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());
                final List<BlockState> before = targets.stream().map(level::getBlockState).toList();

                if (protectedByPowder) {
                    PlantEffectTestSupport.activatePowder(level, powder, cropPos.above(23));
                    final var hooks = NaturesAuraAPI.instance();
                    helper.assertTrue(!hooks.isEffectPowderActive(level, spot, powder)
                        && targets.stream().allMatch(pos -> hooks.isEffectPowderActive(level, pos, powder)),
                        "Powder must cover the plants but not the aura spot: " + powder);
                } else {
                    ModConfig.instance.grassDieEffect.set(false);
                    helper.assertTrue(effect.isActiveHere(player, chunk, aura, spot, delta) == IDrainSpotEffect.ActiveType.INACTIVE,
                        "Disabled plant decay was displayed as active");
                    effect.updateTargets(level, spot, delta, targets);
                    helper.assertTrue(targets.stream().map(level::getBlockState).toList().equals(before)
                        && crop.getGrowth() == 0.5F && crop.getLastGrowthTick() == 0L && sapling.getLastUpdateTick() == saplingTick,
                        "Plant decay changed plants while disabled in Nature's Aura");
                }

                ModConfig.instance.grassDieEffect.set(true);
                final var expected = protectedByPowder ? IDrainSpotEffect.ActiveType.INHIBITED : IDrainSpotEffect.ActiveType.ACTIVE;
                helper.assertTrue(effect.isActiveHere(player, chunk, aura, spot, delta) == expected,
                    "Plant decay display disagrees with the powder state: " + powder);
                effect.updateTargets(level, spot, delta, targets);

                if (protectedByPowder) {
                    helper.assertTrue(targets.stream().map(level::getBlockState).toList().equals(before),
                        "Plant block states changed under powder: " + powder);
                    helper.assertTrue(crop.getGrowth() == 0.5F && crop.getLastGrowthTick() == 0L,
                        "Crop growth data changed under powder: " + powder);
                    helper.assertTrue(sapling.getLastUpdateTick() == saplingTick, "Sapling counter changed under powder: " + powder);
                } else {
                    assertCrop(helper, level, cropPos, wheat, crop, 0.38F);
                    helper.assertTrue(level.getBlockState(saplingPos).isAir(), "Unprotected sapling survived the seeded decay");
                    helper.assertTrue(level.getBlockState(grassPos).is(soil(SoilBlockType.DIRT).getBlock()), "Unprotected grass survived");
                    helper.assertTrue(level.getBlockState(leavesPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()), "Unprotected leaves survived");
                }
            }
        } finally {
            ModConfig.instance.grassDieEffect.set(originalSetting);
            PlantEffectTestSupport.release(helper, spot);
        }
    }

    private static TickCounterBlockEntity placeSapling(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos.below(), soil(SoilBlockType.DIRT));
        level.setBlockAndUpdate(pos, TFCBlocks.WOODS.get(Wood.OAK).get(Wood.BlockType.SAPLING).get().defaultBlockState());
        return level.getBlockEntity(pos, TFCBlockEntities.TICK_COUNTER.get()).orElseThrow();
    }

    private static CropBlockEntity placeCrop(ServerLevel level, BlockPos pos, CropBlock crop, float growth) {
        level.setBlockAndUpdate(pos.below(), soil(SoilBlockType.FARMLAND));
        level.setBlockAndUpdate(pos, crop.defaultBlockState());
        final CropBlockEntity entity = level.getBlockEntity(pos, TFCBlockEntities.CROP.get()).orElseThrow();
        entity.setGrowth(growth);
        entity.setLastGrowthTick(0L);
        return entity;
    }

    private static void assertCrop(GameTestHelper helper, ServerLevel level, BlockPos pos, CropBlock crop,
                                   CropBlockEntity entity, float expectedGrowth) {
        helper.assertTrue(Math.abs(entity.getGrowth() - expectedGrowth) < 0.0001F,
            "Unexpected crop growth " + entity.getGrowth() + " instead of " + expectedGrowth);
        final BlockState state = level.getBlockState(pos);
        helper.assertTrue(state.is(crop), "The crop was removed by decay");
        final int expectedAge = Mth.floor(expectedGrowth * crop.getMaxAge());
        helper.assertTrue(state.getValue(crop.getAgeProperty()) == expectedAge,
            "The crop age did not match growth " + expectedGrowth);
        helper.assertTrue(entity.getLastGrowthTick() == Calendars.get(level).getTicks(),
            "The crop growth timestamp was not reset");
        helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0D)).isEmpty(),
            "Crop decay produced item loot");
    }

    private static long seedFor(float chance, boolean below) {
        for (long seed = 0; ; seed++) {
            if ((RandomSource.create(seed).nextFloat() < chance) == below) {
                return seed;
            }
        }
    }

    @GameTest(template = "empty3x3x3")
    public static void plantDecayConvertsLeavesAndKeepsNether(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos spot = PlantEffectTestSupport.spot(helper, 500, 0);
        final ExposedDecay effect = new ExposedDecay();
        PlantEffectTestSupport.setAura(level, spot, -600_000);
        effect.calc(level, spot, -600_000);

        try {
            final BlockPos leavesPos = spot.above();
            level.setBlockAndUpdate(leavesPos.below(), TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
            level.setBlockAndUpdate(leavesPos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());
            effect.decay(level, leavesPos, level.random);
            helper.assertTrue(level.getBlockState(leavesPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()),
                "Ancient leaves were not converted to decayed leaves");
            level.getBlockState(leavesPos).randomTick(level, leavesPos, level.random);
            helper.assertTrue(level.getBlockState(leavesPos).isAir(), "Decayed leaves did not vanish on a random tick");

            final BlockPos goldenPos = spot.offset(0, 0, 1).above();
            level.setBlockAndUpdate(goldenPos, TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState());
            effect.decay(level, goldenPos, level.random);
            helper.assertTrue(level.getBlockState(goldenPos).is(TFAuraWoodBlocks.GOLDEN_LEAVES.get()),
                "Golden leaves were converted by plant decay");

            final BlockPos decayedPos = spot.offset(0, 0, 2).above();
            level.setBlockAndUpdate(decayedPos, TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState());
            effect.decay(level, decayedPos, level.random);
            helper.assertTrue(level.getBlockState(decayedPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()),
                "Decayed leaves were converted again");

            final BlockPos vanillaPos = spot.offset(0, 0, 3).above();
            level.setBlockAndUpdate(vanillaPos, Blocks.OAK_LEAVES.defaultBlockState());
            effect.decay(level, vanillaPos, level.random);
            helper.assertTrue(level.getBlockState(vanillaPos).is(Blocks.OAK_LEAVES),
                "Vanilla leaves were converted by plant decay");

            helper.assertTrue(!effect.appliesHere(level.getChunkAt(spot), IAuraChunk.getAuraChunk(level, spot), NaturesAuraAPI.TYPE_NETHER),
                "Plant decay applied to the Nether aura type");
            final ResourceLocation netherGrass = ResourceLocation.fromNamespaceAndPath(NaturesAuraAPI.MOD_ID, "nether_grass");
            final ResourceLocation netherDecay = ResourceLocation.fromNamespaceAndPath(NaturesAuraAPI.MOD_ID, "nether_decay");
            helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(netherGrass),
                "Nature's Aura nether grass effect was removed");
            helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(netherDecay),
                "Nature's Aura nether decay effect was removed");

            final ResourceLocation grassDie = ResourceLocation.fromNamespaceAndPath(NaturesAuraAPI.MOD_ID, "grass_die");
            helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.get(grassDie).get() instanceof NaturesAuraGrassDieWrapper,
                "Nature's Aura grass die was not replaced by the TFC-aware wrapper");
            helper.assertTrue(NaturesAuraGrassDieWrapper.isTfcTarget(TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState()),
                "The grass die wrapper did not skip ancient leaves");
            helper.assertTrue(NaturesAuraGrassDieWrapper.isTfcTarget(TFAuraWoodBlocks.GOLDEN_LEAVES.get().defaultBlockState()),
                "The grass die wrapper did not skip golden leaves");
            helper.assertTrue(NaturesAuraGrassDieWrapper.isTfcTarget(TFAuraWoodBlocks.DECAYED_LEAVES.get().defaultBlockState()),
                "The grass die wrapper did not skip decayed leaves");
            helper.assertTrue(!NaturesAuraGrassDieWrapper.isTfcTarget(Blocks.OAK_LEAVES.defaultBlockState()),
                "The grass die wrapper stopped handling vanilla leaves");
        } finally {
            PlantEffectTestSupport.release(helper, spot);
        }
        helper.succeed();
    }

    private static void assertValues(GameTestHelper helper, ServerLevel level, BlockPos spot, ExposedDecay effect,
                                     int delta, int tier, int dist, float intensity, int staged,
                                     float cropDecay, float deadCrop, float grassDie, float saplingChance, float genericChance) {
        PlantEffectTestSupport.setAura(level, spot, delta);
        helper.assertTrue(effect.calc(level, spot, delta), "Negative aura did not activate plant decay at " + delta);
        helper.assertTrue(effect.amount() == Math.min(400, Mth.ceil(Math.abs(delta) / 90_000.0F)),
            "Unexpected scan count " + effect.amount() + " at " + delta);
        helper.assertTrue(effect.dist() == dist, "Unexpected scan distance " + effect.dist() + " at " + delta);
        helper.assertTrue(effect.tier() == tier, "Unexpected tier " + effect.tier() + " at " + delta);
        helper.assertTrue(Math.abs(effect.intensity() - intensity) < 0.0001F,
            "Unexpected intensity " + effect.intensity() + " at " + delta);
        helper.assertTrue(effect.staged() == staged, "Unexpected random tick attempts " + effect.staged() + " at " + delta);
        helper.assertTrue(Math.abs(effect.cropDecay() - cropDecay) < 0.0001F,
            "Unexpected crop decay " + effect.cropDecay() + " at " + delta);
        helper.assertTrue(Math.abs(effect.deadCrop() - deadCrop) < 0.0001F,
            "Unexpected dead crop chance " + effect.deadCrop() + " at " + delta);
        helper.assertTrue(Math.abs(effect.grassDie() - grassDie) < 0.0001F,
            "Unexpected grass die chance " + effect.grassDie() + " at " + delta);
        helper.assertTrue(Math.abs(effect.saplingChance() - saplingChance) < 0.0001F,
            "Unexpected sapling chance " + effect.saplingChance() + " at " + delta);
        helper.assertTrue(Math.abs(effect.genericChance(TFCBlocks.PLANTS.get(Plant.GOLDENROD).get().defaultBlockState()) - genericChance) < 0.0001F,
            "Unexpected generic plant chance " + effect.genericChance(TFCBlocks.PLANTS.get(Plant.GOLDENROD).get().defaultBlockState()) + " at " + delta);
    }

    private static BlockState soil(SoilBlockType type) {
        return TFCBlocks.SOIL.get(type).get(SoilBlockType.Variant.MOLLISOL).get().defaultBlockState();
    }

    private static final class FixedTargetDecay extends TFCPlantDecayEffect {
        private BlockPos target;
        private RandomSource random;

        private void updateTargets(ServerLevel level, BlockPos spot, int delta, List<BlockPos> targets) {
            final IAuraChunk aura = IAuraChunk.getAuraChunk(level, spot);
            for (int i = 0; i < targets.size(); i++) {
                target = targets.get(i);
                random = RandomSource.create(i == 0 ? seedFor(0.18F, false) : seedFor(0.12F, true));
                update(level, level.getChunkAt(spot), aura, spot, delta, aura.getActualDrainSpot(spot, false));
            }
        }

        @Override
        protected int randomAttempts(Level level) {
            return 0;
        }

        @Override
        protected BlockPos findNearbyTarget(Level level, BlockPos spot, RandomSource random, BiPredicate<BlockState, BlockPos> predicate) {
            return predicate.test(level.getBlockState(target), target) ? target : null;
        }

        @Override
        protected void decay(Level level, BlockPos pos, RandomSource random) {
            super.decay(level, pos, this.random);
        }
    }

    private static final class ExposedDecay extends TFCPlantDecayEffect {
        boolean calc(ServerLevel level, BlockPos spot, int aura) {
            return calcNegativeValues(level, spot, aura);
        }

        void decay(ServerLevel level, BlockPos pos, RandomSource random) {
            super.decay(level, pos, random);
        }

        boolean isTarget(BlockState state, BlockPos pos) {
            return isDecayTarget(state, pos);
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

        private float cropDecay() {
            return cropDecayAmount();
        }

        private float deadCrop() {
            return deadCropChance();
        }

        private float grassDie() {
            return grassDieChance();
        }

        private float saplingChance() {
            return saplingDisappearanceChance();
        }

        private float genericChance(BlockState state) {
            return genericPlantDisappearanceChance(state);
        }
    }
}
