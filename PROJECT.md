# Project

Status: active

Project ID: terrafirmaaura
Mod ID: tfaura

## Platform

Minecraft: 1.21.1
NeoForge: 21.1.268
Java: 21

## Purpose

TerraFirmaAura v0.1.0 は、TerraFirmaCraft（以下 TFC）と Nature's Aura（以下 NA）を接続する NeoForge アドオンである。NA の初期魔術、古代木、魔術金属、Infused Iron 装備、オーラの生成・環境作用を TFC の資源体系、冶金、植物成長、家畜繁殖へ適合させる。NA 本体のオーラ管理・装置・完成装備を利用し、独立した魔術システムは構築しない。

開発は `new` ブランチで新規の Mod プロジェクトとして行う。既存 `main` のソース、データ、資産、履歴および GitHub 上の関連リポジトリ・資料の参照を明示的に許可する。旧版の挙動・数値・データ・資産を調査し、更新後の依存環境で機能を再実装する。既存コードを動作前提として改修する方式は採用しない。v0.0.x 以前のワールド、保存データ、設定、レジストリ ID、MOD パックの互換性は一切保証しない。

必須依存は TFC、NA、Patchouli とする。TFC Overdims は必須・任意依存のいずれにも含めず、Ancient Wood は個別に登録する。Nether に対する新規の互換機能は追加しない。既存の Nether オーラ植物の生成と NA 本体の Nether 効果は維持する。

Offering Table およびその生成物を用いる後続コンテンツの統合は行わない。ただし Sky・Depth は TFC 形式の金属素材とその基本加工レシピを登録する。Brilliant Grass は廃止し、Brilliant Fiber は NA 本体のアイテムを MOD パック側で利用するものとする。

## Features

### F-001: Ancient Wood の登録と樹木成長

#### Description

Ancient Wood を `tfaura` 名前空間の独自樹種として登録する。旧版の構成を維持し、TFC 標準の木材 factory、BlockItem、RegistryWood、葉・苗木の処理を利用する。登録対象は Log、Stripped Log、Wood、Stripped Wood、Planks、Lumber、Stairs、Slab、Fence、Log Fence、Fence Gate、Leaves、Sapling、Potted Sapling とする。Twig、Fallen Leaves、Door、Trapdoor、Button、Pressure Plate、収納・作業・動力設備等の追加木材派生品は対象外とする。

基本 ID は `tfaura:wood/<type>/ancient`、派生形状は TFC の対象版の命名規則に従う。Lumber は `tfaura:wood/lumber/ancient`。樹種属性は非針葉樹、木材色 TERRACOTTA_GREEN、樹皮色 COLOR_GREEN、autumn index 3、苗木の成長待ち時間8 TFC日とする。成長の土壌・明るさ・確率は TFC に従う。苗木の成長により生成される樹木の構造は旧版の `tfaura:tree/ancient` を基準とし、幹に `branch_direction=down` を設定する。手置き Log は TFC 標準の `none` とする。Ancient Tree の自然生成は追加しない。

TFC と同形状の木材加工、鋸による Lumber 生産、斧による樹皮除去、正しい工具による採取、一括伐採、フェンス接続、植木鉢、葉の支持判定を実装する。NA 本体の Ancient Wood はレジストリから削除せず、旧来の独立した木材クラフト6種のみ無効化し、対象範囲内の NA レシピでは TFAura の木材を使用する。Ancient Leaves のオーラ機能は F-002 で規定する。

#### Acceptance Criteria

##### AC-F001-001: 木材の登録と資産

Preconditions: 必須依存を満たす新規ワールドとクライアントがある。
Action: 登録ブロック・アイテム、木材タグ、BlockItem を列挙し、全形状を設置して表示を確認する。
Expected Result: 規定の14種類の形態が登録され、重複 ID、欠落モデル、欠落テクスチャがない。各形状の接続・透明部分・植木鉢・インベントリ表示が正常である。対象外の木材派生品は追加されない。

##### AC-F001-002: 木材加工と伐採

Preconditions: Ancient Log、適切な斧・鋸、木材加工材料、成長済み Ancient Tree がある。
Action: 樹皮を剥ぎ、Lumber と各派生材を加工し、成長した幹および手置き幹を伐採する。
Expected Result: TFC の同形状の加工数量・工具消耗・採取条件と一致する。成長木の一括伐採が動作し、手置き幹は TFC 標準の伐採規則に従う。葉の原木支持判定が機能する。

##### AC-F001-003: 苗木の成長

Preconditions: 適正土壌・光量に設置された Ancient Sapling と不適正条件の対照個体がある。
Action: Calendar を8 TFC日以上進め、成長試行を行う。苗木を植木鉢に植え、別の苗木を保存・再読込する。
Expected Result: 適正条件では旧版相当の Ancient Tree に成長し、不適正条件では成長しない。植木鉢と成長時刻の保存が機能する。新規チャンクへ Ancient Tree を自然配置する feature は存在しない。

##### AC-F001-004: 木材の魔術進行への統合

Preconditions: F-010 の Ritual of the Forest と対象レシピがロードされている。
Action: Ancient Sapling の儀式を実行し、得た苗木を成長させ、対象の木材レシピを調べる。
Expected Result: `tfaura` の Ancient Sapling を2個取得する。旧版の NA Ancient Wood クラフト6種は無効であり、対応範囲内の木材要求は TFAura の素材を使用する。対象外の NA レシピには変更を加えない。

### F-002: Ancient Leaves・Golden Leaves・Decayed Leaves

#### Description

`tfaura:wood/leaves/ancient`、`tfaura:wood/leaves/golden`、`tfaura:wood/leaves/decayed` を実装する。TFC の葉と同等の支持距離10、fluidlogging、移動減速、採取条件、葉の描画を基準とする。Ancient Leaves と Golden Leaves は原木支持の喪失による TFC の葉の decay を維持する。Twig、Fallen Leaves は生成しない。

Ancient Leaves は専用 BlockEntity と NA の Aura Capability により `NaturalAuraContainer(TYPE_OVERWORLD, 2000, 500)` 相当の保持・転送機能を持つ。オーラ色は13522057とし、残量を保存・同期する。保持オーラの枯渇時に Decayed Leaves に変換する。

Golden Leaves は `naturesaura:gold_fiber` を使用して対応する葉を変換した結果として生成する。stage 0～3、stage 2以降の隣接葉への伝播、stage 3 の金色粒子および75%の確率で `naturesaura:gold_leaf` を落とす処理を維持する。通常の葉ブロック回収はハサミまたは Silk Touch に限定する。変換対象は TFC の季節葉・果樹葉、TFAura の対象葉、`#tfaura:golden_leaves_convertible` で追加した葉、および AFC (`afc`)・TFC Overdims (`tfcoverdims`) の適格な葉とする。自身・Decayed Leaves は再変換の対象外とする。互換はタグや namespace 判定で実現し、他のアドオンの必須依存は追加しない。

Decayed Leaves はランダム Tick により空気へ変化し、通常の資源を生産しない。

#### Acceptance Criteria

##### AC-F002-001: 古代木のオーラ保持と枯死

Preconditions: 支持された Ancient Leaves と NA のオーラ受給手段がある。
Action: Capability を取得し、保存・再読込を挟んでオーラを段階的に取り出す。
Expected Result: 初期容量2,000、転送設定500、Overworld 型を返す。残量が保存・同期され、枯渇時だけ Decayed Leaves に変化する。新規設置以外の保存・再読込で残量が復元・再生成されない。

##### AC-F002-002: 葉の変換と金色葉の生成

