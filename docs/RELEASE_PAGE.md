# 配布ページ用の文章(Modrinth / CurseForge)

コピーして使えます。**スクリーンショットは自分で撮ったものを貼ってください**(このリポジトリの `docs/preview_*.png` はマイクラ系テーマが代替の絵で描かれているため、配布ページには向きません)。アイコンは `docs/icon_512.png`。

---

## 日本語

# Animated HUD

インベントリの背景を**好きな画像・GIF**に、HUDを**好きなテーマ**に着せ替えられるクライアント専用MODです。リソースパックを作らなくても、ゲーム内の設定画面だけで変えられます。

## できること
- **コンテナ背景**: インベントリ・チェスト・かまど・作業台などの背景に、PNG/JPG/GIF(動く)を敷く。プロファイルを作り、コンテナごとに割り当て
- **HUD着せ替え**: ホットバー・選択枠・経験値・体力・満腹度・防具・空気
  - **通常テーマ34種** × **スタイル14種**(ガラス・ピクセル・ネオン・しゃぼん玉 など)
  - **マイクラモチーフ33種**: 草ブロック・TNT・ダイヤモンド鉱石・クリーパーなど。**ゲーム本体のテクスチャをそのまま**使い、ホットバーをブロックの横並びに
  - **カスタム**: 色を自分で作る。画像・GIFをHUDの背景にもできる
- 吸収・中毒・衰弱・凍結のハート、被ダメージの点滅、低体力警告、騎乗中の乗り物の体力とジャンプバーにも対応
- HUDの位置とサイズの調整、HUDプリセット、ランダム設定
- 日本語・English

## 使い方
`;` キー(キー設定で変更可)、`/animatedhud`、または Mod Menu から設定画面を開きます。画像は `config/animatedhud/images/` に入れます。

## 動作環境
Minecraft 26.3 / Fabric Loader / Fabric API。Mod Menu があれば設定ボタンが出ます(なくても動作)。

## 注意
- 本MODは **Mojangの素材を同梱していません**。マイクラ系テーマのテクスチャは、起動中にゲーム本体から読み込みます。
- **NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

---

## English

# Animated HUD

A client-side mod that lets you restyle your **inventory backgrounds with any image or GIF** and your **HUD with themes** — all from an in-game settings screen, no resource pack needed.

## Features
- **Container backgrounds**: PNG/JPG/GIF (animated) behind the inventory, chests, furnaces, crafting tables and more. Profiles, assignable per container.
- **HUD restyling**: hotbar, selection frame, XP, health, hunger, armor, air
  - **34 color themes** × **14 styles** (Glass, Pixel, Neon, Bubble, …)
  - **33 Minecraft-themed designs** (Grass Block, TNT, Diamond Ore, Creeper, …) that use **the game's own textures** unchanged, turning the hotbar into a row of blocks
  - **Custom**: make your own colors; use an image or GIF as the HUD background
- Absorption / poison / wither / frozen hearts, damage flash, low-health alert, mount health and jump bar
- HUD position and size, HUD presets, randomize
- English / 日本語

## Usage
Open the settings with the `;` key (rebindable), `/animatedhud`, or Mod Menu. Put your images in `config/animatedhud/images/`.

## Requirements
Minecraft 26.3, Fabric Loader, Fabric API. Mod Menu is optional.

## Notes
- This mod **does not bundle any Mojang assets**; Minecraft-themed textures are read from the game at runtime.
- **NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
