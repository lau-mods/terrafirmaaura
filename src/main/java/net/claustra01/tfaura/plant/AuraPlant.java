package net.claustra01.tfaura.plant;

import net.dries007.tfc.common.TFCTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public enum AuraPlant implements StringRepresentable {
    AURA_BLOOM("aura_bloom", TFCTags.Blocks.BUSH_PLANTABLE_ON, null, false),
    AURA_CACTUS("aura_cactus", TFCTags.Blocks.DRY_PLANT_PLANTABLE_ON, null, true),
    AURA_MUSHROOM("aura_mushroom", TFCTags.Blocks.BUSH_PLANTABLE_ON, null, false),
    CRIMSON_AURA_MUSHROOM("crimson_aura_mushroom", null, Blocks.CRIMSON_NYLIUM, false),
    WARPED_AURA_MUSHROOM("warped_aura_mushroom", null, Blocks.WARPED_NYLIUM, false);

    public static final AuraPlant[] VALUES = values();
    public static final com.mojang.serialization.Codec<AuraPlant> CODEC = StringRepresentable.fromEnum(AuraPlant::values);

    private final String name;
    private final TagKey<Block> plantableOn;
    private final Block nylium;
    private final boolean damagesEntities;

    AuraPlant(String name, TagKey<Block> plantableOn, Block nylium, boolean damagesEntities) {
        this.name = name;
        this.plantableOn = plantableOn;
        this.nylium = nylium;
        this.damagesEntities = damagesEntities;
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

    public boolean canSurviveOn(BlockState below) {
        return nylium != null ? below.is(nylium) : below.is(plantableOn);
    }
}