Preconditions: 支持された対象葉、対象外のブロック、Brilliant Fiber がある。
Action: Fiber を使用し、各 stage の成長・伝播・採取を複数の固定乱数シードで試験する。
Expected Result: 適格な葉だけが変換され、stage 0～3 の状態を遷移する。伝播は stage 2以降に限り、Gold Leaf は stage 3 のみで75%の loot 条件を持つ。対象外ブロックは変化しない。

##### AC-F002-003: 枯死と葉の表示

Preconditions: 支持された Ancient/Golden Leaves と Decayed Leaves がある。
Action: 支持原木を除去し、枯死葉の random tick、工具による回収、各 stage の描画と粒子を確認する。
Expected Result: TFC の支持・採取規則に従い、Decayed Leaves はランダム Tick で消滅する。描画、透明部分、stage 3 の粒子が正常で、Twig/Fallen Leaves の生成がない。

### F-003: オーラ植物と自然生成

#### Description

以下の5植物を Block・BlockItem として独自登録する。ID は `tfaura:plant/<name>`。Aura Bloom、Aura Mushroom は TFC の BUSH_PLANTABLE_ON、Aura Cactus は DRY_PLANT_PLANTABLE_ON に従う。Crimson Aura Mushroom と Warped Aura Mushroom は対応する Nylium のみを設置・生成地とする。採取、形状、描画、光量等の個別設定は参照リビジョンの同名植物に従う。

Overworld の placed feature は `#tfc:feature/land_plants` に接続する。気候条件は下表の通り。各 feature は in_square、WORLD_SURFACE_WG、TFC climate filter を利用し、min/max elevation=-64/320、rain_variance_absolute=false とする。パッチ形状・配置試行は旧版の configured feature を基準とする。

| 植物 ID 末尾 | rarity | 温度 ℃ | 地下水量 | 降水変動 | 森林度 |
| --- | ---: | --- | --- | --- | --- |
| aura_bloom | 32 | -5～28 | 180～500 | -0.6～0.75 | 1～4 |
| aura_cactus | 28 | 12～40 | 0～120 | -1～0.35 | 0～1 |
| aura_mushroom | 18 | 0～26 | 260～500 | -0.5～0.8 | 2～4 |

Nether の2植物は既存の NA feature と biome modifier の必要な置換のみを行い、Overworld には生成しない。feature 呼び出しごとの生成確率1/10、試行3～8回、水平±5、上下64の探索、対応 Nylium のみに配置する旧版の仕様を維持する。Overdims 等の新規地形・気候対応は行わない。NA の同種植物との二重の自然生成を避ける。

5植物は自然生成直後の初回 server tick にのみ150,000 Aura を周囲へ供給する。生成フラグは保存し、回収・再設置、チャンクの再読込、隣接更新では再供給しない。

#### Acceptance Criteria

##### AC-F003-001: 植物の設置と採取

Preconditions: 5種類の植物と対応する土壌、非対応土壌がある。
Action: 各植物を両条件に設置し、支持を除去し、採取してクライアント描画を確認する。
Expected Result: 各植物が規定の支持条件に従い、旧版相当の採取結果を返す。欠落モデルがなく、アイテムは独立した植物のスプライトを表示する。

##### AC-F003-002: Overworld と Nether の配置

Preconditions: 気候境界値を検証する環境と、対応する Nether バイオーム・Nylium がある。
Action: 読み込まれた feature の条件を検査し、固定シードで適格・不適格地点の生成処理を実行する。
Expected Result: Overworld 3種は表の配置・気候条件を満たす。Nether 2種は対応 Nylium にのみ生成される。同種の NA 植物が重複生成せず、他の地形・鉱脈 feature は変更されない。

##### AC-F003-003: 一度限りのオーラ供給

Preconditions: 自然生成された各植物と手置きの対照植物がある。
Action: 初回 tick の前後、保存・再読込後、回収・再設置後の Aura 差分を測定する。
Expected Result: 自然生成個体の初回処理だけが各150,000 Aura を供給する。手置き個体、処理済み個体の再読込および再設置による追加供給は0である。

### F-004: Brilliant Grass の廃止と Brilliant Fiber

#### Description

Brilliant Grass を登録しない。旧版の `tfaura:plant/brilliant_grass`、生成、拡散、収穫 loot、モデル、画像、翻訳、タグへの追加はすべて再実装対象外とする。

Brilliant Fiber は NA 本体の `naturesaura:gold_fiber` をそのまま使用する。TFAura 独自の Fiber アイテム・新規取得レシピ・取得用植物を追加せず、NA 本体の Fiber レシピにも上書きを行わない。取得経路の TFC 向け調整は KubeJS・データパック等の MOD パック側に委ねる。KubeJS への依存は追加しない。Fiber を取得した後の葉変換・魔術クラフトは TFAura の対応範囲に含める。

#### Acceptance Criteria

##### AC-F004-001: 廃止資産と登録の不存在

Preconditions: v0.1.0 のビルド成果物がロードされている。
Action: ブロック・アイテム・feature・レシピ・タグ・loot・資産と翻訳を検査する。
Expected Result: Brilliant Grass の登録、生成、収穫機能および参照が存在しない。独自 Fiber アイテムも存在しない。

##### AC-F004-002: MOD パックからの利用

Preconditions: NA 本体の Fiber と、外部データパックでそのアイテムを出力するテストレシピがある。
Action: データパックをロードして Fiber を取得し、Golden Leaves 変換および Gold Brick 等の対応レシピに使用する。
Expected Result: NA 本体 ID の Fiber がそのまま使用され、TFAura による取得制限・強制変換・競合レシピ上書きがない。KubeJS 非導入でも動作する。

### F-005: 4種の TFC 金属素材

#### Description

Infused Iron、Tainted Gold、Sky、Depth を TFAura 固有の RegistryMetal として扱う。全4種について ingot、double_ingot、sheet、double_sheet、rod の5フォーム、計20アイテムと溶融 Fluid の source/flowing を登録する。ID は `tfaura:metal/<form>/<metal>` および `tfc:metal/<metal>` / `tfc:metal/flowing_<metal>`。NA 本体の同名インゴットは別アイテムのまま維持する。TFC More Items 形式、金属ブロック、追加装備等はこの Feature では登録しない。

| Metal ID | 融点 ℃ | 鍛造 Tier | Rarity | 色 |
| --- | ---: | ---: | --- | --- |
| infused_iron | 1535 | 3 | uncommon | #3BAC42 |
| tainted_gold | 1060 | 1 | uncommon | #AC672A |
| sky | 1540 | 5 | rare | #8FD7F8 |
| depth | 1600 | 6 | epic | #5E4C67 |

熱容量・加熱可能温度・溶接温度等の TFC metal/heat データは参照リビジョンの対応する金属データを正とする。インゴット積みの画像は TFC の固定参照パスに対応させる。溶融 Fluid は TFC の molten_still/molten_flow に金属色を適用する。素材の外観は Infused Iron=wrought iron、Tainted Gold=gold、Sky=blue steel、Depth=black steel の TFC 形状と NA 元インゴットの色を基準とする。

#### Acceptance Criteria

##### AC-F005-001: 金属フォームと Fluid

Preconditions: 必須依存 MOD と TFAura がロードされている。
Action: 4金属のフォーム、Fluid、熱データ、タグ、rarity、色を列挙する。
Expected Result: 20アイテムと4組の source/flowing Fluid が存在し、表と参照データに一致する。NA 本体インゴットは別 ID のままである。4種以外の独自金属・規定外フォームは追加されない。

##### AC-F005-002: 金属素材の表示

Preconditions: 4種全フォームの ItemStack、溶融金属の表示環境および積み置き可能なインゴットがある。
Action: 各アイテムのインベントリ、インゴット積み、溶融 Fluid の表示をクライアントで確認する。
Expected Result: TFC に準拠した形状・金属色が識別でき、欠落テクスチャ・モデル・Fluid 描画異常がない。

