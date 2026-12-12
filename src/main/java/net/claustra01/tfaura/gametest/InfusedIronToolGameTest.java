package net.claustra01.tfaura.gametest;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.forge.ForgingBonus;
import net.dries007.tfc.common.component.forge.ForgingBonusComponent;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InfusedIronToolGameTest {
    private InfusedIronToolGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void toolsAreForgedAndAssembledWithBonus(GameTestHelper helper) {
        final Level level = helper.getLevel();
        final ItemStack rod = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("tfc", "wood/twig/oak")));

        for (InfusedIronPart part : InfusedIronPart.values()) {
            if (!part.isTool()) {
                continue;
            }
            final ItemStack input = inputFor(part);
            final List<RecipeHolder<AnvilRecipe>> anvilRecipes = AnvilRecipe.getAll(level, input, TFAuraMetal.INFUSED_IRON.anvilTier());
            final List<RecipeHolder<AnvilRecipe>> matching = anvilRecipes.stream()
                .filter(holder -> holder.value().getResultItem(level.registryAccess()).getItem() == TFAuraItems.infusedIronPart(part).get())
                .toList();
            helper.assertTrue(matching.size() == 1, "Expected one anvil recipe for " + part + " but found " + matching.size());

            final AnvilRecipe recipe = matching.getFirst().value();
            helper.assertTrue(recipe.getRules().equals(part.forgeRules()), "Unexpected forging rules for " + part);
            helper.assertTrue(recipe.getMinTier() == TFAuraMetal.INFUSED_IRON.anvilTier(), "Unexpected anvil tier for " + part);
            helper.assertTrue(recipe.shouldApplyForgingBonus(), "Anvil recipe does not apply a forging bonus for " + part);
            helper.assertTrue(!recipe.isCorrectTier(TFAuraMetal.INFUSED_IRON.anvilTier() - 1),
                "Anvil recipe was available on a too low tier for " + part);
        }

        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            if (equipment.isArmor()) {
                continue;
            }
            final ForgingBonus bonus = bonusFor(equipment);
            final ItemStack head = new ItemStack(TFAuraItems.infusedIronPart(equipment.part()).get());
            ForgingBonusComponent.set(head, bonus);

            final CraftingInput input = CraftingInput.of(1, 2, List.of(head, rod));
            final Optional<RecipeHolder<CraftingRecipe>> match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
            helper.assertTrue(match.isPresent(), "Missing assembly recipe for " + equipment);
            final RecipeHolder<CraftingRecipe> holder = match.get();
            helper.assertTrue(holder.id().equals(equipment.recipeId()), "Unexpected assembly recipe " + holder.id() + " for " + equipment);

            final ItemStack output = holder.value().assemble(input, level.registryAccess());
            final Item tool = BuiltInRegistries.ITEM.get(equipment.id());
            helper.assertTrue(output.getItem() == tool, "Assembly did not produce " + equipment);
            helper.assertTrue(ForgingBonusComponent.get(output) == bonus, "Assembly lost the forging bonus for " + equipment);

            assertDirectRecipeIsGone(helper, level, equipment, tool);
        }
        helper.succeed();
    }

    private static ItemStack inputFor(InfusedIronPart part) {
        final MetalForm form = switch (part) {
            case SWORD_BLADE -> MetalForm.DOUBLE_INGOT;
            case UNFINISHED_HELMET, UNFINISHED_CHESTPLATE, UNFINISHED_GREAVES -> MetalForm.DOUBLE_SHEET;
            case UNFINISHED_BOOTS -> MetalForm.SHEET;
            default -> MetalForm.INGOT;
        };
        return new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, form).get());
    }

    private static ForgingBonus bonusFor(InfusedIronEquipment equipment) {
        return switch (equipment) {
            case PICKAXE -> ForgingBonus.NONE;
            case AXE -> ForgingBonus.MODEST;
            case SHOVEL -> ForgingBonus.WELL;
            case HOE -> ForgingBonus.EXPERT;
            case SWORD -> ForgingBonus.PERFECT;
            default -> throw new IllegalArgumentException("Not a tool: " + equipment);
        };
    }

    private static void assertDirectRecipeIsGone(GameTestHelper helper, Level level, InfusedIronEquipment equipment, Item tool) {
        final ItemStack ingot = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "infused_iron")));
        final ItemStack stick = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", "ancient_stick")));
        final CraftingInput direct = switch (equipment) {
            case PICKAXE -> grid("AAA", " S ", " S ", ingot, stick);
            case AXE -> grid("AA", "AS", " S", ingot, stick);
            case SHOVEL -> grid("A", "S", "S", ingot, stick);
            case HOE -> grid("AA", " S", " S", ingot, stick);
            case SWORD -> grid("A", "A", "S", ingot, stick);
            default -> throw new IllegalArgumentException("Not a tool: " + equipment);
        };
        level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, direct, level)
            .ifPresent(holder -> helper.assertTrue(
                holder.value().getResultItem(level.registryAccess()).getItem() != tool,
                "Direct crafting still produces " + equipment + " via " + holder.id()
            ));
    }

    private static CraftingInput grid(String row0, String row1, String row2, ItemStack ingot, ItemStack stick) {
        final ItemStack[] items = new ItemStack[9];
        final String[] rows = {row0, row1, row2};
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                final char key = column < rows[row].length() ? rows[row].charAt(column) : ' ';
                items[row * 3 + column] = switch (key) {
                    case 'A' -> ingot;
                    case 'S' -> stick;
                    default -> ItemStack.EMPTY;
                };
            }
        }
        return CraftingInput.of(3, 3, List.of(items));
    }
}
