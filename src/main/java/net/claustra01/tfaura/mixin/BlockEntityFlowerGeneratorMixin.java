package net.claustra01.tfaura.mixin;

import de.ellpeck.naturesaura.blocks.tiles.BlockEntityFlowerGenerator;
import net.claustra01.tfaura.registry.TFAuraTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Widens only the Herbivorous Absorber's flower test with TFAura's dedicated tag, leaving the vanilla flower tag and
 * the Offering Table untouched.
 */
@Mixin(BlockEntityFlowerGenerator.class)
public abstract class BlockEntityFlowerGeneratorMixin {
    @Redirect(method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean tfaura$isAbsorberFlower(BlockState state, TagKey<Block> tag) {
        return state.is(tag)
            || (tag == BlockTags.SMALL_FLOWERS && state.is(TFAuraTags.Blocks.ABSORBER_FLOWERS));
    }
}