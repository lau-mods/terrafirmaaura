package net.claustra01.tfaura.altar;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class AltarTags {
    public static final TagKey<Block> ALTAR_WOOD =
        TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("naturesaura", "altar_wood"));
    public static final TagKey<Block> ALTAR_STONE =
        TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("naturesaura", "altar_stone"));
    public static final TagKey<Block> ALTAR_FANCY_BRICK =
        TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("naturesaura", "altar_fancy_brick"));

    private AltarTags() {
    }
}
