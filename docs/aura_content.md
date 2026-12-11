# Aura Nature Effects

TFAura registers two Overworld drain spot effects for TFC plants. Nature's Aura reports aura around a spot as a
difference from `IAuraChunk.DEFAULT_AURA` (1,000,000). Positive differences are surplus, negative differences are
deficits, and `intensity` is `clamp(abs(delta) / 1,000,000, 0.25, 2.0)`.

| Effect | Activation | Search count | Search distance | Cost |
| --- | --- | --- | --- | --- |
| `tfaura:tfc_plant_boost` | positive spot aura, area delta ≥ 250,000 | `ceil(abs(delta) / 80,000 / spots)`, max 160 | `clamp(abs(delta) / 100,000, 4, 45)` | 2,500 / 4,000 / 5,500 aura for tier 1 / 2 / 3 |
| `tfaura:tfc_plant_decay` | negative spot aura, negative area delta with abs ≥ 250,000 | `ceil(abs(delta) / 90,000 / spots)`, max 400 | `clamp(abs(delta) / 70,000, 4, 85)` | none |

Tier 1 starts at 250,000, tier 2 at 600,000, and tier 3 at 1,000,000. The effects apply only to the Overworld aura type.
Nature's Aura keeps its own Nether effects unchanged.

## Targets

Namespace gating keeps vanilla plants on Nature's Aura's own plant boost. The TFAura effects accept `tfc`, `tfaura`,
`beneath`, `arborfirmacraft`, `arbor_firmacraft`, and `afc` blocks that match `#tfaura:aura_nature_effects`,
`#minecraft:leaves`, `#minecraft:saplings`, `#minecraft:flowers`, `#minecraft:small_flowers`, or the TFC plant, grass,
bush, sapling, and leaf tags. `#tfaura:aura_nature_effects` lists the TFC tags and optional Beneath/ArborFirmaCraft/AFC
tags for packs that add them.

To avoid duplicate processing, TFC/TFAura blocks are added to Nature's Aura's `PlantBoostEffect.EXCEPTIONS`, and the
Overworld `naturesaura:grass_die` effect is replaced by `NaturesAuraGrassDieWrapper`, which skips TFC/TFAura leaves,
grass, and plants while keeping the vanilla and Nether behavior.

`tfaura:wood/leaves/golden` and `tfaura:wood/leaves/decayed` are always excluded. Ancient leaves are valid leaves.

## Boost

| Target | Action |
| --- | --- |
| TFC sapling | advance the tick counter by `clamp(24,000 * intensity, 6,000, 240,000)` and run `clamp(staged + tier, 1, 12)` random ticks |
| Fruit tree sapling | add the same ticks to the ticking plant block entity and run the staged random ticks |
| Bamboo sapling / tagged plants | run the staged random ticks |
| Crop | move the last growth tick back by `clamp(18,000 * intensity, 6,000, 336,000)`, run the TFC growth tick, and add `clamp(0.04 * intensity, 0.02, 0.35)` growth when a `DefaultCropBlock` did not grow |
| Grass | run staged random ticks plus one |
| Dirt | tier 2 and above converts to its grass variant when TFC propagation is valid and grass is adjacent |

Staged random ticks are 1 / 3 / `6 + floor(intensity * 2)` for tiers 1 / 2 / 3. A successful target consumes its tier
cost from the nearest aura spot.

## Decay

| Tier | Crop | Sapling | Grass and other plants |
| --- | --- | --- | --- |
| 1 | growth -0.015 | reset the tick counter | no change |
| 2 | growth -`clamp(0.05 * intensity, 0.03, 0.12)`, dead crop chance `clamp(0.04 * intensity, 0.03, 0.12)` | disappearance 2% | grass death 3%, other non-leaf plants disappear 2% |
| 3 | growth -`clamp(0.12 * intensity, 0.08, 0.35)`, dead crop chance `clamp(0.18 * intensity, 0.12, 0.75)` | disappearance `clamp(0.12 * intensity, 0.08, 0.65)` | grass death `clamp(0.25 * intensity, 0.25, 0.85)`, other non-leaf plants disappear `clamp(0.1 * intensity, 0.08, 0.55)` |

Decay keeps the crop growth, yield, and age block state consistent and converts dead crops through TFC's `die` path,
which produces no harvest loot. Leaves become `tfaura:wood/leaves/decayed`; the decayed leaf random tick removes them
without resources.
