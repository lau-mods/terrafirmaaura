package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = TerraFirmaAura.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TFAuraDataGen {
    private TFAuraDataGen() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        final DataGenerator generator = event.getGenerator();
        final PackOutput output = generator.getPackOutput();
        final CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
        final ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        final TFAuraBlockTags blockTags = new TFAuraBlockTags(output, lookup, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new NaturesAuraBlockTags(output, lookup, existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraRecipes(output, lookup));
        generator.addProvider(event.includeServer(), new TFAuraNaturesAuraRecipes(output));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
            List.of(
                new LootTableProvider.SubProviderEntry(TFAuraLootTables::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(TFAuraBlockLoot::new, LootContextParamSets.BLOCK)
            ), lookup));
        generator.addProvider(event.includeServer(), new TFAuraItemTags(output, lookup, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraFluidTags(output, lookup, existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraItemHeat(output, lookup, existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraItemSizes(output, lookup, existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraFluidHeat(output, lookup, existingFileHelper));
        generator.addProvider(event.includeServer(), new TFAuraWorldgenTags(output, lookup, existingFileHelper));
        generator.addProvider(event.includeClient(), new TFAuraBlockStates(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new TFAuraItemModels(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new TFAuraLang(output, "en_us"));
        generator.addProvider(event.includeClient(), new TFAuraLang(output, "ja_jp"));
        generator.addProvider(event.includeClient(), new TFAuraFluidAssets(output));
    }
}
