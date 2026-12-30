# TerraFirmaAura 開発ガイド

製品仕様と受け入れ条件は `PROJECT.md` を参照する。

## M02 実装仕様

- Ancient Wood は `net.claustra01.tfaura.registry.ModWoods` の `RegistryWood` として登録する。非針葉樹、木材色 `TERRACOTTA_GREEN`、樹皮色 `COLOR_GREEN`、autumn index 3、苗木の成長待ち 8 TFC 日とする。
- 形状は Log、Stripped Log、Wood、Stripped Wood、Planks、Lumber、Stairs、Slab、Fence、Log Fence、Fence Gate、Leaves、Sapling、Potted Sapling の 14 種。ブロック ID は `tfaura:wood/<type>/ancient`、Lumber は `tfaura:wood/lumber/ancient`。Stairs/Slab は `tfaura:wood/stairs/ancient` と `tfaura:wood/slab/ancient` を使う。
- Log、Stripped Log、Wood、Stripped Wood の BlockItem は旧版の `textures/item/wood/<type>/ancient.png` を使う平面モデル `minecraft:item/generated` とする。配置時は各ブロックの立体モデルを使う。
- TFC の `Wood.BlockType` factory と `BlockItem` を使い、斧の樹皮除去、一括伐採、フェンス接続、葉の支持判定を TFC 実装へ委譲する。Sapling は `TFCSaplingBlock` 派生と `tfaura:tick_counter` BlockEntity を使い、成長カウンタの保存と植木鉢を TFC と同じ経路で扱う。Leaves は `TFCLeavesBlock` 派生で Twig/Fallen Leaves を生成しない。
- 成長木は `tfaura:tree/ancient` configured feature とし、成長した幹は `branch_direction=down`、手置き Log は `none` を使う。自然生成用 placed feature は追加しない。
- `tfaura:wood/lumber/ancient` は `#tfc:lumber`、Ancient の各木材は `#minecraft:logs`、`#minecraft:planks`、`#tfc:logs_that_log`、`#tfc:ancient_logs` へ接続する。木材加工レシピは TFC の木種レシピと同形で `tfaura` 名前空間に生成する。Ancient Log 4 個を 2×2 に並べると Ancient Wood 3 個になる。鋸加工では丸太から Lumber 8 個、板材から 4 個、Slab から 2 個、Stairs から 3 個を得る。
- Nature's Aura の Ancient Wood 独立クラフト 6 種 (`ancient_bark`, `ancient_planks`, `ancient_planks_from_bark`, `ancient_slab`, `ancient_stairs`, `ancient_stick`) は `neoforge:false` で無効化する。
- Ritual of the Forest の苗木は `#tfaura:tree_ritual_saplings` を使い、TFC の通常 1 本植え樹種と Ancient Sapling を含める。果樹・竹・2×2 成長前提の苗木は含めない。Ancient Sapling の儀式出力は `tfaura:wood/sapling/ancient` 2 個とする。
- Natural Altar は `naturesaura:altar_wood` に Ancient Planks、`altar_fancy_brick` に TFC Chiseled Rock を追加する。TFC Planks と通常 Rock Bricks は既存の `#minecraft:planks` / `#minecraft:stone_bricks` 経由で受け付ける。
- `naturesaura:altar/infused_iron` は TFC Wrought Iron Ingot から TFAura Infused Iron Ingot を 15,000 Aura・80 ticks で、`altar/tainted_gold` は TFC Gold Ingot から TFAura Tainted Gold Ingot を 3,000 Aura・300 ticks で生成する。`altar/infused_iron_block` と `altar/tainted_gold_block` は旧版同様 TFC の storage block から NA 金属ブロックを作る。
- Infused Iron/Tainted Gold の圧縮・展開は NA 金属ブロック ID を維持し、TFAura Ingot 9 個と NA ブロック 1 個の間で往復する。
- M02 で変更する Nature's Aura レシピ ID は次の通り。REPLACE: `altar/infused_iron`、`altar/tainted_gold`、`altar/infused_iron_block`、`altar/tainted_gold_block`、`infused_iron`、`infused_iron_block`、`tainted_gold`、`tainted_gold_block`、および F-016 の対象内9件の `tree_ritual/*`（苗木タグと Ancient Sapling 出力のため）。DISABLE: `ancient_bark`、`ancient_planks`、`ancient_planks_from_bark`、`ancient_slab`、`ancient_stairs`、`ancient_stick`。根拠は TFC の Wrought Iron/Gold を材料にした魔術金属生成と、TFAura Ancient Wood への木材系統の一本化である。
- M02 の GameTest は `AncientWoodRegistrationGameTest`、`AncientWoodProcessingGameTest`、`AncientSaplingGameTest`、`TreeRitualGameTest`、`AltarMetalGameTest`、`AltarStructureGameTest` に置く。E2E は `tests/e2e/ancient-wood.mjs` で 14 形状のアイテム表示と設置形状を確認する。

## F-002 Ancient / Golden / Decayed Leaves

