package net.claustra01.tfaura.gametest;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.recipes.AltarRecipe;
import de.ellpeck.naturesaura.recipes.TreeRitualRecipe;
import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.aura.effect.animal.TFCAnimalBreedingEffect;
import net.claustra01.tfaura.aura.effect.animal.TFCAngerEffect;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantBoostEffect;
import net.claustra01.tfaura.aura.effect.plant.TFCPlantDecayEffect;
import net.claustra01.tfaura.blockentity.AncientLeavesBlockEntity;
import net.claustra01.tfaura.blockentity.AuraPlantBlockEntity;
import net.claustra01.tfaura.event.GoldenLeafEvents;
import net.claustra01.tfaura.leaves.GoldenLeavesBlock;
import net.claustra01.tfaura.metal.InfusedIronEquipment;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.recipe.RecipeScope;
import net.claustra01.tfaura.registry.TFAuraBlockEntities;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.claustra01.tfaura.registry.TFAuraItems;
import net.claustra01.tfaura.wood.AncientSaplingBlockEntity;
import net.claustra01.tfaura.wood.TFAuraWoodBlocks;
import net.dries007.tfc.common.blockentities.CropBlockEntity;
import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.crop.Crop;
import net.dries007.tfc.common.blocks.crop.CropBlock;
import net.dries007.tfc.common.recipes.AnvilRecipe;
import net.dries007.tfc.common.recipes.QuernRecipe;
import net.dries007.tfc.common.recipes.TFCRecipeTypes;
import net.dries007.tfc.common.recipes.WeldingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * Integration coverage for a fresh world: the pinned dependency set boots, the in-scope progression links resolve,
 * and every TerraFirmaAura-owned persistent state survives a save and reload.
 */
