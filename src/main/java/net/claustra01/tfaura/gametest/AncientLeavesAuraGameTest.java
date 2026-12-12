package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.container.IAuraContainer;
import de.ellpeck.naturesaura.api.aura.container.NaturalAuraContainer;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.blockentity.AncientLeavesBlockEntity;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AncientLeavesAuraGameTest {
    private AncientLeavesAuraGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void ancientLeavesHoldAndDecayAura(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos logPos = helper.absolutePos(new BlockPos(0, 0, 0));
        final BlockPos leafPos = logPos.above();
        final BlockState ancientState = TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState();

        level.setBlockAndUpdate(logPos, TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
        level.setBlockAndUpdate(leafPos, ancientState);

        final AncientLeavesBlockEntity leaves = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
        helper.assertTrue(leaves != null, "Ancient leaves did not create a block entity");

        final IAuraContainer capability = level.getCapability(NaturesAuraAPI.AURA_CONTAINER_BLOCK_CAPABILITY, leafPos, null);
        helper.assertTrue(capability != null, "Ancient leaves did not expose the aura container capability");
        helper.assertTrue(capability.getMaxAura() == AncientLeavesBlockEntity.AURA_CAPACITY,
            "Unexpected aura capacity: " + capability.getMaxAura());
        helper.assertTrue(capability.getStoredAura() == AncientLeavesBlockEntity.AURA_CAPACITY,
            "New ancient leaves did not start full: " + capability.getStoredAura());
        helper.assertTrue(capability.getAuraColor() == AncientLeavesBlockEntity.AURA_COLOR,
            "Unexpected aura color: " + capability.getAuraColor());
        helper.assertTrue(capability.isAcceptableType(NaturesAuraAPI.TYPE_OVERWORLD),
            "Ancient leaves do not accept the overworld aura type");
        helper.assertTrue(!capability.isAcceptableType(NaturesAuraAPI.TYPE_NETHER),
            "Ancient leaves accept the nether aura type");

        final NaturalAuraContainer container = (NaturalAuraContainer) capability;
        helper.assertTrue(container.drainAuraPassively(1_000, false) == AncientLeavesBlockEntity.AURA_TRANSFER,
            "Ancient leaves did not cap a passive transfer at 500 aura");
        helper.assertTrue(container.getStoredAura() == 1_500, "Unexpected aura after one transfer: " + container.getStoredAura());
        helper.assertTrue(container.drainAuraPassively(AncientLeavesBlockEntity.AURA_TRANSFER, false)
            == AncientLeavesBlockEntity.AURA_TRANSFER, "Ancient leaves did not transfer a second 500 aura");

        final CompoundTag saved = leaves.getUpdateTag(level.registryAccess());
        helper.assertTrue(saved.getInt("aura") == 1_000, "The update tag did not contain the current aura");

        level.setBlockAndUpdate(leafPos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(leafPos, ancientState);
        final AncientLeavesBlockEntity reloaded = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
        helper.assertTrue(reloaded != null, "Reloaded ancient leaves did not create a block entity");
        reloaded.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(reloaded.getAuraContainer().getStoredAura() == 1_000,
            "Reloaded ancient leaves regenerated or lost aura: " + reloaded.getAuraContainer().getStoredAura());

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(level.getBlockState(leafPos).is(TFAuraWoodBlocks.ANCIENT_LEAVES.get()),
                "Ancient leaves decayed while they still held aura");
            helper.assertTrue(reloaded.getAuraContainer().getStoredAura() == 1_000,
                "Ancient leaves changed aura while idle");

            helper.assertTrue(reloaded.getAuraContainer().drainAuraPassively(AncientLeavesBlockEntity.AURA_TRANSFER, false)
                == AncientLeavesBlockEntity.AURA_TRANSFER, "Ancient leaves did not transfer the third 500 aura");
            helper.assertTrue(reloaded.getAuraContainer().drainAuraPassively(AncientLeavesBlockEntity.AURA_TRANSFER, false)
                == AncientLeavesBlockEntity.AURA_TRANSFER, "Ancient leaves did not transfer the last 500 aura");
            helper.assertTrue(reloaded.getAuraContainer().getStoredAura() == 0, "Ancient leaves did not reach zero aura");
            helper.assertTrue(level.getBlockState(leafPos).is(TFAuraWoodBlocks.ANCIENT_LEAVES.get()),
                "Ancient leaves decayed in the same tick they were depleted");

            final CompoundTag zeroSaved = reloaded.getUpdateTag(level.registryAccess());
            helper.assertTrue(zeroSaved.getInt("aura") == 0, "The zero aura update tag was not saved");
            level.setBlockAndUpdate(leafPos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(leafPos, ancientState);
            final AncientLeavesBlockEntity zeroReloaded = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
            helper.assertTrue(zeroReloaded != null, "Depleted ancient leaves did not create a block entity on reload");
            zeroReloaded.loadWithComponents(zeroSaved, level.registryAccess());
            helper.assertTrue(zeroReloaded.getAuraContainer().getStoredAura() == 0,
                "Depleted ancient leaves regenerated aura on reload");
            helper.assertTrue(level.getBlockState(leafPos).is(TFAuraWoodBlocks.ANCIENT_LEAVES.get()),
                "Reloaded depleted leaves changed before the server tick");

            helper.runAfterDelay(3, () -> {
                helper.assertTrue(level.getBlockState(leafPos).is(TFAuraWoodBlocks.DECAYED_LEAVES.get()),
                    "Depleted ancient leaves did not become decayed leaves");
                helper.succeed();
            });
        });
    }
}
