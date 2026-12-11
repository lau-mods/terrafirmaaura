package net.claustra01.tfaura.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashSet;
import java.util.Set;

/** Devices whose Nature's Aura acquisition recipes are disabled by TFAura. */
public final class DisabledContent {
    private static final Set<Item> ITEMS = build();

    private DisabledContent() {
    }

    public static Set<Item> items() {
        return ITEMS;
    }

    public static boolean isDisabled(ItemStack stack) {
        return ITEMS.contains(stack.getItem());
    }

    private static Set<Item> build() {
        final Set<Item> items = new LinkedHashSet<>();
        for (String path : new String[]{
            "oak_generator", "animal_generator", "animal_spawner", "furnace_heater",
            "blast_furnace_booster", "snow_creator", "weather_changer"
        }) {
            items.add(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("naturesaura", path)));
        }
        return Set.copyOf(items);
    }
}
