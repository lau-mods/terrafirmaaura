# Nature's Aura Recipe Scope

Nature's Aura 41.10 contains 241 recipes. Every recipe ID is classified once. The order is OUT_OF_SCOPE, explicit KEEP, DISABLE, REPLACE, then default KEEP, as specified in F-016.

| Class | Count |
| --- | ---: |
| REPLACE | 46 |
| DISABLE | 11 |
| KEEP | 26 |
| OUT_OF_SCOPE | 158 |

## Boundaries

- REPLACE: TFC materials, TFAura woods and metals, or TFC processing replace the Nature's Aura input.
- DISABLE: TFC geology, biology, weather, heating, or acquisition routes conflict with the listed recipe.
- KEEP: Nature's Aura definition is retained. No TFAura override exists for these IDs.
- OUT_OF_SCOPE: the Offering Table itself, every offering recipe, Sky/Depth generation, equipment and
  compression, Energetic Aura Forge, Everlasting Spring, and recipes that consume their outputs.
- `naturesaura:gold_fiber` stays KEEP: F-004 leaves the Nature's Aura fiber recipe untouched.
- The Altar of Birthing requires Sky Ingot and Token of Euphoria. The device and its entity recipes are OUT_OF_SCOPE.
- Conversion Catalyst requires Sky Ingot. Altar recipes that use this catalyst are OUT_OF_SCOPE, including the egg and water recipes.
- Winter's Calling requires Sky Ingot, Armorer's Aid requires Token of Terror, and Cloudshifter requires Token of Euphoria and Token of Terror. All three devices are OUT_OF_SCOPE.

## Classification

| Recipe ID | Class | Reason |
| --- | --- | --- |
| `naturesaura:altar/amethyst` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/arrow` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/blaze` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/bone` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/breath` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/chorus` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/coal` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/crimson_fungus` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/egg` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/ender_pearl` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/fermented` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/ghast_tear` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/gilded_blackstone` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/glowstone` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/gold_powder` | DISABLE | Gold powder moved to the TFC quern (F-011) |
| `naturesaura:altar/infused_iron` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/infused_iron_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/infused_stone` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:altar/lead` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/leather` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/milk` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/mud` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/nether_wart` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/nether_wart_crushing` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/potato` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/prismarine` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/prismarine_crystal` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/rabbit_foot` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/sand` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:altar/soul_sand` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/soul_sand_crushing` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/sugar` | KEEP | Nature's Aura definition retained |
| `naturesaura:altar/tainted_gold` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/tainted_gold_block` | REPLACE | TFAura altar metals and compression (F-007) |
| `naturesaura:altar/warped_fungus` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:altar/water` | OUT_OF_SCOPE | Requires conversion_catalyst |
| `naturesaura:ancient_bark` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_planks` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_planks_from_bark` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_slab` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_stairs` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:ancient_stick` | DISABLE | Ancient Wood replaced by TFAura wood (F-001) |
| `naturesaura:animal_container` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:animal_generator` | DISABLE | TFC animal spawning conflict (F-016) |
| `naturesaura:animal_spawner` | OUT_OF_SCOPE | Requires sky_ingot, token_euphoria |
| `naturesaura:animal_spawner/armadillo` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/axolotl` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/bat` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/bee` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/blaze` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/bogged` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/breeze` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/camel` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/cat` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/cave_spider` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/chicken` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/cow` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/creeper` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/dolphin` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/donkey` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/enderman` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/endermite` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/fox` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/frog` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/ghast` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/glow_squid` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/goat` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/guardian` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/hoglin` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/horse` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/husk` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/llama` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/magma_cube` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/mooshroom` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/mule` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/ocelot` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/panda` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/parrot` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/phantom` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/pig` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/piglin` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/piglin_brute` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/polar_bear` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/rabbit` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_black` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_blue` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_brown` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_cyan` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_gray` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_green` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_light_blue` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_light_gray` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_lime` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_magenta` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_orange` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_pink` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_purple` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_red` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_white` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sheep_yellow` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/shulker` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/silverfish` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/skeleton` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/slime` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/sniffer` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/spider` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/squid` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/stray` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/strider` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/tadpole` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/turtle` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/witch` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/wither_skeleton` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/wolf` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/zoglin` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/zombie` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:animal_spawner/zombified_piglin` | OUT_OF_SCOPE | Requires the Altar of Birthing, which requires Sky Ingot and Token of Euphoria |
| `naturesaura:aura_cache` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:aura_detector` | KEEP | Nature's Aura definition retained |
| `naturesaura:aura_timer` | REPLACE | TFC material compatibility (F-011) |
| `naturesaura:aura_trove` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:auto_crafter` | OUT_OF_SCOPE | Depends on Offering Table output |
| `naturesaura:blast_furnace_booster` | OUT_OF_SCOPE | Requires token_terror |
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
| `naturesaura:snow_creator` | OUT_OF_SCOPE | Requires sky_ingot |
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
| `naturesaura:weather_changer` | OUT_OF_SCOPE | Requires token_euphoria, token_terror |
| `naturesaura:wood_stand` | KEEP | Nature's Aura definition retained |