@GameTestHolder(TerraFirmaAura.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NewWorldIntegrationGameTest {
    private static final int GENERATED_AURA = 150_000;
    private static final int AURA_MEASURE_RADIUS = 64;
    private static final Set<ResourceLocation> OUT_OF_SCOPE_ITEMS = Set.of(
        id("naturesaura", "offering_table"),
        id("naturesaura", "clock_hand"),
        id("naturesaura", "sky_ingot"),
        id("naturesaura", "depth_ingot"),
        id("naturesaura", "token_euphoria"),
        id("naturesaura", "token_grief"),
        id("naturesaura", "token_rage"),
        id("naturesaura", "token_terror"),
        id("naturesaura", "rf_converter"),
        id("naturesaura", "spring")
    );

    private NewWorldIntegrationGameTest() {
    }

    @GameTest(template = "empty3x3x3", batch = "dependency", timeoutTicks = 100)
    public static void requiredDependenciesBoot(GameTestHelper helper) {
        assertVersion(helper, "tfaura", "0.1.0");
        assertVersion(helper, "tfc", "4.2.16");
        assertVersion(helper, "naturesaura", "41.10");
        assertVersion(helper, "patchouli", "1.21.1-93-NEOFORGE");
        assertVersion(helper, "neoforge", "21.1.268");

        final var dependencies = ModList.get().getModFileById(TerraFirmaAura.MOD_ID).getMods().getFirst().getDependencies();
        for (String[] requirement : new String[][]{
            {"neoforge", "21.1.268"}, {"minecraft", "1.21.1"},
            {"tfc", "4.2.16"}, {"naturesaura", "41.10"}, {"patchouli", "1.21.1-93-NEOFORGE"}
        }) {
            final var dependency = dependencies.stream()
                .filter(candidate -> candidate.getModId().equals(requirement[0])
                    && candidate.getType() == IModInfo.DependencyType.REQUIRED)
                .findFirst()
                .orElse(null);
            helper.assertTrue(dependency != null, "TFAura does not require " + requirement[0]);
            helper.assertTrue(dependency.getVersionRange().toString().contains(requirement[1]),
                "TFAura metadata does not accept " + requirement[0] + " " + requirement[1]);
        }
        for (var mod : ModList.get().getMods()) {
            helper.assertTrue(!mod.getModId().equals("tfcoverdims")
                    && !mod.getModId().equals("overdims")
                    && !mod.getModId().equals("kubejs"),
                "An optional add-on was loaded in the integration environment: " + mod.getModId());
        }

        assertRegistry(helper);
        helper.assertTrue(helper.getLevel().getRecipeManager()
                .byKey(id("naturesaura", "gold_powder")).isPresent(),
            "The gold powder recipe is not loaded");
        helper.assertTrue(helper.getLevel().getRecipeManager()
                .byKey(id("naturesaura", "tree_ritual/ancient_sapling")).isPresent(),
            "The ancient sapling ritual is not loaded");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3", batch = "integration", timeoutTicks = 200)
    public static void inScopeIntegrationProgresses(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final RecipeManagerView recipes = new RecipeManagerView(level);

        assertInitialMagic(helper, level);
        assertAncientWoodChain(helper, level, recipes);
        assertAltarMetals(helper, recipes);
        assertEquipmentChain(helper, level, recipes);
        assertAuraDevices(helper, recipes);
        assertTfauraRecipesResolve(helper, level);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3", batch = "integration", timeoutTicks = 100)
    public static void statesPersistAndSync(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0)).offset(20_000, 0, 20_000);
        level.getChunkAt(base);
        level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);

        assertAuraPlantsPersist(level, base);
        assertAncientLeavesPersist(level, base.offset(2, 0, 2));
        assertSaplingPersists(level, base.offset(-2, 0, 2));
        assertCropPersists(level, base.offset(2, 0, -2));
        assertChestPersists(level, base.offset(-2, 0, -2));
        level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, false);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3", batch = "integration", timeoutTicks = 600)
    public static void chunkUnloadKeepsTfauraState(GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos base = helper.absolutePos(new BlockPos(0, 0, 0)).offset(30_000, 0, 30_000);
        final int chunkX = base.getX() >> 4;
        final int chunkZ = base.getZ() >> 4;
        level.getChunkAt(base);
        level.setChunkForced(chunkX, chunkZ, true);

        final Block plant = TFAuraBlocks.plant(AuraPlant.AURA_BLOOM).get();
        final BlockPos processedPos = base.above();
        level.setBlockAndUpdate(base, Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(processedPos, plant.defaultBlockState());
        final AuraPlantBlockEntity processed = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
        processed.markNaturallyGenerated();
        processed.serverTick();

        final BlockPos pendingPos = base.above(3);
        level.setBlockAndUpdate(base.above(2), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(pendingPos, plant.defaultBlockState());
        final AuraPlantBlockEntity pending = (AuraPlantBlockEntity) level.getBlockEntity(pendingPos);
        pending.markNaturallyGenerated();

        final BlockState ancient = TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState();
        final BlockPos logPos = base.offset(2, 0, 2);
        final BlockPos leafPos = logPos.above();
        level.setBlockAndUpdate(logPos, TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
        level.setBlockAndUpdate(leafPos, ancient);
        final AncientLeavesBlockEntity leaves = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
        leaves.getAuraContainer().drainAura(500, false);
        leaves.getAuraContainer().drainAura(500, false);

        final BlockPos saplingSupport = base.offset(-2, 0, 2);
        level.setBlockAndUpdate(saplingSupport, Blocks.GRASS_BLOCK.defaultBlockState());
        final BlockPos saplingPos = saplingSupport.above();
        level.setBlock(saplingPos, TFAuraWoodBlocks.ANCIENT_SAPLING.get().defaultBlockState(), 3);
        final AncientSaplingBlockEntity sapling = level.getBlockEntity(saplingPos, TFAuraBlockEntities.TICK_COUNTER.get()).orElse(null);
        helper.assertTrue(sapling != null, "The ancient sapling is missing its growth counter");
        sapling.increaseCounter(1_234L);
        final long saplingLastUpdate = sapling.getLastUpdateTick();

        final CropBlock crop = (CropBlock) TFCBlocks.CROPS.get(Crop.WHEAT).get();
        final BlockPos cropPos = base.offset(2, 0, -2);
        level.setBlockAndUpdate(cropPos, crop.defaultBlockState());
        final CropBlockEntity cropEntity = level.getBlockEntity(cropPos, TFCBlockEntities.CROP.get()).orElse(null);
        helper.assertTrue(cropEntity != null, "The TFC crop did not create its block entity");
        cropEntity.setGrowth(0.35F);
        cropEntity.setYield(0.2F);
        cropEntity.setLastGrowthTick(1_234L);

        final BlockPos chestPos = base.offset(-2, 0, -2);
        level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
        final ChestBlockEntity chest = (ChestBlockEntity) level.getBlockEntity(chestPos);
        chest.setItem(0, new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, MetalForm.INGOT).get()));
        chest.setItem(1, new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 8));

        final CompoundTag pendingState = pending.saveWithFullMetadata(level.registryAccess());
        pendingState.putBoolean("supplied", false);
        pending.loadWithComponents(pendingState, level.registryAccess());
        level.getChunkSource().save(true);
        level.setChunkForced(chunkX, chunkZ, false);
        helper.runAfterDelay(100, () -> {
            helper.assertTrue(level.getChunkSource().getChunkNow(chunkX, chunkZ) == null,
                "The chunk did not unload after removing its forced ticket");

            level.getChunkAt(base);
            final AuraPlantBlockEntity reloadedProcessed = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
            final CompoundTag processedTag = reloadedProcessed.saveWithFullMetadata(level.registryAccess());
            helper.assertTrue(processedTag.getBoolean("natural") && processedTag.getBoolean("supplied"),
                "The processed aura plant lost its flags across chunk reload");
            final AuraPlantBlockEntity reloadedPending = (AuraPlantBlockEntity) level.getBlockEntity(pendingPos);
            final CompoundTag pendingTag = reloadedPending.saveWithFullMetadata(level.registryAccess());
            helper.assertTrue(pendingTag.getBoolean("natural") && !pendingTag.getBoolean("supplied"),
                "The unprocessed aura plant changed flags across chunk reload");

            final AncientLeavesBlockEntity reloadedLeaves = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
            helper.assertTrue(reloadedLeaves.getAuraContainer().getStoredAura() == 1_000,
                "The ancient leaves aura was regenerated or lost across chunk reload");
            helper.assertTrue(level.getBlockState(leafPos).is(TFAuraWoodBlocks.ANCIENT_LEAVES.get()),
                "The ancient leaves decayed across chunk reload");

            final AncientSaplingBlockEntity reloadedSapling = level
                .getBlockEntity(saplingPos, TFAuraBlockEntities.TICK_COUNTER.get()).orElse(null);
            helper.assertTrue(reloadedSapling != null && reloadedSapling.getLastUpdateTick() == saplingLastUpdate,
                "The ancient sapling growth time was not saved across chunk reload");

            final CropBlockEntity reloadedCrop = level
                .getBlockEntity(cropPos, TFCBlockEntities.CROP.get()).orElse(null);
            helper.assertTrue(reloadedCrop != null
                    && Math.abs(reloadedCrop.getGrowth() - 0.35F) < 0.0001F
                    && Math.abs(reloadedCrop.getYield() - 0.2F) < 0.0001F
                    && reloadedCrop.getLastGrowthTick() == 1_234L,
                "The TFC crop growth state was not saved across chunk reload");

            final ChestBlockEntity reloadedChest = (ChestBlockEntity) level.getBlockEntity(chestPos);
            helper.assertTrue(reloadedChest.getItem(0).is(
                    TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, MetalForm.INGOT).get())
                    && reloadedChest.getItem(1).is(TFAuraWoodBlocks.ANCIENT_LUMBER.get())
                    && reloadedChest.getItem(1).getCount() == 8,
                "Processed materials were not saved across chunk reload");
            helper.succeed();
        });
    }

    private static void assertVersion(GameTestHelper helper, String modId, String expected) {
        final var container = ModList.get().getModContainerById(modId).orElse(null);
        helper.assertTrue(container != null, "Required mod is missing: " + modId);
        helper.assertTrue(container.getModInfo().getVersion().toString().equals(expected),
            "Unexpected " + modId + " version " + container.getModInfo().getVersion());
    }

    private static void assertRegistry(GameTestHelper helper) {
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_LOG.get(), "wood/log/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.STRIPPED_ANCIENT_LOG.get(), "wood/stripped_log/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_WOOD.get(), "wood/wood/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.STRIPPED_ANCIENT_WOOD.get(), "wood/stripped_wood/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_PLANKS.get(), "wood/planks/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_STAIRS.get(), "wood/stairs/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_SLAB.get(), "wood/slab/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_FENCE.get(), "wood/fence/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_LOG_FENCE.get(), "wood/log_fence/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_FENCE_GATE.get(), "wood/fence_gate/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_LEAVES.get(), "wood/leaves/ancient");
        assertBlockAndItem(helper, TFAuraWoodBlocks.GOLDEN_LEAVES.get(), "wood/leaves/golden");
        assertBlockAndItem(helper, TFAuraWoodBlocks.DECAYED_LEAVES.get(), "wood/leaves/decayed");
        assertBlockAndItem(helper, TFAuraWoodBlocks.ANCIENT_SAPLING.get(), "wood/sapling/ancient");
        helper.assertTrue(BuiltInRegistries.BLOCK.getKey(TFAuraWoodBlocks.POTTED_ANCIENT_SAPLING.get())
            .equals(TerraFirmaAura.id("wood/potted_sapling/ancient")), "Potted sapling is not registered");
        assertItem(helper, TFAuraWoodBlocks.ANCIENT_LUMBER.get(), "wood/lumber/ancient");

        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            for (MetalForm form : MetalForm.values()) {
                assertItem(helper, TFAuraItems.metal(metal, form).get(),
                    "metal/" + form.path() + "/" + metal.getSerializedName());
            }
            helper.assertTrue(BuiltInRegistries.FLUID.containsKey(
                    id("tfc", "metal/" + metal.getSerializedName())),
                "Missing source fluid for " + metal.getSerializedName());
            helper.assertTrue(BuiltInRegistries.FLUID.containsKey(
                    id("tfc", "metal/flowing_" + metal.getSerializedName())),
                "Missing flowing fluid for " + metal.getSerializedName());
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            assertItem(helper, TFAuraItems.infusedIronPart(part).get(),
                "metal/" + part.path() + "/infused_iron");
        }
        for (AuraPlant plant : AuraPlant.VALUES) {
            assertBlockAndItem(helper, TFAuraBlocks.plant(plant).get(), plant.path());
        }
    }

    private static void assertBlockAndItem(GameTestHelper helper, Block block, String path) {
        helper.assertTrue(BuiltInRegistries.BLOCK.getKey(block).equals(TerraFirmaAura.id(path)),
            "Unexpected block registry key for " + path);
        assertItem(helper, block.asItem(), path);
    }

    private static void assertItem(GameTestHelper helper, Item item, String path) {
        helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).equals(TerraFirmaAura.id(path)),
            "Unexpected item registry key for " + path);
    }

    private static void assertInitialMagic(GameTestHelper helper, ServerLevel level) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final BlockPos pos = helper.absolutePos(new BlockPos(0, 0, 0));
        level.setBlockAndUpdate(pos, TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState());

        final Item fiber = item("naturesaura", "gold_fiber");
        final ItemStack held = new ItemStack(fiber);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        final PlayerInteractEvent.RightClickBlock event = new PlayerInteractEvent.RightClickBlock(
            player,
            InteractionHand.MAIN_HAND,
            pos,
            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
        );
        GoldenLeafEvents.onRightClickBlock(event);
        helper.assertTrue(event.isCanceled(), "The external gold fiber did not convert Ancient Leaves");
        helper.assertTrue(held.isEmpty(), "The external gold fiber was not consumed");
        helper.assertTrue(level.getBlockState(pos).is(TFAuraWoodBlocks.GOLDEN_LEAVES.get()),
            "Ancient Leaves did not become Golden Leaves");
        helper.assertTrue(level.getBlockState(pos).getValue(GoldenLeavesBlock.STAGE) == 0,
            "Golden Leaves did not start at stage zero");

        final RecipeHolder<?> powder = level.getRecipeManager().byKey(id("naturesaura", "gold_powder")).orElse(null);
        helper.assertTrue(powder != null && powder.value() instanceof QuernRecipe,
            "Gold Leaf cannot be ground in the TFC quern");
        final QuernRecipe quern = (QuernRecipe) powder.value();
        final ItemStack leaf = new ItemStack(item("naturesaura", "gold_leaf"));
        helper.assertTrue(quern.matches(leaf), "The quern rejects Gold Leaf");
        helper.assertTrue(quern.assemble(leaf).is(item("naturesaura", "gold_powder")),
            "The quern does not produce Gold Powder");
        helper.assertTrue(quern.assemble(leaf).getCount() == 2, "The quern does not return two Gold Powder");

        final CraftingInput brickInput = CraftingInput.of(2, 1, List.of(
            new ItemStack(fiber),
            new ItemStack(item("tfc", "rock/bricks/granite"))
        ));
        final RecipeHolder<CraftingRecipe> brick = level.getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, brickInput, level).orElse(null);
        helper.assertTrue(brick != null && brick.value().assemble(brickInput, level.registryAccess())
            .is(item("naturesaura", "gold_brick")), "Gold Brick cannot be crafted from external fiber and TFC bricks");
    }

    private static void assertAncientWoodChain(GameTestHelper helper, ServerLevel level, RecipeManagerView recipes) {
        final RecipeHolder<?> ritualHolder = recipes.get("naturesaura", "tree_ritual/ancient_sapling");
        helper.assertTrue(ritualHolder != null && ritualHolder.value() instanceof TreeRitualRecipe,
            "The ancient sapling tree ritual is missing");
        final TreeRitualRecipe ritual = (TreeRitualRecipe) ritualHolder.value();
        helper.assertTrue(ritual.saplingType.test(new ItemStack(TFAuraWoodBlocks.ANCIENT_SAPLING.get())),
            "The ancient sapling ritual rejects the TFAura sapling");
        final ItemStack ritualOutput = ritual.getResultItem(level.registryAccess());
        helper.assertTrue(ritualOutput.is(TFAuraWoodBlocks.ANCIENT_SAPLING.get().asItem()) && ritualOutput.getCount() == 2,
            "The ancient sapling ritual does not return two TFAura saplings");

        final RecipeHolder<?> lumberHolder = recipes.get("tfaura", "crafting/wood/lumber/ancient_from_logs");
        helper.assertTrue(lumberHolder != null, "The ancient lumber recipe is missing");
        final ItemStack lumber = lumberHolder.value().getResultItem(level.registryAccess());
        helper.assertTrue(lumber.is(TFAuraWoodBlocks.ANCIENT_LUMBER.get()) && lumber.getCount() == 8,
            "The ancient lumber recipe does not return eight lumber");
        helper.assertTrue(new ItemStack(TFAuraWoodBlocks.ANCIENT_LOG.get()).is(
                ItemTags.create(ResourceLocation.fromNamespaceAndPath("tfc", "ancient_logs"))),
            "Ancient logs are missing from the TFC ancient log tag");

        final CraftingInput planksInput = CraftingInput.of(2, 2, List.of(
            new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get()),
            new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get()),
            new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get()),
            new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get())
        ));
        final RecipeHolder<CraftingRecipe> planks = level.getRecipeManager()
            .getRecipeFor(RecipeType.CRAFTING, planksInput, level).orElse(null);
        helper.assertTrue(planks != null && planks.value().assemble(planksInput, level.registryAccess())
            .is(TFAuraWoodBlocks.ANCIENT_PLANKS.get().asItem()), "Ancient Lumber cannot be crafted into Ancient Planks");
    }

    private static void assertAltarMetals(GameTestHelper helper, RecipeManagerView recipes) {
        assertAltarMetal(helper, recipes, "altar/infused_iron", "tfc:metal/ingot/wrought_iron",
            "tfaura:metal/ingot/infused_iron", 15_000, 80);
        assertAltarMetal(helper, recipes, "altar/tainted_gold", "tfc:metal/ingot/gold",
            "tfaura:metal/ingot/tainted_gold", 3_000, 300);

        for (TFAuraMetal metal : new TFAuraMetal[]{TFAuraMetal.INFUSED_IRON, TFAuraMetal.TAINTED_GOLD}) {
            final String blockId = metal == TFAuraMetal.INFUSED_IRON
                ? "naturesaura:infused_iron_block" : "naturesaura:tainted_gold_block";
            final String blockRecipe = metal == TFAuraMetal.INFUSED_IRON
                ? "infused_iron_block" : "tainted_gold_block";
            final String ingotRecipe = metal == TFAuraMetal.INFUSED_IRON ? "infused_iron" : "tainted_gold";
            helper.assertTrue(recipes.get("naturesaura", blockRecipe) != null,
                "Missing compression recipe for " + metal.getSerializedName());
            helper.assertTrue(recipes.get("naturesaura", ingotRecipe) != null,
                "Missing decompression recipe for " + metal.getSerializedName());
            helper.assertTrue(BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(blockId)),
                "Missing Nature's Aura metal block for " + metal.getSerializedName());
        }
    }

    private static void assertAltarMetal(GameTestHelper helper, RecipeManagerView recipes, String path, String input,
                                         String output, int aura, int time) {
        final RecipeHolder<?> holder = recipes.get("naturesaura", path);
        helper.assertTrue(holder != null && holder.value() instanceof AltarRecipe, "Missing altar recipe " + path);
        final AltarRecipe recipe = (AltarRecipe) holder.value();
        helper.assertTrue(recipe.input.test(new ItemStack(item(input))), "Altar recipe " + path + " rejects its TFC input");
        helper.assertTrue(recipe.output.is(item(output)), "Altar recipe " + path + " has the wrong output");
        helper.assertTrue(recipe.aura == aura && recipe.time == time, "Altar recipe " + path + " changed its cost or time");
    }

    private static void assertEquipmentChain(GameTestHelper helper, ServerLevel level, RecipeManagerView recipes) {
        final ItemStack rod = new ItemStack(item("tfc", "wood/twig/oak"));
        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            if (equipment.isArmor()) {
                continue;
            }
            helper.assertTrue(recipes.get(equipment.recipeId().getNamespace(), equipment.recipeId().getPath()) != null,
                "Missing equipment recipe " + equipment.recipeId());
            final ItemStack head = new ItemStack(TFAuraItems.infusedIronPart(equipment.part()).get());
            final CraftingInput input = CraftingInput.of(1, 2, List.of(head, rod));
            final RecipeHolder<CraftingRecipe> assembled = level.getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, level).orElse(null);
            helper.assertTrue(assembled != null && assembled.value().assemble(input, level.registryAccess())
                .is(item(equipment.id())), "The infused iron tool cannot be assembled: " + equipment);
        }

        final List<RecipeHolder<WeldingRecipe>> welding = recipes.welding();
        for (InfusedIronEquipment equipment : InfusedIronEquipment.values()) {
            if (!equipment.isArmor()) {
                continue;
            }
            final Item armor = item(equipment.id());
            final List<WeldingRecipe> matches = welding.stream()
                .map(RecipeHolder::value)
                .filter(recipe -> recipe.getResultItem(level.registryAccess()).is(armor))
                .toList();
            helper.assertTrue(matches.size() == 1, "Missing or duplicate armor welding recipe for " + equipment);
            final WeldingRecipe recipe = matches.getFirst();
            helper.assertTrue(recipe.getFirstInput().test(new ItemStack(
                TFAuraItems.infusedIronPart(equipment.part()).get())), "The armor welding rejects the unfinished piece");
            helper.assertTrue(recipe.getSecondInput().test(new ItemStack(
                TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, equipment.weldingSheet()).get())),
                "The armor welding rejects its sheet");
            helper.assertTrue(level.getRecipeManager().byKey(equipment.recipeId()).isEmpty(),
                "The direct armor crafting recipe is still loaded for " + equipment);
        }

        for (InfusedIronPart part : InfusedIronPart.values()) {
            if (!part.isTool()) {
                continue;
            }
            final ItemStack input = new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON,
                part == InfusedIronPart.SWORD_BLADE ? MetalForm.DOUBLE_INGOT : MetalForm.INGOT).get());
            helper.assertTrue(AnvilRecipe.getAll(level, input, TFAuraMetal.INFUSED_IRON.anvilTier()).stream()
                .anyMatch(recipe -> recipe.value().getResultItem(level.registryAccess())
                    .is(TFAuraItems.infusedIronPart(part).get())),
                "The infused iron part cannot be forged: " + part);
        }
    }

    private static void assertAuraDevices(GameTestHelper helper, RecipeManagerView recipes) {
        for (String device : new String[]{
            "flower_generator", "moss_generator", "projectile_generator", "range_visualizer",
            "aura_timer", "aura_cache", "animal_container", "hopper_upgrade", "slime_split_generator"
        }) {
            helper.assertTrue(recipes.get("naturesaura", device) != null, "Missing in-scope aura device recipe " + device);
        }
        helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(TFCPlantBoostEffect.NAME),
            "TFAura plant boost is not registered");
        helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(TFCPlantDecayEffect.NAME),
            "TFAura plant decay is not registered");
        helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(TFCAnimalBreedingEffect.NAME),
            "TFAura animal breeding is not registered");
        helper.assertTrue(NaturesAuraAPI.DRAIN_SPOT_EFFECTS.containsKey(TFCAngerEffect.NAME),
            "TFAura anger is not registered");
        helper.assertTrue(NaturesAuraAPI.EFFECT_POWDERS.get(TFCPlantBoostEffect.NAME) == 0x7BE65A,
            "The plant boost effect powder color changed");
        helper.assertTrue(NaturesAuraAPI.EFFECT_POWDERS.get(TFCPlantDecayEffect.NAME) == 0x72624D,
            "The plant decay effect powder color changed");
    }

    private static void assertTfauraRecipesResolve(GameTestHelper helper, ServerLevel level) {
        final Set<ResourceLocation> checked = new java.util.HashSet<>();
        for (RecipeHolder<?> holder : level.getRecipeManager().getOrderedRecipes()) {
            final boolean inScope = holder.id().getNamespace().equals(TerraFirmaAura.MOD_ID)
                || (holder.id().getNamespace().equals("naturesaura")
                    && RecipeScope.entries().containsKey(holder.id().getPath())
                    && RecipeScope.entries().get(holder.id().getPath()).kind() == RecipeScope.Kind.REPLACE);
            if (!inScope || !checked.add(holder.id())) {
                continue;
            }
            final ItemStack result = holder.value().getResultItem(level.registryAccess());
            for (Ingredient ingredient : holder.value().getIngredients()) {
                if (ingredient == Ingredient.EMPTY) {
                    continue;
                }
                helper.assertTrue(ingredient.getItems().length > 0,
                    "Recipe " + holder.id() + " has an empty or unknown ingredient tag");
                helper.assertTrue(result.isEmpty() || Arrays.stream(ingredient.getItems())
                        .anyMatch(candidate -> !ItemStack.isSameItemSameComponents(result, candidate)),
                    "Recipe " + holder.id() + " requires its own output");
                for (ItemStack stack : ingredient.getItems()) {
                    helper.assertTrue(!OUT_OF_SCOPE_ITEMS.contains(BuiltInRegistries.ITEM.getKey(stack.getItem())),
                        "Recipe " + holder.id() + " requires out-of-scope " + BuiltInRegistries.ITEM.getKey(stack.getItem()));
                }
            }
            if (!result.isEmpty()) {
                helper.assertTrue(!OUT_OF_SCOPE_ITEMS.contains(BuiltInRegistries.ITEM.getKey(result.getItem())),
                    "Recipe " + holder.id() + " produces out-of-scope " + BuiltInRegistries.ITEM.getKey(result.getItem()));
            }
        }
        for (String id : new String[]{
            "naturesaura:gold_fiber", "naturesaura:gold_powder", "naturesaura:gold_brick",
            "naturesaura:tree_ritual/ancient_sapling", "naturesaura:altar/infused_iron",
            "naturesaura:infused_pickaxe", "tfaura:welding/metal/helmet/infused_iron"
        }) {
            helper.assertTrue(level.getRecipeManager().byKey(ResourceLocation.parse(id)).isPresent(),
                "The integration chain is missing " + id);
        }
    }

    private static void assertAuraPlantsPersist(ServerLevel level, BlockPos support) {
        final Block plant = TFAuraBlocks.plant(AuraPlant.AURA_BLOOM).get();
        level.setBlockAndUpdate(support, Blocks.DIRT.defaultBlockState());
        final BlockPos processedPos = support.above();
        level.setBlockAndUpdate(processedPos, plant.defaultBlockState());
        final AuraPlantBlockEntity processed = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
        processed.markNaturallyGenerated();
        processed.serverTick();
        final CompoundTag processedSaved = processed.saveWithFullMetadata(level.registryAccess());
        if (!processedSaved.getBoolean("natural") || !processedSaved.getBoolean("supplied")) {
            throw new IllegalStateException("A processed aura plant did not save its natural and supplied flags");
        }

        final int beforeReload = auraAround(level, processedPos);
        level.setBlockAndUpdate(processedPos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(processedPos, plant.defaultBlockState());
        final AuraPlantBlockEntity reloaded = (AuraPlantBlockEntity) level.getBlockEntity(processedPos);
        reloaded.loadWithComponents(processedSaved, level.registryAccess());
        reloaded.serverTick();
        if (auraAround(level, processedPos) != beforeReload) {
            throw new IllegalStateException("A processed aura plant supplied aura again after reloading");
        }

        final BlockPos pendingPos = support.above(3);
        level.setBlockAndUpdate(support.above(2), Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(pendingPos, plant.defaultBlockState());
        final AuraPlantBlockEntity pending = (AuraPlantBlockEntity) level.getBlockEntity(pendingPos);
        pending.markNaturallyGenerated();
        final CompoundTag pendingSaved = pending.saveWithFullMetadata(level.registryAccess());
        if (!pendingSaved.getBoolean("natural") || pendingSaved.getBoolean("supplied")) {
            throw new IllegalStateException("A pending aura plant saved the wrong flags");
        }
        level.setBlockAndUpdate(pendingPos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pendingPos, plant.defaultBlockState());
        final AuraPlantBlockEntity pendingReloaded = (AuraPlantBlockEntity) level.getBlockEntity(pendingPos);
        pendingReloaded.loadWithComponents(pendingSaved, level.registryAccess());
        final int beforePending = auraAround(level, pendingPos);
        pendingReloaded.serverTick();
        if (auraAround(level, pendingPos) - beforePending != GENERATED_AURA) {
            throw new IllegalStateException("A pending aura plant did not supply once after reloading");
        }
        final CompoundTag pendingAfter = pendingReloaded.saveWithFullMetadata(level.registryAccess());
        if (!pendingAfter.getBoolean("supplied")) {
            throw new IllegalStateException("A pending aura plant did not save its supplied flag");
        }
        pendingReloaded.serverTick();
        if (auraAround(level, pendingPos) != beforePending + GENERATED_AURA) {
            throw new IllegalStateException("A processed pending aura plant supplied aura again");
        }
    }

    private static void assertAncientLeavesPersist(ServerLevel level, BlockPos logPos) {
        final BlockState ancient = TFAuraWoodBlocks.ANCIENT_LEAVES.get().defaultBlockState();
        level.setBlockAndUpdate(logPos, TFAuraWoodBlocks.ANCIENT_LOG.get().defaultBlockState());
        final BlockPos leafPos = logPos.above();
        level.setBlockAndUpdate(leafPos, ancient);
        final AncientLeavesBlockEntity leaves = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
        leaves.getAuraContainer().drainAura(500, false);
        leaves.getAuraContainer().drainAura(500, false);
        final CompoundTag saved = leaves.getUpdateTag(level.registryAccess());
        if (saved.getInt("aura") != 1_000) {
            throw new IllegalStateException("The ancient leaves update tag did not contain the drained aura");
        }
        level.setBlockAndUpdate(leafPos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(leafPos, ancient);
        final AncientLeavesBlockEntity reloaded = (AncientLeavesBlockEntity) level.getBlockEntity(leafPos);
        reloaded.loadWithComponents(saved, level.registryAccess());
        if (reloaded.getAuraContainer().getStoredAura() != 1_000) {
            throw new IllegalStateException("The ancient leaves aura was regenerated or lost on reload");
        }
        if (reloaded.getUpdatePacket() == null) {
            throw new IllegalStateException("The ancient leaves do not produce a client sync packet");
        }
        reloaded.serverTick();
        if (!level.getBlockState(leafPos).is(TFAuraWoodBlocks.ANCIENT_LEAVES.get())) {
            throw new IllegalStateException("Ancient leaves decayed while they still held aura");
        }
    }

    private static void assertSaplingPersists(ServerLevel level, BlockPos support) {
        level.setBlockAndUpdate(support, Blocks.GRASS_BLOCK.defaultBlockState());
        final BlockPos pos = support.above();
        level.setBlock(pos, TFAuraWoodBlocks.ANCIENT_SAPLING.get().defaultBlockState(), 3);
        final AncientSaplingBlockEntity sapling = level.getBlockEntity(pos, TFAuraBlockEntities.TICK_COUNTER.get()).orElse(null);
        if (sapling == null) {
            throw new IllegalStateException("The ancient sapling is missing its growth counter");
        }
        sapling.increaseCounter(1_234L);
        final long lastUpdate = sapling.getLastUpdateTick();
        final CompoundTag saved = new CompoundTag();
        sapling.saveAdditional(saved, level.registryAccess());
        final AncientSaplingBlockEntity loaded = new AncientSaplingBlockEntity(pos, sapling.getBlockState());
        loaded.loadAdditional(saved, level.registryAccess());
        if (loaded.getLastUpdateTick() != lastUpdate) {
            throw new IllegalStateException("The ancient sapling growth time was not saved");
        }
    }

    private static void assertCropPersists(ServerLevel level, BlockPos pos) {
        final CropBlock crop = (CropBlock) TFCBlocks.CROPS.get(Crop.WHEAT).get();
        level.setBlockAndUpdate(pos, crop.defaultBlockState());
        final CropBlockEntity entity = level.getBlockEntity(pos, TFCBlockEntities.CROP.get()).orElse(null);
        if (entity == null) {
            throw new IllegalStateException("The TFC crop did not create its block entity");
        }
        entity.setGrowth(0.35F);
        entity.setYield(0.2F);
        entity.setLastGrowthTick(1_234L);
        final CompoundTag saved = entity.saveWithFullMetadata(level.registryAccess());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, crop.defaultBlockState());
        final CropBlockEntity reloaded = level.getBlockEntity(pos, TFCBlockEntities.CROP.get()).orElse(null);
        if (reloaded == null) {
            throw new IllegalStateException("The TFC crop did not create a reloaded block entity");
        }
        reloaded.loadWithComponents(saved, level.registryAccess());
        if (Math.abs(reloaded.getGrowth() - 0.35F) > 0.0001F
            || Math.abs(reloaded.getYield() - 0.2F) > 0.0001F
            || reloaded.getLastGrowthTick() != 1_234L) {
            throw new IllegalStateException("The TFC crop growth state was not saved");
        }
    }

    private static void assertChestPersists(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        final ChestBlockEntity chest = (ChestBlockEntity) level.getBlockEntity(pos);
        chest.setItem(0, new ItemStack(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, MetalForm.INGOT).get()));
        chest.setItem(1, new ItemStack(TFAuraItems.metal(TFAuraMetal.TAINTED_GOLD, MetalForm.INGOT).get()));
        chest.setItem(2, new ItemStack(TFAuraWoodBlocks.ANCIENT_LUMBER.get(), 8));
        chest.setItem(3, new ItemStack(item("naturesaura", "gold_powder"), 2));
        final CompoundTag saved = chest.saveWithFullMetadata(level.registryAccess());

        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        final ChestBlockEntity reloaded = (ChestBlockEntity) level.getBlockEntity(pos);
        reloaded.loadWithComponents(saved, level.registryAccess());
        if (!reloaded.getItem(0).is(TFAuraItems.metal(TFAuraMetal.INFUSED_IRON, MetalForm.INGOT).get())
            || !reloaded.getItem(1).is(TFAuraItems.metal(TFAuraMetal.TAINTED_GOLD, MetalForm.INGOT).get())
            || !reloaded.getItem(2).is(TFAuraWoodBlocks.ANCIENT_LUMBER.get())
            || reloaded.getItem(2).getCount() != 8
            || !reloaded.getItem(3).is(item("naturesaura", "gold_powder"))
            || reloaded.getItem(3).getCount() != 2) {
            throw new IllegalStateException("Processed materials were not saved in the chest");
        }
    }

    private static int auraAround(ServerLevel level, BlockPos center) {
        final int[] total = {0};
        IAuraChunk.getSpotsInArea(level, center, AURA_MEASURE_RADIUS, (pos, amount) -> total[0] += amount);
        return total[0];
    }

    private static Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.get(id(namespace, path));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static Item item(ResourceLocation id) {
        return BuiltInRegistries.ITEM.get(id);
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    /**
     * Small view over the recipe manager so the integration assertions stay one expression per link.
     */
    private record RecipeManagerView(ServerLevel level) {
        private RecipeHolder<?> get(String namespace, String path) {
            return level.getRecipeManager().byKey(id(namespace, path)).orElse(null);
        }

        private List<RecipeHolder<WeldingRecipe>> welding() {
            return new ArrayList<>(level.getRecipeManager().getAllRecipesFor(TFCRecipeTypes.WELDING.get()));
        }
    }
}
