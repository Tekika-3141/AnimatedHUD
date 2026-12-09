# Animated HUD (クライアント専用 Fabric MOD)

好きな画像・GIFをインベントリ/チェスト/かまど等の盤面に敷き、画面下のHUD(ホットバー・経験値・体力・満腹度・防具・空気)を
**テーマ x スタイル**で着せ替えるMOD。サーバー側への導入は不要です。

- 対象: Minecraft Java **26.3** / Fabric Loader 0.20.1+ / Fabric API / Java 25
- 必要なのは Fabric API だけ(Mod Menu は任意。入っていれば設定ボタンからメニュー開ける)

## 使い方

1. jar を `mods/` に入れて起動(初回に `config/animatedhud/` が作られる)
2. 画像を `config/animatedhud/images/` に入れる(png / jpg / bmp / gif / webp。webpはJavaのwebpプラグインがある環境のみ)
3. チャットで `/animatedhud`、または **Mod Menu**(導入している場合)の「Animated HUD」→ 設定ボタン → 設定画面(タブ: **HUD / 背景 / プロファイル**)
4. `/animatedhud reload` で設定ファイルと画像を読み直し
5. **設定を開くキー**(初期値は `;`)。オプション > コントロール > キー設定 の「Animated HUD」から変更できる

表示言語はMinecraftの言語設定に従う(日本語・英語。他の言語は英語表示)。

設定画面は1タブが基本1画面に収まる2列配置。収まらない場合(窓が小さい・GUI倍率が大きい・割り当て一覧)は、マウスホイールか右側の ▲▼ で行単位にスクロールする。テーマ・スタイル・アイコンは、`<` `>` で順送りのほか、**真ん中のボタンを押すと一覧から選べる**。

### 名前の変更・統合(v0.3.2)
一部のテーマ名とIDを分かりやすく改めた(設定ファイル・プリセットのIDは自動で新IDに移行される): 森の葉→**リーフ**(`leaf`)、モノスレート/モノクローム→**モノクロ**(`mono`)、ラベンダードリーム→**ラベンダー**(`lavender`)、桃→**ピーチ**(`peach`)、雪白→**スノー**(`snow`)。配色が近いテーマは統合した(例: ルビー→深紅、ジェイド→エメラルド、ブルーベリー→真夜中、アンバー→ゴールド)。

### HUDタブ
- **テーマ**は3種類
  - **通常テーマ(34種)**: 配色。Sakura Moon(桜月夜), Ocean Drop(海のしずく), Galaxy(銀河) …。似た配色は統合した
  - **マイクラモチーフ(33種)**: ブロック24種(草ブロック・石・丸石・TNT・各鉱石・金ブロック・グロウストーン・溶岩・スライムブロック・スカルク・ハニカムブロック・作業台 …)とモブ9種(クリーパー・ゾンビ・スケルトン・エンダーマン・クモ・ブレイズ・ガスト・ウィザースケルトン・ピグリン。顔のテクスチャ)。ホットバーは「そのテクスチャを9個横一列に並べた見た目で、選択枠・経験値バーも専用の絵。体力・満腹度・防具のアイコンは、**ハート / 骨付き肉 / 胸当ての形に、そのテーマのテクスチャを敷いたもの**で、空気だけ気泡。**スタイルはこれらには適用されない**(スタイルの欄は「テーマ固有」と表示)
    - **テクスチャはゲーム本体のものをそのまま使う**(絵柄は変えず、サイズだけ16x16に合わせる)。Mojangの素材はMODに同梱せず、実行時にゲーム(とリソースパック)から読む。リソースパックを変えたら、テーマを選び直すか `/animatedhud reload` で反映される。読めなかったときだけ、近い雰囲気の代替の絵になる(docs のプレビュー画像はこの代替の絵)
  - **カスタム**: 色相・彩度・明るさ・副色のずれの4つの値から配色を作る。さらに `images/` の画像を**HUD背景(ホットバー)**に使える(画像を選ぶと、ホットバーが画像 + 暗幕 + スロットの窪みになる。スタイルは選択枠と経験値バーに反映)。画像を選ぶと、**X・Y・拡大**の小さなボタンが1行出る(`<` `>` で動かし、真ん中を押すと初期値に戻る。拡大100%=バーをちょうど覆う大きさ)