### F-006: 4金属の基本加工

#### Description

4金属すべてに旧版と同等の基本加工レシピセットを提供する。フォームごとの溶融量は ingot=100、double_ingot=200、sheet=200、double_sheet=400、rod=50 mB とする。金床において ingot 1個から rod 2個、double_ingot 1個から sheet 1個を作る。鍛造ルールは旧版と同じ `hit_last`、`hit_second_last`、`hit_third_last`、Tier は F-005 の表に従う。溶接では ingot 2個から double_ingot 1個、sheet 2個から double_sheet 1個を得る。溶接の可否・温度は TFC の既存システムに従う。鋳造は旧版に存在する基本加工の範囲に限り、独自の鋳造・合金・金属生成経路は追加しない。

加工レシピは `tfaura` 名前空間で定義する。TFC 金属フォームタグに接続しつつ、Sky・Depth の NA 本体インゴットを TFAura の加工レシピに意図せず投入できる共通タグ構成は避ける。Sky・Depth については Creative や MOD パックから取得した TFAura 金属を加工できればよく、標準のサバイバル入手経路は保証しない。NA の金属生成・圧縮・展開レシピを Sky・Depth 用に変更しない。

#### Acceptance Criteria

##### AC-F006-001: 加熱と金属量

Preconditions: 4種全フォームと TFC の加熱設備がある。
Action: 各フォームを融点未満・融点以上まで加熱し、溶融結果を取得する。
Expected Result: 各金属の融点に従って対応 Fluid に変わり、規定量を返す。異なる金属の Fluid への変換、重複した heating レシピ、金属量の増殖がない。

##### AC-F006-002: 鍛造と溶接

Preconditions: 4金属の ingot/double_ingot/sheet と必要な Tier の金床、低 Tier の対照金床がある。
Action: Rod、Sheet、Double Ingot、Double Sheet の加工を温度・Tier・鍛造条件を変えて実行する。
Expected Result: 適格な条件でのみ規定数の完成品を取得する。加工前後の金属量が保存され、TFC の温度・Tier・鍛造規則を迂回しない。

##### AC-F006-003: Sky・Depth の独立性

Preconditions: NA 本体と TFAura の Sky・Depth 素材、全レシピおよびタグがロードされている。
Action: 両者の材料判定と出力を比較し、外部レシピで取得した TFAura 素材を加工する。
Expected Result: TFAura 素材に基本加工セットが存在する。NA 本体の Sky・Depth 生成・圧縮・展開・装備レシピは変更されず、本体素材と TFAura 素材を自動変換するレシピは追加されない。

### F-007: Infused Iron と Tainted Gold の魔術的取得

#### Description

Natural Altar で TFC の Wrought Iron Ingot 1個から TFAura Infused Iron Ingot 1個を作る。必要 Aura は15,000、処理時間80 ticks。TFC Gold Ingot 1個から TFAura Tainted Gold Ingot 1個を作る。必要 Aura は3,000、処理時間300 ticks。いずれも対応する NA altar recipe の ID を上書きする。

この2金属については、対応範囲内の NA レシピの入力・出力を TFAura のインゴットへ置換する。既存の NA 金属ブロックと TFAura Ingot の9:1圧縮・1:9展開および旧版の対応 altar レシピは維持する。NA の金属ブロック ID は維持し、TFAura 独自の金属ブロックは作らない。Offering Table および後続レシピには置換を適用しない。

#### Acceptance Criteria

##### AC-F007-001: Altar での金属生成

Preconditions: 組み立て済み Natural Altar、TFC Wrought Iron/Gold と十分な Aura がある。
Action: 各金属を個別に変換し、処理時間、オーラ消費、出力を測定する。不足条件も試験する。
Expected Result: 各1個の指定材料から TFAura の対応 Ingot 1個が規定時間・消費量で得られる。Aura 不足では本来の Altar 条件に従い、NA 本体インゴットを誤って出力しない。

##### AC-F007-002: 圧縮・展開と参照整合

Preconditions: TFAura の両金属 Ingot と NA の対応 Block がある。
Action: 9個の Ingot を圧縮し、Block を展開し、対象の魔術レシピを照合する。
Expected Result: 元の9個に戻る。対象範囲内で両金属を要求・生成するレシピは TFAura ID を使う。対象範囲外レシピは NA 本体の定義を維持する。

### F-008: Infused Iron 製工具・防具の製造

#### Description

Infused Iron の中間素材として Pickaxe Head、Axe Head、Shovel Head、Hoe Head、Sword Blade および Unfinished Helmet、Unfinished Chestplate、Unfinished Greaves、Unfinished Boots の9種類を `tfaura:metal/<form>/infused_iron` に登録する。完成品は NA 本体の Infused Iron 工具5種と防具4種を利用する。独自の完成品は追加しない。

TFC Wrought Iron 装備の工程と旧版の同装備レシピに従い、金床鍛造、木製 rod による工具組立、Sheet との溶接による防具完成を実装する。加工 Tier・鍛造ルール・金属投入量・溶接条件は参照リビジョンの対応レシピを正とする。旧作業台で完成品を直接クラフトする経路は置換・無効化する。TFC の鍛造ボーナスは完成品へ引き継ぐ。中間素材・完成品は実際の金属投入量に応じた heating を持ち、完成品は `use_durability: true` 相当で残存耐久値に比例する回収量とする。Sky・Depth の工具・防具は一切変更しない。

#### Acceptance Criteria

##### AC-F008-001: 工具の鍛造と組立

Preconditions: Infused Iron、適切な金床、木製 rod がある。
Action: 5種類の工具中間素材を鍛造し、異なる鍛造ボーナスを付けた状態で工具を組み立てる。旧直接レシピも試す。
Expected Result: 各中間素材から対応する NA 完成品を取得し、鍛造ボーナスが保持される。工具は規定の材料・金床条件を要求し、旧直接製法では取得できない。

##### AC-F008-002: 防具の鍛造と溶接

Preconditions: Infused Iron と必要な Sheet、適切な金床がある。
Action: 4種の Unfinished Armor を鍛造し、所定の Sheet と溶接する。
Expected Result: 対応する NA 完成防具が得られ、鍛造ボーナス、装備枠、元の特殊能力を保持する。中間素材・Sheet の消費は旧版の加工仕様と一致する。

##### AC-F008-003: 装備の溶かし戻しと資産

Preconditions: 9中間素材、耐久100%および部分消耗した9完成品がある。
Action: 加熱して Fluid 回収量を比較し、中間素材・完成品のインベントリ表示および装備表示を確認する。
Expected Result: 中間素材は投入金属量、完成品は投入金属量と残存耐久に応じて回収される。資源増殖・他金属への変換がなく、各中間素材と完成品の表示は正常である。

### F-009: Botanist 装備の TFC 対応

#### Description

Botanist's Pickaxe は通常 TFC rock の Cobble/Bricks および対応する Slab/Stairs/Wall を Mossy 形態へ変換する。実在する対応関係だけを追加し、向き・形状・waterlogged 等の共有状態を保持する。Botanist's Shovel は TFC 土壌 variant を維持し、Dirt を Grass、Grass を Grass Path へ変換する。通常3×3、スニーク1×1。草地化は耐久5、道化は変換ブロック数によらず耐久1を消費する。Botanist's Hoe は成熟した TFC 栽培作物を破壊した際に同種 Seed を25%で1個追加する。未成熟、Wild/Dead Crop、Double Crop の上部、Creative 破壊を対象外とする。NA 本体のそれ以外の装備能力は変更しない。

#### Acceptance Criteria

##### AC-F009-001: 石材の苔化

