package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntityFlowerGenerator;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntityMossGenerator;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntityProjectileGenerator;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.dries007.tfc.common.blocks.DecorationBlockHolder;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.plant.Plant;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.misc.GlowArrow;
import net.dries007.tfc.common.entities.misc.ThrownJavelin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AuraDeviceGameTest {
    private AuraDeviceGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void absorberConsumesDedicatedFlowers(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final long originalGameTime = level.getGameTime();
        try {
            absorberConsumesDedicatedFlowers(helper, level);
        } finally {
            setGameTime(level, originalGameTime);
        }
    }

    private static void absorberConsumesDedicatedFlowers(GameTestHelper helper, ServerLevel level) {
        final BlockPos absorberPos = helper.absolutePos(new BlockPos(1, 1, 1));
        final BlockPos flowerPos = absorberPos.offset(0, 0, 1);
        level.setBlockAndUpdate(absorberPos, ModBlocks.FLOWER_GENERATOR.defaultBlockState());
        final BlockEntityFlowerGenerator absorber = (BlockEntityFlowerGenerator) level.getBlockEntity(absorberPos);

        drainAura(level, absorberPos, 20);
        int before = auraInArea(level, absorberPos);
        placeFlower(level, flowerPos, Blocks.DIRT, Blocks.POPPY);
        setGameTime(level, 10);
        absorber.tick();
        helper.assertTrue(level.getBlockState(flowerPos).isAir(), "Native small flower was not consumed");
        helper.assertTrue(auraInArea(level, absorberPos) - before == 25_000,
            "Native flower did not generate 25,000 aura");

        drainAura(level, absorberPos, 20);
        before = auraInArea(level, absorberPos);
        final Block tfcPoppy = TFCBlocks.PLANTS.get(Plant.POPPY).get();
        placeFlower(level, flowerPos, Blocks.DIRT, tfcPoppy);
        setGameTime(level, 20);
        absorber.tick();
        helper.assertTrue(level.getBlockState(flowerPos).isAir(), "TFC small flower was not consumed");
        helper.assertTrue(auraInArea(level, absorberPos) - before == 25_000,
            "TFC flower did not generate 25,000 aura");

        drainAura(level, absorberPos, 20);
        before = auraInArea(level, absorberPos);
        final Block auraBloom = TFAuraBlocks.plant(AuraPlant.AURA_BLOOM).get();
        placeFlower(level, flowerPos, Blocks.DIRT, auraBloom);
        setGameTime(level, 30);
        absorber.tick();
        helper.assertTrue(level.getBlockState(flowerPos).isAir(), "TFAura flower was not consumed");
        helper.assertTrue(auraInArea(level, absorberPos) - before == 25_000,
            "TFAura flower did not generate 25,000 aura");

        drainAura(level, absorberPos, 20);
        before = auraInArea(level, absorberPos);
        placeFlower(level, flowerPos, Blocks.DIRT, TFCBlocks.PLANTS.get(Plant.BLUEGRASS).get());
        final BlockPos fernPos = absorberPos.offset(0, 0, -1);
        placeFlower(level, fernPos, Blocks.DIRT, Blocks.FERN);
        setGameTime(level, 40);
        absorber.tick();
        helper.assertTrue(level.getBlockState(flowerPos).is(TFCBlocks.PLANTS.get(Plant.BLUEGRASS).get()),
            "Non-flower TFC plant was consumed");
        helper.assertTrue(level.getBlockState(fernPos).is(Blocks.FERN), "Non-flower vanilla plant was consumed");
        helper.assertTrue(auraInArea(level, absorberPos) == before, "Non-flowers generated aura");

        helper.assertTrue(!auraBloom.defaultBlockState().is(BlockTags.SMALL_FLOWERS),
            "TFAura flower leaked into the shared small flower tag");
        helper.assertTrue(!auraBloom.defaultBlockState().is(BlockTags.FLOWERS),
            "TFAura flower leaked into the shared flowers tag");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void swampHomiRevertsMossyRocks(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final long originalGameTime = level.getGameTime();
        try {
            swampHomiRevertsMossyRocks(helper, level);
        } finally {
            setGameTime(level, originalGameTime);
        }
    }

    private static void swampHomiRevertsMossyRocks(GameTestHelper helper, ServerLevel level) {
        final BlockPos homiPos = helper.absolutePos(new BlockPos(1, 1, 1));
        final BlockPos targetPos = homiPos.offset(0, 0, 1);
        level.setBlockAndUpdate(homiPos, ModBlocks.MOSS_GENERATOR.defaultBlockState());
        final BlockEntityMossGenerator homi = (BlockEntityMossGenerator) level.getBlockEntity(homiPos);

        int ticks = 20;
        for (Rock rock : Rock.VALUES) {
            for (Rock.BlockType type : new Rock.BlockType[]{Rock.BlockType.COBBLE, Rock.BlockType.BRICKS}) {
                final Rock.BlockType mossyType = type == Rock.BlockType.COBBLE
                    ? Rock.BlockType.MOSSY_COBBLE : Rock.BlockType.MOSSY_BRICKS;
                final Block cleanBlock = TFCBlocks.ROCK_BLOCKS.get(rock).get(type).get();
                final Block mossyBlock = TFCBlocks.ROCK_BLOCKS.get(rock).get(mossyType).get();
                assertHomiConversion(helper, level, homi, targetPos, ticks, cleanBlock,
                    mossyBlock.defaultBlockState());

                final DecorationBlockHolder clean = TFCBlocks.ROCK_DECORATIONS.get(rock).get(type);
                final DecorationBlockHolder mossy = TFCBlocks.ROCK_DECORATIONS.get(rock).get(mossyType);
                ticks += 20;
                assertHomiConversion(helper, level, homi, targetPos, ticks, clean.slab().get(),
                    mossy.slab().get().defaultBlockState()
                        .setValue(SlabBlock.TYPE, SlabType.TOP)
                        .setValue(SlabBlock.WATERLOGGED, true));
                ticks += 20;
                assertHomiConversion(helper, level, homi, targetPos, ticks, clean.stair().get(),
                    mossy.stair().get().defaultBlockState()
                        .setValue(StairBlock.FACING, Direction.EAST)
                        .setValue(StairBlock.HALF, Half.TOP)
                        .setValue(StairBlock.SHAPE, StairsShape.STRAIGHT)
                        .setValue(StairBlock.WATERLOGGED, true));
                ticks += 20;
                assertHomiConversion(helper, level, homi, targetPos, ticks, clean.wall().get(),
                    mossy.wall().get().defaultBlockState()
                        .setValue(WallBlock.UP, true)
                        .setValue(WallBlock.NORTH_WALL, WallSide.TALL)
                        .setValue(WallBlock.WEST_WALL, WallSide.LOW)
                        .setValue(WallBlock.WATERLOGGED, true));
                ticks += 20;
            }
        }

        drainAura(level, homiPos, 20);
        final int beforeUnsupported = auraInArea(level, homiPos);
        final Block mossyLoose = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.MOSSY_LOOSE).get();
        level.setBlockAndUpdate(targetPos, mossyLoose.defaultBlockState());
        setGameTime(level, ticks);
        homi.tick();
        helper.assertTrue(level.getBlockState(targetPos).is(mossyLoose), "Unsupported mossy shape was converted");
        helper.assertTrue(auraInArea(level, homiPos) == beforeUnsupported,
            "Unsupported mossy shape generated aura");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void shootingMarkRewardsTfcProjectiles(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos markPos = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(markPos, ModBlocks.PROJECTILE_GENERATOR.defaultBlockState());
        final BlockEntityProjectileGenerator mark = (BlockEntityProjectileGenerator) level.getBlockEntity(markPos);
        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(markPos), Direction.NORTH, markPos, false);

        drainAura(level, markPos, 20);
        int before = auraInArea(level, markPos);
        mark.nextSide = Direction.NORTH;
        final ThrownJavelin javelin = TFCEntities.THROWN_JAVELIN.get().create(level);
        helper.assertTrue(javelin != null, "Could not create a TFC javelin");
        level.addFreshEntity(javelin);
        final ProjectileImpactEvent javelinImpact = new ProjectileImpactEvent(javelin, hit);
        NeoForge.EVENT_BUS.post(javelinImpact);
        helper.assertTrue(javelinImpact.isCanceled(), "Shooting Mark did not accept the javelin");
        helper.assertTrue(javelin.isRemoved(), "Javelin was not consumed");
        helper.assertTrue(auraInArea(level, markPos) - before == 30_000, "Javelin did not generate 30,000 aura");

        drainAura(level, markPos, 20);
        before = auraInArea(level, markPos);
        mark.nextSide = Direction.NORTH;
        final GlowArrow glowArrow = TFCEntities.GLOW_ARROW.get().create(level);
        helper.assertTrue(glowArrow != null, "Could not create a glow arrow");
        level.addFreshEntity(glowArrow);
        final ProjectileImpactEvent glowImpact = new ProjectileImpactEvent(glowArrow, hit);
        NeoForge.EVENT_BUS.post(glowImpact);
        helper.assertTrue(glowImpact.isCanceled(), "Shooting Mark did not accept the glow arrow");
        helper.assertTrue(glowArrow.isRemoved(), "Glow arrow was not consumed");
        helper.assertTrue(auraInArea(level, markPos) - before == 45_000, "Glow arrow did not generate 45,000 aura");

        drainAura(level, markPos, 20);
        before = auraInArea(level, markPos);
        mark.nextSide = Direction.NORTH;
        final Arrow arrow = EntityType.ARROW.create(level);
        helper.assertTrue(arrow != null, "Could not create a vanilla arrow");
        level.addFreshEntity(arrow);
        final ProjectileImpactEvent arrowImpact = new ProjectileImpactEvent(arrow, hit);
        NeoForge.EVENT_BUS.post(arrowImpact);
        helper.assertTrue(arrowImpact.isCanceled(), "Shooting Mark lost its vanilla arrow behavior");
        helper.assertTrue(auraInArea(level, markPos) - before == 30_000,
            "Vanilla arrow lost its original aura value");

        helper.assertTrue(NaturesAuraAPI.PROJECTILE_GENERATIONS.get(TFCEntities.THROWN_JAVELIN.get()) == 30_000,
            "Javelin value is not registered");
        helper.assertTrue(NaturesAuraAPI.PROJECTILE_GENERATIONS.get(TFCEntities.GLOW_ARROW.get()) == 45_000,
            "Glow arrow value is not registered");
        helper.assertTrue(!NaturesAuraAPI.PROJECTILE_GENERATIONS.containsKey(TFCEntities.ROPE_KNOT.get()),
            "An unrelated TFC entity was added to the projectile table");
        helper.succeed();
    }

    private static void assertHomiConversion(GameTestHelper helper, ServerLevel level, BlockEntityMossGenerator homi,
                                             BlockPos pos, long gameTime, Block cleanBlock, BlockState mossyState) {
        drainAura(level, homi.getBlockPos(), 20);
        final int before = auraInArea(level, homi.getBlockPos());
        level.setBlockAndUpdate(pos, mossyState);
        setGameTime(level, gameTime);
        homi.tick();
        final BlockState expected = cleanBlock.withPropertiesOf(mossyState);
        final BlockState actual = level.getBlockState(pos);
        helper.assertTrue(actual.equals(expected),
            "Swamp Homi converted " + mossyState + " to " + actual + " instead of " + expected);
        helper.assertTrue(auraInArea(level, homi.getBlockPos()) - before == 5_000,
            "Successful Swamp Homi conversion did not generate 5,000 aura");
    }

    private static void placeFlower(ServerLevel level, BlockPos pos, Block support, Block flower) {
        level.setBlockAndUpdate(pos.below(), support.defaultBlockState());
        level.setBlockAndUpdate(pos, flower.defaultBlockState());
    }

    private static void drainAura(ServerLevel level, BlockPos pos, int radius) {
        IAuraChunk.getSpotsInArea(level, pos, radius,
            (spot, amount) -> IAuraChunk.getAuraChunk(level, spot).drainAura(spot, amount));
    }

    private static int auraInArea(ServerLevel level, BlockPos pos) {
        return IAuraChunk.getAuraInArea(level, pos, 20);
    }

    private static void setGameTime(ServerLevel level, long gameTime) {
        ((ServerLevelData) level.getLevelData()).setGameTime(gameTime);
    }
}