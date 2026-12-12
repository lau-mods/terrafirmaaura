package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.altar.AltarTags;
import net.claustra01.tfaura.ritual.TreeRitualTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AltarStructureGameTest {
    private AltarStructureGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void altarAcceptsTfcConstructionMaterials(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(
            ResourceLocation.fromNamespaceAndPath("naturesaura", "nature_altar")), "Nature's Aura altar block is missing");

        helper.assertTrue(blockIs(helper, "tfc:wood/planks/oak", AltarTags.ALTAR_WOOD),
            "TFC planks are not accepted by the altar");
        helper.assertTrue(TFAuraWoodBlocks.ANCIENT_PLANKS.get().defaultBlockState().is(AltarTags.ALTAR_WOOD),
            "Ancient planks are not accepted by the altar");
        helper.assertTrue(blockIs(helper, "tfc:rock/bricks/granite", AltarTags.ALTAR_STONE),
            "TFC rock bricks are not accepted by the altar");
        helper.assertTrue(blockIs(helper, "tfc:rock/chiseled/granite", AltarTags.ALTAR_FANCY_BRICK),
            "TFC chiseled rock is not accepted by the altar");
        helper.assertTrue(!Blocks.DIRT.defaultBlockState().is(AltarTags.ALTAR_WOOD)
                && !Blocks.DIRT.defaultBlockState().is(AltarTags.ALTAR_STONE)
                && !Blocks.DIRT.defaultBlockState().is(AltarTags.ALTAR_FANCY_BRICK),
            "Invalid altar material is accepted");

        helper.assertTrue(new ItemStack(TFAuraWoodBlocks.ANCIENT_SAPLING.get()).is(TreeRitualTags.SAPLINGS),
            "Ancient sapling is not part of the ritual tag");
        helper.succeed();
    }

    private static boolean blockIs(GameTestHelper helper, String id, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState().is(tag);
    }
}
