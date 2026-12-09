# 他のMinecraftバージョンへの対応(移植)ガイド

このMODを別のFabricバージョンで動かすための手引き。**MC非依存の部分(`core/`)はそのまま使える**ので、直すのは下の「MC/Fabric APIに触れるファイル」だけ。

## 1. 構造

- `src/main/java/com/tekika/animatedhud/core/` : 画像・GIF読み込み、テーマ/スタイル/アイコンの描画、マイクラ系テクスチャの組み立て。**Minecraftのクラスを一切使わない**(`java.awt` のみ)。確認: MCのimportは0件
- それ以外(下表)は Minecraft / Fabric API を使う。ここが移植で直す場所。

## 2. MC/Fabric APIに触れるファイルと、使っているクラス

| ファイル | 使っているMC/Fabricのクラス |
|---|---|
| `AnimatedHudClient.java` | `LiteralArgumentBuilder`, `ClientModInitializer`, `ClientCommandRegistrationCallback`, `FabricClientCommandSource`, `ClientTickEvents`, `Minecraft` |
| `ConfigScreen.java` | `GuiGraphicsExtractor`, `AbstractSliderButton`, `AbstractWidget`, `Button`, `EditBox`, `StringWidget`, `Tooltip`, `Screen`, `Component` |
| `ContainerArt.java` | `GuiGraphicsExtractor`, `AbstractContainerScreen`, `CreativeModeInventoryScreen`, `InventoryScreen`, `Identifier`, `Slot` |
| `ContainerKeys.java` | `Screen`, `Component` |
| `Draw.java` | `GuiGraphicsExtractor`, `RenderPipelines`, `Identifier` |
| `GameTextures.java` | `Minecraft`, `Identifier`, `Resource` |
| `HudConfig.java` | `FabricLoader` |
| `HudPreview.java` | `GuiGraphicsExtractor` |
| `HudRenderer.java` | `HudElementRegistry`, `VanillaHudElements`, `Minecraft`, `GuiGraphicsExtractor`, `MobEffects`, `HumanoidArm`, `LivingEntity`, `Player`, `ItemStack` |
| `IconOptions.java` | `Component` |
| `McCompat.java` | `Minecraft`, `Screen` |
| `McTextures.java` | `NativeImage`, `Minecraft`, `DynamicTexture`, `Identifier` |
| `ModMenuIntegration.java` | `ConfigScreenFactory`, `ModMenuApi` |
| `OpenConfigKey.java` | `InputConstants`, `KeyMappingHelper`, `KeyMapping`, `Identifier` |
| `PickerScreen.java` | `Button`, `StringWidget`, `Screen`, `Component` |
| `SkinManager.java` | `Identifier` |
| `T.java` | `Component` |
| `mixin/AbstractContainerScreenMixin.java` | `GuiGraphicsExtractor`, `AbstractContainerScreen` |

ソース内のコメントに「バージョン依存ポイント①〜⑦」と書いてある箇所が、特に版で変わりやすい(`McCompat` `ContainerArt` `HudRenderer` `ConfigScreen` `OpenConfigKey` など)。

## 3. 移植の手順

1. **ブランチを分ける**(例 `mc-1.21.x`)。`core/` は共通なので、差分は上の表のファイルだけに収まる。複数版を同時に保守するなら Stonecutter などの導入も検討。
2. `gradle.properties` の `minecraft_version` `loader_version` `fabric_api_version` `modmenu_version` を対象版に合わせる([fabricmc.net/develop](https://fabricmc.net/develop) で確認)。
3. `build.gradle`: 26.x系は難読化なし(Loomのプラグインid `net.fabricmc.fabric-loom`)。**1.21.x以前は難読化版**なので、プラグインid `fabric-loom` にして `mappings loom.officialMojangMappings()` を追加する(このMODはMojang名で書いてあるので、そのまま通る箇所が多い)。`it.options.release` と `sourceCompatibility` はJavaのバージョン(26.xは25、1.21.xは21)に合わせる。
4. `animatedhud.client.mixins.json` の `compatibilityLevel`(26.xは `JAVA_25`、1.21.xは `JAVA_21`)と、`fabric.mod.json` の `depends`(`minecraft` `java` `fabricloader`)を直す。
5. ビルドして、出たコンパイルエラーを上の表のファイルごとに直す。**まず `tools/Verify.java` が通ること**(MC非依存の部分の健全性)を確認。
6. 実機で `docs/TEST_CHECKLIST.md` を上から確認する。

## 4. 版で変わりやすい点(これまでに分かっていること。移植先で必ず確認すること)

下は私の知識と、26.xの開発中に調べた範囲のメモ。**移植先の版では変わっている可能性が高いので、鵜呑みにせず確認する。**

| 項目 | 26.3(いまの版) | 古い版で変わりうる点 |
|---|---|---|
| テクスチャ等のID型 | `Identifier` | 1.21.x では `ResourceLocation`(クラス名とパッケージが違う) |
| 描画の引数 | `GuiGraphicsExtractor`、`extractRenderState` | 1.21.x では `GuiGraphics`、`render`。`blit` の引数も違う |
| 画面を開く | `minecraft.gui.setScreen(...)`(26.2以降) | 以前は `minecraft.setScreen(...)` |
| HUDの差し替え | Fabric API の `HudElementRegistry.replaceElement` / `VanillaHudElements` | HUD APIが入る前の版(1.21.5以前)では Mixin が必要 |
| 行列スタック | `g.pose()` は `Matrix3x2fStack`(`pushMatrix` `translate` `scale`) | 1.21.5以前は `PoseStack`(`pushPose` `translate` `scale`) |
| キー割り当て | `KeyMapping` のコンストラクタが版で違う(26.3はSDL3移行)。`OpenConfigKey` は実行時に引数の型を見て組み立てている | カテゴリが文字列だった版(1.21.8以前)は `String` のカテゴリを渡す |
| 入力イベント | 26.xではマウス/キーのイベントがオブジェクト | 古い版は `(double, double, int)` の引数 |
| 難読化 | なし | 1.21.x以前は Mojang マッピングが必要 |

## 5. 移植したら

- `docs/TEST_CHECKLIST.md` を通す。
- `fabric.mod.json` の `depends.minecraft` を、動作を確認した範囲に絞る。
- 版ごとにjarを分けて配布する(ModrinthのVersionに対象MCバージョンを指定)。
