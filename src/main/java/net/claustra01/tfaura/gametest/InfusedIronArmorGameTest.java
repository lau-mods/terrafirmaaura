package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.items.tools.ItemArmor;
import de.ellpeck.naturesaura.reg.ModArmorMaterial;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.dries007.tfc.common.component.forge.ForgingBonus;
import net.dries007.tfc.common.component.forge.ForgingBonusComponent;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.dries007.tfc.common.recipes.WeldingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InfusedIronArmorGameTest {
    private InfusedIronArmorGameTest() {
    }

    @GameTest(template = "empty3x3x3")
    public static void armorIsForgedWeldedAndKeepsAbility(GameTestHelper helper) {
        final Level level = helper.getLevel();
        final List<RecipeHolder<WeldingRecipe>> welding = level.getRecipeManager().getAllRecipesFor(TFCRecipeTypes.WELDING.get());

        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            if (!equipment.isArmor()) {
                continue;
            }
            final Item armorItem = BuiltInRegistries.ITEM.get(equipment.id());
            final ItemStack sheet = new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, equipment.weldingSheet()).get());

            assertAnvilRecipe(helper, level, equipment);
            assertWeldingRecipe(helper, welding, equipment, armorItem, sheet);
            assertArmor(helper, equipment, armorItem);
            helper.assertTrue(level.getRecipeManager().byKey(equipment.recipeId()).isEmpty(),
                "Direct crafting recipe is still loaded for " + equipment);
        }

        final ArmorStand stand = helper.spawn(EntityType.ARMOR_STAND, 1, 1, 1);
        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            if (equipment.isArmor()) {
                stand.setItemSlot(equipment.armorType().getSlot(), new ItemStack(BuiltInRegistries.ITEM.get(equipment.id())));
            }
        }
        helper.assertTrue(ItemArmor.isFullSetEquipped(stand, ModArmorMaterial.INFUSED),
            "The finished armor pieces no longer form a Nature's Aura armor set");
        helper.succeed();
    }

    private static void assertAnvilRecipe(GameTestHelper helper, Level level, InfusedIronEquipment equipment) {
        final InfusedIronPart part = equipment.part();
        final MetalForm inputForm = part == InfusedIronPart.UNFINISHED_BOOTS ? MetalForm.SHEET : MetalForm.DOUBLE_SHEET;
        final ItemStack input = new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, inputForm).get());
        final List<RecipeHolder<AnvilRecipe>> matching = AnvilRecipe.getAll(level, input, TFAuraMetal.INFUSED_IRON.anvilTier())
            .stream()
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

    private static void assertWeldingRecipe(GameTestHelper helper, List<RecipeHolder<WeldingRecipe>> welding,
                                            InfusedIronEquipment equipment, Item armorItem, ItemStack sheet) {
        final List<WeldingRecipe> matches = welding.stream()
            .map(RecipeHolder::value)
            .filter(recipe -> recipe.getResultItem(helper.getLevel().registryAccess()).getItem() == armorItem)
            .toList();
        helper.assertTrue(matches.size() == 1, "Expected one welding recipe for " + equipment + " but found " + matches.size());

        final WeldingRecipe recipe = matches.getFirst();
        final ItemStack part = new ItemStack(TFAuraItems.infusedIronPart(equipment.part()).get());
        helper.assertTrue(recipe.getFirstInput().test(part), "Welding does not accept the unfinished piece for " + equipment);
        helper.assertTrue(recipe.getSecondInput().test(sheet), "Welding does not accept the matching sheet for " + equipment);
        helper.assertTrue(!recipe.getSecondInput().test(new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON,
            equipment.weldingSheet() == MetalForm.SHEET ? MetalForm.DOUBLE_SHEET : MetalForm.SHEET).get())),
            "Welding accepts the wrong sheet form for " + equipment);
        helper.assertTrue(recipe.getTier() == TFAuraMetal.INFUSED_IRON.weldingTier(), "Unexpected welding tier for " + equipment);
        helper.assertTrue(recipe.isCorrectTier(TFAuraMetal.INFUSED_IRON.weldingTier()), "Welding rejects its own tier for " + equipment);
        helper.assertTrue(!recipe.isCorrectTier(TFAuraMetal.INFUSED_IRON.weldingTier() - 1),
            "Welding bypasses the anvil tier for " + equipment);

        final ForgingBonus mainBonus = mainBonusFor(equipment);
        final ForgingBonus sheetBonus = sheetBonusFor(equipment);
        final ItemStack main = new ItemStack(TFAuraItems.infusedIronPart(equipment.part()).get());
        final ItemStack secondary = sheet.copy();
        ForgingBonusComponent.set(main, mainBonus);
        ForgingBonusComponent.set(secondary, sheetBonus);

        final ItemStack result = recipe.assemble(new TestWeldingInventory(main, secondary));
        helper.assertTrue(result.getItem() == armorItem, "Welding did not produce " + equipment);
        helper.assertTrue(ForgingBonusComponent.get(result) == best(mainBonus, sheetBonus),
            "Welding did not keep the best forging bonus for " + equipment);
    }

    private static void assertArmor(GameTestHelper helper, InfusedIronEquipment equipment, Item armorItem) {
        helper.assertTrue(armorItem instanceof ItemArmor, "Finished armor is not a Nature's Aura armor item: " + equipment);
        final ArmorItem armor = (ArmorItem) armorItem;
        helper.assertTrue(armor.getType() == equipment.armorType(), "Unexpected armor type for " + equipment);
        helper.assertTrue(armor.getEquipmentSlot() == equipment.armorType().getSlot(), "Unexpected equipment slot for " + equipment);
        helper.assertTrue(armor.getMaterial().value() == ModArmorMaterial.INFUSED.material.value(),
            "Finished armor lost the Infused Iron armor material: " + equipment);
    }

    private static ForgingBonus mainBonusFor(InfusedIronEquipment equipment) {
        return switch (equipment) {
            case HELMET -> ForgingBonus.EXPERT;
            case CHESTPLATE -> ForgingBonus.WELL;
            case GREAVES -> ForgingBonus.NONE;
            case BOOTS -> ForgingBonus.PERFECT;
            default -> throw new IllegalArgumentException("Not armor: " + equipment);
        };
    }

    private static ForgingBonus sheetBonusFor(InfusedIronEquipment equipment) {
        return switch (equipment) {
            case HELMET -> ForgingBonus.WELL;
            case CHESTPLATE -> ForgingBonus.PERFECT;
            case GREAVES -> ForgingBonus.MODEST;
            case BOOTS -> ForgingBonus.NONE;
            default -> throw new IllegalArgumentException("Not armor: " + equipment);
        };
    }

    private static ForgingBonus best(ForgingBonus first, ForgingBonus second) {
        return first.ordinal() >= second.ordinal() ? first : second;
    }

    private static final class TestWeldingInventory implements WeldingRecipe.Inventory {
        private final ItemStack main;
        private final ItemStack secondary;

        private TestWeldingInventory(ItemStack main, ItemStack secondary) {
            this.main = main;
            this.secondary = secondary;
        }

        @Override
        public ItemStack getMain() {
            return main;
        }

        @Override
        public ItemStack getSecondary() {
            return secondary;
        }

        @Override
        public int getTier() {
            return TFAuraMetal.INFUSED_IRON.weldingTier();
        }

        @Override
        public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> main;
                case 1 -> secondary;
                default -> ItemStack.EMPTY;
            };
        }

        @Override
        public int size() {
            return 2;
        }
    }
}
