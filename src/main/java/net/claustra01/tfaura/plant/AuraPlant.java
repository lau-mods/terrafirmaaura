package net.claustra01.tfaura.plant;

import net.dries007.tfc.common.TFCTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.VoxelShape;

public enum AuraPlant implements StringRepresentable {
    AURA_BLOOM("aura_bloom", TFCTags.Blocks.BUSH_PLANTABLE_ON, null, false, 5, 10, 7, MapColor.PLANT),
    AURA_CACTUS("aura_cactus", TFCTags.Blocks.DRY_PLANT_PLANTABLE_ON, null, true, 3, 16, 0, MapColor.PLANT),
    AURA_MUSHROOM("aura_mushroom", TFCTags.Blocks.BUSH_PLANTABLE_ON, null, false, 3, 10, 3, MapColor.PLANT),
    CRIMSON_AURA_MUSHROOM("crimson_aura_mushroom", null, Blocks.CRIMSON_NYLIUM, false, 3, 10, 3, MapColor.CRIMSON_STEM),
    WARPED_AURA_MUSHROOM("warped_aura_mushroom", null, Blocks.WARPED_NYLIUM, false, 3, 10, 3, MapColor.WARPED_STEM);

    public static final AuraPlant[] VALUES = values();
    public static final com.mojang.serialization.Codec<AuraPlant> CODEC = StringRepresentable.fromEnum(AuraPlant::values);

    private final String name;
    private final TagKey<Block> plantableOn;
    private final Block nylium;
    private final boolean damagesEntities;
    private final VoxelShape shape;
    private final int lightLevel;
    private final MapColor mapColor;

    AuraPlant(String name, TagKey<Block> plantableOn, Block nylium, boolean damagesEntities,
              int inset, int height, int lightLevel, MapColor mapColor) {
        this.name = name;
        this.plantableOn = plantableOn;
        this.nylium = nylium;
        this.damagesEntities = damagesEntities;
        this.shape = Block.box(inset, 0, inset, 16 - inset, height, 16 - inset);
        this.lightLevel = lightLevel;
        this.mapColor = mapColor;
    }

    public String plantName() {
        return name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public String path() {
        return "plant/" + name;
    }

    public String patchPath() {
        return "plant/" + name + "_patch";
    }

    public boolean isNether() {
        return nylium != null;
    }

    public boolean damagesEntities() {
        return damagesEntities;
    }

    public VoxelShape shape() {
        return shape;
    }

    public int lightLevel() {
        return lightLevel;
    }

    public MapColor mapColor() {
        return mapColor;
    }

    public boolean canSurviveOn(BlockState below) {
        return nylium != null ? below.is(nylium) : below.is(plantableOn);
    }
}