Preconditions: 全 TFC rock の対応する通常・苔付き形態と Botanist's Pickaxe がある。
Action: Cobble/Bricks とそれぞれの派生形状を変換し、対象外ブロックも試す。
Expected Result: 正しい Mossy 形態に対応付けられ、共有 BlockState が保持される。存在しない組合せは登録されず、対象外ブロックの挙動は変更されない。

##### AC-F009-002: 土壌の草地化と道化

Preconditions: 複数の TFC soil variant、適格・不適格地点を含む3×3領域と Botanist's Shovel がある。
Action: 通常およびスニーク使用で Dirt と Grass を変換する。
Expected Result: soil variant を保持して規定範囲内のみ変換される。草地化・道化の耐久消費はそれぞれ5・1であり、非対応ブロックは変化しない。

##### AC-F009-003: 種子の追加収穫

Preconditions: 成熟・未成熟・野生・枯死作物、Double Crop、Botanist's Hoe がある。
Action: 通常工具との対照を取り、固定乱数で成熟作物の破壊と除外条件を試験する。
Expected Result: 成熟栽培作物の通常 loot を保持し、25%の条件で同種 Seed を1個追加する。規定の除外条件では追加ドロップしない。

### F-010: Ritual of the Forest と Natural Altar

#### Description

Ritual of the Forest の中央苗木および対象レシピの苗木材料を `#tfaura:tree_ritual_saplings` に接続する。通常の TFC の1本植え樹種と適格な Ancient Sapling を対象とし、果樹・竹・2×2成長前提の苗木は除外する。儀式は成長・材料消費・結果取得まで NA 本体の処理を用い、必要な場合に限り TFC 苗木成長との互換を実装する。対象の儀式は F-016 の範囲に限定する。

Natural Altar は既存の NA multiblock を維持し、TFC Planks、通常 Rock Bricks、Chiseled Rock、Ancient Planks を適格な構成材として受け付ける。AFC (`afc`) や TFC Overdims (`tfcoverdims`) の Planks は既存の `#minecraft:planks` 経由で受け付ける。構造タグの拡張は Altar 自身に限定する。NA 本体の祭壇処理・オーラ消費・触媒・進行規則を維持し、対象レシピの材料・出力のみ必要な置換を行う。

#### Acceptance Criteria

##### AC-F010-001: 儀式の成立と苗木選択

Preconditions: 代表的な対応 TFC 苗木、除外苗木、祭壇・Ancient Sapling の儀式材料がある。
Action: 適格苗木を使って儀式を完成させ、除外苗木と不完全な構造で試行する。
Expected Result: 適格な苗木で本来の儀式が成立し、正しい出力を1回のみ得る。除外苗木・不完全な構造では成立しない。通常の苗木成長規則が無関係な地点で変更されない。

##### AC-F010-002: TFC 素材による Altar 構築

Preconditions: TFC 木材・石レンガ・模様入り石材、Ancient Planks、Altar、対応レシピ材料がある。
Action: 各適格素材で構造を構築して処理を実行し、不適格材を使用した構造と比較する。
Expected Result: 適格素材の構造が認識され、対応レシピが完了する。不適格材では認識されない。Altar の Aura 量・処理時間・構造判定のうち素材互換以外は NA の仕様と一致する。

### F-011: 初期素材と対象レシピの TFC 化

#### Description

F-016 で定義する調整対象範囲内に限り、旧版の材料互換を再実装する。TFC に相当する単一素材が存在する場合はそのアイテムを使用し、複数種を許容すべき素材は TFC/Common の既存タグを優先する。木材入力は原則として Planks ではなく `#tfc:lumber`、Ancient Planks の直接入力は Ancient Lumber を用いる。出力の Planks は変更しない。Bottle and Cork が対象範囲にある場合は栓に `#minecraft:wooden_buttons` を使用する。TFC の相当品がない Vanilla 素材は維持する。Brilliant Fiber の製作は F-004 に従う。

Gold Leaf 1個を TFC Quern で Gold Powder 2個に加工する。旧 Natural Altar の同生成経路は置換・無効化し、二重登録を避ける。Gold Brick は `naturesaura:gold_fiber` と `#tfaura:tfc_stone_bricks` を使用する旧版のレシピとする。タグには TFC の通常 Rock Bricks のみを含め、Cracked/Mossy/Chiseled、Vanilla Bricks、Fire Bricks は含めない。その他の初期素材・魔術装置は F-016 により選別された旧版の置換内容を参照する。

#### Acceptance Criteria

##### AC-F011-001: Gold Powder と Gold Brick

Preconditions: Gold Leaf、Quern、Brilliant Fiber、対象・対象外のレンガがある。
Action: Gold Leaf の石臼加工と Gold Brick のクラフトを実行し、旧 Altar レシピも試す。
Expected Result: Leaf 1個から Powder 2個が得られ、Gold Brick は対象の通常 Rock Bricks で作れる。対象外レンガおよび旧 Altar 製法では規定の生成が成立しない。

##### AC-F011-002: 対象レシピの材料互換

Preconditions: 対象レシピの分類表、NA 本体データ、TFC 素材、TFAura 素材がある。
Action: 全 REPLACE レシピの入力・出力・個数・必要部品を参照元と比較し、代表的なクラフトを実行する。
Expected Result: 対象の材料互換が成立し、存在しない ID や空タグを要求しない。変更されない個数・時間・消費量は元の仕様に一致する。対象外レシピの材料には変更がない。

### F-012: オーラ生成装置の TFC 対応

#### Description

Herbivorous Absorber は NA 本来の花に加え TFC 小型花と適格な TFAura 植物を消費対象にする。消費単位、生成量、上限等は NA 本来の処理を維持する。Offering Table のために共通の小型花タグを拡張せず、必要なら Absorber 専用タグ・限定的な判定拡張を使用する。

Swamp Homi は F-009 の TFC clean/mossy 岩石変換と同じ対応表を使用し、苔付き形態から通常形態へ戻す際に5,000 Aura を生成する。Shooting Mark は TFC Thrown Javelin=30,000、Glow Arrow=45,000 Aura として追加する。既存の NA 投射物は維持し、TFC Loose Rock は対象にしない。投射物の消費・再利用・処理条件は NA に従い、独自の無限生成経路を追加しない。対象外の装置への新規互換は行わない。

#### Acceptance Criteria

##### AC-F012-001: 花による生成

Preconditions: Herbivorous Absorber、NA の対象花、TFC 小型花、非対象植物がある。
Action: 各植物を生成条件下で装置に供給して Aura 差分と消費を測定する。
Expected Result: 対象花を消費し、NA 本来の生成規則で Aura が増える。非対象植物は消費されない。TFAura の変更によって Offering Table の花判定は拡張されない。

##### AC-F012-002: 苔の除去による生成

Preconditions: Swamp Homi と F-009 の苔付き TFC 石材がある。
Action: 対応する各形状を処理し、Aura と変換後 BlockState を測定する。
Expected Result: 苔付き形態から通常形態へ戻り、成功1回につき5,000 Aura を生成する。対応しない形態は処理しない。

##### AC-F012-003: 投射物による生成

Preconditions: Shooting Mark、TFC Javelin、Glow Arrow、NA 本来の対象投射物がある。
Action: 各投射物を装置の有効条件下で命中させ、Aura 生成量と再処理の可否を調べる。
Expected Result: Javelin は30,000、Glow Arrow は45,000 Aura を生成する。NA 本体の対象は従来通りで、同一投射物の処理・生成上限は NA の規則に従う。

### F-013: TFC 植物のオーラ成長促進

#### Description

