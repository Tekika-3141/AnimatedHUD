# 引継ぎ書 追記: v0.3.0以降の作業記録

この文書には開発当時の確認メモも含む。現行機能はMinecraft 26.3で実機検証済みで、[`TEST_CHECKLIST.md`](TEST_CHECKLIST.md) の全項目を確認済み。

元の引継ぎ書(HANDOFF_animated-hud-studio.md, v0.2.0時点)に対する差分。章番号は元の文書のもの。

## 追記(v1.0.0-rc.5): 実機テストの指摘への対応
- MOD名を「Animated HUD」に短縮(`fabric.mod.json` の `name`、Mod Menuの名前、キー設定のカテゴリ)。ID `animatedhud` は不変
- アイコンをハートのみに(`tools/IconMaker.java`)
- Mod Menuの説明文(`modmenu.descriptionTranslation.animatedhud`)を、`\n` で意味の切れ目ごとに短く改行(CJKは文字単位で折り返されるため、1行を短くして自動折り返しを避ける)
- クリエイティブで騎乗したとき、`ours(false)`(= サバイバル/アドベンチャーのみ)の条件のせいでジャンプバーと乗り物の体力がバニラの位置に出ていた。`INFO_BAR` はジャンプバーを経験値の有無に関係なく自前で、`MOUNT_HEALTH` は `ours(true)` に変更
- 実機の報告: HUDプレビューは画面が狭い(GUI倍率が大きい)と出ない仕様。なくても問題なし

## 追記(v1.0.0-rc.4): リリース準備
- `HudRenderer` の自前描画は `draw()` で包み、例外が出たらそのセッションはバニラのHUDに戻す(クラッシュ防止)。スプライト名は事前生成(毎フレームの文字列結合を排除)。`HudConfig.load` は、読めない設定ファイルを上書きする前に `config.broken-*.json` に退避
- 追加ドキュメント: `docs/TEST_CHECKLIST.md`(実機テストの全項目)、`docs/PORTING.md`(他のMCバージョンへの移植。MC/Fabric APIに触れるファイルの一覧つき)、`docs/RELEASE_PAGE.md`(配布ページの文章)、`CHANGELOG.md`

## 追記(v1.0.0-rc.3): MODのアイコン
- `fabric.mod.json` の `"icon"` に `assets/animatedhud/icon.png`(128x128)を設定。図柄は、このMODのHUDと同じ体力ハート(Sakura Moon)+しゃぼん玉スタイルのホットバー+きらめき。`tools/IconMaker.java` で生成(MC不要、Mojangの素材は不使用)。`docs/icon_512.png` は配布ページ用
- 実機確認: Mod Menuの一覧と詳細にアイコンが出る

## 追記(v1.0.0-rc.2): 騎乗中の表示
- 実機報告: 馬に乗ると、乗り物の体力(橙のハート)がバニラのまま、レベル数字もバニラの位置のまま(HUDの位置設定に追従しない)。ジャンプバーも未適用との報告
- 対応: `VanillaHudElements.MOUNT_HEALTH` を置き換え、乗り物の体力を満腹度の位置に `health_mount_{full,half}`(ハートを橙に染めたもの)+`health_empty` で描く(バニラと同じ並び: 右端から左へ10個ずつ、行は上へ、最大30)。レベル数字は騎乗中も自前で描く。ジャンプバーの検出を強化(`PlayerRideableJumping` が無ければ `jumpableVehicle()`、溜め具合は `getJumpRidingScale()` → フィールド `jumpRidingScale`)し、初回に「Jump bar support: …」というログを1行出す(`logs/latest.log`)。ジャンプ可能と分かるのに溜め具合が取れない場合は、空のバーを同じ絵で出す
- 実機確認: (a) 馬の体力が橙のハートで、HUDの位置・サイズに追従する (b) 騎乗中のレベル数字が位置・サイズに追従する (c) ジャンプを溜めるとバーが満ちる。満ちない/出ない場合は `latest.log` の「Jump bar support:」の行を確認

