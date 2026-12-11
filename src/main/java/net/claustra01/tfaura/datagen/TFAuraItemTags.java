package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class TFAuraItemTags extends ItemTagsProvider {
    public TFAuraItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                          CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookup, blockTags, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MetalForm form : MetalForm.values()) {
            for (TFAuraMetal metal : TFAuraMetal.VALUES) {
                tag(form.itemTag(metal)).add(TFAuraItems.metal(metal, form).get());
                tag(form.parentItemTag()).addTag(form.itemTag(metal));
            }
        }
    }
}