NA の独自 drain spot effect として `tfaura:tfc_plant_boost` を登録する。Overworld の TFC/TFAura 植物と AFC (`afc`)・TFC Overdims (`tfcoverdims`) の適格な互換植物に作用する。TFC 作物・苗木・果樹苗・竹苗・草・葉・小型花・再生植物等の種別・タグで対象を判定し、AFC・TFC Overdims の適格な対象はハード依存を作らず維持する。明示タグ `#tfaura:aura_nature_effects` で対応対象を拡張する。Golden Leaves と Decayed Leaves は除外する。NA 本体効果と同一対象に重複した成長処理を行わない。Nether 向けの追加処理は実装しない。

以下の共通強度を F-013/F-014 に適用する。NA の基本値は1,000,000であり、spot と周辺 Aura の差分を `delta` とする。`intensity=clamp(abs(delta)/1,000,000,0.25,2.0)`。Tier 1=250,000～599,999、Tier 2=600,000～999,999、Tier 3=1,000,000以上。正の効果は spotAura が正、半径30の周辺差分が250,000以上の場合に発動する。探索回数係数は `ceil(abs(delta)/80,000/spotCount)`（最大160）、探索距離は `clamp(abs(delta)/100,000,4,45)`。Effect Powder による有効化・表示・更新頻度は参照リビジョンの本効果および NA API の規則に従う。`ModConfig` の `plantBoostEffect` を無効にした場合は表示・更新ともに行わない。

| 対象 | 成長処理 |
| --- | --- |
| 通常苗木 | tick counter を `clamp(24000*intensity,6000,240000)` 進め、段階別 random tick 回数に Tier を加え1～12回とする |
| 果樹苗 | 同量の TickingPlant tick を加え、段階別 random tick を行う |
| 竹苗・汎用植物 | 段階別 random tick を行う |
| 栽培作物 | 最終成長時刻を現在時刻から `clamp(18000*intensity,6000,336000)` 以上前に調整し、TFC growth tick を実行する。成長しなかった DefaultCrop で growth limit が正の場合は `clamp(0.04*intensity,0.02,0.35)` の成長を補助する。growth、yield、age を整合させる |
| 草 | 段階別 random tick +1回。Tier 2以上で、近くに草があり TFC の拡散条件を満たす Dirt を対応 Grass に変換する |

段階別 random tick 回数は Tier 1=1、Tier 2=3、Tier 3=`6+floor(intensity*2)`。成功した対象ごとに Tier 1=2,500、Tier 2=4,000、Tier 3=5,500 Aura を消費する。旧版の成功判定に従い、random tick を用いる対象は実際の BlockState 変化、作物は growth または状態の変化、草地化は変換成立を成功とする。Calendar 全体を進めず、土壌・栄養・気候等を無条件に解除しない。

#### Acceptance Criteria

##### AC-F013-001: 発動と段階判定

Preconditions: TFC 植物、制御された Aura spot、Effect Powder の有効・無効状態がある。
Action: delta=0、249999、250000、599999、600000、999999、1000000 と負値について効果を判定し、探索係数・範囲・消費量を検証する。
Expected Result: 指定の境界、spot の符号、旧版の Powder 条件でのみ動作し、距離・探索回数は上限を超えない。成功1回の消費量は Tier ごとの値と一致し、無効な試行では成功分の Aura 消費がない。

##### AC-F013-002: Calendar 植物の成長促進

Preconditions: 未成熟の TFC 通常苗木、果樹苗、竹苗、栽培作物と各対照個体がある。
Action: 固定条件・固定乱数で各 Tier の効果を発動し、個別 counter、growth、yield、age と Calendar を計測する。
Expected Result: 各植物が表の処理に従い、作物の成長・収量・表示段階は整合する。ワールド全体の Calendar は変更されず、成長不能条件を無条件に解除しない。

##### AC-F013-003: 草地化と対象分離

Preconditions: 隣接 Grass のある Dirt、隣接 Grass のない Dirt、対象外ブロック、Golden/Decayed Leaves、Vanilla 植物がある。
Action: 各 Tier で効果を発動し、本体の植物効果との適用対象も比較する。
Expected Result: Tier 2以上の適格 Dirt のみ草地化する。除外対象は独自効果で変化しない。本体効果と独自効果が同じ対象の成長を二重に処理しない。

### F-014: TFC 植物のオーラ不足による衰退

#### Description

NA の drain spot effect として `tfaura:tfc_plant_decay` を登録する。F-013 と同じ対象区分および強度を用いる。spotAura が負、半径50の周辺差分が負でその絶対値が250,000以上の場合に発動する。探索回数係数 `ceil(abs(delta)/90,000/spotCount)`、最大400。探索距離 `clamp(abs(delta)/70,000,4,85)` とする。対象位置で `tfaura:tfc_plant_decay` または `naturesaura:grass_die` の Effect Powder が有効な場合は衰退処理を実行しない。表示はプレイヤー位置で同じ Powder 判定を行い、有効なら `INHIBITED` とする。

| Tier | 作物 | 苗木 | 草・その他 |
| --- | --- | --- | --- |
| 1 | growth を0.015減少 | 成長 counter を reset | 旧版の軽度衰退処理 |
| 2 | `clamp(0.05*intensity,0.03,0.12)` 減少、枯死3～12% | 消滅2% | 草枯死3%、汎用非葉植物消滅2% |
| 3 | `clamp(0.12*intensity,0.08,0.35)` 減少、枯死12～75% | 消滅8～65% | 草枯死25～85%、汎用非葉植物消滅8～55% |

確率の強度依存式、段階ごとの葉変換・果樹・竹等の詳細な衰退分岐は参照リビジョンの `TFAuraTFCPlantDecayEffect` および `TFAuraTFCPlantEffect` を正とする。葉が枯死する場合は直接空気へ変えず Decayed Leaves に変換する。作物の growth と BlockState の年齢を整合させ、TFC の Dead Crop へ変換する。衰退を通常採取による資源取得に転用しない。独自効果による Nether 地形・植生の変換は行わない。

#### Acceptance Criteria

##### AC-F014-001: 発動条件と衰退範囲

Preconditions: 正・中立・負の Aura spot と、各距離に対照植物がある。
Action: 各 Tier 境界で効果を判定し、探索回数・距離・対象を検査する。
Expected Result: 負の条件と閾値を満たす場合にだけ動作し、係数・探索距離は規定上限を超えない。Effect Powder が対象位置で有効な場合は植物を変化させない。`ModConfig` の `grassDieEffect` を無効にした場合は表示・更新ともに行わない。対象外の地形・設備・鉱石を変換しない。

##### AC-F014-002: 作物・苗木・草の衰退

Preconditions: 各種植物、各 Tier の負の Aura、固定乱数を使用する試験環境がある。
Action: growth、counter、age、枯死・消滅判定を各段階で比較する。
Expected Result: 表の成長阻害・確率範囲および参照コードの詳細式に一致する。作物状態と growth が整合し、通常収穫の loot を発生させない。

##### AC-F014-003: 葉の枯死と本体効果の分離

Preconditions: 支持された適格葉、Golden/Decayed Leaves、Vanilla 植物と Nether の対照地点がある。
Action: 負の効果を実行し、葉の変換と時間経過、本体効果の適用を確認する。
Expected Result: 枯死する適格葉は Decayed Leaves を経由して消滅する。Golden/Decayed Leaves を再変換せず、同一対象への本体効果の重複がない。NA の Nether 本来の効果は維持され、新規の Nether 互換処理は存在しない。

### F-015: TFC 動物の繁殖促進と敵対化

#### Description

