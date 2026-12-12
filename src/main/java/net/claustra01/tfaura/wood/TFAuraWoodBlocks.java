package net.claustra01.tfaura.wood;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.leaves.DecayedLeavesBlock;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.registry.ModWoods;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class TFAuraWoodBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TerraFirmaAura.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TerraFirmaAura.MOD_ID);

    public static final DeferredBlock<Block> STRIPPED_ANCIENT_LOG = registerWood("wood/stripped_log/ancient", Wood.BlockType.STRIPPED_LOG,
        Wood.BlockType.STRIPPED_LOG.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> STRIPPED_ANCIENT_WOOD = registerWood("wood/stripped_wood/ancient", Wood.BlockType.STRIPPED_WOOD,
        Wood.BlockType.STRIPPED_WOOD.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_LOG = registerWood("wood/log/ancient", Wood.BlockType.LOG,
        Wood.BlockType.LOG.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_WOOD = registerWood("wood/wood/ancient", Wood.BlockType.WOOD,
        Wood.BlockType.WOOD.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_PLANKS = registerWood("wood/planks/ancient", Wood.BlockType.PLANKS,
        Wood.BlockType.PLANKS.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_STAIRS = registerWood("wood/stairs/ancient", Wood.BlockType.STAIRS,
        Wood.BlockType.STAIRS.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_SLAB = registerWood("wood/slab/ancient", Wood.BlockType.SLAB,
        Wood.BlockType.SLAB.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_FENCE = registerWood("wood/fence/ancient", Wood.BlockType.FENCE,
        Wood.BlockType.FENCE.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_LOG_FENCE = registerWood("wood/log_fence/ancient", Wood.BlockType.LOG_FENCE,
        Wood.BlockType.LOG_FENCE.create(ModWoods.ANCIENT));
    public static final DeferredBlock<Block> ANCIENT_FENCE_GATE = registerWood("wood/fence_gate/ancient", Wood.BlockType.FENCE_GATE,
        Wood.BlockType.FENCE_GATE.create(ModWoods.ANCIENT));

    public static final DeferredBlock<AncientLeavesBlock> ANCIENT_LEAVES = registerWood("wood/leaves/ancient", Wood.BlockType.LEAVES,
        () -> new AncientLeavesBlock(leavesProperties(MapColor.PLANT), ModWoods.ANCIENT));
    public static final DeferredBlock<GoldenLeavesBlock> GOLDEN_LEAVES = registerWood("wood/leaves/golden", Wood.BlockType.LEAVES,
        () -> new GoldenLeavesBlock(leavesProperties(MapColor.GOLD), ModWoods.ANCIENT));
    public static final DeferredBlock<DecayedLeavesBlock> DECAYED_LEAVES = registerWood("wood/leaves/decayed", Wood.BlockType.LEAVES,
        () -> new DecayedLeavesBlock(leavesProperties(MapColor.COLOR_BROWN), ModWoods.ANCIENT));

    public static final DeferredBlock<AncientSaplingBlock> ANCIENT_SAPLING = registerWood("wood/sapling/ancient", Wood.BlockType.SAPLING,
        () -> new AncientSaplingBlock(ExtendedProperties.of(MapColor.PLANT)
            .noCollission()
            .randomTicks()
            .strength(0.0F)
            .sound(SoundType.GRASS)
            .flammableLikeLeaves()
            .blockEntity(TFAuraBlockEntities.TICK_COUNTER)));
    public static final DeferredBlock<FlowerPotBlock> POTTED_ANCIENT_SAPLING = registerNoItem("wood/potted_sapling/ancient",
        () -> new FlowerPotBlock(ANCIENT_SAPLING.get(), ExtendedProperties.of(Blocks.FLOWER_POT).noOcclusion().properties()));

    public static final DeferredItem<Item> ANCIENT_LUMBER =
        ITEMS.register("wood/lumber/ancient", () -> new Item(new Item.Properties()));

    private TFAuraWoodBlocks() {
    }

    private static ExtendedProperties leavesProperties(MapColor color) {
        return ExtendedProperties.of()
            .mapColor(color)
            .strength(0.5F)
            .sound(SoundType.GRASS)
            .defaultInstrument()
            .randomTicks()
            .noOcclusion()
            .isViewBlocking(TFCBlocks::never)
            .flammableLikeLeaves();
    }

    private static <T extends Block> DeferredBlock<T> registerWood(String name, Wood.BlockType type, Supplier<T> blockSupplier) {
        DeferredBlock<T> block = BLOCKS.register(name, blockSupplier);
        ITEMS.register(name, () -> type.createBlockItem(ModWoods.ANCIENT, new Item.Properties()).apply(block.get()));
        return block;
    }

    private static <T extends Block> DeferredBlock<T> registerNoItem(String name, Supplier<T> blockSupplier) {
        return BLOCKS.register(name, blockSupplier);
    }
}
