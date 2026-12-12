package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.util.MetalItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.Set;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MetalIndependenceGameTest {
    private MetalIndependenceGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void naturesAuraIngotsStayIndependent(GameTestHelper helper) {
        final Item skyIngot = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "sky_ingot"));
        final Item depthIngot = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "depth_ingot"));
        final Item infusedIron = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "infused_iron"));
        final Item taintedGold = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "tainted_gold"));

        assertIndependent(helper, TFAuraMetal.SKY, skyIngot);
        assertIndependent(helper, TFAuraMetal.DEPTH, depthIngot);
        assertIndependent(helper, TFAuraMetal.INFUSED_IRON, infusedIron);
        assertIndependent(helper, TFAuraMetal.TAINTED_GOLD, taintedGold);

        helper.assertTrue(MetalItem.getOrUnknown(new ItemStack(TFAuraItems.metal(TFAuraMetal.SKY, MetalForm.INGOT).get())).name().equals("sky"),
            "TerraFirmaAura sky ingot is not recognised as sky by TFC");
        helper.assertTrue(MetalItem.getOrUnknown(new ItemStack(TFAuraItems.metal(TFAuraMetal.DEPTH, MetalForm.INGOT).get())).name().equals("depth"),
            "TerraFirmaAura depth ingot is not recognised as depth by TFC");
        helper.assertTrue(MetalItem.getOrUnknown(new ItemStack(skyIngot)).name().equals(MetalItem.unknown().name()),
            "Nature's Aura sky ingot was treated as a TerraFirmaAura metal");
        helper.assertTrue(MetalItem.getOrUnknown(new ItemStack(depthIngot)).name().equals(MetalItem.unknown().name()),
            "Nature's Aura depth ingot was treated as a TerraFirmaAura metal");

        int tfauraRecipes = 0;
        final Set<ResourceLocation> basicRecipeIds = new HashSet<>();
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final String name = metal.getSerializedName();
            basicRecipeIds.add(TerraFirmaAura.id("anvil/metal/rod/" + name));
            basicRecipeIds.add(TerraFirmaAura.id("anvil/metal/sheet/" + name));
            basicRecipeIds.add(TerraFirmaAura.id("welding/metal/double_ingot/" + name));
            basicRecipeIds.add(TerraFirmaAura.id("welding/metal/double_sheet/" + name));
            for (MetalForm form : MetalForm.values()) {
                basicRecipeIds.add(TerraFirmaAura.id("heating/metal/" + form.path() + "/" + name));
            }
        }
        for (ResourceLocation id : basicRecipeIds) {
            final RecipeHolder<?> holder = helper.getLevel().getRecipeManager().byKey(id).orElse(null);
            helper.assertTrue(holder != null, "Missing basic processing recipe " + id);
            tfauraRecipes++;
            final ItemStack result = holder.value().getResultItem(helper.getLevel().registryAccess());
            if (!result.isEmpty()) {
                helper.assertTrue(BuiltInRegistries.ITEM.getKey(result.getItem()).getNamespace().equals(TerraFirmaAura.MOD_ID),
                    "TerraFirmaAura recipe " + holder.id() + " outputs a foreign item " + BuiltInRegistries.ITEM.getKey(result.getItem()));
            }
        }
        helper.assertTrue(tfauraRecipes == 36, "Expected exactly the 36 basic processing recipes, found " + tfauraRecipes);
        helper.succeed();
    }

    private static void assertIndependent(GameTestHelper helper, TFAuraMetal metal, Item naturesAuraIngot) {
        final Item tfauraIngot = TFAuraItems.metal(metal, MetalForm.INGOT).get();
        final TagKey<Item> commonIngot = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("c", "ingots/" + metal.getSerializedName()));
        final ItemStack tfauraStack = new ItemStack(tfauraIngot);
        helper.assertTrue(tfauraStack.is(commonIngot), "TerraFirmaAura " + metal + " ingot is missing from " + commonIngot.location());
        helper.assertTrue(!new ItemStack(naturesAuraIngot).is(commonIngot),
            "Nature's Aura " + metal + " ingot leaked into " + commonIngot.location());
        helper.assertTrue(tfauraIngot != naturesAuraIngot, "TerraFirmaAura and Nature's Aura share the " + metal + " ingot item");
    }
}