- `tfaura:wood/leaves/ancient`、`tfaura:wood/leaves/golden`、`tfaura:wood/leaves/decayed` を `TFCLeavesBlock` 派生で登録する。支持距離10、fluidlogging、移動減速、葉の描画、原木支持喪失時の decay は TFC 実装へ委譲し、Fallen Leaves と Twig の supplier は null にする。
- Ancient Leaves は `AncientLeavesBlockEntity` を持ち、`NaturalAuraContainer(TYPE_OVERWORLD, 2000, 500)` の派生で容量2,000、passive 転送500、オーラ色13,522,057 を提供する。Capability は `NaturesAuraAPI.AURA_CONTAINER_BLOCK_CAPABILITY` に登録する。新規設置時は満タンで開始し、NBT の `aura` を保存・再読込し、`getUpdateTag`/`getUpdatePacket` でクライアントへ同期する。枯渇時のみ server tick で Decayed Leaves へ置換する。
- Golden Leaves は `stage` 0～3 を持ち、gold fiber 使用時に `GoldenLeavesTags.CONVERTIBLE`、または `tfc`・`tfaura`・`afc`・`tfcoverdims` の `#minecraft:leaves` に属する葉を stage 0 へ変換する。変換元の共通 state（distance、persistent、fluid）を保持し、自身・Decayed Leaves は除外する。random tick で段階を進め、旧 stage が2以上なら隣接葉へ伝播する。stage 3 の `animateTick` は NA の魔法粒子を出し、出現確率は25%とする。
- `#tfaura:golden_leaves_convertible` は `tfaura:wood/leaves/ancient`、`#tfc:seasonal_leaves`、`#tfc:fruit_tree_leaves`、および TFC Overdims の `tfcoverdims:wood/leaves/crimson`・`tfcoverdims:wood/leaves/warped`（optional）を含む。AFC (`afc`) の葉は `#minecraft:leaves` と namespace 判定で受け付ける。TFC の葉は `minecraft:leaves`、`minecraft:mineable/hoe`、item の `minecraft:leaves` に接続する。
- 葉の loot は `#c:tools/shear` に含まれるハサミまたは Silk Touch のとき自身を落とす。Golden Leaves は stage 3 のとき、加えて 75% で `naturesaura:gold_leaf` を落とす。Decayed Leaves は random tick で空気へ変わり、通常資源を落とさない。
- 3種の葉モデルは `minecraft:cutout_mipped` を明示し、透明 texel が背景を透かす。Ancient Leaves の block / item tint は旧版と同じ `15031191` とする。Golden Leaves の block tint は stage 0 の foliage 色から stage 3 の金色へ補間し、item tint は金色固定とする。
- gold fiber は NA の `ItemGoldFiber` が TFC 葉を判定できないため、`PlayerInteractEvent.RightClickBlock` で TFAura 側の変換を先に行い、成功時だけ1個消費して item use を止める。
- GameTest は `AncientLeavesAuraGameTest`（容量・色・型・500転送・保存/再読込・枯渇変換）、`GoldenLeavesGameTest`（Fiber 変換対象、stage 遷移、stage 2以降の伝播、stage 3 の75% loot、工具条件）、`DecayedLeavesGameTest`（原木支持喪失、random tick 消滅、資源なし、Twig/Fallen Leaves なし）を実行する。E2E は `tests/e2e/ancient-leaves.mjs` で stage 0～3、Decayed、透明部分、stage 3 粒子を撮影する。

## オーラ植物 (F-003)

- Block と BlockItem の ID は `tfaura:plant/<name>`。`aura_bloom`、`aura_cactus`、`aura_mushroom`、`crimson_aura_mushroom`、`warped_aura_mushroom` の5種を登録する。
- 設置支持は `#tfc:bush_plantable_on` (Aura Bloom、Aura Mushroom)、`#tfc:dry_plant_plantable_on` (Aura Cactus)、`crimson_nylium` または `warped_nylium` との完全一致 (Nether 2種)。Aura Cactus は接触した Entity に1ダメージを与える。
- 選択形状は Bloom が 6×10×6、Cactus が 10×16×10、Mushroom 3種が 10×10×10。発光レベルは順に 7、0、3。MapColor は Overworld 3種が `PLANT`、Nether 2種が `CRIMSON_STEM` と `WARPED_STEM`。描画は `minecraft:block/cross` と cutout、loot は自身1個。
- Overworld 3種の configured/placed feature は `tfaura:plant/<name>_patch`。rarity、温度、地下水量、降水変動、森林度は `PROJECT.md` の表の値を使い、`minecraft:in_square`、`WORLD_SURFACE_WG`、`tfc:climate`、elevation -64～320、`rain_variance_absolute=false` を設定して `#tfc:feature/land_plants` に追加する。
- Nether 2種は `naturesaura:worldgen/configured_feature/<name>` を `tfaura:aura_plant` に置換する。1/10 の確率、3～8回の試行、水平±5、上下64の探索、対応 Nylium のみの設置を維持し、NA の placed feature と biome modifier はそのまま使う。
- NA の Overworld 3種の configured feature は `minecraft:no_op` に置換して二重生成を除去する。他の地形・鉱脈 feature は変更しない。
- 各植物は `AuraPlantBlockEntity` を持つ。feature は支持条件を満たす空気ブロックにだけ配置し、自然生成時だけ natural フラグを立て、最初の server tick で `IAuraChunk` の最低 spot へ合計150,000 Aura を供給して supplied フラグを保存する。手置き、回収・再設置、チャンク再読込後の個体は供給しない。
- blockstate、block model、item model、loot、lang、worldgen tag は Datagen で生成する。テクスチャは Nature's Aura の植物 block テクスチャを複製し、植物ごとの item sprite にする。
- GameTest は `tfaura:empty3x3x3` で設置・採取、Overworld/Nether の feature 条件、Aura の初回供給を検証する。`tests/e2e/aura-plants.mjs` が5植物と item sprite の描画を確認する。

