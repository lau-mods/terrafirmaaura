package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.animal.TFCAnimalBreedingEffect;
import net.dries007.tfc.common.component.EggComponent;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.entities.TFCEntities;
import net.dries007.tfc.common.entities.livestock.Gender;
import net.dries007.tfc.common.entities.livestock.OviparousAnimal;
import net.dries007.tfc.common.entities.livestock.TFCAnimalProperties;
import net.dries007.tfc.common.entities.prey.Prey;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OviparousBreedingGameTest {
    private static final int POWDER_AND_AURA = 100_000_000;
    private static final int BREEDING_AURA_COST = 3_500;

    private OviparousBreedingGameTest() {
    }

    @GameTest(template = "empty3x3x3", timeoutTicks = 400)
    public static void oviparousHensGetFertilizedAndLayHatchingEggs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos spot = helper.absolutePos(new BlockPos(1, 1, 1)).offset(4_000, 0, 4_000);
        level.getChunkAt(spot);
        level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, true);
        IAuraChunk auraChunk = IAuraChunk.getAuraChunk(level, spot);

        helper.runAfterDelay(AnimalEffectTestSupport.delayToNextInterval(level, 200), () -> {
            helper.assertTrue(level.getGameTime() % 200 == 0L, "The test did not reach the 200 tick effect interval");
            auraChunk.storeAura(spot, POWDER_AND_AURA);

            AnimalEffectTestSupport.activatePowder(level, TFCAnimalBreedingEffect.NAME, spot);

            OviparousAnimal female = AnimalEffectTestSupport.spawn(TFCEntities.CHICKEN.get(), level, spot);
            AnimalEffectTestSupport.makeReady(level, female, Gender.FEMALE);
            OviparousAnimal male = AnimalEffectTestSupport.spawn(TFCEntities.CHICKEN.get(), level, spot.east());
            AnimalEffectTestSupport.makeReady(level, male, Gender.MALE);
            helper.assertTrue(female.isReadyToMate(), "The hen was not ready to mate");
            helper.assertTrue(male.isReadyToMate(), "The rooster was not ready to mate");
            helper.assertTrue(female.canMate(male), "The chicken pair could not mate");
            helper.assertTrue(NaturesAuraAPI.instance().isEffectPowderActive(level, female.blockPosition(), TFCAnimalBreedingEffect.NAME),
                "The fertility powder was not active");
            helper.assertTrue(level.getEntitiesOfClass(
                    Animal.class,
                    new AABB(spot).inflate(35),
                    animal -> animal instanceof TFCAnimalProperties
                ).size() >= 2,
                "The chickens were outside the effect search area");

            Prey wildFemale = AnimalEffectTestSupport.spawn(TFCEntities.DEER.get(), level, spot.west());
            wildFemale.setIsMale(false);
            wildFemale.setBaby(false);
            Prey wildMale = AnimalEffectTestSupport.spawn(TFCEntities.DEER.get(), level, spot.west(2));
            wildMale.setIsMale(true);
            wildMale.setBaby(false);

            AABB animalBounds = new AABB(spot).inflate(8);
            int chickensBefore = level.getEntitiesOfClass(OviparousAnimal.class, animalBounds).size();
            int deerBefore = level.getEntitiesOfClass(Prey.class, animalBounds).size();
            long femaleBirthTick = female.getBirthTick();
            long maleBirthTick = male.getBirthTick();
            long calendarTick = Calendars.get(level).getTicks();
            long spotBefore = auraChunk.getDrainSpot(spot);

            TFCAnimalBreedingEffect effect = new TFCAnimalBreedingEffect();
            effect.update(
                level,
                level.getChunkAt(spot),
                auraChunk,
                spot,
                auraChunk.getDrainSpot(spot),
                auraChunk.getActualDrainSpot(spot, false)
            );

            helper.assertTrue(female.isFertilized(), "The hen was not fertilized");
            helper.assertTrue(male.getLastMateTick() == calendarTick, "The rooster's mating time was not updated");
            helper.assertTrue(female.getBirthTick() == femaleBirthTick, "Breeding changed the hen's growth time");
            helper.assertTrue(male.getBirthTick() == maleBirthTick, "Breeding changed the rooster's growth time");
            helper.assertTrue(level.getEntitiesOfClass(OviparousAnimal.class, animalBounds).size() == chickensBefore,
                "Breeding spawned a chicken immediately");
            helper.assertTrue(level.getEntitiesOfClass(Prey.class, animalBounds).size() == deerBefore,
                "Breeding spawned a wild animal");
            helper.assertTrue(!wildFemale.isBaby() && !wildMale.isBaby(), "Wild animals were changed by breeding");
            helper.assertTrue(spotBefore - auraChunk.getDrainSpot(spot) == BREEDING_AURA_COST, "Successful breeding did not consume 3500 aura");

            ItemStack egg = female.makeEgg();
            EggComponent eggComponent = egg.get(TFCComponents.EGG);
            helper.assertTrue(egg.is(Items.EGG), "The hen did not lay an egg");
            helper.assertTrue(eggComponent != null && eggComponent.fertilized(), "The laid egg was not fertilized");
            helper.assertTrue(
                eggComponent.hatchDay() == Calendars.get(level).getTotalCalendarDays() + TFCConfig.SERVER.chickenConfig.hatchDays().get(),
                "The egg hatch day did not follow the TFC chicken config"
            );
            helper.assertTrue(!eggComponent.canHatch(egg), "The egg hatched immediately");
            level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, false);
            helper.succeed();
        });
    }
}
