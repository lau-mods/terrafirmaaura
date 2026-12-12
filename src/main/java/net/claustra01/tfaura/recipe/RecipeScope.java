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
altar/arrow	OUT_OF_SCOPE	Requires conversion_catalyst
altar/blaze	KEEP	Nature's Aura definition retained
altar/bone	KEEP	Nature's Aura definition retained
altar/breath	OUT_OF_SCOPE	Requires conversion_catalyst
altar/chorus	OUT_OF_SCOPE	Requires conversion_catalyst
altar/coal	OUT_OF_SCOPE	Requires conversion_catalyst
altar/crimson_fungus	OUT_OF_SCOPE	Requires conversion_catalyst
altar/egg	OUT_OF_SCOPE	Requires conversion_catalyst
altar/ender_pearl	OUT_OF_SCOPE	Requires conversion_catalyst
altar/fermented	OUT_OF_SCOPE	Requires conversion_catalyst
altar/ghast_tear	OUT_OF_SCOPE	Requires conversion_catalyst
altar/gilded_blackstone	OUT_OF_SCOPE	Requires conversion_catalyst
altar/glowstone	KEEP	Nature's Aura definition retained
altar/gold_powder	DISABLE	Gold powder moved to the TFC quern (F-011)
altar/infused_iron	REPLACE	TFAura altar metals and compression (F-007)
altar/infused_iron_block	REPLACE	TFAura altar metals and compression (F-007)
altar/infused_stone	REPLACE	TFC material compatibility (F-011)
altar/lead	OUT_OF_SCOPE	Requires conversion_catalyst
altar/leather	OUT_OF_SCOPE	Requires conversion_catalyst
altar/milk	OUT_OF_SCOPE	Requires conversion_catalyst
altar/mud	KEEP	Nature's Aura definition retained
altar/nether_wart	OUT_OF_SCOPE	Requires conversion_catalyst
altar/nether_wart_crushing	KEEP	Nature's Aura definition retained
altar/potato	OUT_OF_SCOPE	Requires conversion_catalyst
altar/prismarine	OUT_OF_SCOPE	Requires conversion_catalyst
altar/prismarine_crystal	OUT_OF_SCOPE	Requires conversion_catalyst
altar/rabbit_foot	OUT_OF_SCOPE	Requires conversion_catalyst
altar/sand	REPLACE	TFC material compatibility (F-011)
altar/soul_sand	OUT_OF_SCOPE	Requires conversion_catalyst
altar/soul_sand_crushing	KEEP	Nature's Aura definition retained
altar/sugar	KEEP	Nature's Aura definition retained
altar/tainted_gold	REPLACE	TFAura altar metals and compression (F-007)
altar/tainted_gold_block	REPLACE	TFAura altar metals and compression (F-007)
altar/warped_fungus	OUT_OF_SCOPE	Requires conversion_catalyst
altar/water	OUT_OF_SCOPE	Requires conversion_catalyst
ancient_bark	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_planks	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_planks_from_bark	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_slab	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_stairs	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
ancient_stick	DISABLE	Ancient Wood replaced by TFAura wood (F-001)
animal_container	REPLACE	TFC material compatibility (F-011)
animal_generator	DISABLE	TFC animal spawning conflict (F-016)
animal_spawner	OUT_OF_SCOPE	Requires sky_ingot, token_euphoria
animal_spawner/armadillo	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/axolotl	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/bat	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/bee	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/blaze	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/bogged	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/breeze	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/camel	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/cat	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/cave_spider	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/chicken	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/cow	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/creeper	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/dolphin	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/donkey	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/enderman	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/endermite	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/fox	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/frog	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/ghast	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/glow_squid	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/goat	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/guardian	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/hoglin	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/horse	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/husk	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/llama	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/magma_cube	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/mooshroom	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/mule	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/ocelot	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/panda	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/parrot	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/phantom	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/pig	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/piglin	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/piglin_brute	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/polar_bear	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/rabbit	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_black	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_blue	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_brown	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_cyan	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_gray	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_green	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_light_blue	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_light_gray	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_lime	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_magenta	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_orange	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_pink	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_purple	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_red	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_white	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sheep_yellow	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/shulker	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/silverfish	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/skeleton	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/slime	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/sniffer	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/spider	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/squid	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/stray	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/strider	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/tadpole	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/turtle	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/witch	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/wither_skeleton	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/wolf	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/zoglin	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/zombie	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
animal_spawner/zombified_piglin	OUT_OF_SCOPE	Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria
aura_cache	REPLACE	TFC material compatibility (F-011)
aura_detector	KEEP	Nature's Aura definition retained
aura_timer	REPLACE	TFC material compatibility (F-011)
aura_trove	OUT_OF_SCOPE	Depends on Offering Table output
auto_crafter	OUT_OF_SCOPE	Depends on Offering Table output
blast_furnace_booster	OUT_OF_SCOPE	Requires token_terror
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
snow_creator	OUT_OF_SCOPE	Requires sky_ingot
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
weather_changer	OUT_OF_SCOPE	Requires token_euphoria, token_terror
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
