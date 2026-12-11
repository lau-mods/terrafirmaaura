# TerraFirmaAura 開発ガイド

製品仕様と受け入れ条件は `PROJECT.md` を参照する。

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