## 追記(v1.0.0-rc.1): HUDの仕上げ(位置・サイズ、状態表示、アニメーション、低体力警告)
- `HudRenderer` を全面的に更新。**位置・サイズ**は `layout()` で、画面下中央を基準に pose(`pushMatrix/translate/scale/popMatrix`)を掛ける(`hudOffsetX/Y`、`hudScale`。Yは上がプラス)。各 `HudElement` の描画を `layout(g, () -> …)` で包む。バニラのまま描かれる要素(攻撃インジケーター等)は追従しない
- **状態表示**: 吸収(金)・中毒(緑)・衰弱(黒)・凍結(氷色)のハートと、被ダメージ時の白い点滅(700ms、110msごとに切り替え)。`PresetBaker.bake` がふだんのハートを `tint()`(明暗を保って染める)して `health_{poison,wither,frozen,abs}_{full,half}` と `health_flash_{full,half,empty}` を作る。吸収ハートは体力の最大数のあとに続けて描き、防具の段も行数に含める
- **低体力警告**(`lowHealthWarning`): 体力3ハート以下で、ハートの濃淡(約1.3Hz)と±1pxの震え
- **XPレベル数字**: `VanillaHudElements.EXPERIENCE_LEVEL` を置き換えて自前で描く(`g.text(font, String, x, y, 0xFFRRGGBB, false)`、黒縁取り+黄緑)
- **騎乗中のジャンプバー**: `PlayerRideableJumping` と `getJumpRidingScale` をリフレクションで探し、取れたときだけ経験値バーと同じ絵で描く。取れなければバニラのまま
- **HUDアニメーション**: `HudBg` が `AnimatedImage` を持つ。`PresetBaker.bake` がホットバーを `hotbar`(0コマ目)+`hotbar_1…` として焼き、`SkinManager.hotbarKey()` が時間でコマを選ぶ(`HudRenderer` と `HudPreview` が使う)。`ImageScaler.limitFrames` で最大40コマに間引く
- 実機確認: (a) 位置・サイズのボタンでHUDが動く/大きさが変わる(アイテム・レベル数字も一緒に) (b) 吸収・中毒・衰弱・凍結のハートの色 (c) ダメージで白く点滅 (d) 3ハート以下で脈打つ/震える(設定でOFFにできる) (e) レベル数字がバニラと同じ位置に出る (f) 馬などに乗ったときジャンプバーが出る (g) カスタム+GIFでホットバーが動く
- 未確認のAPI: `GuiGraphicsExtractor#pose()` の `Matrix3x2fStack`(Fabric公式ドキュメントで確認済みの形)、`g.text(Font, String, int, int, int, boolean)`(他MODのコードで確認した形)、`MobEffects.POISON/WITHER` と `Player#hasEffect(Holder)`、`VanillaHudElements.EXPERIENCE_LEVEL`

