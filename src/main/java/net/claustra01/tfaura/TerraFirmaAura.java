package net.claustra01.tfaura;

import net.claustra01.tfaura.compat.aura.AuraDeviceCompat;
import net.claustra01.tfaura.registry.ModWoods;
import net.claustra01.tfaura.registry.TFAuraAuraEffects;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.registry.TFAuraCreativeTab;
import net.claustra01.tfaura.registry.TFAuraFeatures;
import net.claustra01.tfaura.registry.TFAuraFluids;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;

@Mod(TerraFirmaAura.MOD_ID)
public final class TerraFirmaAura {
    public static final String MOD_ID = "tfaura";

    public TerraFirmaAura(IEventBus modEventBus) {
        TFAuraWoodBlocks.BLOCKS.register(modEventBus);
        TFAuraWoodBlocks.ITEMS.register(modEventBus);
        TFAuraItems.ITEMS.register(modEventBus);
        TFAuraBlocks.BLOCKS.register(modEventBus);
        TFAuraBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        TFAuraFeatures.FEATURES.register(modEventBus);
        TFAuraFluids.FLUID_TYPES.register(modEventBus);
        TFAuraFluids.FLUIDS.register(modEventBus);
        TFAuraFluids.BLOCKS.register(modEventBus);
        TFAuraCreativeTab.TABS.register(modEventBus);

        modEventBus.addListener(TerraFirmaAura::commonSetup);
        installGameTestReporter();
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (ModWoods wood : ModWoods.VALUES) {
                BlockSetType.register(wood.getBlockSet());
                WoodType.register(wood.getVanillaWoodType());
            }

            final FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
            pot.addPlant(TFAuraWoodBlocks.ANCIENT_SAPLING.getId(), TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING);

            AuraDeviceCompat.register();
            TFAuraAuraEffects.register();
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void installGameTestReporter() {
        final String reportPath = System.getProperty("tfaura.gametest.report");
        if (reportPath == null) {
            return;
        }
        final File report = new File(reportPath);
        final File parent = report.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        try {
            GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(report));
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("Failed to create the game test report at " + reportPath, e);
        }
    }
}
