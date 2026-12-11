package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.items.ModItems;
import net.claustra01.tfaura.TerraFirmaAura;
import net.dries007.tfc.common.blocks.DecorationBlockHolder;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.blocks.crop.DoubleCropBlock;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.soil.SoilBlockType;
import net.dries007.tfc.common.items.TFCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BotanistGameTest {
    private BotanistGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void mossyRocksConvertAndKeepSharedState(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));

        for (Rock rock : Rock.VALUES) {
            for (Rock.BlockType type : new Rock.BlockType[]{Rock.BlockType.COBBLE, Rock.BlockType.BRICKS}) {
                final Rock.BlockType mossyType = type == Rock.BlockType.COBBLE
                    ? Rock.BlockType.MOSSY_COBBLE : Rock.BlockType.MOSSY_BRICKS;
                final Block cleanBlock = TFCBlocks.ROCK_BLOCKS.get(rock).get(type).get();
                final Block mossyBlock = TFCBlocks.ROCK_BLOCKS.get(rock).get(mossyType).get();
                assertPickaxeConversion(helper, level, player, pos, mossyBlock, cleanBlock.defaultBlockState());

                final DecorationBlockHolder clean = TFCBlocks.ROCK_DECORATIONS.get(rock).get(type);
                final DecorationBlockHolder mossy = TFCBlocks.ROCK_DECORATIONS.get(rock).get(mossyType);

                final BlockState slab = clean.slab().get().defaultBlockState()
                    .setValue(SlabBlock.TYPE, SlabType.TOP)
                    .setValue(SlabBlock.WATERLOGGED, true);
                assertPickaxeConversion(helper, level, player, pos, mossy.slab().get(), slab);

                final BlockState stairs = clean.stair().get().defaultBlockState()
                    .setValue(StairBlock.FACING, Direction.EAST)
                    .setValue(StairBlock.HALF, Half.TOP)
                    .setValue(StairBlock.SHAPE, StairsShape.STRAIGHT)
                    .setValue(StairBlock.WATERLOGGED, true);
                assertPickaxeConversion(helper, level, player, pos, mossy.stair().get(), stairs);

                final BlockState wall = clean.wall().get().defaultBlockState()
                    .setValue(WallBlock.UP, true)
                    .setValue(WallBlock.NORTH_WALL, WallSide.TALL)
                    .setValue(WallBlock.WEST_WALL, WallSide.LOW)
                    .setValue(WallBlock.WATERLOGGED, true);
                assertPickaxeConversion(helper, level, player, pos, mossy.wall().get(), wall);
            }
        }

        final Block smooth = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.SMOOTH).get();
        final Block cracked = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.CRACKED_BRICKS).get();
        final Block gravel = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.GRAVEL).get();
        final Block loose = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.LOOSE).get();
        final Block mossyCobble = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.MOSSY_COBBLE).get();
        final Block mossyBricks = TFCBlocks.ROCK_BLOCKS.get(Rock.GRANITE).get(Rock.BlockType.MOSSY_BRICKS).get();
        for (Block block : List.of(smooth, cracked, gravel, loose, mossyCobble, mossyBricks)) {
            helper.assertTrue(!NaturesAuraAPI.BOTANIST_PICKAXE_CONVERSIONS.containsKey(block.defaultBlockState()),
                block + " was registered as a mossy conversion");
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            final ItemStack pickaxe = new ItemStack(ModItems.INFUSED_IRON_PICKAXE);
            pickaxe.useOn(useOn(level, player, pickaxe, pos));
            helper.assertTrue(level.getBlockState(pos).is(block), "Botanist's Pickaxe changed " + block);
            helper.assertTrue(pickaxe.getDamageValue() == 0, "Botanist's Pickaxe was damaged by " + block);
        }
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void shovelGrassifiesAndPavesTfcSoil(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos center = helper.absolutePos(new BlockPos(1, 1, 1));
        player.setPos(center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5);

        for (SoilBlockType.Variant variant : SoilBlockType.Variant.values()) {
            fillSoilArea(level, center, soil(SoilBlockType.DIRT, variant));

            final ItemStack shovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
            shovel.onItemUseFirst(useOn(level, player, shovel, center));
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    final BlockPos pos = center.offset(x, 0, z);
                    helper.assertTrue(level.getBlockState(pos).is(soil(SoilBlockType.GRASS, variant)),
                        variant + " dirt at " + pos + " was not grassified");
                }
            }
            helper.assertTrue(shovel.getDamageValue() == 5, "Grassification did not consume 5 durability");

            final ItemStack secondShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
            secondShovel.onItemUseFirst(useOn(level, player, secondShovel, center));
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    final BlockPos pos = center.offset(x, 0, z);
                    helper.assertTrue(level.getBlockState(pos).is(soil(SoilBlockType.GRASS_PATH, variant)),
                        variant + " grass at " + pos + " was not paved");
                }
            }
            helper.assertTrue(secondShovel.getDamageValue() == 1, "Paving did not consume 1 durability");
        }

        prepareMixedDirtArea(level, center);
        final ItemStack mixedDirtShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        mixedDirtShovel.onItemUseFirst(useOn(level, player, mixedDirtShovel, center));
        assertMixedDirtResult(helper, level, center);
        helper.assertTrue(mixedDirtShovel.getDamageValue() == 5, "Mixed grassification did not consume 5 durability");

        prepareMixedGrassArea(level, center);
        final ItemStack mixedPathShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        mixedPathShovel.onItemUseFirst(useOn(level, player, mixedPathShovel, center));
        assertMixedGrassResult(helper, level, center);
        helper.assertTrue(mixedPathShovel.getDamageValue() == 1, "Mixed paving did not consume 1 durability");

        player.setShiftKeyDown(true);
        prepareMixedDirtArea(level, center);
        final ItemStack sneakShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        sneakShovel.onItemUseFirst(useOn(level, player, sneakShovel, center));
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Sneak use did not convert the clicked dirt");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 0)).is(soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL)),
            "Sneak use converted a neighboring dirt");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, -1)).is(soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL)),
            "Sneak use converted a neighboring dirt");
        helper.assertTrue(sneakShovel.getDamageValue() == 5, "Sneak grassification did not consume 5 durability");

        prepareMixedGrassArea(level, center);
        final ItemStack sneakPathShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        sneakPathShovel.onItemUseFirst(useOn(level, player, sneakPathShovel, center));
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS_PATH, SoilBlockType.Variant.ENTISOL)),
            "Sneak use did not pave the clicked grass");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 0)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Sneak use paved a neighboring grass");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, -1)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Sneak use paved a neighboring grass");
        helper.assertTrue(sneakPathShovel.getDamageValue() == 1, "Sneak paving did not consume 1 durability");
        player.setShiftKeyDown(false);

        setOpen(level, center, soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        final ItemStack downShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        downShovel.onItemUseFirst(useOn(level, player, downShovel, center, Direction.DOWN));
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Bottom-face use paved grass");
        helper.assertTrue(downShovel.getDamageValue() == 0, "Bottom-face paving consumed durability");

        final Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.setPos(center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5);
        setOpen(level, center, soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        final ItemStack creativeShovel = new ItemStack(ModItems.INFUSED_IRON_SHOVEL);
        creativeShovel.onItemUseFirst(useOn(level, creative, creativeShovel, center));
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Creative use did not grassify the clicked dirt");
        helper.assertTrue(creativeShovel.getDamageValue() == 0, "Creative use consumed durability");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void hoeAddsCropSeedOnlyUnderRules(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        final Player survival = helper.makeMockPlayer(GameType.SURVIVAL);
        final Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        final ItemStack hoe = new ItemStack(ModItems.INFUSED_IRON_HOE);
        final long dropSeed = seedFor(true);
        final long keepSeed = seedFor(false);

        final CropBlock wheat = (CropBlock) TFCBlocks.CROPS.get(Crop.WHEAT).get();
        final BlockState matureWheat = wheat.defaultBlockState()
            .setValue(wheat.getAgeProperty(), wheat.getMaxAge());
        final BlockState immatureWheat = wheat.defaultBlockState();

        final List<ItemEntity> matureDrops = new ArrayList<>();
        final ItemEntity normalLoot = new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(Items.WHEAT));
        matureDrops.add(normalLoot);
        level.getRandom().setSeed(dropSeed);
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, matureWheat, null, matureDrops, survival, hoe));
        helper.assertTrue(matureDrops.contains(normalLoot), "Normal crop loot was removed");
        helper.assertTrue(countSeeds(matureDrops, Crop.WHEAT) == 1,
            "Mature crop did not receive one extra seed");

        level.getRandom().setSeed(keepSeed);
        final List<ItemEntity> noDrop = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, matureWheat, null, noDrop, survival, hoe));
        helper.assertTrue(countSeeds(noDrop, Crop.WHEAT) == 0, "Seed was added outside the 25% roll");

        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> immatureDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, immatureWheat, null, immatureDrops, survival, hoe));
        helper.assertTrue(countSeeds(immatureDrops, Crop.WHEAT) == 0, "Immature crop received a seed");

        final BlockState wildWheat = TFCBlocks.WILD_CROPS.get(Crop.WHEAT).get().defaultBlockState();
        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> wildDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, wildWheat, null, wildDrops, survival, hoe));
        helper.assertTrue(countSeeds(wildDrops, Crop.WHEAT) == 0, "Wild crop received a seed");

        final BlockState deadWheat = TFCBlocks.DEAD_CROPS.get(Crop.WHEAT).get().defaultBlockState();
        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> deadDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, deadWheat, null, deadDrops, survival, hoe));
        helper.assertTrue(countSeeds(deadDrops, Crop.WHEAT) == 0, "Dead crop received a seed");

        final CropBlock maize = (CropBlock) TFCBlocks.CROPS.get(Crop.MAIZE).get();
        final BlockState doubleBottom = maize.defaultBlockState()
            .setValue(maize.getAgeProperty(), maize.getMaxAge())
            .setValue(DoubleCropBlock.PART, DoubleCropBlock.Part.BOTTOM);
        final BlockState doubleTop = doubleBottom.setValue(DoubleCropBlock.PART, DoubleCropBlock.Part.TOP);
        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> bottomDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, doubleBottom, null, bottomDrops, survival, hoe));
        helper.assertTrue(countSeeds(bottomDrops, Crop.MAIZE) == 1, "Mature double crop bottom received no seed");
        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> topDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, doubleTop, null, topDrops, survival, hoe));
        helper.assertTrue(countSeeds(topDrops, Crop.MAIZE) == 0, "Double crop top received a seed");

        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> creativeDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, matureWheat, null, creativeDrops, creative, hoe));
        helper.assertTrue(countSeeds(creativeDrops, Crop.WHEAT) == 0, "Creative breaking received a seed");

        level.getRandom().setSeed(dropSeed);
        final List<ItemEntity> otherToolDrops = new ArrayList<>();
        NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, matureWheat, null, otherToolDrops, survival,
            new ItemStack(Items.IRON_HOE)));
        helper.assertTrue(countSeeds(otherToolDrops, Crop.WHEAT) == 0, "A normal hoe received the Botanist's Hoe bonus");
        helper.succeed();
    }

    private static void assertPickaxeConversion(GameTestHelper helper, ServerLevel level, Player player,
                                                BlockPos pos, Block mossyBlock, BlockState cleanState) {
        final BlockState expected = mossyBlock.withPropertiesOf(cleanState);
        final BlockState registered = NaturesAuraAPI.BOTANIST_PICKAXE_CONVERSIONS.get(cleanState);
        helper.assertTrue(registered != null && registered.equals(expected),
            "Conversion for " + cleanState + " was registered as " + registered + " instead of " + expected);

        level.setBlockAndUpdate(pos, cleanState);
        final ItemStack pickaxe = new ItemStack(ModItems.INFUSED_IRON_PICKAXE);
        pickaxe.useOn(useOn(level, player, pickaxe, pos));
        final BlockState converted = level.getBlockState(pos);
        helper.assertTrue(converted.equals(expected),
            "Conversion for " + cleanState + " became " + converted + " instead of " + expected);
    }

    private static void prepareMixedDirtArea(ServerLevel level, BlockPos center) {
        setOpen(level, center, soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(-1, 0, 0), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, -1), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, 0), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(0, 0, -1), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ARIDISOL).defaultBlockState());
        setOpen(level, center.offset(0, 0, 1), Blocks.STONE.defaultBlockState());
        setCovered(level, center.offset(-1, 0, -1), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, 1), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(-1, 0, 1), Blocks.STONE.defaultBlockState());
    }

    private static void prepareMixedGrassArea(ServerLevel level, BlockPos center) {
        setOpen(level, center, soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(-1, 0, 0), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, -1), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, 0), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(0, 0, -1), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ARIDISOL).defaultBlockState());
        setOpen(level, center.offset(0, 0, 1), Blocks.STONE.defaultBlockState());
        setCovered(level, center.offset(-1, 0, -1), soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(1, 0, 1), soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL).defaultBlockState());
        setOpen(level, center.offset(-1, 0, 1), Blocks.STONE.defaultBlockState());
    }

    private static void assertMixedDirtResult(GameTestHelper helper, ServerLevel level, BlockPos center) {
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Clicked dirt was not grassified");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 0)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Eligible dirt was not grassified");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, -1)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Eligible dirt was not grassified");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, 0)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Grass in the area was changed by grassification");
        helper.assertTrue(level.getBlockState(center.offset(0, 0, -1)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ARIDISOL)),
            "A different dirt variant lost its variant when grassified");
        helper.assertTrue(level.getBlockState(center.offset(0, 0, 1)).is(Blocks.STONE), "Stone in the area was changed");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, -1)).is(soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL)),
            "Covered dirt was grassified");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, 1)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Grass in the area was changed by grassification");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 1)).is(Blocks.STONE), "Stone in the area was changed");
    }

    private static void assertMixedGrassResult(GameTestHelper helper, ServerLevel level, BlockPos center) {
        helper.assertTrue(level.getBlockState(center).is(soil(SoilBlockType.GRASS_PATH, SoilBlockType.Variant.ENTISOL)),
            "Clicked grass was not paved");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 0)).is(soil(SoilBlockType.GRASS_PATH, SoilBlockType.Variant.ENTISOL)),
            "Eligible grass was not paved");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, -1)).is(soil(SoilBlockType.GRASS_PATH, SoilBlockType.Variant.ENTISOL)),
            "Eligible grass was not paved");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, 0)).is(soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL)),
            "Dirt in the area was paved");
        helper.assertTrue(level.getBlockState(center.offset(0, 0, -1)).is(soil(SoilBlockType.GRASS_PATH, SoilBlockType.Variant.ARIDISOL)),
            "A different grass variant lost its variant when paved");
        helper.assertTrue(level.getBlockState(center.offset(0, 0, 1)).is(Blocks.STONE), "Stone in the area was changed");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, -1)).is(soil(SoilBlockType.GRASS, SoilBlockType.Variant.ENTISOL)),
            "Covered grass was paved");
        helper.assertTrue(level.getBlockState(center.offset(1, 0, 1)).is(soil(SoilBlockType.DIRT, SoilBlockType.Variant.ENTISOL)),
            "Dirt in the area was paved");
        helper.assertTrue(level.getBlockState(center.offset(-1, 0, 1)).is(Blocks.STONE), "Stone in the area was changed");
    }

    private static void setOpen(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, state);
        level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
    }

    private static void setCovered(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, state);
        level.setBlockAndUpdate(pos.above(), Blocks.STONE.defaultBlockState());
    }

    private static void fillSoilArea(ServerLevel level, BlockPos center, Block soil) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                final BlockPos pos = center.offset(x, 0, z);
                level.setBlockAndUpdate(pos, soil.defaultBlockState());
                level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static UseOnContext useOn(ServerLevel level, Player player, ItemStack stack, BlockPos pos) {
        return useOn(level, player, stack, pos, Direction.UP);
    }

    private static UseOnContext useOn(ServerLevel level, Player player, ItemStack stack, BlockPos pos, Direction face) {
        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false);
        return new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
    }

    private static Block soil(SoilBlockType type, SoilBlockType.Variant variant) {
        return TFCBlocks.SOIL.get(type).get(variant).get();
    }

    private static long seedFor(boolean drop) {
        for (long seed = 0; ; seed++) {
            if ((RandomSource.create(seed).nextInt(4) == 0) == drop) {
                return seed;
            }
        }
    }

    private static int countSeeds(List<ItemEntity> drops, Crop crop) {
        return (int) drops.stream()
            .filter(entity -> entity.getItem().is(TFCItems.CROP_SEEDS.get(crop).asItem()))
            .count();
    }
}