## 追記(v0.3.4): 本物のテクスチャ・設定を開くキー・背景画像の位置調整
- マイクラ系テーマの絵は、手続き生成をやめて**ゲーム本体のテクスチャを実行時に読む**方式に変更(`core/Motifs.Provider` + mod側の `GameTextures`)。Mojangの素材はMODに同梱しない。`SkinManager.rebuildHud` の先頭で provider を設定し直す(リソースパック変更に追従)。読めなければ従来の手続き生成にフォールバック。絵柄は変えず、拡大は最近傍・縮小は面積平均で16x16にする(顔は8x8→2倍、ガストは32x32→1/2、ピグリンは中央8x8)
- 顔の領域(26.3で確認済み): クリーパー/ゾンビ/スケルトン/エンダーマン/ウィザースケルトン=(8,8,8,8) 基準幅64、クモ=(40,12,8,8)、ブレイズ=(8,8,8,8) の `entity/blaze/blaze.png`(64x32)、ガスト=(16,16,16,16) 基準幅64(実ファイルは128x64なので倍率2)、ピグリン=(9,8,8,8)。草ブロックは側面+オーバーレイ(0x79C05A で着色)。エンダーマンは `enderman_eyes` を重ねる
- テーマの入れ替え/改名: ウォーデン→Sculk(`sculk`)、ウーパールーパー→Crafting Table(`crafting_table`)、スライム→Slime Block(`slime_block`)、ミツバチ→Honeycomb Block(`honeycomb_block`)、ウィザー→Wither Skeleton(`wither_skeleton`)。旧IDは `Themes.canonical()` が移行
- `tools/Verify.java` に `-Dmc.textures=<assets/minecraft>` を渡すと、全マイクラ系テーマが実際にテクスチャから作れることを確認する。`PreviewMain` も同じプロパティで本物のテクスチャを使ってプレビューできる(確認用。docsには本物のテクスチャを使ったプレビューを置かない)
- 設定を開くキー: `OpenConfigKey`(初期値 `;`、Fabric API の `KeyMappingHelper`)。KeyMappingのコンストラクタは26.3のSDL3移行で変わった可能性があるため、引数の型を見て**実行時にリフレクションで組み立てる**。登録に失敗してもMODは動く(ログに警告)。実機確認: オプション > コントロール > キー設定に「Animated HUD」が出て、キーで設定画面が開く
- カスタム背景画像の位置・拡大(`customBgX/Y/Scale`、HudBg)。画像を選んだときだけ1行(X / Y / 拡大)が出る

## 追記(v0.3.2): テーマ再編・マイクラモチーフ・カスタム背景・しゃぼん玉
- 通常テーマを50→34に統合し、**マイクラモチーフ33種**を追加(`Theme.motif` が非nullのもの)。`core/Motifs`(16x16テクスチャの手続き生成)、`core/MotifBaker`(ホットバー=ブロック9個の横並び・選択枠・経験値バー)、`core/McIcons`(顔のドット絵 `IconShape.px` と固定色マスク `IconShape.fixed`。アイコン一覧から選べるだけで、マイクラ系テーマの既定には使わない)。マイクラ系テーマの既定アイコンは `Motifs.heartIcon/foodIcon/armorIcon`(ハート・骨付き肉・胸当ての形にテーマのテクスチャを敷く。`PresetBaker.bake` で組み立て)。立方体案は9x9では読みにくかったので不採用。マイクラ系テーマではスタイルは無視され、設定画面のスタイル欄は「テーマ固有」の押せない表示になる
- 名前・ID変更: 森の葉→leaf, モノスレート/モノクローム→mono, ラベンダードリーム→lavender, 桃→peach, 雪白→snow。統合で消えた旧IDは `Themes.canonical()` が新IDに移行(`HudConfig.clamp` と `HudPreset.clamp` から呼ぶ)
- カスタムテーマに背景画像(`HudConfig.customBg`、`HudPreset.customBg`)。画像を選ぶと `PresetBaker.imageHotbar` でホットバーを描く(`SkinManager.customBackground`)
- スタイル「バブル」を全面刷新(虹色の膜・窓の映り込みの三日月・屈折光・背景の小さな泡)。日本語名は「しゃぼん玉」
- 日本語名の方針: 伝わりやすさを優先しつつ、短く響きのよい名前にする(スタイル: ガラス/立体/ぷっくり/縁取り/しゃぼん玉 など)。マイクラ系はマイクラの公式日本語名に合わせた
- 実機確認: (a) マイクラ系テーマのホットバーが9個のブロックに見え、アイテムが読める (b) マイクラ系で体力・満腹度・防具のアイコンがテーマのテクスチャのハート・骨付き肉・胸当てになる (c) スタイル欄が「テーマ固有」になる (d) カスタム+画像でホットバー背景になる (e) 旧IDの設定が新IDに移行される (f) しゃぼん玉スタイル

