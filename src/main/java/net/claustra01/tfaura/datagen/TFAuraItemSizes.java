package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.component.size.ItemSizeDefinition;
import net.dries007.tfc.common.component.size.Size;
import net.dries007.tfc.common.component.size.Weight;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.JsonCodecProvider;

import java.util.concurrent.CompletableFuture;

public class TFAuraItemSizes extends JsonCodecProvider<ItemSizeDefinition> {
    public TFAuraItemSizes(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper existingFileHelper) {
        super(output, PackOutput.Target.DATA_PACK, "tfc/item_size", PackType.SERVER_DATA, ItemSizeDefinition.CODEC,
            lookup, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void gather() {
        size("tiny_very_light", Size.TINY, Weight.VERY_LIGHT,
            TFAuraBlocks.plant(AuraPlant.AURA_BLOOM).get(),
            TFAuraBlocks.plant(AuraPlant.AURA_CACTUS).get(),
            TFAuraBlocks.plant(AuraPlant.AURA_MUSHROOM).get(),
            TFAuraBlocks.plant(AuraPlant.CRIMSON_AURA_MUSHROOM).get(),
            TFAuraBlocks.plant(AuraPlant.WARPED_AURA_MUSHROOM).get(),
            na("aura_bloom"),
            na("aura_cactus"),
            na("aura_mushroom"),
            na("crimson_aura_mushroom"),
            na("warped_aura_mushroom"),
            na("end_flower"),
            na("nether_grass"),
            na("nether_wart_mushroom"),
            na("gold_leaf"),
            na("gold_powder"),
            na("effect_powder"),
            na("calling_spirit"),
            na("crimson_meal"));
        size("small_very_light", Size.SMALL, Weight.VERY_LIGHT, na("gold_fiber"));
        size("normal_light", Size.NORMAL, Weight.LIGHT, TFAuraWoodBlocks.ANCIENT_LUMBER.get());
        size("very_large_very_heavy", Size.VERY_LARGE, Weight.VERY_HEAVY,
            na("infused_iron_axe"),
            na("infused_iron_sword"));
        size("large_medium", Size.LARGE, Weight.MEDIUM, na("tainted_gold"));
        size("large_heavy", Size.LARGE, Weight.HEAVY,
            na("animal_container"),
            na("aura_detector"),
            na("aura_timer"),
            na("crushing_catalyst"),
            na("flower_generator"),
            na("grated_chute"),
            na("hopper_upgrade"),
            na("item_distributor"),
            na("moss_generator"),
            na("pickup_stopper"),
            na("placer"),
            na("powder_placer"),
            na("projectile_generator"),
            na("slime_split_generator"));
        size("large_very_heavy", Size.LARGE, Weight.VERY_HEAVY,
            na("animal_generator"),
            na("animal_spawner"),
            na("blast_furnace_booster"),
            na("chunk_loader"),
            na("furnace_heater"),
            na("oak_generator"),
            na("snow_creator"),
            na("weather_changer"));
        size("large_light", Size.LARGE, Weight.LIGHT,
            na("nature_altar"),
            na("wood_stand"),
            na("ender_crate"));
        size("normal_heavy", Size.NORMAL, Weight.HEAVY, na("aura_cache"));
        size("normal_medium", Size.NORMAL, Weight.MEDIUM,
            na("aura_bottle"),
            na("bottle_two_the_rebottling"),
            na("vacuum_bottle"),
            na("end_city_finder"),
            na("fortress_finder"),
            na("outpost_finder"));
        size("small_light", Size.SMALL, Weight.LIGHT,
            na("ender_access"),
            na("eye"),
            na("farming_stencil"),
            na("multiblock_maker"),
            na("range_visualizer"));
    }

    private void size(String name, Size size, Weight weight, ItemLike... items) {
        final Ingredient ingredient = Ingredient.of(items);
        unconditional(TerraFirmaAura.id(name), new ItemSizeDefinition(ingredient, size, weight));
    }

    private static Item na(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.fromNamespaceAndPath("naturesaura", path))
            .orElseThrow(() -> new IllegalStateException("Missing Nature's Aura item: " + path));
    }
}
