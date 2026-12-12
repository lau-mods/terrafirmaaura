package net.claustra01.tfaura.aura.effect.animal;

import de.ellpeck.naturesaura.ModConfig;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.api.aura.chunk.IDrainSpotEffect;
import de.ellpeck.naturesaura.api.aura.type.IAuraType;
import net.dries007.tfc.common.entities.livestock.TFCAnimalProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * Replaces Nature's Aura's Increase of Fertility with TFC livestock breeding. TFC owns the readiness rules, the
 * pregnancy/genes for mammals, and the fertilized flag for oviparous animals; this effect only finds a ready pair
 * and lets the female run her own breeding process.
 */
public final class TFCAnimalBreedingEffect implements IDrainSpotEffect {
    public static final ResourceLocation NAME = ResourceLocation.fromNamespaceAndPath(NaturesAuraAPI.MOD_ID, "animal");
    private static final int REQUIRED_AURA_DELTA = IAuraChunk.DEFAULT_AURA * 3 / 2;
    private static final int BREEDING_AURA_COST = 3_500;
    private static final double MAX_PAIR_DISTANCE_SQR = 25.0D;

    private int chance;
    private int dist;

    @Override
    public ActiveType isActiveHere(Player player, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura) {
        if (!calcValues(player.level(), spot, spotAura)) {
            return ActiveType.INACTIVE;
        }

        if (player.distanceToSqr(spot.getX(), spot.getY(), spot.getZ()) > dist * dist) {
            return ActiveType.INACTIVE;
        }

        return NaturesAuraAPI.instance().isEffectPowderActive(player.level(), player.blockPosition(), NAME)
            ? ActiveType.ACTIVE
            : ActiveType.INHIBITED;
    }

    @Override
    public ItemStack getDisplayIcon() {
        return new ItemStack(Items.WHEAT);
    }

    @Override
    public void update(Level level, LevelChunk chunk, IAuraChunk auraChunk, BlockPos spot, Integer spotAura, IAuraChunk.DrainSpot drainSpot) {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % 200 != 0 || !calcValues(level, spot, spotAura)) {
            return;
        }

        AABB bounds = new AABB(spot).inflate(dist);
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, bounds, animal -> animal instanceof TFCAnimalProperties);
        if (animals.size() < 2 || animals.size() >= ModConfig.instance.maxAnimalsAroundPowder.get()) {
            return;
        }

        if (level.random.nextInt(20) > chance) {
            return;
        }

        tryBreed(serverLevel, animals, spot);
    }

    @Override
    public ResourceLocation getName() {
        return NAME;
    }

    @Override
    public boolean appliesHere(LevelChunk chunk, IAuraChunk auraChunk, IAuraType type) {
        return ModConfig.instance.animalEffect.get() && type.isSimilar(NaturesAuraAPI.TYPE_OVERWORLD);
    }

    private boolean calcValues(Level level, BlockPos spot, int spotAura) {
        if (spotAura <= 0) {
            return false;
        }

        Pair<Integer, Integer> aura = IAuraChunk.getAuraAndSpotAmountInArea(level, spot, 30);
        int auraDeltaInArea = aura.getLeft() - IAuraChunk.DEFAULT_AURA;
        if (auraDeltaInArea < REQUIRED_AURA_DELTA) {
            return false;
        }

        int spots = Math.max(1, aura.getRight());
        chance = Math.min(50, Mth.ceil(Math.abs(auraDeltaInArea) / 500_000.0F / spots));
        dist = Mth.clamp(Math.abs(auraDeltaInArea) / 150_000, 5, 35);
        return chance > 0;
    }

    private void tryBreed(ServerLevel level, List<Animal> animals, BlockPos spot) {
        int start = level.random.nextInt(animals.size());
        for (int i = 0; i < animals.size(); i++) {
            Animal animal = animals.get((start + i) % animals.size());
            if (!(animal instanceof TFCAnimalProperties properties) || !properties.isReadyToMate()) {
                continue;
            }

            Animal partner = findNearestPartner(animal, animals);
            if (partner == null) {
                continue;
            }
            if (!NaturesAuraAPI.instance().isEffectPowderActive(level, animal.blockPosition(), NAME)
                && !NaturesAuraAPI.instance().isEffectPowderActive(level, partner.blockPosition(), NAME)) {
                continue;
            }

            Animal female = properties.isFemale() ? animal : partner;
            Animal male = properties.isMale() ? animal : partner;
            TFCAnimalProperties maleProperties = (TFCAnimalProperties) male;
            female.getBreedOffspring(level, male);
            maleProperties.setLastMatedNow();

            double x = (female.getX() + male.getX()) * 0.5D;
            double y = Math.max(female.getEyeY(), male.getEyeY());
            double z = (female.getZ() + male.getZ()) * 0.5D;
            level.sendParticles(ParticleTypes.HEART, x, y, z, 7, 0.6D, 0.4D, 0.6D, 0.02D);

            BlockPos drainSpot = IAuraChunk.getHighestSpot(level, female.blockPosition(), 35, spot);
            IAuraChunk.getAuraChunk(level, drainSpot).drainAura(drainSpot, BREEDING_AURA_COST);
            return;
        }
    }

    private static Animal findNearestPartner(Animal animal, List<Animal> animals) {
        Animal nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Animal candidate : animals) {
            if (candidate == animal || !animal.canMate(candidate)) {
                continue;
            }

            double distance = animal.distanceToSqr(candidate);
            if (distance <= MAX_PAIR_DISTANCE_SQR && distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }

        return nearest;
    }
}
