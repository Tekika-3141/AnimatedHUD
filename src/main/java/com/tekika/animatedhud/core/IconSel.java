package com.tekika.animatedhud.core;

import java.awt.image.BufferedImage;

/** アイコンの元: 内蔵の形 か ユーザー画像(どちらか一方)。 */
public record IconSel(IconShape shape, BufferedImage image) {
    public static IconSel of(IconShape s) { return new IconSel(s, null); }
    public static IconSel of(BufferedImage i) { return new IconSel(null, i); }
}
