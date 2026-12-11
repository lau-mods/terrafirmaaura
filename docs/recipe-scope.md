# Nature's Aura Recipe Scope

Nature's Aura 41.10 contains 241 recipes. Every recipe ID is classified once. Precedence follows the milestone: the explicit DISABLE devices and REPLACE entries are applied first, then the Offering Table chain is marked OUT_OF_SCOPE, and every remaining recipe stays KEEP.

| Class | Count |
| --- | ---: |
| REPLACE | 48 |
| DISABLE | 87 |
| KEEP | 45 |
| OUT_OF_SCOPE | 61 |

## Boundaries

- REPLACE: TFC materials, TFAura woods and metals, or TFC processing replace the Nature's Aura input.
- DISABLE: TFC geology, biology, weather, heating, or acquisition routes conflict with the listed recipe.
- KEEP: Nature's Aura definition is retained. No TFAura override exists for these IDs.
- OUT_OF_SCOPE: the Offering Table itself, every offering recipe, Sky/Depth generation, equipment and
  compression, Energetic Aura Forge, Everlasting Spring, and recipes that consume their outputs.
- `naturesaura:gold_fiber` stays KEEP: F-004 leaves the Nature's Aura fiber recipe untouched.
- The Altar of Birthing recipes are DISABLE even though they consume Sky Ingots, because the milestone
  names the device as a target conflict.

## Classification