## 追記(v0.3.1): HUDプレビューとツールチップ
- 追加: `HudPreview`(設定画面のHUDタブ右側に、ゲーム中と同じスプライトでHUDを描く。固定値)。`HudRenderer.spr` を package-private にした(描き方は HudRenderer と揃えてあるので、HudRenderer を変えたら合わせる)
- 追加: 全設定項目のツールチップ(`animatedhud.tip.<キー>`)。`ConfigScreen` の `toggle/button/cycle/slider` は第1引数がツールチップのキー。`tools/Verify.java` がキー漏れを検査する
- プレビューは横幅が足りないと出ない(コンテンツ幅260以上 + プレビュー幅190 + 余白が必要。GUI倍率が大きい場合は出ない)
- **実機未確認のAPI**: `Screen#extractRenderState(GuiGraphicsExtractor,int,int,float)` のオーバーライド(Fabric公式ドキュメントで確認済みの形), `Button.Builder#tooltip(Tooltip)`, `Tooltip.create(Component)`, `AbstractWidget#setTooltip(Tooltip)`
- 実機確認: (a) HUDタブの右にプレビューが出る (b) テーマ・スタイル・アイコン変更が即プレビューに反映される (c) 不透明度スライダーでプレビューが薄くなる (d) 各ボタンにマウスを乗せると説明が出る (e) 日本語/英語で説明が切り替わる

## 現在の検証状況
- `docs/TEST_CHECKLIST.md` の全項目をMinecraft 26.3で検証済み。
- HUD、設定画面、コンテナ背景、画像/GIF、プロファイル、互換性を含むチェックを完了。

## 変更点(元の文書の6.2 ファイル構成への差分)
- **JSON入出力は廃止**(機能が多くて混乱するため)。入出力タブも廃止し、タブは3つ(HUD / 背景 / プロファイル)。画像フォルダを開く・再読込は背景タブ、全設定の初期化はプロファイルタブの最下部
- 追加: 画面下の「ランダム」「元に戻す」(HUD/背景タブで、選ぶ系の設定を全選択肢から無作為に選び直す。数値とON/OFFは対象外。1段階だけ戻せる)
- 追加: `PickerScreen`(一覧から選ぶ画面), `HudPreset` / `HudPresets`(HUDプリセット), `core/CustomTheme`, `ModMenuIntegration`, `tools/Verify.java`, `assets/animatedhud/lang/{en_us,ja_jp}.json`
- 削除: `AssignScreen`(割り当てはプロファイルタブに統合)
- 変更: `T`(言語ファイルから引く。`T.t(ja,en)` は廃止), `ConfigScreen`(全面書き直し), `ContainerKeys` / `IconOptions`(名前を Component で返す), `HudConfig`(customHue/Sat/Val/Shift, hudPresets), `Themes`(`choices()` と custom)

## 設計判断
- タブは3つ(HUD / 背景 / プロファイル)。1行=1〜2セルの2列配置。収まらない画面は「行単位スクロール」: 表示範囲の行だけウィジェットを作る方式(`rebuildWidgets` のみ使用。座標の付け替えや可視フラグは使わない)
- スクロール入力は ▲▼ ボタン(確実)と `mouseScrolled`(`@Override` を付けていない。シグネチャが違えば呼ばれないだけ)
- テーマ・スタイル・アイコンは `<` `>` の順送り + 真ん中ボタンで `PickerScreen`
- カスタムテーマはスライダーではなく `<` `>` の段階変更。理由: スライダーのドラッグ中は変更が連続し、そのたびにHUDテクスチャを焼き直すため
- HUDプリセットは「新規保存」「削除」のみ(上書き・改名なし)
- 名前の翻訳は `animatedhud.theme.<id>` 等。無ければ英語名(`translatableWithFallback`)

## 当時の未確認API前提(現行版では実機確認済み)
- `Component.translatableWithFallback(key, fallback)` / `Component.translatable(key, args…)` に整数を渡す
- `Component#append` を `Component.empty()` / `Component.literal()` の戻り値に使う
- `Screen` の `mouseScrolled(double,double,double,double)`
- 画面を `McCompat.show` で戻したときに `init()` が再実行される(AssignScreenと同じ前提)

## 今後の改善候補
- 数値の直接入力
- HUDプリセットの上書き・改名
