package net.claustra01.tfaura.ritual;

import net.claustra01.tfaura.TerraFirmaAura;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class TreeRitualTags {
    public static final TagKey<Item> SAPLINGS = ItemTags.create(TerraFirmaAura.id("tree_ritual_saplings"));

    private TreeRitualTags() {
    }
}
