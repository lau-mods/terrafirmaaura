package net.claustra01.tfaura.recipe;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Classification of every Nature's Aura 41.10 recipe; see docs/recipe-scope.md. */
public final class RecipeScope {
    public enum Kind { REPLACE, DISABLE, KEEP, OUT_OF_SCOPE }

    public record Entry(Kind kind, String reason) {
    }

    private static final String CLASSIFICATION = """
altar/amethyst	KEEP	Nature's Aura definition retained
altar/arrow	KEEP	Nature's Aura definition retained
altar/blaze	KEEP	Nature's Aura definition retained
altar/bone	KEEP	Nature's Aura definition retained
altar/breath	KEEP	Nature's Aura definition retained
altar/chorus	KEEP	Nature's Aura definition retained
altar/coal	KEEP	Nature's Aura definition retained
altar/crimson_fungus	KEEP	Nature's Aura definition retained
altar/egg	REPLACE	TFC material compatibility (F-011)
altar/ender_pearl	KEEP	Nature's Aura definition retained
altar/fermented	KEEP	Nature's Aura definition retained
altar/ghast_tear	KEEP	Nature's Aura definition retained
altar/gilded_blackstone	KEEP	Nature's Aura definition retained
altar/glowstone	KEEP	Nature's Aura definition retained
altar/gold_powder	DISABLE	Gold powder moved to the TFC quern (F-011)
altar/infused_iron	REPLACE	TFAura altar metals and compression (F-007)
altar/infused_iron_block	REPLACE	TFAura altar metals and compression (F-007)
altar/infused_stone	REPLACE	TFC material compatibility (F-011)
altar/lead	KEEP	Nature's Aura definition retained
altar/leather	KEEP	Nature's Aura definition retained
altar/milk	KEEP	Nature's Aura definition retained
altar/mud	KEEP	Nature's Aura definition retained
altar/nether_wart	KEEP	Nature's Aura definition retained
altar/nether_wart_crushing	KEEP	Nature's Aura definition retained
altar/potato	KEEP	Nature's Aura definition retained
altar/prismarine	KEEP	Nature's Aura definition retained
altar/prismarine_crystal	KEEP	Nature's Aura definition retained
altar/rabbit_foot	KEEP	Nature's Aura definition retained
altar/sand	REPLACE	TFC material compatibility (F-011)
altar/soul_sand	KEEP	Nature's Aura definition retained
altar/soul_sand_crushing	KEEP	Nature's Aura definition retained
altar/sugar	KEEP	Nature's Aura definition retained
altar/tainted_gold	REPLACE	TFAura altar metals and compression (F-007)
altar/tainted_gold_block	REPLACE	TFAura altar metals and compression (F-007)
altar/warped_fungus	KEEP	Nature's Aura definition retained
altar/water	REPLACE	TFC material compatibility (F-011)
ancient_bark	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_planks	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_planks_from_bark	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_slab	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_stairs	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_stick	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
animal_container	REPLACE	TFC material compatibility (F-011)
animal_generator	DISABLE	TFC animal spawning conflict (F-016)
animal_spawner	DISABLE	TFC animal system conflict (F-016)
animal_spawner/armadillo	DISABLE	TFC animal system conflict (F-016)
animal_spawner/axolotl	DISABLE	TFC animal system conflict (F-016)
animal_spawner/bat	DISABLE	TFC animal system conflict (F-016)
animal_spawner/bee	DISABLE	TFC animal system conflict (F-016)
animal_spawner/blaze	DISABLE	TFC animal system conflict (F-016)
animal_spawner/bogged	DISABLE	TFC animal system conflict (F-016)
animal_spawner/breeze	DISABLE	TFC animal system conflict (F-016)
animal_spawner/camel	DISABLE	TFC animal system conflict (F-016)
animal_spawner/cat	DISABLE	TFC animal system conflict (F-016)
animal_spawner/cave_spider	DISABLE	TFC animal system conflict (F-016)
animal_spawner/chicken	DISABLE	TFC animal system conflict (F-016)
animal_spawner/cow	DISABLE	TFC animal system conflict (F-016)
animal_spawner/creeper	DISABLE	TFC animal system conflict (F-016)
animal_spawner/dolphin	DISABLE	TFC animal system conflict (F-016)
animal_spawner/donkey	DISABLE	TFC animal system conflict (F-016)
animal_spawner/enderman	DISABLE	TFC animal system conflict (F-016)
animal_spawner/endermite	DISABLE	TFC animal system conflict (F-016)
animal_spawner/fox	DISABLE	TFC animal system conflict (F-016)
animal_spawner/frog	DISABLE	TFC animal system conflict (F-016)
animal_spawner/ghast	DISABLE	TFC animal system conflict (F-016)
animal_spawner/glow_squid	DISABLE	TFC animal system conflict (F-016)
animal_spawner/goat	DISABLE	TFC animal system conflict (F-016)
animal_spawner/guardian	DISABLE	TFC animal system conflict (F-016)
animal_spawner/hoglin	DISABLE	TFC animal system conflict (F-016)
animal_spawner/horse	DISABLE	TFC animal system conflict (F-016)
animal_spawner/husk	DISABLE	TFC animal system conflict (F-016)
animal_spawner/llama	DISABLE	TFC animal system conflict (F-016)
animal_spawner/magma_cube	DISABLE	TFC animal system conflict (F-016)
animal_spawner/mooshroom	DISABLE	TFC animal system conflict (F-016)
animal_spawner/mule	DISABLE	TFC animal system conflict (F-016)
animal_spawner/ocelot	DISABLE	TFC animal system conflict (F-016)
animal_spawner/panda	DISABLE	TFC animal system conflict (F-016)
animal_spawner/parrot	DISABLE	TFC animal system conflict (F-016)
animal_spawner/phantom	DISABLE	TFC animal system conflict (F-016)
animal_spawner/pig	DISABLE	TFC animal system conflict (F-016)
animal_spawner/piglin	DISABLE	TFC animal system conflict (F-016)
animal_spawner/piglin_brute	DISABLE	TFC animal system conflict (F-016)
animal_spawner/polar_bear	DISABLE	TFC animal system conflict (F-016)
animal_spawner/rabbit	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_black	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_blue	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_brown	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_cyan	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_gray	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_green	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_light_blue	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_light_gray	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_lime	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_magenta	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_orange	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_pink	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_purple	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_red	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_white	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sheep_yellow	DISABLE	TFC animal system conflict (F-016)
animal_spawner/shulker	DISABLE	TFC animal system conflict (F-016)
animal_spawner/silverfish	DISABLE	TFC animal system conflict (F-016)
animal_spawner/skeleton	DISABLE	TFC animal system conflict (F-016)
animal_spawner/slime	DISABLE	TFC animal system conflict (F-016)
animal_spawner/sniffer	DISABLE	TFC animal system conflict (F-016)
animal_spawner/spider	DISABLE	TFC animal system conflict (F-016)
animal_spawner/squid	DISABLE	TFC animal system conflict (F-016)
animal_spawner/stray	DISABLE	TFC animal system conflict (F-016)
animal_spawner/strider	DISABLE	TFC animal system conflict (F-016)
animal_spawner/tadpole	DISABLE	TFC animal system conflict (F-016)
animal_spawner/turtle	DISABLE	TFC animal system conflict (F-016)
animal_spawner/witch	DISABLE	TFC animal system conflict (F-016)
animal_spawner/wither_skeleton	DISABLE	TFC animal system conflict (F-016)
animal_spawner/wolf	DISABLE	TFC animal system conflict (F-016)
animal_spawner/zoglin	DISABLE	TFC animal system conflict (F-016)
animal_spawner/zombie	DISABLE	TFC animal system conflict (F-016)
animal_spawner/zombified_piglin	DISABLE	TFC animal system conflict (F-016)
aura_cache	REPLACE	TFC material compatibility (F-011)
aura_detector	KEEP	Nature's Aura definition retained
aura_timer	REPLACE	TFC material compatibility (F-011)
aura_trove	OUT_OF_SCOPE	Depends on Offering Table output
auto_crafter	OUT_OF_SCOPE	Depends on Offering Table output
blast_furnace_booster	DISABLE	TFC heating conflict (F-016)
book	KEEP	Nature's Aura definition retained
bottle_two_the_rebottling	REPLACE	TFC material compatibility (F-011)
calling_spirit	REPLACE	TFC material compatibility (F-011)
cave_finder	OUT_OF_SCOPE	Depends on Offering Table output
chorus_generator	OUT_OF_SCOPE	Depends on Offering Table output
chunk_loader	KEEP	Nature's Aura definition retained
color_changer	OUT_OF_SCOPE	Depends on Offering Table output
crimson_meal	KEEP	Nature's Aura definition retained
death_ring	OUT_OF_SCOPE	Depends on Offering Table output
depth_axe	OUT_OF_SCOPE	Sky/Depth chain
depth_chest	OUT_OF_SCOPE	Sky/Depth chain
depth_helmet	OUT_OF_SCOPE	Sky/Depth chain
depth_hoe	OUT_OF_SCOPE	Sky/Depth chain
depth_ingot	OUT_OF_SCOPE	Sky/Depth chain
depth_ingot_block	OUT_OF_SCOPE	Sky/Depth chain
depth_ingot_creation	OUT_OF_SCOPE	Sky/Depth chain
depth_pants	OUT_OF_SCOPE	Sky/Depth chain
depth_pickaxe	OUT_OF_SCOPE	Sky/Depth chain
depth_shoes	OUT_OF_SCOPE	Sky/Depth chain
depth_shovel	OUT_OF_SCOPE	Sky/Depth chain
depth_sword	OUT_OF_SCOPE	Sky/Depth chain
dimension_rail_end	OUT_OF_SCOPE	Depends on Offering Table output
dimension_rail_nether	OUT_OF_SCOPE	Depends on Offering Table output
dimension_rail_overworld	OUT_OF_SCOPE	Depends on Offering Table output
end_city_finder	KEEP	Nature's Aura definition retained
ender_access	KEEP	Nature's Aura definition retained
ender_crate	KEEP	Nature's Aura definition retained
farming_stencil	REPLACE	TFC material compatibility (F-011)
field_creator	OUT_OF_SCOPE	Depends on Offering Table output
firework_generator	OUT_OF_SCOPE	Depends on Offering Table output
flower_generator	REPLACE	TFC material compatibility (F-011)
fortress_finder	KEEP	Nature's Aura definition retained
generator_limit_remover	OUT_OF_SCOPE	Depends on Offering Table output
gold_brick	REPLACE	TFC rock bricks (F-011)
gold_fiber	KEEP	Nature's Aura fiber recipe retained (F-004)
gold_nether_brick	KEEP	Nature's Aura definition retained
gold_powder	REPLACE	TFC quern processing (F-011)
grated_chute	REPLACE	TFC material compatibility (F-011)
hopper_upgrade	REPLACE	TFC material compatibility (F-011)
infused_axe	REPLACE	TFC equipment forging (F-008)
infused_brick	KEEP	Nature's Aura definition retained
infused_brick_slab	KEEP	Nature's Aura definition retained
infused_brick_stairs	KEEP	Nature's Aura definition retained
infused_chest	REPLACE	TFC equipment forging (F-008)
infused_helmet	REPLACE	TFC equipment forging (F-008)
infused_hoe	REPLACE	TFC equipment forging (F-008)
infused_iron	REPLACE	TFAura altar metals and compression (F-007)
infused_iron_block	REPLACE	TFAura altar metals and compression (F-007)
infused_pants	REPLACE	TFC equipment forging (F-008)
infused_pickaxe	REPLACE	TFC equipment forging (F-008)
infused_shoes	REPLACE	TFC equipment forging (F-008)
infused_shovel	REPLACE	TFC equipment forging (F-008)
infused_slab	KEEP	Nature's Aura definition retained
infused_stairs	KEEP	Nature's Aura definition retained
infused_sword	REPLACE	TFC equipment forging (F-008)
item_distributor	REPLACE	TFC material compatibility (F-011)
light_staff	OUT_OF_SCOPE	Depends on Offering Table output
loot_finder	OUT_OF_SCOPE	Depends on Offering Table output
lower_limiter	OUT_OF_SCOPE	Depends on Offering Table output
moss_generator	REPLACE	TFC material compatibility (F-011)
mover_cart	OUT_OF_SCOPE	Depends on Offering Table output
netherite_finder	OUT_OF_SCOPE	Depends on Offering Table output
oak_generator	DISABLE	TFC tree growth conflict (F-016)
offering/clock_hand	OUT_OF_SCOPE	Offering Table chain
offering/sky_ingot	OUT_OF_SCOPE	Offering Table chain
offering/sky_ingot_from_gold	OUT_OF_SCOPE	Offering Table chain
offering/token_euphoria	OUT_OF_SCOPE	Offering Table chain
offering/token_grief	OUT_OF_SCOPE	Offering Table chain
offering/token_rage	OUT_OF_SCOPE	Offering Table chain
offering/token_terror	OUT_OF_SCOPE	Offering Table chain
offering_table	OUT_OF_SCOPE	Offering Table chain
outpost_finder	KEEP	Nature's Aura definition retained
pet_reviver	OUT_OF_SCOPE	Depends on Offering Table output
pickup_stopper	REPLACE	TFC material compatibility (F-011)
placer	REPLACE	TFC material compatibility (F-011)
potion_generator	OUT_OF_SCOPE	Depends on Offering Table output
powder_placer	KEEP	Nature's Aura definition retained
projectile_generator	REPLACE	TFC material compatibility (F-011)
range_visualizer	REPLACE	TFC material compatibility (F-011)
rf_converter	OUT_OF_SCOPE	Offering Table output dependent device
shockwave_creator	OUT_OF_SCOPE	Depends on Offering Table output
sky_axe	OUT_OF_SCOPE	Sky/Depth chain
sky_chest	OUT_OF_SCOPE	Sky/Depth chain
sky_helmet	OUT_OF_SCOPE	Sky/Depth chain
sky_hoe	OUT_OF_SCOPE	Sky/Depth chain
sky_ingot	OUT_OF_SCOPE	Sky/Depth chain
sky_ingot_block	OUT_OF_SCOPE	Sky/Depth chain
sky_pants	OUT_OF_SCOPE	Sky/Depth chain
sky_pickaxe	OUT_OF_SCOPE	Sky/Depth chain
sky_shoes	OUT_OF_SCOPE	Sky/Depth chain
sky_shovel	OUT_OF_SCOPE	Sky/Depth chain
sky_sword	OUT_OF_SCOPE	Sky/Depth chain
slime_split_generator	REPLACE	TFC material compatibility (F-011)
snow_creator	DISABLE	TFC world and weather system conflict (F-016)
spawn_lamp	OUT_OF_SCOPE	Depends on Offering Table output
spring	OUT_OF_SCOPE	Offering Table output dependent device
tainted_gold	REPLACE	TFAura altar metals and compression (F-007)
tainted_gold_block	REPLACE	TFAura altar metals and compression (F-007)
time_changer	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/ancient_sapling	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/animal_powder	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/break_prevention	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/cache_powder	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/conversion_catalyst	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/crushing_catalyst	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/eye	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/eye_improved	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/furnace_heater	DISABLE	TFC heating conflict (F-016)
tree_ritual/nature_altar	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/nether_grass_powder	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/ore_spawn_powder	DISABLE	TFC ore generation conflict (F-016)
tree_ritual/plant_powder	OUT_OF_SCOPE	Depends on Offering Table output
tree_ritual/token_anger	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/token_fear	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/token_joy	REPLACE	TFC saplings and materials (F-010, F-011)
tree_ritual/token_sorrow	REPLACE	TFC saplings and materials (F-010, F-011)
weather_changer	DISABLE	TFC world and weather system conflict (F-016)
wood_stand	KEEP	Nature's Aura definition retained
""";

    private static final Map<String, Entry> ENTRIES = parse();

    private RecipeScope() {
    }

    public static Map<String, Entry> entries() {
        return ENTRIES;
    }

    private static Map<String, Entry> parse() {
        final Map<String, Entry> entries = new LinkedHashMap<>();
        for (String line : CLASSIFICATION.split("\n")) {
            final String[] parts = line.split("\t", 3);
            entries.put(parts[0], new Entry(Kind.valueOf(parts[1]), parts[2]));
        }
        return Collections.unmodifiableMap(entries);
    }
}
