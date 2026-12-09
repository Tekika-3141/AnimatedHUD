package com.tekika.animatedhud.core;

/** ホットバー/経験値バーの形・質感(配色とは独立)。hotbarKindは PresetBaker の描画分岐。 */
public record Style(String id, String name, int hotbarKind, int xpKind, double selRadius, int glow) {
    public static final int XP_PILL = 0, XP_RECT = 1, XP_SEGMENT = 2, XP_LINE = 3, XP_CHAMFER = 4;
}
