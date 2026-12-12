package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TFAuraCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TerraFirmaAura.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.tfaura"))
        .withTabsBefore(CreativeModeTabs.NATURAL_BLOCKS)
        .icon(() -> new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get()))
        .displayItems((parameters, output) -> {
            TFAuraWoodBlocks.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
            TFAuraItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
        })
        .build());

    private TFAuraCreativeTab() {
    }
}
