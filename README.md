# TerraFirmaAura

TerraFirmaAura は TerraFirmaCraft (TFC) と Nature's Aura (NA) を接続する NeoForge アドオンです。NA のオーラ管理・装置・完成装備をそのまま利用し、古代木、魔術金属、Infused Iron 装備、オーラ植物、植物・家畜への環境効果を TFC の資源・冶金・農業・季節体系に適合させます。

## 対応環境

- Minecraft 1.21.1 / Java 21
- NeoForge 21.1.268
- 必須依存: TerraFirmaCraft 4.2.16、Nature's Aura 41.10、Patchouli 1.21.1-93-NEOFORGE

## 対応範囲

- Ancient Wood の登録、樹木成長、木材加工と関連レシピ
- Ancient / Golden / Decayed Leaves とオーラ保持・gold fiber 変換
- 5 種のオーラ植物と Overworld / Nether の自然生成
- Infused Iron、Tainted Gold、Sky、Depth の TFC 金属フォームと基本加工
- Natural Altar による Infused Iron / Tainted Gold の生成
- Infused Iron 工具・防具の TFC 鍛造・組立・溶接
- Botanist 装備、Ritual of the Forest、Natural Altar の TFC 素材対応
- TFC 植物のオーラ成長促進・衰退と、TFC 家畜の繁殖促進・敵対化
- Item Size / Weight、Creative Tab、日英翻訳

Offering Table とその出力に依存する後続コンテンツは統合対象外です。Sky / Depth も TFC 形式の金属素材と基本加工のみを提供し、標準のサバイバル入手経路は保証しません。

## MOD パック向けの前提

Brilliant Grass は提供しません。Golden Leaves の変換には Nature's Aura 本体の `naturesaura:gold_fiber` を使用します。Fiber の入手経路と Sky / Depth 素材の供給は MOD パック側のレシピ・データパックで用意してください。

## 旧ワールド

v0.0.x 以前のワールド、保存データ、設定、レジストリ ID、MOD パックとの互換性は保証しません。新規ワールドで利用してください。

## ビルド

```sh
./gradlew build
```

GameTest は `./gradlew runGameTestServer`、E2E シナリオは `tests/e2e/` と `tests/acceptance.json` で管理します。
