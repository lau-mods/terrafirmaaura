package net.claustra01.tfaura.leaves;

import net.claustra01.tfaura.TerraFirmaAura;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class GoldenLeavesTags {
    public static final TagKey<Block> CONVERTIBLE = TagKey.create(Registries.BLOCK, TerraFirmaAura.id("golden_leaves_convertible"));

    private GoldenLeavesTags() {
    }
}
