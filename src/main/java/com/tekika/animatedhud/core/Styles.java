package com.tekika.animatedhud.core;

import java.util.List;

/** 14スタイル。 */
public final class Styles {
    private Styles() {}

    public static final List<Style> ALL = List.of(
        new Style("glass",   "Glass",   0, Style.XP_PILL,    4.0, 0),
        new Style("pixel",   "Pixel",   1, Style.XP_RECT,    0.5, 0),
        new Style("frame",   "Frame",   2, Style.XP_RECT,    1.5, 0),
        new Style("ribbon",  "Ribbon",  3, Style.XP_PILL,    8.0, 0),
        new Style("minimal", "Minimal", 4, Style.XP_LINE,    1.0, 0),
        new Style("neon",    "Neon",    5, Style.XP_PILL,    3.0, 2),
        new Style("bevel",   "Bevel",   6, Style.XP_RECT,    0.5, 0),
        new Style("chunky",  "Chunky",  7, Style.XP_PILL,    6.0, 0),
        new Style("crystal", "Crystal", 8, Style.XP_CHAMFER, 2.0, 1),
        new Style("stitch",  "Stitch",  9, Style.XP_SEGMENT, 3.0, 0),
        new Style("outline", "Outline", 10, Style.XP_LINE,   2.0, 0),
        new Style("gradient","Gradient",11, Style.XP_PILL,   5.0, 0),
        new Style("retro",   "Retro",   12, Style.XP_SEGMENT, 0.5, 0),
        new Style("bubble",  "Bubble",  13, Style.XP_PILL,   12.0, 1)
    );

    public static Style byId(String id) {
        for (Style s : ALL) if (s.id().equals(id)) return s;
        return null;
    }
}
