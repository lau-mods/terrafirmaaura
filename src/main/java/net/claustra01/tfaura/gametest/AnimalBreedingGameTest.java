package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.animal.TFCAnimalBreedingEffect;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.livestock.Age;
import net.dries007.tfc.common.entities.livestock.DairyAnimal;
import net.dries007.tfc.common.entities.livestock.Gender;
import net.dries007.tfc.common.entities.livestock.WoolyAnimal;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AnimalBreedingGameTest {
    private static final int POWDER_AND_AURA = 100_000_000;
    private static final int BREEDING_THRESHOLD_AURA = 1_500_000;
    private static final int BREEDING_AURA_COST = 3_500;

    private AnimalBreedingGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 400)
    public static void mammalsBreedOnlyWhenReady(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos spot = helper.absolutePos(new BlockPos(1, 1, 1)).offset(2_000, 0, 2_000);
        level.getChunkAt(spot);
        level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, true);
        IAuraChunk auraChunk = IAuraChunk.getAuraChunk(level, spot);

        helper.runAfterDelay(AnimalEffectTestSupport.delayToNextInterval(level, 200), () -> {
            helper.assertTrue(level.getGameTime() % 200 == 0L, "The test did not reach the 200 tick effect interval");
            assertBreedingConditions(helper, level, spot, auraChunk);
        });
    }

    private static void assertBreedingConditions(GameTestHelper helper, ServerLevel level, BlockPos spot, IAuraChunk auraChunk) {
        TFCAnimalBreedingEffect effect = new TFCAnimalBreedingEffect();

        auraChunk.storeAura(spot, POWDER_AND_AURA);
        DairyAnimal powderlessFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, true);
        DairyAnimal powderlessMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        helper.assertTrue(powderlessFemale.isReadyToMate() && powderlessMale.isReadyToMate(), "The powderless pair was not ready");
        long spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!powderlessFemale.isFertilized(), "A ready pair was bred without Effect Powder");
        helper.assertTrue(powderlessMale.getLastMateTick() == Long.MIN_VALUE, "A male was marked as mated without Effect Powder");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A powderless attempt consumed aura");
        discard(powderlessFemale, powderlessMale);

        auraChunk.drainAura(spot, auraChunk.getDrainSpot(spot));
        auraChunk.storeAura(spot, BREEDING_THRESHOLD_AURA - 1);
        AnimalEffectTestSupport.activatePowder(level, TFCAnimalBreedingEffect.NAME, spot);
        DairyAnimal weakAuraFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, true);
        DairyAnimal weakAuraMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        helper.assertTrue(weakAuraFemale.isReadyToMate() && weakAuraMale.isReadyToMate(), "The weak aura pair was not ready");
        spotBefore = auraChunk.getDrainSpot(spot);
        level.random.setSeed(0L);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!weakAuraFemale.isFertilized(), "A ready pair was bred below the aura threshold");
        helper.assertTrue(weakAuraMale.getLastMateTick() == Long.MIN_VALUE, "A male below the aura threshold was marked as mated");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A below threshold attempt consumed aura");
        discard(weakAuraFemale, weakAuraMale);
        auraChunk.storeAura(spot, POWDER_AND_AURA);

        DairyAnimal immatureFemale = spawnCow(level, spot, Gender.FEMALE, false, 0.5F, true);
        DairyAnimal immatureMale = spawnCow(level, spot.east(), Gender.MALE, false, 0.5F, true);
        helper.assertTrue(immatureFemale.getAgeType() == Age.CHILD, "The control female was not immature");

        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!immatureFemale.isFertilized(), "An immature pair was bred");
        helper.assertTrue(immatureMale.getLastMateTick() == Long.MIN_VALUE, "An immature male was marked as mated");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A failed attempt consumed aura");
        discard(immatureFemale, immatureMale);

        DairyAnimal hungryFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, false);
        DairyAnimal hungryMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, false);
        helper.assertTrue(hungryFemale.isHungry(), "The control female was not hungry");
        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!hungryFemale.isFertilized(), "A hungry pair was bred");
        helper.assertTrue(hungryMale.getLastMateTick() == Long.MIN_VALUE, "A hungry male was marked as mated");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A hungry pair consumed aura");
        discard(hungryFemale, hungryMale);

        DairyAnimal unfamiliarFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.1F, true);
        DairyAnimal unfamiliarMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!unfamiliarFemale.isFertilized(), "A low familiarity pair was bred");
        helper.assertTrue(unfamiliarMale.getLastMateTick() == Long.MIN_VALUE, "A low familiarity male was marked as mated");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A low familiarity pair consumed aura");
        discard(unfamiliarFemale, unfamiliarMale);

        DairyAnimal pregnantFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, true);
        DairyAnimal pregnantMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        pregnantFemale.setFertilized(true);
        pregnantFemale.setPregnantTime(Calendars.get(level).getTotalCalendarDays());
        long pregnantSince = pregnantFemale.getPregnantTime();
        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(pregnantFemale.getPregnantTime() == pregnantSince, "A pregnant female was bred again");
        helper.assertTrue(pregnantMale.getLastMateTick() == Long.MIN_VALUE, "A male paired with a pregnant female was marked as mated");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A pregnant pair consumed aura");
        discard(pregnantFemale, pregnantMale);

        DairyAnimal coolingFemale = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, true);
        DairyAnimal coolingMale = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        coolingMale.setLastMatedNow();
        long coolingSince = coolingMale.getLastMateTick();
        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!coolingFemale.isFertilized(), "A female was bred during the male's mating cooldown");
        helper.assertTrue(coolingMale.getLastMateTick() == coolingSince, "A cooling down male was marked as mated again");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A cooling down pair consumed aura");
        discard(coolingFemale, coolingMale);

        DairyAnimal cow = spawnCow(level, spot, Gender.MALE, true, 0.5F, true);
        WoolyAnimal sheep = AnimalEffectTestSupport.spawn(TFCEntities.SHEEP.get(), level, spot.east());
        AnimalEffectTestSupport.makeReady(level, sheep, Gender.FEMALE);
        spotBefore = auraChunk.getDrainSpot(spot);
        update(effect, level, auraChunk, spot);
        helper.assertTrue(!sheep.isFertilized(), "Animals of different species were bred");
        helper.assertTrue(cow.getLastMateTick() == Long.MIN_VALUE, "A male was marked as mated by a different species");
        helper.assertTrue(auraChunk.getDrainSpot(spot) == spotBefore, "A different species pair consumed aura");
        discard(cow, sheep);

        AnimalEffectTestSupport.activatePowder(level, TFCAnimalBreedingEffect.NAME, spot);
        auraChunk.drainAura(spot, auraChunk.getDrainSpot(spot) - BREEDING_THRESHOLD_AURA);

        DairyAnimal female = spawnCow(level, spot, Gender.FEMALE, true, 0.5F, true);
        DairyAnimal male = spawnCow(level, spot.east(), Gender.MALE, true, 0.5F, true);
        long femaleBirthTick = female.getBirthTick();
        long maleBirthTick = male.getBirthTick();
        long gestationDays = female.getGestationDays();
        long calendarDay = Calendars.get(level).getTotalCalendarDays();
        long calendarTick = Calendars.get(level).getTicks();
        spotBefore = auraChunk.getDrainSpot(spot);

        level.random.setSeed(0L);
        update(effect, level, auraChunk, spot);

        helper.assertTrue(female.isFertilized(), "The ready female was not fertilized");
        helper.assertTrue(female.getPregnantTime() == calendarDay, "Pregnancy did not start on the current calendar day");
        helper.assertTrue(female.getGenes() != null, "Pregnancy did not store genes");
        helper.assertTrue(female.getGestationDays() == gestationDays, "Breeding changed the gestation length");
        helper.assertTrue(male.getLastMateTick() == calendarTick, "The male's mating time was not updated");
        helper.assertTrue(female.getBirthTick() == femaleBirthTick, "Breeding changed the female's growth time");
        helper.assertTrue(male.getBirthTick() == maleBirthTick, "Breeding changed the male's growth time");
        helper.assertTrue(spotBefore - auraChunk.getDrainSpot(spot) == BREEDING_AURA_COST, "Successful breeding did not consume 3500 aura");
        level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, false);
        helper.succeed();
    }

    private static DairyAnimal spawnCow(ServerLevel level, BlockPos pos, Gender gender, boolean adult, float familiarity, boolean fed) {
        DairyAnimal cow = AnimalEffectTestSupport.spawn(TFCEntities.COW.get(), level, pos);
        cow.setGender(gender);
        if (adult) {
            AnimalEffectTestSupport.setAdult(level, cow);
        } else {
            cow.setBirthTickNow();
        }
        cow.setFamiliarity(familiarity);
        if (fed) {
            cow.setLastFedNow();
        }
        return cow;
    }

    private static void update(TFCAnimalBreedingEffect effect, ServerLevel level, IAuraChunk auraChunk, BlockPos spot) {
        effect.update(
            level,
            level.getChunkAt(spot),
            auraChunk,
            spot,
            auraChunk.getDrainSpot(spot),
            auraChunk.getActualDrainSpot(spot, false)
        );
    }

    private static void discard(Entity... entities) {
        for (Entity entity : entities) {
            entity.discard();
        }
    }
}