| Recipe ID | Class | Reason |
| --- | --- | --- |
| `naturesaura:altar/amethyst` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/arrow` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/blaze` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/bone` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/breath` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/chorus` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/coal` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/crimson_fungus` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/egg` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:altar/ender_pearl` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/fermented` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/ghast_tear` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/gilded_blackstone` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/glowstone` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/gold_powder` | DISABLE | Gold powder moved to the TFC quern (F-011) |
| `naturesaura:altar/infused_iron` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/infused_iron_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/infused_stone` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:altar/lead` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/leather` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/milk` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/mud` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/nether_wart` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/nether_wart_crushing` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/potato` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/prismarine` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/prismarine_crystal` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/rabbit_foot` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/sand` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:altar/soul_sand` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/soul_sand_crushing` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/sugar` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/tainted_gold` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/tainted_gold_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/warped_fungus` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/water` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:ancient_bark` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_planks` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_planks_from_bark` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_slab` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_stairs` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_stick` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:animal_container` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:animal_generator` | DISABLE | TFC animal spawning conflict (F-016) |
| `naturesaura:animal_spawner` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/armadillo` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/axolotl` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/bat` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/bee` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/blaze` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/bogged` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/breeze` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/camel` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/cat` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/cave_spider` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/chicken` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/cow` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/creeper` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/dolphin` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/donkey` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/enderman` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/endermite` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/fox` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/frog` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/ghast` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/glow_squid` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/goat` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/guardian` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/hoglin` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/horse` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/husk` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/llama` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/magma_cube` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/mooshroom` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/mule` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/ocelot` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/panda` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/parrot` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/phantom` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/pig` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/piglin` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/piglin_brute` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/polar_bear` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/rabbit` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_black` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_blue` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_brown` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_cyan` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_gray` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_green` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_light_blue` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_light_gray` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_lime` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_magenta` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_orange` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_pink` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_purple` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_red` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_white` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sheep_yellow` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/shulker` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/silverfish` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/skeleton` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/slime` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/sniffer` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/spider` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/squid` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/stray` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/strider` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/tadpole` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/turtle` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/witch` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/wither_skeleton` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/wolf` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/zoglin` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/zombie` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:animal_spawner/zombified_piglin` | DISABLE | TFC animal system conflict (F-016) |
| `naturesaura:aura_cache` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:aura_detector` | KEEP | Nature's Aura definition retained |
| `naturesaura:aura_timer` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:aura_trove` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:auto_crafter` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:blast_furnace_booster` | DISABLE | TFC heating conflict (F-016) |
| `naturesaura:book` | KEEP | Nature's Aura definition retained |
| `naturesaura:bottle_two_the_rebottling` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:calling_spirit` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:cave_finder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:chorus_generator` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:chunk_loader` | KEEP | Nature's Aura definition retained |
| `naturesaura:color_changer` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:crimson_meal` | KEEP | Nature's Aura definition retained |
| `naturesaura:death_ring` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:depth_axe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_chest` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_helmet` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_hoe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_ingot` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_ingot_block` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_ingot_creation` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_pants` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_pickaxe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_shoes` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_shovel` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:depth_sword` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:dimension_rail_end` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:dimension_rail_nether` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:dimension_rail_overworld` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:end_city_finder` | KEEP | Nature's Aura definition retained |
| `naturesaura:ender_access` | KEEP | Nature's Aura definition retained |
| `naturesaura:ender_crate` | KEEP | Nature's Aura definition retained |
| `naturesaura:farming_stencil` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:field_creator` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:firework_generator` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:flower_generator` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:fortress_finder` | KEEP | Nature's Aura definition retained |
| `naturesaura:generator_limit_remover` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:gold_brick` | REPLACE | TFC rock bricks (F-011) |
| `naturesaura:gold_fiber` | KEEP | Nature's Aura fiber recipe retained (F-004) |
| `naturesaura:gold_nether_brick` | KEEP | Nature's Aura definition retained |
| `naturesaura:gold_powder` | REPLACE | TFC quern processing (F-011) |
| `naturesaura:grated_chute` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:hopper_upgrade` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:infused_axe` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_brick` | KEEP | Nature's Aura definition retained |
| `naturesaura:infused_brick_slab` | KEEP | Nature's Aura definition retained |
| `naturesaura:infused_brick_stairs` | KEEP | Nature's Aura definition retained |
| `naturesaura:infused_chest` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_helmet` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_hoe` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_iron` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:infused_iron_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:infused_pants` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_pickaxe` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_shoes` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_shovel` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:infused_slab` | KEEP | Nature's Aura definition retained |
| `naturesaura:infused_stairs` | KEEP | Nature's Aura definition retained |
| `naturesaura:infused_sword` | REPLACE | TFC equipment forging (F-008) |
| `naturesaura:item_distributor` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:light_staff` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:loot_finder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:lower_limiter` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:moss_generator` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:mover_cart` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:netherite_finder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:oak_generator` | DISABLE | TFC tree growth conflict (F-016) |
| `naturesaura:offering/clock_hand` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/sky_ingot` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/sky_ingot_from_gold` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/token_euphoria` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/token_grief` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/token_rage` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering/token_terror` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:offering_table` | OUT_OF_SCOPE | Offering Table chain |
| `naturesaura:outpost_finder` | KEEP | Nature's Aura definition retained |
| `naturesaura:pet_reviver` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:pickup_stopper` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:placer` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:potion_generator` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:powder_placer` | KEEP | Nature's Aura definition retained |
| `naturesaura:projectile_generator` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:range_visualizer` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:rf_converter` | OUT_OF_SCOPE | Offering Table output dependent device |
| `naturesaura:shockwave_creator` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:sky_axe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_chest` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_helmet` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_hoe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_ingot` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_ingot_block` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_pants` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_pickaxe` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_shoes` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_shovel` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:sky_sword` | OUT_OF_SCOPE | Sky/Depth chain |
| `naturesaura:slime_split_generator` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:snow_creator` | DISABLE | TFC world and weather system conflict (F-016) |
| `naturesaura:spawn_lamp` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:spring` | OUT_OF_SCOPE | Offering Table output dependent device |
| `naturesaura:tainted_gold` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:tainted_gold_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:time_changer` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/ancient_sapling` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/animal_powder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/break_prevention` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/cache_powder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/conversion_catalyst` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/crushing_catalyst` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/eye` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/eye_improved` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/furnace_heater` | DISABLE | TFC heating conflict (F-016) |
| `naturesaura:tree_ritual/nature_altar` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/nether_grass_powder` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/ore_spawn_powder` | DISABLE | TFC ore generation conflict (F-016) |
| `naturesaura:tree_ritual/plant_powder` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:tree_ritual/token_anger` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/token_fear` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/token_joy` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:tree_ritual/token_sorrow` | REPLACE | TFC saplings and materials (F-010, F-011) |
| `naturesaura:weather_changer` | DISABLE | TFC world and weather system conflict (F-016) |
| `naturesaura:wood_stand` | KEEP | Nature's Aura definition retained |
