package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class TFAuraBlockStates extends BlockStateProvider {
    private static final ResourceLocation LOG_SIDE = TerraFirmaAura.id("block/wood/log/ancient");
    private static final ResourceLocation LOG_TOP = TerraFirmaAura.id("block/wood/log_top/ancient");
    private static final ResourceLocation BARK = TerraFirmaAura.id("block/wood/bark/ancient");
    private static final ResourceLocation BARK_TOP = TerraFirmaAura.id("block/wood/bark_top/ancient");
    private static final ResourceLocation PLANKS = TerraFirmaAura.id("block/wood/planks/ancient");
    private static final ResourceLocation LEAVES = TerraFirmaAura.id("block/wood/leaves/ancient");
    private static final ResourceLocation GOLDEN_LEAVES = TerraFirmaAura.id("block/wood/leaves/golden");
    private static final ResourceLocation DECAYED_LEAVES = TerraFirmaAura.id("block/wood/leaves/decayed");
    private static final ResourceLocation SAPLING = TerraFirmaAura.id("block/wood/sapling/ancient");
    private static final ResourceLocation STRIPPED_SIDE = TerraFirmaAura.id("block/wood/stripped_log/ancient");
    private static final ResourceLocation STRIPPED_TOP = TerraFirmaAura.id("block/wood/stripped_log_top/ancient");

    public TFAuraBlockStates(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, TerraFirmaAura.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        axisBlock((RotatedPillarBlock) TFAuraWoodBlocks.ANCIENT_LOG.get(), LOG_SIDE, LOG_TOP);
        axisBlock((RotatedPillarBlock) TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(), STRIPPED_SIDE, STRIPPED_TOP);
        axisBlock((RotatedPillarBlock) TFAuraWoodBlocks.ANCIENT_WOOD.get(), BARK, BARK_TOP);
        axisBlock((RotatedPillarBlock) TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get(), STRIPPED_SIDE, STRIPPED_TOP);

        final ModelFile planksModel = models().cubeAll("wood/planks/ancient", PLANKS);
        simpleBlock(TFAuraWoodBlocks.ANCIENT_PLANKS.get(), planksModel);
        stairsBlock((StairBlock) TFAuraWoodBlocks.ANCIENT_STAIRS.get(), PLANKS);
        final ModelFile slabBottom = models().slab("wood/slab/ancient", PLANKS, PLANKS, PLANKS);
        final ModelFile slabTop = models().slabTop("wood/slab/ancient_top", PLANKS, PLANKS, PLANKS);
        slabBlock((SlabBlock) TFAuraWoodBlocks.ANCIENT_SLAB.get(), slabBottom, slabTop, planksModel);
        fenceBlock((FenceBlock) TFAuraWoodBlocks.ANCIENT_FENCE.get(), PLANKS);
        models().withExistingParent("wood/fence/ancient_inventory", "minecraft:block/fence_inventory")
            .texture("texture", PLANKS);
        fenceBlock((FenceBlock) TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get(), LOG_SIDE);
        models().withExistingParent("wood/log_fence/ancient_inventory", "minecraft:block/fence_inventory")
            .texture("texture", LOG_SIDE);
        fenceGateBlock((FenceGateBlock) TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get(), PLANKS);

        final ModelFile leaves = models()
            .withExistingParent("wood/leaves/ancient", "minecraft:block/leaves")
            .texture("all", LEAVES)
            .renderType("cutout_mipped");
        simpleBlock(TFAuraWoodBlocks.ANCIENT_LEAVES.get(), leaves);

        final ModelFile goldenLeaves = models()
            .withExistingParent("wood/leaves/golden", "minecraft:block/leaves")
            .texture("all", GOLDEN_LEAVES)
            .renderType("cutout_mipped");
        for (int stage = 0; stage <= GoldenLeavesBlock.HIGHEST_STAGE; stage++) {
            getVariantBuilder(TFAuraWoodBlocks.GOLDEN_LEAVES.get())
                .partialState()
                .with(GoldenLeavesBlock.STAGE, stage)
                .modelForState()
                .modelFile(goldenLeaves)
                .addModel();
        }
        final ModelFile decayedLeaves = models()
            .withExistingParent("wood/leaves/decayed", "minecraft:block/leaves")
            .texture("all", DECAYED_LEAVES)
            .renderType("cutout_mipped");
        simpleBlock(TFAuraWoodBlocks.DECAYED_LEAVES.get(), decayedLeaves);
        final ModelFile sapling = models()
            .withExistingParent("wood/sapling/ancient", "minecraft:block/cross")
            .texture("cross", SAPLING)
            .renderType("cutout");
        simpleBlock(TFAuraWoodBlocks.ANCIENT_SAPLING.get(), sapling);
        final ModelFile potted = models()
            .withExistingParent("wood/potted_sapling/ancient", "minecraft:block/flower_pot_cross")
            .texture("plant", SAPLING)
            .renderType("cutout");
        simpleBlock(TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get(), potted);

        for (AuraPlant plant : AuraPlant.VALUES) {
            simpleBlock(TFAuraBlocks.plant(plant).get(),
                models().getBuilder("block/" + plant.path())
                    .parent(new ModelFile.UncheckedModelFile("minecraft:block/cross"))
                    .texture("cross", modLoc("block/" + plant.path()))
                    .renderType("cutout"));
        }
    }
}
