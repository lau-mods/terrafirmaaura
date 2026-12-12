package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.claustra01.tfaura.wood.WoodTags;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.component.forge.ForgeRule;
import net.dries007.tfc.common.recipes.AdvancedShapedRecipe;
import net.dries007.tfc.common.recipes.AdvancedShapelessRecipe;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.HeatingRecipe;
import net.dries007.tfc.common.recipes.WeldingRecipe;
import net.dries007.tfc.common.recipes.outputs.CopyForgingBonusModifier;
import net.dries007.tfc.common.recipes.outputs.DamageCraftingRemainderModifier;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.neoforged.neoforge.common.conditions.FalseCondition;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class TFAuraRecipes extends RecipeProvider {
    private static final List<ForgeRule> FORGE_RULES = List.of(ForgeRule.HIT_LAST, ForgeRule.HIT_SECOND_LAST, ForgeRule.HIT_THIRD_LAST);
    private static final TagKey<Item> WOODEN_RODS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("c", "rods/wooden"));

    public TFAuraRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final String name = metal.getSerializedName();
            final Ingredient ingot = Ingredient.of(MetalForm.INGOT.itemTag(metal));
            final Ingredient doubleIngot = Ingredient.of(MetalForm.DOUBLE_INGOT.itemTag(metal));
            final Ingredient sheet = Ingredient.of(MetalForm.SHEET.itemTag(metal));

            output.accept(TerraFirmaAura.id("anvil/metal/rod/" + name), new AnvilRecipe(
                ingot,
                metal.anvilTier(),
                FORGE_RULES,
                false,
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.ROD).get(), 2)
            ), null);
            output.accept(TerraFirmaAura.id("anvil/metal/sheet/" + name), new AnvilRecipe(
                doubleIngot,
                metal.anvilTier(),
                FORGE_RULES,
                false,
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.SHEET).get())
            ), null);
            output.accept(TerraFirmaAura.id("welding/metal/double_ingot/" + name), new WeldingRecipe(
                ingot,
                ingot,
                metal.weldingTier(),
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.DOUBLE_INGOT).get()),
                WeldingRecipe.Behavior.IGNORE
            ), null);
            output.accept(TerraFirmaAura.id("welding/metal/double_sheet/" + name), new WeldingRecipe(
                sheet,
                sheet,
                metal.weldingTier(),
                ItemStackProvider.of(TFAuraItems.metal(metal, MetalForm.DOUBLE_SHEET).get()),
                WeldingRecipe.Behavior.IGNORE
            ), null);

            for (MetalForm form : MetalForm.values()) {
                output.accept(TerraFirmaAura.id("heating/metal/" + form.path() + "/" + name), new HeatingRecipe(
                    Ingredient.of(form.itemTag(metal)),
                    ItemStackProvider.empty(),
                    new FluidStack(TFAuraFluids.METAL_FLUIDS.get(metal).getSource(), form.fluidAmount()),
                    metal.meltingTemperature(),
                    false
                ), null);
            }
        }

        woodRecipes(output);

        for (InfusedIronPart part : InfusedIronPart.values()) {
            final ItemStack result = new ItemStack(TFAuraItems.infusedIronPart(part).get());
            final Ingredient input = switch (part) {
                case UNFINISHED_HELMET, UNFINISHED_CHESTPLATE, UNFINISHED_GREAVES ->
                    Ingredient.of(MetalForm.DOUBLE_SHEET.itemTag(TFAuraMetal.INFUSED_IRON));
                case UNFINISHED_BOOTS -> Ingredient.of(MetalForm.SHEET.itemTag(TFAuraMetal.INFUSED_IRON));
                case SWORD_BLADE -> Ingredient.of(MetalForm.DOUBLE_INGOT.itemTag(TFAuraMetal.INFUSED_IRON));
                default -> Ingredient.of(MetalForm.INGOT.itemTag(TFAuraMetal.INFUSED_IRON));
            };
            output.accept(TerraFirmaAura.id("anvil/metal/" + part.path() + "/infused_iron"), new AnvilRecipe(
                input,
                TFAuraMetal.INFUSED_IRON.anvilTier(),
                part.forgeRules(),
                true,
                ItemStackProvider.of(result)
            ), null);
            output.accept(TerraFirmaAura.id("heating/metal/" + part.path() + "/infused_iron"), new HeatingRecipe(
                Ingredient.of(result.getItem()),
                ItemStackProvider.empty(),
                new FluidStack(TFAuraFluids.METAL_FLUIDS.get(TFAuraMetal.INFUSED_IRON).getSource(), part.fluidAmount()),
                TFAuraMetal.INFUSED_IRON.meltingTemperature(),
                false
            ), null);
        }

        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            final Item item = BuiltInRegistries.ITEM.get(equipment.id());

            output.accept(TerraFirmaAura.id("heating/equipment/" + equipment.recipePath()), new HeatingRecipe(
                Ingredient.of(item),
                ItemStackProvider.empty(),
                new FluidStack(TFAuraFluids.METAL_FLUIDS.get(TFAuraMetal.INFUSED_IRON).getSource(), equipment.fluidAmount()),
                TFAuraMetal.INFUSED_IRON.meltingTemperature(),
                true
            ), null);

            if (equipment.isArmor()) {
                final String weldingPath = equipment.part().path().substring("unfinished_".length());
                output.accept(TerraFirmaAura.id("welding/metal/" + weldingPath + "/infused_iron"),
                    new WeldingRecipe(
                        Ingredient.of(TFAuraItems.infusedIronPart(equipment.part()).get()),
                        Ingredient.of(equipment.weldingSheet().itemTag(TFAuraMetal.INFUSED_IRON)),
                        TFAuraMetal.INFUSED_IRON.weldingTier(),
                        ItemStackProvider.of(item),
                        WeldingRecipe.Behavior.COPY_BEST
                    ), null);
                disableDirectArmorRecipe(output, equipment);
            } else {
                output.accept(equipment.recipeId(), new AdvancedShapedRecipe(
                    ShapedRecipePattern.of(Map.of(
                        'X', Ingredient.of(TFAuraItems.infusedIronPart(equipment.part()).get()),
                        'S', Ingredient.of(WOODEN_RODS)
                    ), "X", "S"),
                    true,
                    ItemStackProvider.of(new ItemStack(item), CopyForgingBonusModifier.INSTANCE),
                    Optional.empty(),
                    0,
                    0
                ), null);
            }
        }
    }

    private static void woodRecipes(RecipeOutput output) {
        final Ingredient saw = Ingredient.of(TFCTags.Items.TOOLS_SAW);
        final Ingredient ancientLogs = Ingredient.of(WoodTags.ANCIENT_LOGS_ITEM);
        final Ingredient planks = Ingredient.of(TFAuraWoodBlocks.ANCIENT_PLANKS.get());
        final Ingredient lumber = Ingredient.of(TFAuraWoodBlocks.ANCIENT_LUMBER.get());
        final ItemStackProvider damagedSaw = ItemStackProvider.of(DamageCraftingRemainderModifier.INSTANCE);

        sawing(output, "crafting/wood/lumber/ancient_from_logs", saw, ancientLogs, TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 8, damagedSaw);
        sawing(output, "crafting/wood/lumber/ancient_from_planks", saw, planks, TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 4, damagedSaw);
        sawing(output, "crafting/wood/lumber/ancient_from_slabs", saw, Ingredient.of(TFAuraWoodBlocks.ANCIENT_SLAB.get()),
            TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 2, damagedSaw);
        sawing(output, "crafting/wood/lumber/ancient_from_stairs", saw, Ingredient.of(TFAuraWoodBlocks.ANCIENT_STAIRS.get()),
            TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 3, damagedSaw);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_WOOD.get(), 3)
            .define('X', TFAuraWoodBlocks.ANCIENT_LOG.get())
            .pattern("XX")
            .pattern("XX")
            .unlockedBy("has_log", has(TFAuraWoodBlocks.ANCIENT_LOG.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/wood/ancient"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_PLANKS.get(), 1)
            .define('X', lumber)
            .pattern("XX")
            .pattern("XX")
            .unlockedBy("has_lumber", has(TFAuraWoodBlocks.ANCIENT_LUMBER.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/planks/ancient"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_STAIRS.get(), 8)
            .define('#', planks)
            .pattern("#  ")
            .pattern("## ")
            .pattern("###")
            .unlockedBy("has_planks", has(TFAuraWoodBlocks.ANCIENT_PLANKS.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/planks/ancient_stairs"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_SLAB.get(), 6)
            .define('#', planks)
            .pattern("###")
            .unlockedBy("has_planks", has(TFAuraWoodBlocks.ANCIENT_PLANKS.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/planks/ancient_slab"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_FENCE.get(), 8)
            .define('L', lumber)
            .define('P', planks)
            .pattern("PLP")
            .pattern("PLP")
            .unlockedBy("has_lumber", has(TFAuraWoodBlocks.ANCIENT_LUMBER.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/fence/ancient"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get(), 8)
            .define('L', lumber)
            .define('P', ancientLogs)
            .pattern("PLP")
            .pattern("PLP")
            .unlockedBy("has_logs", has(WoodTags.ANCIENT_LOGS_ITEM))
            .save(output, TerraFirmaAura.id("crafting/wood/log_fence/ancient"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get(), 2)
            .define('L', lumber)
            .define('P', planks)
            .pattern("LPL")
            .pattern("LPL")
            .unlockedBy("has_lumber", has(TFAuraWoodBlocks.ANCIENT_LUMBER.get()))
            .save(output, TerraFirmaAura.id("crafting/wood/fence_gate/ancient"));
    }

    private static void sawing(RecipeOutput output, String path, Ingredient saw, Ingredient input,
                               net.minecraft.world.level.ItemLike result, int count, ItemStackProvider remainder) {
        output.accept(TerraFirmaAura.id(path), new AdvancedShapelessRecipe(
            NonNullList.of(Ingredient.EMPTY, saw, input),
            ItemStackProvider.of(result, count),
            Optional.of(remainder),
            Optional.of(saw)
        ), null);
    }

    private static void disableDirectArmorRecipe(RecipeOutput output, InfusedIronEquipment equipment) {
        final ItemStack result = new ItemStack(BuiltInRegistries.ITEM.get(equipment.id()));
        output.withConditions(FalseCondition.INSTANCE).accept(equipment.recipeId(), new ShapedRecipe(
            "",
            CraftingBookCategory.EQUIPMENT,
            ShapedRecipePattern.of(Map.of('X', Ingredient.of(Items.BARRIER)), "X"),
            result
        ), null);
    }
}
