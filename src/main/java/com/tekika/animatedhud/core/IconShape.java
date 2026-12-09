package com.tekika.animatedhud.core;

/**
 * アイコンの形。通常は7x7のピクセルマスク('#'が塗り。縁取りと陰影は自動)で、色はテーマ色。
 * fixed が0以外ならその色で塗る(マイクラ風の固定色)。px があれば9x9(81要素)のARGBドット絵そのもの(mask は null)。
 */
public record IconShape(String id, String name, String[] mask, int fixed, int[] px) {
    public IconShape(String id, String name, String[] mask) { this(id, name, mask, 0, null); }
}
