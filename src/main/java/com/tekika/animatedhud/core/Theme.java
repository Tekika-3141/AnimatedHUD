package com.tekika.animatedhud.core;

/**
 * 配色テーマ(+既定の体力/空腹アイコン)。motif が null でなければ「マイクラモチーフ」テーマで、
 * ホットバー・選択枠・経験値バーは motif のテクスチャで作り込まれる(スタイルは使われない)。
 */
public record Theme(String id, String name, int primary, int secondary, int dark, int accent,
                    String healthIcon, String foodIcon, String motif) {
    public Theme(String id, String name, int primary, int secondary, int dark, int accent, String healthIcon, String foodIcon) {
        this(id, name, primary, secondary, dark, accent, healthIcon, foodIcon, null);
    }

    public boolean isMotif() { return motif != null; }
}
