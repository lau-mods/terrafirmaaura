package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.ritual.TreeRitualTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import de.ellpeck.naturesaura.recipes.TreeRitualRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TreeRitualGameTest {
    private static final List<String> DISABLED_ANCIENT_WOOD_RECIPES = List.of(
        "ancient_bark", "ancient_planks", "ancient_planks_from_bark", "ancient_slab", "ancient_stairs", "ancient_stick"
    );

    private TreeRitualGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void treeRitualAcceptsEligibleSaplingsOnly(GameTestHelper helper) {
        final ItemStack ancientSapling = new ItemStack(TFAuraWoodBlocks.ANCIENT_SAPLING.get());
        final ItemStack oakSapling = new ItemStack(
            BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "wood/sapling/oak")));
        helper.assertTrue(ancientSapling.is(TreeRitualTags.SAPLINGS), "Ancient sapling is missing from the ritual tag");
        helper.assertTrue(oakSapling.is(TreeRitualTags.SAPLINGS), "TFC saplings are missing from the ritual tag");

        for (String excluded : List.of("minecraft:dark_oak_sapling", "minecraft:jungle_sapling",
            "tfc:plant/plum_sapling", "tfc:plant/banana_sapling")) {
            final ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(excluded)));
            helper.assertTrue(!stack.is(TreeRitualTags.SAPLINGS), "Excluded sapling is eligible for the ritual: " + excluded);
        }

        final RecipeHolder<?> holder = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "tree_ritual/eye")).orElse(null);
        helper.assertTrue(holder != null, "Missing Nature's Aura tree ritual recipe");
        helper.assertTrue(holder.value() instanceof TreeRitualRecipe, "Tree ritual has an unexpected recipe type");
        final TreeRitualRecipe ritual = (TreeRitualRecipe) holder.value();
        helper.assertTrue(ritual.saplingType.test(ancientSapling), "Tree ritual rejects the ancient sapling");
        helper.assertTrue(ritual.saplingType.test(oakSapling), "Tree ritual rejects regular TFC saplings");
        helper.assertTrue(!ritual.saplingType.test(new ItemStack(Items.DARK_OAK_SAPLING)),
            "Tree ritual accepts a 2x2 sapling");

        final RecipeHolder<?> ancientRecipe = helper.getLevel().getRecipeManager()
            .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", "tree_ritual/ancient_sapling")).orElse(null);
        helper.assertTrue(ancientRecipe != null, "Missing ancient sapling tree ritual");
        final ItemStack result = ancientRecipe.value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(result.getItem() == TFAuraWoodBlocks.ANCIENT_SAPLING.get().asItem(),
            "Ancient sapling ritual does not output the TerraFirmaAura sapling");
        helper.assertTrue(result.getCount() == 2, "Ancient sapling ritual must output exactly two saplings");

        for (String name : DISABLED_ANCIENT_WOOD_RECIPES) {
            helper.assertTrue(helper.getLevel().getRecipeManager()
                    .byKey(ResourceLocation.fromNamespaceAndPath("naturesaura", name)).isEmpty(),
                "Disabled Nature's Aura ancient wood recipe is still loaded: " + name);
        }
        helper.succeed();
    }
}
