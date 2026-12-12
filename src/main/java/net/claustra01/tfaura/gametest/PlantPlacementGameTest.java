package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PlantPlacementGameTest {
    private PlantPlacementGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void plantsFollowSupportAndDropThemselves(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos support = helper.absolutePos(new BlockPos(0, 0, 0));
        final BlockPos plantPos = support.above();

        for (AuraPlant plant : AuraPlant.VALUES) {
            final Block block = TFAuraBlocks.plant(plant).get();
            final BlockState supportState = supportFor(plant);

            level.setBlockAndUpdate(plantPos, Blocks.AIR.defaultBlockState());

            level.setBlockAndUpdate(support, supportState);
            place(level, player, block, support);
            helper.assertTrue(level.getBlockState(plantPos).is(block),
                plant.plantName() + " was not placed on its plantable soil");
            assertAppearance(helper, level, plantPos, plant);

            level.setBlockAndUpdate(plantPos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
            place(level, player, block, support);
            helper.assertTrue(!level.getBlockState(plantPos).is(block),
                plant.plantName() + " was placed on unsupported soil");

            level.setBlockAndUpdate(support, supportState);
            level.setBlockAndUpdate(plantPos, block.defaultBlockState());
            level.setBlockAndUpdate(support, Blocks.AIR.defaultBlockState());
            helper.assertTrue(level.getBlockState(plantPos).isAir(),
                plant.plantName() + " survived losing its support");

            level.setBlockAndUpdate(support, supportState);
            level.setBlockAndUpdate(plantPos, block.defaultBlockState());
            final List<ItemStack> drops = Block.getDrops(level.getBlockState(plantPos), level, plantPos,
                level.getBlockEntity(plantPos));
            helper.assertTrue(drops.size() == 1 && drops.getFirst().is(block.asItem()),
                plant.plantName() + " did not drop itself");
        }
        helper.succeed();
    }

    private static BlockState supportFor(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM, AURA_MUSHROOM -> Blocks.DIRT.defaultBlockState();
            case AURA_CACTUS -> Blocks.SAND.defaultBlockState();
            case CRIMSON_AURA_MUSHROOM -> Blocks.CRIMSON_NYLIUM.defaultBlockState();
            case WARPED_AURA_MUSHROOM -> Blocks.WARPED_NYLIUM.defaultBlockState();
        };
    }

    private static void assertAppearance(GameTestHelper helper, ServerLevel level, BlockPos pos, AuraPlant plant) {
        final BlockState state = level.getBlockState(pos);
        final int inset = plant == AuraPlant.AURA_BLOOM ? 5 : 3;
        final int height = plant == AuraPlant.AURA_CACTUS ? 16 : 10;
        final AABB expected = new AABB(inset / 16.0, 0, inset / 16.0, (16 - inset) / 16.0, height / 16.0, (16 - inset) / 16.0);
        helper.assertTrue(state.getShape(level, pos).toAabbs().equals(List.of(expected)), "Wrong shape for " + plant);
        final int light = switch (plant) {
            case AURA_BLOOM -> 7;
            case AURA_CACTUS -> 0;
            default -> 3;
        };
        helper.assertTrue(state.getLightEmission(level, pos) == light, "Wrong light level for " + plant);
        final MapColor color = switch (plant) {
            case CRIMSON_AURA_MUSHROOM -> MapColor.CRIMSON_STEM;
            case WARPED_AURA_MUSHROOM -> MapColor.WARPED_STEM;
            default -> MapColor.PLANT;
        };
        helper.assertTrue(state.getMapColor(level, pos) == color, "Wrong map color for " + plant);
    }

    private static void place(ServerLevel level, Player player, Block block, BlockPos support) {
        final ItemStack stack = new ItemStack(block.asItem());
        final BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(support), Direction.UP, support, false);
        stack.useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit));
    }
}
