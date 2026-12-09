package com.tekika.animatedhud;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * 一覧から1つ選ぶ画面(テーマ・スタイル・アイコン用)。
 * 選ぶと即反映して元の画面に戻る。数が多いときはホイール or ▲▼ でスクロール。
 */
final class PickerScreen extends Screen {
    private static final int LINE = 22;

    private final Screen parent;
    private final List<Component> options;
    private final int current;
    private final IntConsumer onPick;
    private int scrollLine = 0;
    private boolean firstInit = true;
    private int maxScroll = 0;

    PickerScreen(Screen parent, Component title, List<Component> options, int current, IntConsumer onPick) {
        super(title);
        this.parent = parent;
        this.options = options;
        this.current = current;
        this.onPick = onPick;
    }

    @Override
    protected void init() {
        int cols = width >= 420 ? 4 : width >= 300 ? 3 : 2;
        int gap = 4, contentW = Math.max(120, Math.min(width - 56, 460));
        int cw = (contentW - gap * (cols - 1)) / cols, x0 = (width - contentW) / 2;
        int top = 28, bottom = height - 32;
        int visible = Math.max(2, (bottom - top) / LINE);
        int totalLines = (options.size() + cols - 1) / cols;
        maxScroll = Math.max(0, totalLines - visible);
        if (firstInit) { // 最初は選択中の項目が見える位置から
            scrollLine = Math.max(0, Math.max(0, current) / cols - visible / 2);
            firstInit = false;
        }
        scrollLine = Math.max(0, Math.min(scrollLine, maxScroll));

        addRenderableWidget(new StringWidget(x0, 10, contentW, 12, title, font));

        for (int r = 0; r < visible; r++) {
            int line = scrollLine + r;
            for (int cIdx = 0; cIdx < cols; cIdx++) {
                int i = line * cols + cIdx;
                if (i >= options.size()) break;
                final int pick = i;
                Button b = addRenderableWidget(Button.builder(options.get(i), bb -> {
                    onPick.accept(pick);
                    McCompat.show(minecraft, parent);
                }).bounds(x0 + cIdx * (cw + gap), top + r * LINE, cw, 20).build());
                b.active = (i != current);
            }
        }

        if (maxScroll > 0) {
            int sx = x0 + contentW + 4;
            addRenderableWidget(Button.builder(Component.literal("▲"), b -> scrollBy(-1)).bounds(sx, top, 18, 20).build()).active = scrollLine > 0;
            addRenderableWidget(Button.builder(Component.literal("▼"), b -> scrollBy(1)).bounds(sx, top + (visible - 1) * LINE, 18, 20).build()).active = scrollLine < maxScroll;
        }
        addRenderableWidget(Button.builder(T.c("picker.back"), b -> onClose()).bounds(width / 2 - 50, height - 26, 100, 20).build());
    }

    private void scrollBy(int d) {
        int n = Math.max(0, Math.min(scrollLine + d, maxScroll));
        if (n != scrollLine) { scrollLine = n; rebuildWidgets(); }
    }

    // ホイール。シグネチャが版で違うとこのメソッドは呼ばれないだけ(▲▼ボタンは常に使える)。
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll == 0 || scrollY == 0) return false;
        scrollBy(scrollY > 0 ? -1 : 1);
        return true;
    }

    @Override
    public void onClose() {
        McCompat.show(minecraft, parent);
    }
}