- **スタイル**(14種: 形・質感。ガラス, ピクセル, フレーム, リボン, ミニマル, ネオン, 立体, ぷっくり, クリスタル, ステッチ, 縁取り, グラデーション, レトロ, しゃぼん玉)は通常テーマとカスタムで選べ、テーマと組み合わせて 34x14 通り以上
- **アイコン個別設定**: 体力 / 満腹度 / 防具 / 空気 のそれぞれに、内蔵の形(80種。ハート・星・盾・歯車 …に加え、マイクラ風のドット絵アイコン)、または `images/` 内の自作画像を指定できる(「テーマ既定」に戻すことも可)
  - 画像アイコンは9x9マス相当に収めて表示。半分・空の状態は自動で暗く半透明になる
- **カスタムテーマ**: テーマ一覧の末尾の「Custom」。色相・彩度・明るさ・副色のずれの4つの値から4色を自動で決める(選ぶとHUDタブに調整行が出る。`<` `>` で一定幅ずつ変更)
- **HUDプリセット**: 今のHUDの見た目(テーマ・スタイル・アイコン・不透明度・満腹度の向き・カスタム色)を名前を付けて保存し、あとで1クリックで呼び出せる。保存は「新規保存」(HUD 1, HUD 2 …)、更新したいときは削除して保存し直す。
- HUD不透明度
- **満腹度の減る向き**: 左から減る(バニラ。境目のアイコンは右半分が満ちる)/ 右から減る(左詰め)を切替
- **低体力警告**: 体力が3ハート以下のとき、ハートが脈打って(濃淡)小さく震える。ON/OFF
- **HUDの位置とサイズ**: X・Y・サイズの小さなボタンが1行。`<` `>` で動かし、真ん中を押すと初期値(Yは上がプラス、サイズは50〜200%。画面下中央が基準)。アイテムや経験値のレベル数字も一緒に動く

### HUDの表示(状態に応じた変化)
- **吸収ハート**(金色)、**中毒**(緑)・**衰弱**(黒)・**凍結**(氷色)のハート、**被ダメージ時の点滅**(白)。どのテーマ・アイコンでも、その絵を染めて作る
- **経験値のレベル数字**も専用に描く(位置・サイズの設定に追従。騎乗中も)。**騎乗中のジャンプバー**も、経験値バーと同じ絵で描く(ジャンプできる乗り物のとき)。**乗り物の体力**(馬など)は、満腹度の位置に橙色のハートで描く(最大30ハート)
- **HUD背景がGIFならアニメーション**する(カスタムテーマ + `images/` のGIF)。コマ数が多いGIFは最大40コマに間引く

### HUDプレビューとツールチップ
- HUDタブでは、横幅に余裕があるとき(GUI倍率が小さめのとき)、右側に**HUDのプレビュー**が出る。ゲーム中と同じ絵・同じ並びで、固定の値(体力・防具・満腹度が約7割、空気7個、経験値60%)を描くので、テーマ・スタイル・アイコン・不透明度・満腹度の向きの変更がすぐ見える。横幅が足りないときは出ない
- ほぼすべてのボタン・スライダーにマウスを乗せると**ツールチップ**(説明)が出る(`lang` の `animatedhud.tip.*`)

### ランダム
画面下の **ランダム** ボタンは、今開いているタブの「選ぶ系」の設定を、全選択肢から無作為に選び直す(スライダーとON/OFFは変えない)。直前の1回だけ **元に戻す** で戻せる。
- HUDタブ: テーマ(カスタム含む50+1種。カスタムのときは色の値も)、スタイル、アイコン4種(「テーマ既定」・内蔵形・自作画像から)
- 背景タブ: 編集中プロファイルの画像(「なし」含む)とフィット
- プロファイルタブでは使えない

