package net.claustra01.tfaura.wood;

import net.dries007.tfc.common.TFCTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class WoodTags {
    public static final TagKey<Block> ANCIENT_LOGS =
        BlockTags.create(ResourceLocation.fromNamespaceAndPath("tfc", "ancient_logs"));
    public static final TagKey<Item> ANCIENT_LOGS_ITEM =
        ItemTags.create(ResourceLocation.fromNamespaceAndPath("tfc", "ancient_logs"));
    public static final TagKey<Block> LOGS_THAT_LOG = TFCTags.Blocks.LOGS_THAT_LOG;
    public static final TagKey<Item> LOGS_THAT_LOG_ITEM =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tfc", "logs_that_log"));
    public static final TagKey<Item> LUMBER = TFCTags.Items.LUMBER;

    private WoodTags() {
    }
}