Increase of Fertility は NA の `naturesaura:animal` ID を維持し、旧版と同様に TFC 家畜向けの効果に差し替える。spot が正、半径30の delta が1,500,000以上、Effect Powder が有効な場合に動作する。更新間隔200 game ticks、chance=`ceil(abs(delta)/500000/spotCount)`（最大50）、探索半径=`clamp(abs(delta)/150000,5,35)` とする。対象は Animal かつ TFCAnimalProperties を持つ家畜であり、TFC 本体の ready/mate 条件（成体、親密度0.3以上、空腹でない、未受精、交配間隔、同種・異性）を満たすペアに限定する。メスの TFC 繁殖処理により哺乳類の妊娠・遺伝情報、卵生家畜の受精を成立させ、オスの最終交配時刻を更新する。成功1回につき3,500 Aura を消費する。成長、妊娠、孵化期間は変更せず、野生動物の自然繁殖は追加しない。

Inexplicable Anger（`naturesaura:anger`）は NA 本来の NeutralMob への効果を維持し、TFC 家畜・野生動物への対象拡張を再実装する。TFC 捕食動物は Brain の攻撃対象と戦闘 Activity を含む既存 AI へ正しく状態を伝達する。発動閾値、範囲、頻度および対象選択は参照リビジョンの `TFAuraTFCAngerEffect` を基準とする。新規の Nether Mob 対応は行わない。

#### Acceptance Criteria

##### AC-F015-001: 哺乳類の交配

Preconditions: 交配可能な TFC 哺乳類の同種異性ペアと、未成熟・空腹・低親密度・妊娠中・交配待機中等の対照個体がある。
Action: 閾値未満・閾値以上、Powder の有無、適格・不適格ペアで効果を試行する。
Expected Result: 全条件を満たすペアだけに TFC の妊娠・遺伝情報が設定され、オスの交配時刻が更新される。成功時のみ3,500 Aura を消費し、妊娠日数・成長日数は変化しない。

##### AC-F015-002: 卵生家畜の交配

Preconditions: 適格な TFC 卵生家畜ペア、対象外の野生動物がある。
Action: 繁殖促進効果を実行し、その後の TFC の産卵・孵化処理を検証する。
Expected Result: TFC の受精状態が設定され、既定の産卵・孵化に従う。即時成長・孵化や野生動物の繁殖処理を追加しない。

##### AC-F015-003: 敵対化の対象と AI

Preconditions: TFC 家畜・野生動物・捕食動物、NA 本来の NeutralMob、効果を受ける適格プレイヤーがある。
Action: 負の Aura 効果を制御条件下で発動し、攻撃対象・AI 状態と正または中立の対照を比較する。
Expected Result: 本体対象の挙動を維持し、適格な TFC 動物にも旧版の敵対効果が作用する。捕食動物の Brain と戦闘状態が整合し、他の AI に恒久的な変更を加えない。

### F-016: レシピの対応範囲と Offering Table 以降の除外

#### Description

旧版の NA 全レシピ ID 一括上書き方式を廃止し、対象版の NA の全レシピを調査して次の4区分に分類する。分類はレシピ ID 単位とし、各判定の根拠と入出力の依存関係を `docs/recipe-scope.md` 等の参照可能な一覧に記録する。実装する Feature に対応する具体的な変更だけを収録する。

| 区分 | 意味 |
| --- | --- |
| REPLACE | 対応対象で、TFC 適合に必要な材料・出力・製造方式の置換を行う |
| DISABLE | 対応対象で、競合する取得・製造経路を無効化する |
| KEEP | 対応対象だが置換不要、または明示的に本体定義を維持する |
| OUT_OF_SCOPE | Offering Table 以降、その他の今回の非対象であり調整しない |

分類の優先順位は OUT_OF_SCOPE、明示的な KEEP、DISABLE、REPLACE、その他 KEEP の順とする。NA 本体のレシピと同一内容の JSON を再収録しない。旧版のレシピ上書きは比較資料であって、新版の上書き一覧ではない。必要な対象レシピは同名上書きし、追加の TFC 加工レシピは `tfaura` の ID を使用する。

**Offering Table 以降の境界。** NA 本体の Offering Table 自身の製作と機能、全 offering recipe、その固有出力（Sky Ingot、Clock Hand、Token of Euphoria/Grief/Rage/Terror 等、実データを正とする）およびそれらに依存する後続コンテンツを OUT_OF_SCOPE とする。依存関係は本体レシピの材料・タグ・出力・レシピ方式を確認し、直接・間接依存を追跡する。Offering Table を製作するための前段素材や Tree Ritual で取得する前段 Token は、それだけを理由に除外しない。複数の生成経路を持つ素材は経路ごとに調べ、Offering Table と無関係に取得できる前段素材まで一律に除外しない。

最低限、次の対象には旧版の変更を再実装しない。

- `naturesaura:offering_table` のレシピ、構造・花判定、全 `naturesaura:offering/*` レシピ。
- NA の Sky/Depth Ingot とそれらの生成・圧縮・展開、工具・防具・後続装置。旧版の Sky/Depth 装備の無効化と `[Disabled]` tooltip も撤廃する。F-005/F-006 の独自4金属登録と基本加工だけは例外として実施する。
- Energetic Aura Forge（`naturesaura:rf_converter`）、Everlasting Spring（`naturesaura:spring`）、その他 Offering Table の出力に依存する装置・アイテム。専用の FE 変換有効化、流体処理、素材置換、ツールチップ変更、タグ・マルチブロック拡張は追加しない。
- 後続コンテンツのレシピを成立させる目的での共通タグへの独自素材の追加、汎用レシピイベントによる置換、Mixin による間接変更。F-001/F-005/F-006 で必要となる標準 TFC/Common タグへの接続自体は許容するが、後続レシピ向けの意図的な追加・橋渡しは行わない。

**対象内の無効化。** 旧版で TFC の地質・生物・季節・加熱システムと競合した以下の機能は、OUT_OF_SCOPE に該当しない限り DISABLE とする。該当レシピを `neoforge:false` で無効化し、完成品を持つ装置は `[Disabled]` のローカライズ可能な tooltip を表示する。レジストリからは削除しない。Mineral Amassing は入手レシピの無効化のみとし、Creative 等で取得された Powder のランタイム無効化は行わない。

| コンテンツ | 対象レシピ ID またはパス |
| --- | --- |
| Canopy Diminisher | `naturesaura:oak_generator` |
| Disentangler of Mortals | `naturesaura:animal_generator` |
| Altar of Birthing | `naturesaura:animal_spawner` と全 `animal_spawner/*`（装置が対象内の場合） |
| Extraneous Firestarter | `naturesaura:tree_ritual/furnace_heater` および存在する他の取得レシピ |
| Armorer's Aid | `naturesaura:blast_furnace_booster` |
| Winter's Calling | `naturesaura:snow_creator` |
| Cloudshifter | `naturesaura:weather_changer` |
| Mineral Amassing | `naturesaura:tree_ritual/ore_spawn_powder` |

その他の対象内コンテンツ（Environmental Eye/Ocular、Effect Powder、Eir's Token、Aura Cache 等）のレシピは、旧版で実際に実施された素材置換に限り必要な変更を引き継ぐ。旧版の未実装方針を新規の実装要求として扱わない。NA 本来のオーラ管理、Crimson Overgrowth、Crimson Decay、Natural Storage、その他の未拡張効果は本体定義を維持する。Nether と End の新規互換処理を作らない。

Offering Table 以降のサバイバル進行の成立は受入要件としない。対象内の進行に必要な Brilliant Fiber の外部供給は F-004 に従う。

#### Acceptance Criteria

##### AC-F016-001: レシピ分類の完全性

Preconditions: 対象版 NA 本体のレシピ全体、参照リビジョンの上書きレシピ、および v0.1.0 の分類一覧と JAR がある。
Action: レシピ ID の集合を突合し、分類一覧の一意性と Offering Table 出力に対する依存関係、実際の追加・上書き JSON を検査する。
Expected Result: NA の全レシピが漏れなく4区分のいずれか一つに分類される。REPLACE/DISABLE の根拠が明示され、KEEP/OUT_OF_SCOPE の同名上書きは0件である。重複 ID、理由のない上書き、内容が本体と同じだけの再収録がない。

