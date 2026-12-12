package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.entities.EntityEffectInhibitor;
import de.ellpeck.naturesaura.entities.ModEntities;
import net.dries007.tfc.common.entities.livestock.Gender;
import net.dries007.tfc.common.entities.livestock.TFCAnimalProperties;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.Objects;

final class AnimalEffectTestSupport {
    private static final long ADULT_BIRTH_TICKS_AGO = 400L * 28800L;

    private AnimalEffectTestSupport() {
    }

    static long delayToNextInterval(ServerLevel level, int interval) {
        long remainder = level.getGameTime() % interval;
        return remainder == 0L ? interval : interval - remainder;
    }

    static <T extends Mob> T spawn(EntityType<T> type, ServerLevel level, BlockPos pos) {
        T animal = Objects.requireNonNull(type.create(level));
        animal.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        animal.setPersistenceRequired();
        animal.setNoAi(true);
        level.addFreshEntity(animal);
        return animal;
    }

    static void setAdult(ServerLevel level, TFCAnimalProperties animal) {
        animal.setBirthTick(Calendars.get(level).getTicks() - ADULT_BIRTH_TICKS_AGO);
    }

    static void makeReady(ServerLevel level, TFCAnimalProperties animal, Gender gender) {
        animal.setGender(gender);
        setAdult(level, animal);
        animal.setFamiliarity(0.5F);
        animal.setLastFedNow();
    }

    static void activatePowder(ServerLevel level, ResourceLocation effect, BlockPos pos) {
        EntityEffectInhibitor powder = new EntityEffectInhibitor(ModEntities.EFFECT_INHIBITOR, level);
        powder.setInhibitedEffect(effect);
        powder.setColor(NaturesAuraAPI.EFFECT_POWDERS.getOrDefault(effect, 0));
        powder.setAmount(24);
        powder.setPos(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        level.addFreshEntity(powder);
        powder.tick();
    }
}
