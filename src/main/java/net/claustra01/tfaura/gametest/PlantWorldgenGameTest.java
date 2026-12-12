package net.claustra01.tfaura.gametest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.registry.TFAuraFeatures;
import net.claustra01.tfaura.worldgen.AuraPlantFeature;
import net.dries007.tfc.world.placement.ClimatePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlantWorldgenGameTest {
    private static final TagKey<PlacedFeature> LAND_PLANTS = TagKey.create(Registries.PLACED_FEATURE,
        ResourceLocation.fromNamespaceAndPath("tfc", "feature/land_plants"));

    private PlantWorldgenGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void overworldPlantsUseClimateAndLandPlants(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final HolderLookup.Provider registries = level.registryAccess();
        final HolderLookup.RegistryLookup<PlacedFeature> placed =
            registries.lookupOrThrow(Registries.PLACED_FEATURE);
        final HolderSet.Named<PlacedFeature> landPlants = placed.getOrThrow(LAND_PLANTS);

        for (AuraPlant plant : AuraPlant.VALUES) {
            if (plant.isNether()) {
                continue;
            }
            final ResourceKey<PlacedFeature> key = ResourceKey.create(Registries.PLACED_FEATURE,
                TerraFirmaAura.id(plant.patchPath()));
            final Holder.Reference<PlacedFeature> holder = placed.getOrThrow(key);
            helper.assertTrue(landPlants.contains(holder), plant.patchPath() + " is missing from #tfc:feature/land_plants");
            helper.assertTrue(holder.value().feature().value().feature() == TFAuraFeatures.AURA_PLANT.get(),
                plant.patchPath() + " does not use the aura plant feature");

            final JsonObject json = PlacedFeature.DIRECT_CODEC.encodeStart(JsonOps.INSTANCE, holder.value())
                .getOrThrow().getAsJsonObject();
            final JsonArray placement = json.getAsJsonArray("placement");
            final JsonObject rarity = findPlacement(placement, "minecraft:rarity_filter");
            helper.assertTrue(rarity.get("chance").getAsInt() == expectedRarity(plant),
                "Unexpected rarity for " + plant.patchPath());
            findPlacement(placement, "minecraft:in_square");
            final JsonObject heightmap = findPlacement(placement, "minecraft:heightmap");
            helper.assertTrue(heightmap.get("heightmap").getAsString().equals("WORLD_SURFACE_WG"),
                "Unexpected heightmap for " + plant.patchPath());

            findPlacement(placement, "tfc:climate");
            final ClimatePlacement climate = holder.value().placement().stream()
                .filter(ClimatePlacement.class::isInstance)
                .map(ClimatePlacement.class::cast)
                .findFirst()
                .orElseThrow();
            assertFloat(helper, climate.getMinTemp(), minTemperature(plant), "min_temperature", plant);
            assertFloat(helper, climate.getMaxTemp(), maxTemperature(plant), "max_temperature", plant);
            assertFloat(helper, climate.getMinGroundwater(), minGroundwater(plant), "min_groundwater", plant);
            assertFloat(helper, climate.getMaxGroundwater(), maxGroundwater(plant), "max_groundwater", plant);
            assertFloat(helper, climate.getMinRainVariance(), minRainVariance(plant), "min_rain_variance", plant);
            assertFloat(helper, climate.getMaxRainVariance(), maxRainVariance(plant), "max_rain_variance", plant);
            helper.assertTrue(!climate.isRainVarianceAbsolute(), "rain_variance_absolute was enabled for " + plant.patchPath());
            helper.assertTrue(climate.getMinForest() == minForest(plant),
                "Unexpected min_forest for " + plant.patchPath() + ": " + climate.getMinForest());
            helper.assertTrue(climate.getMaxForest() == maxForest(plant),
                "Unexpected max_forest for " + plant.patchPath() + ": " + climate.getMaxForest());
            helper.assertTrue(climate.getMinElevation() == -64,
                "Unexpected min_elevation for " + plant.patchPath() + ": " + climate.getMinElevation());
            helper.assertTrue(climate.getMaxElevation() == 320,
                "Unexpected max_elevation for " + plant.patchPath() + ": " + climate.getMaxElevation());
        }

        final HolderLookup.RegistryLookup<ConfiguredFeature<?, ?>> configured =
            registries.lookupOrThrow(Registries.CONFIGURED_FEATURE);
        int noOpPlants = 0;
        int auraPlants = 0;
        for (Holder.Reference<ConfiguredFeature<?, ?>> holder : configured.listElements().toList()) {
            if (!holder.key().location().getNamespace().equals("naturesaura")) {
                continue;
            }
            final Feature<?> feature = holder.value().feature();
            if (feature == Feature.NO_OP) {
                noOpPlants++;
            } else if (feature == TFAuraFeatures.AURA_PLANT.get()) {
                auraPlants++;
            }
        }
        helper.assertTrue(noOpPlants == 3, "Expected the three overworld Nature's Aura plants to be disabled, found " + noOpPlants);
        helper.assertTrue(auraPlants == 2, "Expected the two Nether Nature's Aura plants to be replaced, found " + auraPlants);

        final Holder.Reference<PlacedFeature> volcano = placed.getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE,
            ResourceLocation.fromNamespaceAndPath("tfc", "volcano_fissure")));
        helper.assertTrue(volcano.value().feature().value().feature() != Feature.NO_OP,
            "An unrelated TFC feature was disabled");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void netherPlantsOnlyGenerateOnMatchingNylium(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final HolderLookup.Provider registries = level.registryAccess();
        final HolderLookup.RegistryLookup<ConfiguredFeature<?, ?>> configured =
            registries.lookupOrThrow(Registries.CONFIGURED_FEATURE);
        final BlockPos center = new BlockPos(helper.absolutePos(new BlockPos(0, 0, 0)).getX(), 64,
            helper.absolutePos(new BlockPos(0, 0, 0)).getZ());

        final AuraPlant crimson = AuraPlant.CRIMSON_AURA_MUSHROOM;
        final AuraPlant warped = AuraPlant.WARPED_AURA_MUSHROOM;
        assertNetherFeature(helper, configured, crimson);
        assertNetherFeature(helper, configured, warped);

        final BlockPos crimsonArea = center.offset(0, 0, 0);
        fillArea(level, crimsonArea, Blocks.CRIMSON_NYLIUM);
        final Block crimsonBlock = TFAuraBlocks.plant(crimson).get();
        final int crimsonSeed = placeUntilPlaced(level, configured, crimson, crimsonArea, 300, crimsonBlock);
        assertGeneratedOnlyOn(helper, level, crimsonArea, crimsonBlock, Blocks.CRIMSON_NYLIUM);
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                level.setBlockAndUpdate(crimsonArea.offset(dx, 1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        helper.assertTrue(!placedFeature(configured, crimson).place(level, level.getChunkSource().getGenerator(),
                RandomSource.create(crimsonSeed), crimsonArea), "The Nether feature placed a plant in an occupied patch");
        helper.assertTrue(countBlocks(level, crimsonArea, Blocks.STONE) == 27 * 27,
            "A Nether aura plant overwrote an existing block above nylium");

        final BlockPos warpedArea = center.offset(20, 0, 0);
        fillArea(level, warpedArea, Blocks.WARPED_NYLIUM);
        final Block warpedBlock = TFAuraBlocks.plant(warped).get();
        placeUntilPlaced(level, configured, warped, warpedArea, 300, warpedBlock);
        assertGeneratedOnlyOn(helper, level, warpedArea, warpedBlock, Blocks.WARPED_NYLIUM);

        final BlockPos mismatchedArea = center.offset(40, 0, 0);
        fillArea(level, mismatchedArea, Blocks.WARPED_NYLIUM);
        for (int seed = 0; seed < 300; seed++) {
            placedFeature(configured, crimson).place(level, level.getChunkSource().getGenerator(),
                RandomSource.create(seed), mismatchedArea);
        }
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                helper.assertTrue(!level.getBlockState(mismatchedArea.offset(dx, 1, dz)).is(crimsonBlock),
                    "Crimson Aura Fungus generated on warped nylium");
            }
        }
        helper.succeed();
    }

    private static void assertNetherFeature(GameTestHelper helper, HolderLookup.RegistryLookup<ConfiguredFeature<?, ?>> configured,
                                            AuraPlant plant) {
        final ConfiguredFeature<?, ?> feature = placedFeature(configured, plant);
        helper.assertTrue(feature.feature() == TFAuraFeatures.AURA_PLANT.get(),
            plant.plantName() + " is not using the aura plant feature");
        final AuraPlantFeature.Configuration config = (AuraPlantFeature.Configuration) feature.config();
        helper.assertTrue(config.nether(), plant.plantName() + " is not configured for the Nether");
        helper.assertTrue(config.chance() == 10, plant.plantName() + " does not keep the one in ten chance");
        helper.assertTrue(config.block().getState(RandomSource.create(0), BlockPos.ZERO).is(TFAuraBlocks.plant(plant).get()),
            plant.plantName() + " places the wrong block");
    }

    private static ConfiguredFeature<?, ?> placedFeature(HolderLookup.RegistryLookup<ConfiguredFeature<?, ?>> configured, AuraPlant plant) {
        return configured.getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath("naturesaura", plant.plantName()))).value();
    }

    private static void fillArea(ServerLevel level, BlockPos center, Block ground) {
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                level.setBlockAndUpdate(center.offset(dx, 0, dz), ground.defaultBlockState());
                for (int dy = 1; dy <= 3; dy++) {
                    level.setBlockAndUpdate(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    private static int placeUntilPlaced(ServerLevel level, HolderLookup.RegistryLookup<ConfiguredFeature<?, ?>> configured,
                                         AuraPlant plant, BlockPos center, int attempts, Block expected) {
        final ConfiguredFeature<?, ?> feature = placedFeature(configured, plant);
        for (int seed = 0; seed < attempts; seed++) {
            feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), center);
            if (countBlocks(level, center, expected) > 0) {
                return seed;
            }
        }
        throw new AssertionError(plant.plantName() + " did not generate on matching nylium");
    }

    private static void assertGeneratedOnlyOn(GameTestHelper helper, ServerLevel level, BlockPos center, Block placed, Block nylium) {
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                final BlockPos pos = center.offset(dx, 1, dz);
                if (level.getBlockState(pos).is(placed)) {
                    helper.assertTrue(level.getBlockState(pos.below()).is(nylium),
                        placed + " generated without matching nylium below");
                }
            }
        }
    }

    private static int countBlocks(ServerLevel level, BlockPos center, Block block) {
        int count = 0;
        for (int dx = -13; dx <= 13; dx++) {
            for (int dz = -13; dz <= 13; dz++) {
                if (level.getBlockState(center.offset(dx, 1, dz)).is(block)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static JsonObject findPlacement(JsonArray placement, String type) {
        for (JsonElement element : placement) {
            final JsonObject object = element.getAsJsonObject();
            if (object.get("type").getAsString().equals(type)) {
                return object;
            }
        }
        throw new AssertionError("Missing placement modifier " + type);
    }

    private static void assertFloat(GameTestHelper helper, float actual, float expected, String field, AuraPlant plant) {
        helper.assertTrue(Math.abs(actual - expected) < 1.0E-4F,
            "Unexpected " + field + " for " + plant.patchPath() + ": " + actual);
    }

    private static int expectedRarity(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 32;
            case AURA_CACTUS -> 28;
            case AURA_MUSHROOM -> 18;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float minTemperature(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> -5.0F;
            case AURA_CACTUS -> 12.0F;
            case AURA_MUSHROOM -> 0.0F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float maxTemperature(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 28.0F;
            case AURA_CACTUS -> 40.0F;
            case AURA_MUSHROOM -> 26.0F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float minGroundwater(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 180.0F;
            case AURA_CACTUS -> 0.0F;
            case AURA_MUSHROOM -> 260.0F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float maxGroundwater(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 500.0F;
            case AURA_CACTUS -> 120.0F;
            case AURA_MUSHROOM -> 500.0F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float minRainVariance(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> -0.6F;
            case AURA_CACTUS -> -1.0F;
            case AURA_MUSHROOM -> -0.5F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static float maxRainVariance(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 0.75F;
            case AURA_CACTUS -> 0.35F;
            case AURA_MUSHROOM -> 0.8F;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static int minForest(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 1;
            case AURA_CACTUS -> 0;
            case AURA_MUSHROOM -> 2;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }

    private static int maxForest(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> 4;
            case AURA_CACTUS -> 1;
            case AURA_MUSHROOM -> 4;
            default -> throw new AssertionError("Not an overworld plant: " + plant);
        };
    }
}
