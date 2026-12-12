package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class TFAuraTags {
    private TFAuraTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> ABSORBER_FLOWERS = TagKey.create(Registries.BLOCK,
            TerraFirmaAura.id("absorber_flowers"));
        public static final TagKey<Block> AURA_NATURE_EFFECTS = TagKey.create(Registries.BLOCK,
            TerraFirmaAura.id("aura_nature_effects"));

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> TFC_STONE_BRICKS = TagKey.create(Registries.ITEM,
            TerraFirmaAura.id("tfc_stone_bricks"));

        private Items() {
        }
    }
}