##### AC-F016-002: Offering Table 以降の非干渉

Preconditions: TFC+NA+Patchouli の対照環境と TFAura を追加した環境、分類済み OUT_OF_SCOPE 一覧がある。
Action: Offering Table と全 offering recipe、Sky/Depth の生成・装備、FE 発電、後続装置のレシピ・機能変更・tooltip・専用タグを比較する。
Expected Result: TFAura 由来のレシピ置換、無効化、機能差し替え、専用タグ拡張、Disabled 表示が存在しない。Offering Table の小型花判定に TFAura 独自の互換判定が追加されない。F-005/F-006 の TFAura 金属素材のみ例外として登録・加工できる。

##### AC-F016-003: 対象内競合レシピの無効化

Preconditions: DISABLE に分類されたレシピ・装置と、同種の OUT_OF_SCOPE 装置がある。
Action: レシピマネージャ、通常取得経路、クライアント tooltip を検査する。
Expected Result: DISABLE 対象の指定取得経路のみ無効で、該当装置に Disabled 表示がある。OUT_OF_SCOPE の装置・Sky/Depth 装備に旧版の Disabled 表示・レシピ無効化がない。Mineral Amassing のランタイムに追加の制限はない。

##### AC-F016-004: 依存元の効果・次元システムの維持

Preconditions: 必須依存だけの対照環境と TFAura を追加した環境がある。
Action: NA の本体オーラ管理、未拡張効果、Nether 固有効果、TFC Calendar および次元設定を比較し、Mod metadata とクラス参照を検査する。
Expected Result: 明示されたオーラ効果・植物生成以外の次元・気候・Calendar・地形処理に変更がない。Overdims の API、Mod ID を用いた連携、必須・任意依存は存在せず、Overdims 非導入で機能する。

### F-017: Item Size / Weight と表示の統合

#### Description

TFAura の登録アイテムと対応範囲内の NA アイテムに対して TFC の Size/Weight を整合させる。旧版の `docs/item_size.md` を分類の基準とするが、OUT_OF_SCOPE の NA アイテムへの独自 item_size 定義は追加しない。4金属フォームは F-005/F-006 の対象として扱い、TFC の共通タグによる定義を優先する。独自の金属フォーム・木材・植物は TFC の同等品に合わせる。TFC の既定値で要件を満たす場合は重複定義しない。

| 分類 | Size | Weight |
| --- | --- | --- |
| 植物・粉末 | tiny | very_light |
| Brilliant Fiber | small | very_light |
| Ingot | large | medium |
| Log/Wood | very_large | medium |
| Lumber | normal | light |
| Slab | small | very_light |
| 一般建材・葉・苗木 | small | light（個別の TFC 定義を優先） |
| 工具 | very_large | very_heavy |
| 防具 | large | very_heavy |

対象の機能ブロックは一律に扱わず、TFC の table/chest/minecart/bloomery/power loom/grill 等の相当設備を参照する。レシピや機能を変更しない後続コンテンツにサイズ調整を加えることはしない。

登録アイテムは TFAura の Creative Tab に過不足なく表示し、アイコンは Ancient Lumber とする。登録アイテム・ブロック、独自効果と必要な tooltip は en_us / ja_jp に翻訳する。植物・苗木の item model は独立した `minecraft:item/generated` のスプライトを使用する。モデル・Blockstate・テクスチャ・言語・描画タイプ・粒子・金属色を各コンテンツの機能に整合させる。

#### Acceptance Criteria

##### AC-F017-001: サイズ・重量の一致

Preconditions: すべての TFAura アイテム、対応範囲内の NA アイテム、比較対象の TFC アイテムがある。
Action: TFC の実際の Size/Weight 解決結果と適用される定義を調べ、容器への投入とスタック上限を比較する。
Expected Result: 各アイテムの Size/Weight が TFC 相当品・本 Feature の規定に一致し、重複する独自定義がない。OUT_OF_SCOPE の NA アイテムに TFAura 固有の Size/Weight 定義が追加されない。

##### AC-F017-002: Creative Tab と言語

Preconditions: 英語・日本語のクライアントと登録アイテムの一覧がある。
Action: Creative Tab を開き、全登録アイテム・ブロックの名称、tooltip、アイコン、表示回数を検査する。
Expected Result: 全登録アイテムが適切に一度ずつ表示され、Ancient Lumber を Tab アイコンとする。未翻訳キー・欠落モデル・Brilliant Grass・対象外の独自装備が表示されない。

##### AC-F017-003: 資産の参照整合

Preconditions: Datagen およびビルド済みの全リソースと必須依存の資産がある。
Action: JSON、モデル・Blockstate・テクスチャ・タグ・loot・レシピ参照を検査し、クライアントで対象の植物・木材・金属・装備・魔術装置を表示する。
Expected Result: 未解決参照、不正 JSON、欠落テクスチャ、描画例外がなく、各 Feature の視覚要件を満たす。不要な旧版リソースや対象外の翻訳上書きは残存しない。

### F-018: 新規ワールドでの統合動作

#### Description

新規ワールドを前提とし、必須依存のみのクライアント・専用サーバーで実装対象の機能が成立することを保証する。TFAura 固有の保持 Aura、自然生成フラグ、植物成長等の永続状態を新規保存データで保存・再読込し、必要な状態をクライアントに同期する。

標準の統合確認では、MOD パック側から Brilliant Fiber を供給し、TFC の木材・冶金・農業素材を用いて初期魔術、Ancient Tree、Natural Altar、Infused Iron/Tainted Gold、Infused Iron 装備、オーラ生成・環境効果を順に試験する。Offering Table および後続コンテンツの成立は要求しない。Sky/Depth の基本加工は外部供給した TFAura 素材を使用して確認する。

#### Acceptance Criteria

##### AC-F018-001: 必須依存による起動

Preconditions: 更新・確定済みの Java、Minecraft、NeoForge、必須依存 MOD と v0.1.0 JAR がある。旧版 TFAura、Overdims、KubeJS、他の任意アドオンは導入していない。
Action: Gradle の解決済み依存、Mod metadata、専用サーバー・クライアントの実際のバージョンを照合し、専用サーバーとクライアントを起動して新規ワールドに接続し、データパックをロード・再ロードする。
Expected Result: 更新・確定済みの依存バージョンがビルド・検証環境で一致し、Mod metadata がその環境を許容する。Registry、Mixin、データロード、クラスロード、通信時のエラーがなく接続できる。依存が不足する場合は MOD ローダーの通常の依存エラーで拒否される。

##### AC-F018-002: 対応範囲の統合進行

Preconditions: 新規ワールド、外部レシピで入手した Brilliant Fiber、必要な TFC 素材・設備および対象の NA 装置がある。
Action: Golden Leaves、Gold Leaf/Powder、Tree Ritual、Ancient Wood、Natural Altar、両魔術金属、Infused Iron 装備、対応オーラ生成装置と環境効果を順に実行する。
Expected Result: 対応範囲の製作と機能が成立する。欠落 ID・空タグ・循環した必須素材要求等により初期進行が停止しない。Offering Table 以降の取得を必須とする新規レシピは追加されない。

##### AC-F018-003: 保存・再読込と同期

Preconditions: 新規ワールドに処理済み・未処理のオーラ植物、部分消費済み Ancient Leaves、成長途中の苗木と作物、加工素材が存在する。
Action: チャンクの unload/reload、サーバー停止・再起動、クライアント再接続を行う。
Expected Result: 各状態が適切に保存され、表示とサーバー状態が一致する。処理済み植物のオーラ再供給や古代葉の Aura 再生成が発生しない。旧版保存データの移行処理を要求しない。

