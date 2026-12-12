package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.registry.ModWoods;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.calendar.ICalendar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.LinkedHashSet;
import java.util.Set;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AncientWoodRegistrationGameTest {
    private static final Set<String> BLOCK_PATHS = Set.of(
        "wood/log/ancient",
        "wood/stripped_log/ancient",
        "wood/wood/ancient",
        "wood/stripped_wood/ancient",
        "wood/planks/ancient",
        "wood/stairs/ancient",
        "wood/slab/ancient",
        "wood/fence/ancient",
        "wood/log_fence/ancient",
        "wood/fence_gate/ancient",
        "wood/leaves/ancient",
        "wood/leaves/golden",
        "wood/leaves/decayed",
        "wood/sapling/ancient",
        "wood/potted_sapling/ancient"
    );
    private static final Set<String> ITEM_PATHS = Set.of(
        "wood/log/ancient",
        "wood/stripped_log/ancient",
        "wood/wood/ancient",
        "wood/stripped_wood/ancient",
        "wood/planks/ancient",
        "wood/stairs/ancient",
        "wood/slab/ancient",
        "wood/fence/ancient",
        "wood/log_fence/ancient",
        "wood/fence_gate/ancient",
        "wood/leaves/ancient",
        "wood/leaves/golden",
        "wood/leaves/decayed",
        "wood/sapling/ancient",
        "wood/lumber/ancient"
    );

    private AncientWoodRegistrationGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void ancientWoodFormsAndAssetsAreRegistered(GameTestHelper helper) {
        final Set<String> blockPaths = new LinkedHashSet<>();
        BuiltInRegistries.BLOCK.keySet().stream()
            .filter(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID) && id.getPath().startsWith("wood/"))
            .forEach(id -> blockPaths.add(id.getPath()));
        helper.assertTrue(blockPaths.equals(BLOCK_PATHS),
            "Unexpected ancient wood block forms: " + blockPaths);

        final Set<String> itemPaths = new LinkedHashSet<>();
        BuiltInRegistries.ITEM.keySet().stream()
            .filter(id -> id.getNamespace().equals(TerraFirmaAura.MOD_ID) && id.getPath().startsWith("wood/"))
            .forEach(id -> itemPaths.add(id.getPath()));
        helper.assertTrue(itemPaths.equals(ITEM_PATHS),
            "Unexpected ancient wood item forms: " + itemPaths);

        for (String path : ITEM_PATHS) {
            final ResourceLocation id = TerraFirmaAura.id(path);
            final Item item = BuiltInRegistries.ITEM.get(id);
            helper.assertTrue(item != null, "Missing item " + id);
            final boolean blockItem = !path.equals("wood/lumber/ancient");
            helper.assertTrue(blockItem == (item instanceof BlockItem), "Unexpected item type for " + id);
            helper.assertTrue(resourceExists("assets/tfaura/models/item/" + path + ".json"), "Missing item model for " + id);
            if (blockItem && !path.contains("fence")) {
                helper.assertTrue(resourceExists("assets/tfaura/blockstates/" + path + ".json"),
                    "Missing blockstate for " + id);
                helper.assertTrue(resourceExists("assets/tfaura/models/" + path + ".json"),
                    "Missing block model for " + id);
            }
        }
        for (String path : BLOCK_PATHS) {
            final Block block = BuiltInRegistries.BLOCK.get(TerraFirmaAura.id(path));
            helper.assertTrue(block != null, "Missing block " + path);
            helper.assertTrue(resourceExists("assets/tfaura/blockstates/" + path + ".json"),
                "Missing blockstate for " + path);
        }

        for (String texture : new String[]{
            "textures/block/wood/log/ancient", "textures/block/wood/log_top/ancient",
            "textures/block/wood/bark/ancient", "textures/block/wood/bark_top/ancient",
            "textures/block/wood/planks/ancient", "textures/block/wood/leaves/ancient",
            "textures/block/wood/sapling/ancient", "textures/block/wood/stripped_log/ancient",
            "textures/block/wood/stripped_log_top/ancient", "textures/item/wood/lumber/ancient"
        }) {
            helper.assertTrue(resourceExists("assets/tfaura/" + texture + ".png"), "Missing texture " + texture);
        }

        helper.assertTrue(ModWoods.ANCIENT.isConifer() == false, "Ancient wood must not be a conifer");
        helper.assertTrue(ModWoods.ANCIENT.woodColor() == MapColor.TERRACOTTA_GREEN, "Unexpected wood color");
        helper.assertTrue(ModWoods.ANCIENT.barkColor() == MapColor.COLOR_GREEN, "Unexpected bark color");
        helper.assertTrue(ModWoods.ANCIENT.autumnIndex() == 3, "Unexpected autumn index");
        helper.assertTrue(ModWoods.ANCIENT.ticksToGrow().get() == 8 * ICalendar.CALENDAR_TICKS_IN_DAY,
            "Ancient saplings must wait eight TFC days to grow");
        helper.assertTrue(ModWoods.ANCIENT.getBlock(Wood.BlockType.LOG).get() == TFAuraWoodBlocks.ANCIENT_LOG.get(),
            "RegistryWood does not resolve the ancient log");
        helper.succeed();
    }

    private static boolean resourceExists(String path) {
        return AncientWoodRegistrationGameTest.class.getClassLoader().getResource(path) != null;
    }
}