### 背景タブ
- 編集中のプロファイルの見た目: 画像 + フィット + 拡大率 + 不透明度 + GIF速度 + 位置 + スロット枠 + **プレイヤー枠の不透明度**
- **プレイヤー枠の不透明度**: インベントリのプレイヤー表示の部分だけ、背景画像の濃さを別に設定できる(0で画像を敷かず、プレイヤーがはっきり見える)
- 画像フォルダを開く / 画像を再読込(画像は `config/animatedhud/images/` に置く)

### プロファイルタブ
- コンテナ背景 / クリエイティブ画面への適用のON/OFF、既定プロファイル
- **プロファイル**を複数作れる(新規 / 複製 / 削除 / 名前変更 / 既定にする)
- **コンテナ別の割り当て**: インベントリ、チェスト、かまど、作業台、金床 … ごとに使うプロファイルを選べる。未割当は「既定プロファイル」
  - コンテナの種類は画面クラス名で識別するため、他のMODの画面も、一度開けば一覧に出て割り当てられる
- 一番下に「全設定を初期化」(2回押しで実行)

## 翻訳・プリセットの追加

- 表示文言は `src/main/resources/assets/animatedhud/lang/` の `en_us.json` / `ja_jp.json`(キーは `animatedhud.*`)。言語を足すときは同名のファイル(例 `ko_kr.json`)を追加するだけ。無いキーは英語になる
- テーマ名・スタイル名・アイコン名は `animatedhud.theme.<id>` / `animatedhud.style.<id>` / `animatedhud.icon.<id>`。無ければコード側の英語名で表示される
- テーマは `core/Themes.java` の表に1行、アイコンは `core/Icons.java` に7x7のマスクを1行足すだけ。スタイルは `core/Styles.java` と `PresetBaker.hotbar` の `case` を足す

## ビルド