## Global Requirements

- MOD 名 `TerraFirmaAura`、MOD ID `tfaura`、バージョン `0.1.0`、基本 Java パッケージ `net.claustra01.tfaura` を使用する。Minecraft 1.21.1 / Java 21 を維持し、NeoForge、TFC、NA、Patchouli および関連するビルドツールは、開発開始時に Minecraft 1.21.1 と相互に互換性のある最新安定版へ更新する。2026-12-11 に確認した初期基準版は NeoForge 21.1.268、TFC 4.2.16、NA 41.10、Patchouli 1.21.1-93-neoforge とする。より新しい安定版がある場合は公式配布情報と依存要件を確認し、計画確定前に Platform、依存バージョン記述、Gradle 設定および Mod metadata を整合させる。更新可能な依存を旧版のバージョンへ固定することは禁止する。ビルド・GameTest・E2E のクライアント・専用サーバーは確定した同一バージョンを使用する。依存の選定根拠と解決済みバージョンを記録し、動的バージョン指定は使用しない。対応範囲は実際に検証した版を基準とし、未検証の将来版への無条件の対応は保証しない。 依存版の確認先は [NeoForge Maven](https://maven.neoforged.net/releases/net/neoforged/neoforge/)、[TFC Releases](https://github.com/TerraFirmaCraft/TerraFirmaCraft/releases)、[Nature's Aura Files](https://www.curseforge.com/minecraft/mc-mods/natures-aura/files/all)、[Patchouli Files](https://www.curseforge.com/minecraft/mc-mods/patchouli/files/all) とする。
- ゲーム処理の権威は server 側に置き、必要な状態だけを client に同期する。共通コードや必須初期化から client 専用クラスを参照しない。専用サーバーでロードできることを必須とする。
- TFC の Calendar、農業、動物、生存、加工、収納機能、および NA の Aura 管理・Capability・装置処理を尊重する。既存の保存・成長・消費・資源量の規則を不必要に再実装しない。未ロードチャンクを独自に強制ロードせず、効果の探索・反復回数には規定の上限を適用する。
- 登録 ID・タグ・レシピ・翻訳・資産は対象版の実際の pack layout に従う。全 JSON は BOM なし UTF-8。新規データには原則 `tfaura` 名前空間を用いる。ただし TFC の Fluid・固定参照パス、明示的な依存元レシピ・タグ・feature 上書きは各 Feature の規定に従う。依存元の全データを複製しない。
- 各 Feature の AC は `tests/acceptance.json` に実際の検証を対応付ける。ゲーム状態・処理・レジストリ・データについては NeoForge GameTest、表示・GUI・モデル・tooltip 等については MC Pilot を用いた E2E を使用する。同一 AC に両種の検証が必要な場合は両方を登録する。確率処理は制御された乱数・境界値・複数の固定シードで検証し、偶然の成功を合格基準にしない。
- Gradle のコンパイル、ビルド、GameTest が成功すること。GameTest は Harness が利用する JUnit XML を出力し、対象テスト名と `tests/acceptance.json` の対応が一致すること。E2E は実際のクライアント・サーバーで実行し、画面証跡を保存する。未実行の検証を成功扱いしない。
- 本書を製品仕様の正本とし、実装上のクラス・API・データ生成・検証手順は `AGENTS.md` と必要な詳細文書へ記録する。Feature/AC ID は変更しない。マイルストーン計画とテスト対応は Harness が生成・管理するため、本書に実装順序や進捗の固定表は設けない。
- README には利用者向け概要、必須依存、対応範囲、Brilliant Fiber と Sky/Depth の MOD パック向け供給前提、旧ワールド非対応を明記する。ライセンス・第三者資産の出典は既存権利と整合させる。

## Constraints

- `new` ブランチ上に対象版 NeoForge MDK を基礎とする新規ワークスペースを構築する。`main` を変更しない。旧ソース・旧生成済み JSON・旧テスト・旧 Harness 進捗の一括コピーを禁止する。必要なアルゴリズム・数値・利用権の確認されたテクスチャや樹木構造等は、各 Feature を満たすために選択して再利用してよい。旧コードの全体構成は要件ではない。
- 以下のリビジョンを旧版仕様値と Harness 書式の再現用基準とする。固定するのは本書が引用する旧版の仕様値であり、調査対象をこれらのリビジョンに限定するものではない。既存のローカル `main`、GitHub 上の `main`・その他のブランチ・タグ・コミット・履歴・Issue・Pull Request・Release・文書、依存元の公式リポジトリおよび必要な関連 MOD の公開ソース・資料を、実装・計画・レビュー・検証時に参照してよい。`git show`、`git log`、別 worktree、読み取り専用 clone 等を利用してよく、`main` への変更・コミット・マージは行わない。後から参照元の `main` が変更されても、本書の要件値を自動的に変更しない。
  - TerraFirmaAura `main`: [3c8499723f87589e8c31506c9ee2bcc3fdc2ed88](https://github.com/lau-mods/terrafirmaaura/tree/3c8499723f87589e8c31506c9ee2bcc3fdc2ed88)。`AGENTS.md`、`docs/aura_content.md`、`docs/item_size.md`、`gradle.properties`、`src/main/java/`、`src/main/resources/` を参照する。本書と矛盾する旧仕様は継承しない。
  - modding-harness `main`: [3fc6ee6422c0645349475549171279607a345d9a](https://github.com/lau-mods/modding-harness/tree/3fc6ee6422c0645349475549171279607a345d9a)。`templates/PROJECT.md`、`README.md`、`src/spec/parser.ts`、`src/spec/check.ts` の規約に従う。
- 更新後の対象版の依存元ソース・実 JAR・データを確認し、旧版の API、Mixin 対象、Registry ID、タグ、データ形式、Gradle 設定を無検証で継承しない。互換性のために旧依存へダウングレードするのではなく、更新後の API・挙動に適合するよう再実装する。依存の組合せに制約がある場合は公式の互換要件に基づき最も新しい安定した組合せを選び、その理由を記録する。依存の更新や仕様書の変更は Harness の計画確定前または開発停止中に行い、develop の実行中には変更しない。公開 API、registry、tag、data を優先し、必要な Mixin・accessor は最小限に限定する。全レシピ置換など広範なグローバルフックは使用しない。
- TFC Overdims に依存しない。木材の登録・専用葉の機能・苗木の BlockEntity は TFC と NA の機構を用いて個別に実装する。Overdims の API 拡張、同 MOD の内部クラス参照、ネザー互換専用処理は作業範囲に含めない。ArborFirmaCraft・KubeJS へのハード依存を追加しない。
- 旧ワールド・レジストリ・設定・セーブデータの互換維持、MissingMappings 対応、データ移行・変換、代替登録は一切要件としない。新規ワールドの保存・再読込は保証する。
- Brilliant Grass の廃止、Offering Table 以降の調整除外、Sky/Depth の素材・基本加工のみという境界を、参照元よりも優先する。対象外の旧機能・レシピ・資産・Mixin・翻訳・無効化処理を便宜的に残さない。
- 旧版の未実装コンテンツ（追加装備、携帯 Aura 容器の独自挙動、上位機械等）の新規互換実装は本バージョンに含めない。新規設定項目、追加のゲーム進行、独自金属合金、FE 発電等を要求なしに追加しない。
- データ生成は再現可能な Datagen を優先する。生成済みリソースと手動リソースに同一パスを重複させない。依存 JAR、展開物、作業用画像・スクリプト、ビルド成果物、IDE データ、Harness runtime を製品ソースとして Git に含めない。画像等の再利用に必要なライセンス・第三者表示を確認する。

## Open Questions

None.
