package net.claustra01.tfaura.gametest;

import com.mojang.authlib.GameProfile;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import io.netty.channel.embedded.EmbeddedChannel;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.animal.TFCAngerEffect;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.livestock.DairyAnimal;
import net.dries007.tfc.common.entities.predator.Predator;
import net.dries007.tfc.common.entities.prey.Prey;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.animal.Wolf;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AnimalAngerGameTest {
    private static final int POSITIVE_AURA = 1_000_000;
    private static final int NEGATIVE_AURA = 4_000_000;

    private AnimalAngerGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 2_000)
    public static void angerTargetsNeutralAndTFCAnimals(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1)).offset(6_000, 0, 6_000);
        // Keep every spawned animal inside the force-loaded chunk so the effect can query it.
        BlockPos spot = new BlockPos((origin.getX() & ~15) + 8, origin.getY(), (origin.getZ() & ~15) + 8);
        level.getChunkAt(spot);
        int chunkX = spot.getX() >> 4;
        int chunkZ = spot.getZ() >> 4;
        level.setChunkForced(chunkX, chunkZ, false);
        level.setChunkForced(chunkX, chunkZ, true);
        clearAura(level, spot);
        IAuraChunk auraChunk = IAuraChunk.getAuraChunk(level, spot);
        auraChunk.storeAura(spot, POSITIVE_AURA);

        helper.startSequence()
            .thenWaitUntil(() -> helper.assertTrue(
                level.isPositionEntityTicking(spot) && level.getGameTime() % 100 == 0L,
                "The anger effect chunk was not entity-ticking"))
            .thenExecute(() -> assertAngerEffect(helper, level, spot, auraChunk))
            .thenSucceed();
    }

    private static void assertAngerEffect(GameTestHelper helper, ServerLevel level, BlockPos spot, IAuraChunk auraChunk) {
        Wolf wolf = AnimalEffectTestSupport.spawn(EntityType.WOLF, level, spot.offset(1, 0, 0));
        DairyAnimal cow = AnimalEffectTestSupport.spawn(TFCEntities.COW.get(), level, spot.offset(2, 0, 0));
        Prey deer = AnimalEffectTestSupport.spawn(TFCEntities.DEER.get(), level, spot.offset(3, 0, 0));
        Predator bear = AnimalEffectTestSupport.spawn(TFCEntities.GRIZZLY_BEAR.get(), level, spot.offset(-1, 0, 0));
        net.minecraft.world.entity.animal.Cow vanillaCow = AnimalEffectTestSupport.spawn(EntityType.COW, level, spot.offset(-2, 0, 0));

        ServerPlayer player = spawnSurvivalPlayer(level, spot);
        TFCAngerEffect effect = new TFCAngerEffect();

        try {
            update(effect, level, auraChunk, spot);
            helper.assertTrue(wolf.getTarget() == null, "A positive aura angered a neutral mob");
            helper.assertTrue(cow.getTarget() == null, "A positive aura angered a TFC animal");
            helper.assertTrue(deer.getTarget() == null, "A positive aura angered a wild animal");
            helper.assertTrue(bear.getTarget() == null, "A positive aura angered a predator");
            helper.assertTrue(vanillaCow.getTarget() == null, "A positive aura angered a vanilla cow");

            cow.getBrain().setMemory(MemoryModuleType.AVOID_TARGET, player);
            cow.getBrain().setActiveActivityIfPossible(Activity.AVOID);
            deer.getBrain().setMemory(MemoryModuleType.AVOID_TARGET, player);
            deer.getBrain().setActiveActivityIfPossible(Activity.AVOID);
            bear.setSleeping(true);
            bear.getBrain().setMemory(MemoryModuleType.PACIFIED, true);
            bear.getBrain().setMemory(MemoryModuleType.HUNTED_RECENTLY, true);
            helper.assertTrue(cow.getBrain().getActiveNonCoreActivity().orElse(null) == Activity.AVOID,
                "The TFC animal was not prepared in the avoid activity");
            helper.assertTrue(deer.getBrain().getActiveNonCoreActivity().orElse(null) == Activity.AVOID,
                "The wild animal was not prepared in the avoid activity");
            helper.assertTrue(bear.isSleeping(), "The predator was not prepared asleep");

            auraChunk.drainAura(spot, POSITIVE_AURA);
            auraChunk.drainAura(spot, NEGATIVE_AURA);
            update(effect, level, auraChunk, spot);

            helper.assertTrue(wolf.getTarget() == player, "A negative aura did not anger a neutral mob: spot="
                + auraChunk.getDrainSpot(spot) + " area=" + IAuraChunk.getAuraInArea(level, spot, 50)
                + " distance=" + player.distanceToSqr(spot.getX(), spot.getY(), spot.getZ()));
            helper.assertTrue(cow.getTarget() == player, "A negative aura did not anger a TFC animal");
            helper.assertTrue(cow.isAggressive(), "A TFC animal did not become aggressive");
            helper.assertTrue(cow.getLastHurtByMob() == player, "A TFC animal did not remember the anger source");
            helper.assertTrue(cow.getBrain().getActiveNonCoreActivity().orElse(null) == Activity.AVOID,
                "A TFC animal lost its avoid activity");
            helper.assertTrue(cow.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null) == player,
                "A TFC animal lost its avoid target");
            helper.assertTrue(deer.getTarget() == player, "A negative aura did not anger a wild animal");
            helper.assertTrue(deer.isAggressive(), "A wild animal did not become aggressive");
            helper.assertTrue(deer.getBrain().getActiveNonCoreActivity().orElse(null) == Activity.AVOID,
                "A wild animal lost its avoid activity");
            helper.assertTrue(deer.getBrain().getMemory(MemoryModuleType.AVOID_TARGET).orElse(null) == player,
                "A wild animal lost its avoid target");
            helper.assertTrue(bear.getTarget() == player, "A negative aura did not anger a predator");
            helper.assertTrue(bear.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == player,
                "A predator did not receive an attack target");
            helper.assertTrue(bear.getBrain().getActiveNonCoreActivity().orElse(null) == Activity.FIGHT,
                "A predator did not switch to the fight activity");
            helper.assertTrue(!bear.isSleeping(), "An angered predator stayed asleep");
            helper.assertTrue(bear.getBrain().getMemory(MemoryModuleType.PACIFIED).isEmpty(), "An angered predator stayed pacified");
            helper.assertTrue(bear.getBrain().getMemory(MemoryModuleType.HUNTED_RECENTLY).isEmpty(),
                "An angered predator kept the hunted recently memory");
            helper.assertTrue(vanillaCow.getTarget() == null, "A negative aura angered a vanilla cow");
        } finally {
            level.players().remove(player);
            level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, false);
        }
    }

    private static void update(TFCAngerEffect effect, ServerLevel level, IAuraChunk auraChunk, BlockPos spot) {
        effect.update(
            level,
            level.getChunkAt(spot),
            auraChunk,
            spot,
            auraChunk.getDrainSpot(spot),
            auraChunk.getActualDrainSpot(spot, false)
        );
    }

    private static void clearAura(ServerLevel level, BlockPos spot) {
        IAuraChunk.getSpotsInArea(level, spot, 50, (pos, amount) -> {
            if (amount > 0) {
                IAuraChunk.getAuraChunk(level, pos).drainAura(pos, amount, true, true);
            } else if (amount < 0) {
                IAuraChunk.getAuraChunk(level, pos).storeAura(pos, -amount);
            }
        });
    }

    private static ServerPlayer spawnSurvivalPlayer(ServerLevel level, BlockPos pos) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "test-survival-player");
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile, ClientInformation.createDefault()) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player, CommonListenerCookie.createInitial(profile, false));
        player.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.players().add(player);
        return player;
    }
}