```
./gradlew build          # build/libs/animatedhud-1.0.0-rc.5.jar
./gradlew runClient      # 開発環境で起動(Minecraft本体を開発用にダウンロードする。通常のプレイでは不要)
```
Java 25 が必要。Minecraft版を変える場合は `gradle.properties` の `minecraft_version` / `fabric_api_version`
(https://fabricmc.net/develop) と `fabric.mod.json` の `minecraft` を合わせて変更。

## 免責・素材について
- このMODは **Mojangの素材を同梱していない**(マイクラ系テーマのテクスチャは、実行時にゲーム本体から読む)。
- **NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**
- 配布: `docs/RELEASE_PAGE.md`(配布ページの文章)、`CHANGELOG.md`(更新履歴)、`docs/TEST_CHECKLIST.md`(実機テスト)、`docs/PORTING.md`(他のMCバージョンへの対応)。

## MODのアイコン
`src/main/resources/assets/animatedhud/icon.png`(128x128。Mod Menuなどに出る)。`docs/icon_512.png` は配布ページ用の大きい版。どちらも `tools/IconMaker.java` で作る(MC不要・Mojangの素材は使わない):
```
javac -d out src/main/java/com/tekika/animatedhud/core/*.java tools/IconMaker.java
java -cp out IconMaker src/main/resources/assets/animatedhud/icon.png 128
java -cp out IconMaker docs/icon_512.png 512
```

## 整合チェック(MC不要)

```
javac -d out src/main/java/com/tekika/animatedhud/core/*.java tools/Verify.java
java -Dstdout.encoding=UTF-8 -cp out Verify
```
ID重複、アイコンマスク(7x7)、テーマが参照するアイコンの有無、言語ファイル(en/jaのキー一致・`%s`の数・全テーマ/スタイル/アイコン/コンテナ名の訳)、コードが使う `T.c("…")` のキー漏れを調べる。実機が使えないときの保険。テーマ・アイコン・言語キーを足したあとに回す。

## プレビュー(MC不要)

`docs/` に `preview_themes_glass.png`(67テーマ)、`preview_styles_sakura_moon.png`(14スタイル)、`preview_icons.png`(80アイコン)。再生成:
```
javac -d out src/main/java/com/tekika/animatedhud/core/*.java tools/PreviewMain.java
java -cp out PreviewMain themes themes.png [style]
java -cp out PreviewMain styles styles.png [theme]
java -cp out PreviewMain icons icons.png
java -cp out PreviewMain custom custom.png [style]
java -cp out PreviewMain motifs motifs.png
```
テーマ・スタイル・アイコンはコード(`core/Themes.java` `core/Styles.java` `core/Icons.java` + `core/PresetBaker.java`)から生成する。
テーマは表に1行、アイコンは7x7のマスクを1つ足すだけで増やせる。

## 検証状況

| 部分 | 状況 |
|---|---|
| `core/`(画像/GIF読み込み、テーマ・スタイル・アイコンの描画、縮小) | この環境で実行・目視確認済み(上のプレビュー) |
| v0.1相当の機能(HUDの置換、サバイバル画面のコンテナ背景、設定画面) | 26.3の実機(runClient)で動作確認済み |
| v0.2で追加した部分(プロファイル、コンテナ別割り当て、プレイヤー枠の不透明度、アイコン個別設定。JSON入出力はv0.3で廃止) | 26.3の `runClient` で動作確認済み |
| Mod Menu連携 | 26.3で設定画面への遷移を確認済み |
| **v0.3〜1.0.0-rc.5の機能**(設定画面、多言語、テーマ/スタイル/アイコン、カスタムテーマ、HUDプリセット、HUDプレビュー、ツールチップ、マイクラモチーフ、背景画像、設定キー、HUD位置・サイズなど) | Minecraft 26.3で実機確認済み。 [`docs/TEST_CHECKLIST.md`](docs/TEST_CHECKLIST.md) の全項目を検証済み。`core/` の描画もMC不要のプレビューで確認済み |

旧設定(v1)の移行は、Gsonが無い環境のため単体テストできていない。

## 既知の制限

- コンテナ背景は、バニラ盤面とウィジェットの描画後に敷くため、盤面内のボタン(レシピブックなど)は背景の下に隠れる
- クリエイティブ画面では検索欄やスクロールバーが背景の下に隠れることがある(設定でOFF可)
- プレイヤー枠の位置はバニラのインベントリ(盤面内 26,8〜75,78)を前提にしている
- HUD: 攻撃インジケーター、ロケーターバー(経験値バーの位置に出るもの)はバニラのまま。バニラのまま描かれるものは、HUDの位置・サイズの設定に追従しない
- HUDアニメーションはホットバーの背景のみ(選択枠・体力・経験値バーは静止)
- プロファイルの名前変更は24文字まで、`\ / : * ? " < > |` は使えない

## バージョン依存ポイント(26.3で確認済みのものを含む)

| # | ファイル | 内容 |
|---|---|---|
| ① | `McTextures` | `DynamicTexture` のコンストラクタ形 |
| ② | `Draw` | `GuiGraphicsExtractor#blit` の色付きオーバーロード |
| ③ | `HudRenderer` | `HudElement` のメソッド名、`item`/`itemDecorations`/`text`/`pose()`(pushMatrix・translate・scale)、`getSelectedSlot`、`MobEffects.POISON/WITHER`、`hasEffect`、`getAbsorptionAmount`、`isFullyFrozen`、`VanillaHudElements.EXPERIENCE_LEVEL`。ジャンプバーは `PlayerRideableJumping` / `getJumpRidingScale` をリフレクションで探す(取れなければバニラのまま) |
| ④ | `mixin/AbstractContainerScreenMixin` | 差し込み先 `extractContents`(26.3で確認済み。版が変わったら `gradlew dumpAcs --no-configuration-cache` でバイトコードを出して確認) |
| ⑤ | `AnimatedHudClient` | クライアントコマンド登録のAPI |
| ⑥ | `McCompat` | 画面の取得・表示(26.2以降は `Minecraft.gui` 経由) |

## 利用規約・素材

背景画像として使う作品の権利(原作者・二次創作ガイドラインなど)は、使う人が確認してください。
画像は個人で使う範囲に留め、他人の作品を再配布・販売しないでください。

ライセンス: MIT(`LICENSE`)。