## E2E ランタイム

- Gradle、専用サーバー、クライアントで Minecraft 1.21.1、NeoForge 21.1.268、Java 21 を使う。macOS では CPU アーキテクチャに合う Java 21 を選ぶ。
- ランタイムはリポジトリ専用の `.harness-state/runtime/` に置く。MC Pilot のクライアントは `tfaura-a`、サーバーの接続先は `127.0.0.1:25603`。Harness は実行ごとにフラットワールド `harness-world` を再作成し、Gradle がビルドした Mod JAR を両側に配置する。
- サーバーの `server/server.properties` では `server-ip=127.0.0.1` と `server-port=25603` を設定する。Minecraft EULA への同意は `server/eula.txt` に記録する。
- TFC 4.2.16、Nature's Aura 41.10、Patchouli 1.21.1-93-neoforge の配布 JAR を `server/mods/` と `mct-home/clients/tfaura-a/minecraft/mods/` に置く。配布元は [TFC](https://modrinth.com/mod/terrafirmacraft/version/4.2.16/)、[Nature's Aura](https://modrinth.com/mod/natures-aura/version/41.10)、[Patchouli](https://modrinth.com/mod/patchouli/version/BIogJv2D) を参照する。
- クライアントの `mct-home/clients/tfaura-a/instance.json` で `env.MCT_CLIENT_LANGUAGE` を `en_us` に設定し、`launchArgs` に `"--max-mem", "3G"` を追加する。macOS で NeoForge の起動画面がディスプレイを検出できない場合は、クライアントの `minecraft/config/fml.toml` で `earlyWindowControl = false` を設定する。

リポジトリルートで再構築する。`JAVA_HOME` と `PATH` は Java 21 に合わせる。MC Pilot のクライアント作成には Node.js 22 を使う。

```sh
git submodule update --init .harness
npm --prefix .harness ci
npm --prefix .harness run build
export MCT_HOME="$PWD/.harness-state/runtime/mct-home"
export MCT_CACHE_DIR="$PWD/.harness-state/runtime/mct-cache"
export MCT_SKILL_TARGETS=none
mkdir -p .harness-state/runtime/downloads .harness-state/runtime/pilot .harness-state/runtime/server
npm --prefix .harness-state/runtime/pilot install --save-exact @kzheart_/mc-pilot@0.20.2
# .harness-state/runtime/pilot/node_modules/@kzheart_/mc-pilot/data/variants.json で
# 1.21.1-neoforge の neoforgeVersion を "21.1.268" に設定する。
.harness-state/runtime/pilot/node_modules/.bin/mct client create tfaura-a --loader neoforge --version 1.21.1 --java "$JAVA_HOME/bin/java"
```

[NeoForge 21.1.268 の公式インストーラー](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.268/) を `.harness-state/runtime/downloads/` に置き、専用サーバーを構築する。MC Pilot が作成したキャッシュに `neoforge-21.1.268-client.jar` がなければ、同じインストーラーでクライアント側も補う。

```sh
(
  cd .harness-state/runtime/downloads
  java -jar neoforge-21.1.268-installer.jar --installServer ../server
  # クライアント JAR が欠けている場合のみ実行する。
  # java -jar neoforge-21.1.268-installer.jar --installClient "$MCT_CACHE_DIR/client/runtime/1.21.1"
)
```

サーバーとクライアントの設定および依存 JAR の配置を済ませてから診断する。

```sh
node .harness/dist/cli/main.js doctor
node .harness/dist/cli/main.js validate
./gradlew build
```

E2E シナリオと受け入れ条件の対応は `tests/e2e/` と `tests/acceptance.json` で管理する。

`./gradlew runGameTestServer` は開発時のクラスと検証用構造 `tfaura:empty3x3x3` を読み込む。配布 JAR では `net.claustra01.tfaura.gametest` 以下とこの検証用構造を除外する。Datagen のキャッシュ `src/generated/resources/.cache` も配布 JAR に含めない。

## F-004 Brilliant Grass の廃止と F-011/F-016 レシピ対応範囲

- Brilliant Grass は登録しない。`tfaura:plant/brilliant_grass` の Block/BlockItem、feature、レシピ、タグ、loot、モデル、テクスチャ、翻訳を追加せず、独自 Fiber アイテムも登録しない。Fiber は NA 本体の `naturesaura:gold_fiber` をそのまま使用し、NA の `gold_fiber` レシピを上書きしない。
- Nature's Aura 41.10 の全241レシピを `REPLACE`、`DISABLE`、`KEEP`、`OUT_OF_SCOPE` に分類し、`docs/recipe-scope.md` に ID と根拠を記録する。同名上書きは REPLACE/DISABLE だけに置き、KEEP/OUT_OF_SCOPE の上書きや本体と同一内容の再収録を作らない。
- `naturesaura:gold_powder` は `tfc:quern` の同名上書きとして Gold Leaf 1個から Gold Powder 2個を返す。旧 `naturesaura:altar/gold_powder` は `neoforge:false` で無効化する。`naturesaura:gold_brick` は `naturesaura:gold_fiber` と `#tfaura:tfc_stone_bricks` のクラフトレシピに置換する。`#tfaura:tfc_stone_bricks` は TFC の通常 `tfc:rock/bricks/*` のみを含み、Cracked/Mossy/Chiseled、Vanilla Bricks、Fire Bricks を含めない。
- 対象内の材料互換は TFC 素材へ寄せる。木材入力は `#tfc:lumber`、Ancient Planks/Stick の直接入力は `tfaura:wood/lumber/ancient`、Bottle and Cork の栓は `#minecraft:wooden_buttons` を使う。Altar の石・砂、Bottle and Cork、Calling Spirit、Aura Cache/Timer、Animal Container、Farming Stencil、Flower Generator、Infused 系装置、Projectile Generator、Range Visualizer、Slime Split Generator、Hopper Upgrade などを旧版どおり置換する。
- Tree Ritual は対象内の9件（`ancient_sapling`、`crushing_catalyst`、`eye`、`nature_altar`、`nether_grass_powder`、`token_anger`、`token_fear`、`token_joy`、`token_sorrow`）だけを上書きし、中心苗木を `#tfaura:tree_ritual_saplings`、対象材料を `c:stones`、`c:ingots/gold`、`c:ingots/wrought_iron`、`c:foods/fruit`、`c:foods/raw_meat`、`c:foods/fish`、`#minecraft:small_flowers`、`tfaura:tree_ritual_magma_rocks`、`tfaura:tree_ritual_sugarcanes`、`tfc:torch`、`tfc:poured_glass` へ置換する。Sky を要求する Tree Ritual は OUT_OF_SCOPE として本体定義を維持する。
- F-016 の DISABLE は `altar/gold_powder`、Ancient Wood 6種、`oak_generator`、`animal_generator`、`tree_ritual/furnace_heater`、`tree_ritual/ore_spawn_powder`。各 ID を `neoforge:false` で無効化し、装置3種（Canopy Diminisher、Disentangler of Mortals、Extraneous Firestarter）に `tooltip.tfaura.disabled` を表示する。Mineral Amassing は取得レシピだけを無効化し、Effect Powder のランタイム制限を追加しない。
- Offering Table 本体と全 `offering/*`、Sky/Depth の生成・圧縮・展開・装備、Energetic Aura Forge、Everlasting Spring、および Offering Table 出力に依存する後続レシピは OUT_OF_SCOPE とし、同名上書き・無効化・専用タグ拡張・Disabled 表示を置かない。`#minecraft:small_flowers` を TFAura から拡張せず、Offering Table の花判定へ介入しない。Overdims/KubeJS の依存・API・クラス参照を追加しない。
- Conversion Catalyst 系の Altar レシピ、Altar of Birthing と全 `animal_spawner/*`、Armorer's Aid、Winter's Calling、Cloudshifter は Sky Ingot または上位 Token に依存するため OUT_OF_SCOPE。NA 本体のレシピを使用し、対象外装置には専用の item size/weight 定義も置かない。
- GameTest は `BrilliantGrassGameTest`（廃止資産の不存在、外部供給 Fiber の Golden Leaves 変換と Gold Brick）、`GoldPowderBrickGameTest`（Quern 2個、旧 Altar 不在、通常 Rock Bricks のみ、代表 REPLACE クラフトとタグ充足）、`RecipeScopeGameTest`（241件の分類完全性、KEEP/OOS 非上書き、DISABLE と tooltip 範囲、依存・次元・Calendar 非変更）を実行する。E2E は `tests/e2e/disabled-content.mjs` で DISABLE 装置の Disabled tooltip と OUT_OF_SCOPE 装備の非表示を撮影する。

## F-008 Infused Iron 装備の製造

- 中間素材は `tfaura:metal/<form>/infused_iron` の9種。工具側は `pickaxe_head`、`axe_head`、`shovel_head`、`hoe_head`、`sword_blade`、防具側は `unfinished_helmet`、`unfinished_chestplate`、`unfinished_greaves`、`unfinished_boots` で、TFC の `Metal.ItemType` から生成する。
- 完成品は NA 本体の `naturesaura:infused_iron_pickaxe`、`_axe`、`_shovel`、`_hoe`、`_sword`、`_helmet`、`_chest`、`_pants`、`_shoes` をそのまま使用し、独自の完成品は登録しない。
- 金床は Tier 3。工具頭は Infused Iron Ingot 1個、Sword Blade は Double Ingot 1個、Unfinished 防具は Helmet/Chestplate/Greaves が Double Sheet 1個、Boots が Sheet 1個を入力とし、`apply_bonus` を有効にする。鍛造ルールは `tfaura` 旧版の各素材のものを `InfusedIronPart#forgeRules` に保持する。
- 工具は `tfc:advanced_shaped_crafting` の `X`（対応する頭）+ `S`（`c:rods/wooden`）で組み立て、`tfc:copy_forging_bonus` で頭の鍛造ボーナスを完成品へ引き継ぐ。レシピ ID は NA 旧直接レシピの `naturesaura:infused_pickaxe`、`infused_axe`、`infused_shovel`、`infused_hoe`、`infused_sword` を同名上書きする。
- 防具は Tier 2 の溶接。`welding/metal/helmet|chestplate|greaves|boots/infused_iron` で Unfinished 素材と Sheet（Chestplate のみ Double Sheet）を1個ずつ消費し、`copy_best` で最良の鍛造ボーナスを引き継ぐ。
- 旧作業台の防具直接レシピ `naturesaura:infused_helmet`、`infused_chest`、`infused_pants`、`infused_shoes` は `neoforge:false` で無効化する。工具の直接レシピは上記の組立レシピへ置換し、Infused Iron Ingot と Ancient Stick では完成品を作れない。
- 中間素材の heating は 100/200/400/200 mB、完成品は工具 100、Sword 200、Helmet 600、Chestplate 800、Greaves(Pants) 600、Boots 400 mB。いずれも融点 1535°C で `tfc:metal/infused_iron` を返し、完成品のみ `use_durability` を有効にして残存耐久値へ比例させる。
- item heat は金属投入量に比例させ、工具頭 2.857143、Sword Blade 5.714286、Unfinished Helmet/Chestplate/Greaves 11.428572、Unfinished Boots 5.714286、完成品は対応する投入量の値を与える。鍛造温度 921.00006°C、溶接温度 1228°C は Infused Iron の TFC heat データと一致させる。
- レシピ、item heat、モデル、lang は Datagen で生成する。9中間素材のテクスチャは下記の金属テクスチャ生成に含める。
- GameTest は `InfusedIronToolGameTest`（鍛造・組立・旧直接レシピ不在）、`InfusedIronArmorGameTest`（鍛造・溶接・装備枠・全装備効果）、`InfusedIronRecyclingGameTest`（heating 量・耐久比例・熱容量・資源増殖なし）を実行する。表示は `tests/e2e/infused-iron-equipment.mjs` で中間素材と完成品のスプライト、防具一式の装備表示を撮影する。

## 金属テクスチャ

- TFC 4.2.16 の形状元は Infused Iron が Wrought Iron、Tainted Gold が Gold、Sky が Blue Steel、Depth が Black Steel。Nature's Aura 41.10 の各インゴットを色見本にする。
- TFCM の `tools/textures/palette_transfer.py` (`4d9f6032b9e21d608f7efc4ed228d61c67eadd10`) の `normalize` と `recolor` に従い、NA のパレットを形状ごとの TFC の OKLab 明度範囲へ合わせてから明度順位で転写する。基本5形状 × 4金属と Infused Iron 中間素材9形状が対象。Ingot Pile 用の `assets/tfc/textures/block/metal/smooth/` の4枚は同じ形状元に `recolor_smooth` を適用する。PNG の寸法とアルファは形状元と一致させる。

## F-009 Botanist 装備と F-012 オーラ生成装置の TFC 対応

- Botanist 装備は NA 本体の `naturesaura:infused_iron_pickaxe`、`infused_iron_shovel`、`infused_iron_hoe` を使用し、独自装備を登録しない。`AuraDeviceCompat` を `FMLCommonSetupEvent` の `enqueueWork` で実行し、NA の初期化後に互換データを追加する。
- Botanist's Pickaxe は `NaturesAuraAPI.BOTANIST_PICKAXE_CONVERSIONS` に全 TFC rock の Cobble/Bricks と Slab/Stairs/Wall を登録する。`Block#getStateDefinition().getPossibleStates()` の全状態を `Block#withPropertiesOf` で対応付け、向き・形状・waterlogged 等の共通状態を保持する。Smooth、Cracked Bricks、Gravel、Loose、苔付き状態は登録しない。
- Botanist's Shovel は `UseItemOnBlockEvent` の `ITEM_BEFORE_BLOCK` で TFC soil のみを扱う。`SoilBlockType.DIRT` の各 Variant を `GRASS`、`GRASS` を `GRASS_PATH` へ変換し、Variant を保持する。通常は3×3、スニークは1×1。上空が空気の地点のみ変換し、道化は下面を除外する。草地化は5、道化は変換数によらず1の耐久を消費し、Creative では消費しない。
- Botanist's Hoe は `BlockDropsEvent` で、`naturesaura:infused_iron_hoe` による成熟した `TFCBlocks.CROPS` の破壊時のみ `level.random.nextInt(4) == 0` で `TFCItems.CROP_SEEDS` の同種 Seed を1個追加する。未成熟、Wild/Dead Crop、Double Crop の上段、Creative、通常工具は対象外とし、通常 loot は変更しない。
- Herbivorous Absorber は専用 block tag `#tfaura:absorber_flowers` を使用する。tag には旧版の TFC 小型花リスト（Goldenrod、Rose、Allium、Anthurium、Blood Lily、Blue Ginger、Blue Orchid、Buttercup、Butterfly Milkweed、Black Orchid、Calendula、Cornflower、Dandelion、Desert Flame、Edelweiss、Field Horsetail、Grape Hyacinth、Heliconia、Heather、Houstonia、Nasturtium、Oxeye Daisy、Poppy、Pulsatilla、Silver Spurflower、Snapdragon 4色、Trillium、Tropical Milkweed、Tulip 4色、Yellow Saxifrage）と `tfaura:plant/aura_bloom`、`aura_mushroom`、`crimson_aura_mushroom`、`warped_aura_mushroom` を入れる。`BlockEntityFlowerGeneratorMixin` は Absorber の `tick` 内の `BlockState#is(TagKey)` 呼び出しだけを tag 判定へ置換し、`#minecraft:small_flowers` や Offering Table の判定は変更しない。TFC 自身が TFC 花を `#minecraft:small_flowers` に追加する挙動はそのまま利用する。
- Swamp Homi は同じ `BOTANIST_PICKAXE_CONVERSIONS` の逆変換を使うため、Cobble/Bricks と Slab/Stairs/Wall の全状態が苔付きから通常へ戻り、成功1回につき NA 本来の5,000 Aura を生成する。`MOSSY_LOOSE` など未登録形状は変換しない。
- Shooting Mark は `NaturesAuraAPI.PROJECTILE_GENERATIONS` に `TFCEntities.THROWN_JAVELIN`=30,000、`TFCEntities.GLOW_ARROW`=45,000 を追加する。NA 既存の投射物値は維持し、TFC Loose Rock は投射物 Entity ではないため追加せず、独自の無限生成経路も追加しない。
- GameTest は `BotanistGameTest`（全 rock・全形状の苔化と状態保持、3×3/スニークの土壌変換と耐久、Hoe の25%と除外条件）と `AuraDeviceGameTest`（Absorber の対象花・非対象植物・共有 tag 非拡張、Homi の全形状逆変換と5,000 Aura、Javelin/Glow Arrow/NA 既存投射物）を実行する。表示要件のない AC のため E2E シナリオは追加しない。
## F-013 TFC 植物のオーラ成長促進と F-014 植物の衰退

- `tfaura:tfc_plant_boost` と `tfaura:tfc_plant_decay` を `TFAuraAuraEffects` で NA の `DRAIN_SPOT_EFFECTS` に登録し、Overworld の Aura type だけに適用する。効果色は boost が `0x7BE65A`、decay が `0x72624D`。
- 強度は `intensity=clamp(abs(delta)/1,000,000,0.25,2.0)`。Tier 1=250,000～599,999、Tier 2=600,000～999,999、Tier 3=1,000,000 以上。
- boost は spotAura が正かつ半径30の差分250,000以上で、`ceil(abs(delta)/80,000/spotCount)`（最大160）回、距離 `clamp(abs(delta)/100,000,4,45)` で探索する。成功ごとに Tier 1/2/3 = 2,500/4,000/5,500 Aura を消費する。`tfaura:tfc_plant_boost` または `naturesaura:plant_boost` の Effect Powder が対象位置で有効な場合、その対象を処理せず Aura も消費しない。表示はプレイヤー位置で同じ判定を行い `INHIBITED` にする。
- decay は spotAura が負かつ半径50の負差分の絶対値250,000以上で、`ceil(abs(delta)/90,000/spotCount)`（最大400）回、距離 `clamp(abs(delta)/70,000,4,85)` で探索する。boost と同様に対象位置で `tfaura:tfc_plant_decay` または `naturesaura:grass_die` の Effect Powder が有効なら `decay()` を実行しない。
- `calcPositiveValues` は `ModConfig.plantBoostEffect`、`calcNegativeValues` は `ModConfig.grassDieEffect` を毎回参照し、NA 本体の設定で無効化された効果は表示・更新・Aura 消費を行わない。`appliesHere` は Overworld の Aura type だけを判定し、設定変更を即時反映する。
- `#tfaura:aura_nature_effects` のブロックは名前空間を問わず対象とする。同梱タグから Vanilla の苗木と花を一括追加しない。通常のタグ判定は namespaces `tfc`、`tfaura`、`afc`、`tfcoverdims` で、`#minecraft:leaves`、`#minecraft:saplings`、`#minecraft:flowers`、`#minecraft:small_flowers`、TFC の natural regrowing plants、spreading/thorny bushes、fruit tree sapling、bamboo sapling、grass、seasonal/fruit tree leaves に一致するブロック。Golden Leaves と Decayed Leaves は常に対象外。タグは Datagen で生成する。
- NA 本体の `naturesaura:plant_boost` は TFC/TFAura 系 namespace の全ブロックを `PlantBoostEffect.EXCEPTIONS` に追加する。Overworld の `naturesaura:grass_die` は `NaturesAuraGrassDieWrapper` に差し替え、TFC/TFAura の葉・草・植物をスキップし、Vanilla と Nether の挙動を維持する。decay の `isActiveHere` は `displayType(player, spot, NAME, naturesaura:grass_die)` を使い、距離と Effect Powder の表示条件を boost と揃える。
- boost は TFC 通常苗木の tick counter を `clamp(24,000*intensity,6,000,240,000)` 進め、`clamp(staged+tier,1,12)` 回 random tick する。果樹苗は同じ tick を TickingPlant へ加える。竹苗・汎用植物は staged random tick、草は staged+1 回。Dirt は Tier 2 以上で隣接 Grass と TFC propagation 条件を満たす場合だけ対応 Grass に変換する。作物は lastGrowthTick を `clamp(18,000*intensity,6,000,336,000)` 以上前にし、TFC growth tick 後に成長しなかった DefaultCrop へ `clamp(0.04*intensity,0.02,0.35)` を加え、growth/yield/age を揃える。staged は Tier 1/2/3 = 1/3/`6+floor(intensity*2)`。
- decay は Tier 1 で作物 growth -0.015、苗木 counter reset。Tier 2 は作物 `clamp(0.05*intensity,0.03,0.12)` 減と枯死 `clamp(0.04*intensity,0.03,0.12)`、苗木消滅2%、草枯死3%、汎用非葉植物消滅2%。Tier 3 は作物 `clamp(0.12*intensity,0.08,0.35)` 減と枯死 `clamp(0.18*intensity,0.12,0.75)`、苗木消滅 `clamp(0.12*intensity,0.08,0.65)`、草枯死 `clamp(0.25*intensity,0.25,0.85)`、汎用非葉植物消滅 `clamp(0.1*intensity,0.08,0.55)`。葉は直接消さず `tfaura:wood/leaves/decayed` へ変換し、作物は TFC の dead crop へ変換して通常 loot を出さない。Calendar、土壌・気候条件、Nether 効果は変更しない。
- GameTest は `PlantBoostGameTest`（境界・探索係数・距離上限・Powder 表示・苗木と作物の実抑制・消費量・苗木/果樹/竹/作物/草/Dirt・対象分離）と `PlantDecayGameTest`（境界・探索係数・対象外地形・作物/苗木/草/汎用植物・葉変換・Nether 分離）を実行する。

## F-015 TFC 動物の繁殖促進と敵対化

- `naturesaura:animal` と `naturesaura:anger` の ID を維持し、FMLCommonSetupEvent の enqueueWork で `NaturesAuraAPI.DRAIN_SPOT_EFFECTS` の登録を NA 本体の初期化後に差し替える（`TFAuraAuraEffects`）。Mixin は使わない。
- Increase of Fertility は spot が正、半径30の Aura 差分が 1,500,000 以上、Effect Powder が有効な場合だけ動く。NA API の総量から `IAuraChunk.DEFAULT_AURA`（1,000,000）を引いた差分を閾値・確率・探索半径に使う。更新は 200 game ticks 間隔。`chance = min(50, ceil(abs(delta) / 500,000 / spotCount))`、探索半径は `clamp(abs(delta) / 150,000, 5, 35)`。
- 対象は `Animal` かつ `TFCAnimalProperties`。TFC 本体の `Animal#canMate` / `isReadyToMate` により、成体、親密度0.3以上、空腹でない、未受精、交配間隔終了、同 class 異性のペアだけを選ぶ。近距離上限は25平方ブロック。
- 成功処理はメスの `getBreedOffspring(serverLevel, male)` を呼ぶ。哺乳類は TFC が妊娠日・遺伝子を設定し、卵生家畜は受精フラグを設定する。オスは `setLastMatedNow()` で交配時刻を更新する。成功1回につき最寄り spot から3,500 Aura を消費する。
- 成長 tick、birth tick、妊娠日数、hatchDays は変更しない。野生動物の自然繁殖は追加しない。
- Inexplicable Anger は NA 本来の `NeutralMob` 対象を維持し、`TFCAnimalProperties` と `WildAnimal` を追加対象にする。対象は `setTarget`、`setLastHurtByMob`、`setAggressive(true)` を受け、捕食動物は Brain の `ATTACK_TARGET`、`Activity.FIGHT`、sleep/PACIFIED/HUNTED_RECENTLY の解除まで行う。新しい Activity・Goal・恒久的な AI 変更は追加しない。Nether Mob の対象追加は行わない。
- GameTest は `AnimalBreedingGameTest`（哺乳類の適格・不適格ペア、Powder 有無、3,500 Aura、成長・妊娠不変）、`OviparousBreedingGameTest`（受精、既定 hatchDay、即時孵化なし、野生動物不変）、`AnimalAngerGameTest`（NeutralMob・TFC 家畜・野生動物・捕食動物の対象と Brain、正の対照）を実行する。

## F-017 Item Size / Weight と表示の統合

- 4金属の流体名には既存の `fluid.tfc.metal.<metal>` を使う。英語は金属名のみ、日本語は「溶融」を付ける。

- item size は TFC の `ItemSizeManager` と `data/tfaura/tfc/item_size/` の定義で解決する。定義は Datagen の `TFAuraItemSizes` が生成し、TFC のタグ定義で要件を満たすアイテムには重複定義を置かない。`docs/item_size.md` に分類と対象を記録する。
- TFAura の植物は tiny/very_light、Ancient Lumber は normal/light を明示する。Ancient Slab は `#minecraft:slabs`（`#minecraft:wooden_slabs` を含む）で small/very_light とし、個別定義を追加しない。TFAura 金属の ingot/double_ingot/sheet/double_sheet は `#c:ingots` などの共通タグで large/medium、rod は `#c:rods` で normal/light とし、個別定義を追加しない。Infused Iron 中間素材は TFC 同等の中間素材と同じ very_small/very_light の既定値を使う。
- Ancient Log/Wood と各樹皮なし形状は `#minecraft:logs` の very_large/medium、Stairs は `#minecraft:stairs` の small/light を使う。Planks/Fence/Log Fence/Fence Gate/Leaves/Sapling は BlockItem 既定の small/light を使う。GameTest で対応する TFC Oak の解決値と照合する。
- 対応範囲内の NA アイテムだけに不足分を定義する。`naturesaura:gold_fiber` は small/very_light、`naturesaura:tainted_gold` は large/medium、Infused Iron の斧と剣は very_large/very_heavy、NA の植物・粉末・Spirit 類は tiny/very_light とする。`naturesaura:ancient_stick` は `#c:rods/wooden` を含む `#c:rods` の normal/light、NA の pickaxe/shovel/hoe は TFC tools 定義、防具は armor fallback を使う。
- NA の機能ブロックは相当する TFC 設備に合わせ、Aura Detector/Aura Timer/Animal Container/Crumbling Catalyst/Herbivorous Absorber/Adept Hopper/Hopper Enhancement/Item Distributor/Swamp Homi/Item Grounder/Imperceptible Builder/Powder Manipulator/Shooting Mark/Offshoot Observer を large/heavy、Disentangler of Mortals/World Eye/Extraneous Firestarter/Canopy Diminisher を large/very_heavy、Natural Altar/Wooden Stand/Ender Crate を large/light、Aura Cache を normal/heavy、Aura Bottle/Bottle and Cork/Bottled Vacuum/3種の Eye を normal/medium、Ender Ocular/Environmental Eye/Farming Stencil/Multiblock Maker/Mystical Magnifier を small/light とする。
- Sky/Depth、Offering Table と offering 出力、Energetic Aura Forge、Everlasting Spring、および Offering Table 出力に依存する後続コンテンツには TFAura の item size 定義を追加しない。
- Creative Tab は `tfaura:main` として登録し、`TFAuraWoodBlocks.ITEMS` と `TFAuraItems.ITEMS` の全登録アイテムを一度ずつ表示する。アイコンは `tfaura:wood/lumber/ancient`。タイトルは `itemGroup.tfaura` で en_us/ja_jp に翻訳する。
- 植物と苗木の item model は `minecraft:item/generated` と独立した `tfaura:item/...` スプライトを使う。植物・苗木・葉の block model は cutout/cutout_mipped を明示する。`TFAuraLang` は全ブロック・アイテム、Creative Tab、`tfaura:tfc_plant_boost`/`tfc_plant_decay`、Effect Powder の表示文字列を en_us/ja_jp に生成する。
- GameTest は `ItemSizeGameTest` の `itemSizesMatchTfcEquivalents`（全 TFAura アイテムと代表 NA/TFC の Size/Weight、スタック上限、Small Vessel 収容、TFC item_size 定義との重複なし、F-016 の全 OOS 不在）、`creativeTabAndLanguagesAreComplete`（全アイテム一度ずつ、Ancient Lumber アイコン、en_us/ja_jp 翻訳）、`resourcesResolveAndMatchFeatures`（JSON 構文、モデル・Blockstate・テクスチャ参照、植物/苗木スプライト、描画タイプ、不要資産なし）を実行する。E2E は `tests/e2e/item-size-display.mjs` で Creative Tab と tooltip、植物・木材・金属・装備・魔術装置の表示を撮影する。

## F-018 新規ワールドでの統合動作

- 統合確認は NeoForge 21.1.268、TFC 4.2.16、Nature's Aura 41.10、Patchouli 1.21.1-93-NEOFORGE の解決済み依存と、`tfaura` 0.1.0 の JAR で行う。これらは Minecraft 1.21.1 向けの 2026-12-11 時点の安定版で、ビルド・GameTest・E2E のサーバー・クライアントを同じ版に揃える。`NewWorldIntegrationGameTest.requiredDependenciesBoot` が `ModList` 上の実バージョン、`neoforge.mods.toml` の必須依存宣言、Overdims/KubeJS 非導入、Ancient Wood の全 Block/BlockItem（Lumber を含む）、20 金属アイテム、各金属の source/flowing Fluid、9 Infused Iron 中間素材、5 オーラ植物の登録を検証する。
- `inScopeIntegrationProgresses` は外部供給 `naturesaura:gold_fiber` による Golden Leaves 変換、TFC Quern の Gold Powder、Gold Brick、Ancient Sapling の Tree Ritual 出力2個、Ancient Log から Lumber 8個、Lumber から Planks、両 altar 金属の入力・Aura・時間、圧縮・展開、5工具の組立、4防具の溶接、主要オーラ装置レシピ、TFAura の drain spot effect と Effect Powder 色を順に検証する。TFAura 名前空間と REPLACE の全レシピは、空の材料タグがなく、OUT_OF_SCOPE の Offering Table、Sky/Depth、offering 出力、FE 変換装置、Everlasting Spring を材料・出力に要求しないことを検証する。
- `statesPersistAndSync` は処理済み・未処理のオーラ植物、部分消費した Ancient Leaves、成長途中の Ancient Sapling と TFC 作物、加工素材入り Chest を block entity / container の NBT 保存・再読込で検証する。処理済み植物は再供給せず、未処理植物は再読込後の初回 tick だけ150,000 Aura を供給し、Ancient Leaves は `aura=1000` と client sync packet を保持して枯死しないことを確認する。`chunkUnloadKeepsTfauraState` は同じ状態を `ServerChunkCache#save` 後に forced ticket を外してチャンクを実際に unload し、`getChunkAt` で再読込してフラグ・Aura・成長カウンタ・作物・Chest が保持されることを検証する。
- E2E は `tests/e2e/new-world-integration.mjs` で、必須依存のコンテンツを並べたシーンを `/reload` 後に撮影し、対応範囲の成果物を撮影する。保存状態は `tfc:farmland/entisol` 上の `tfc:crop/wheat`、処理済み/未処理フラグを設定したオーラ植物、`aura=1000` の Ancient Leaves を含め、`forceload` とプレイヤー退避でチャンクを unload/reload し、`mct client reconnect` とサーバー停止・`run.sh` 再起動・再接続を経て撮影する。

