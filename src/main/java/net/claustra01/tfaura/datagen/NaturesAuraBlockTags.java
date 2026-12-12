package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.altar.AltarTags;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class NaturesAuraBlockTags extends BlockTagsProvider {
    public NaturesAuraBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookup, "naturesaura", existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(AltarTags.ALTAR_WOOD)
            .add(TFAuraWoodBlocks.ANCIENT_PLANKS.get())
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arborfirmacraft", "planks"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("arbor_firmacraft", "planks"))
            .addOptionalTag(ResourceLocation.fromNamespaceAndPath("afc", "planks"));
        for (Rock rock : Rock.VALUES) {
            tag(AltarTags.ALTAR_FANCY_BRICK).add(rock.getBlock(Rock.BlockType.CHISELED).get());
        }
    }
}
