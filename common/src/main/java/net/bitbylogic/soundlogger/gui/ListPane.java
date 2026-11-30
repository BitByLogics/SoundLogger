package net.bitbylogic.soundlogger.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ListPane<T> {

    private static final int ROW_HEIGHT = 12;

    private final Function<T, String> labeler;
    private final boolean selectable;
    private final List<T> items = new ArrayList<>();

    private int x;
    private int y;
    private int width;
    private int height;
    private int selected = -1;
    private int firstRow;

    public ListPane(Function<T, String> labeler, boolean selectable) {
        this.labeler = labeler;
        this.selectable = selectable;
    }

    public void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setItems(List<T> newItems) {
        items.clear();
        items.addAll(newItems);

        if (selected >= items.size()) {
            selected = items.size() - 1;
        }

        clampScroll();
    }

    public T getSelected() {
        if (selected < 0 || selected >= items.size()) {
            return null;
        }

        return items.get(selected);
    }

    public int getSelectedIndex() {
        return selected;
    }

    public void select(int index) {
        if (index < 0 || index >= items.size()) {
            selected = -1;
            return;
        }

        selected = index;
    }

    public void draw(Gfx gfx, int mouseX, int mouseY) {
        gfx.fill(x, y, x + width, y + height, 0xB0000000);
        gfx.fill(x, y, x + width, y + 1, 0xFF555555);
        gfx.fill(x, y + height - 1, x + width, y + height, 0xFF555555);
        gfx.fill(x, y, x + 1, y + height, 0xFF555555);
        gfx.fill(x + width - 1, y, x + width, y + height, 0xFF555555);

        int visible = visibleRows();

        for (int i = 0; i < visible; i++) {
            int index = firstRow + i;

            if (index >= items.size()) {
                break;
            }

            int rowY = y + 2 + i * ROW_HEIGHT;

            if (index == selected) {
                gfx.fill(x + 1, rowY - 1, x + width - 6, rowY + ROW_HEIGHT - 1, 0x80557799);
            } else if (selectable && mouseX >= x && mouseX < x + width - 6 && mouseY >= rowY - 1 && mouseY < rowY + ROW_HEIGHT - 1) {
                gfx.fill(x + 1, rowY - 1, x + width - 6, rowY + ROW_HEIGHT - 1, 0x40FFFFFF);
            }

            gfx.text(fit(gfx, labeler.apply(items.get(index)), width - 14), x + 4, rowY, 0xFFFFFFFF);
        }

        if (items.size() > visible) {
            int barHeight = Math.max(8, (height - 4) * visible / items.size());
            int barTravel = height - 4 - barHeight;
            int barY = y + 2 + barTravel * firstRow / Math.max(1, items.size() - visible);
            gfx.fill(x + width - 5, barY, x + width - 2, barY + barHeight, 0xFFAAAAAA);
        }
    }

    public int click(double mouseX, double mouseY) {
        if (mouseX < x || mouseX >= x + width - 6 || mouseY < y + 1 || mouseY >= y + height - 1) {
            return -1;
        }

        int index = firstRow + (int) ((mouseY - y - 1) / ROW_HEIGHT);

        if (index < 0 || index >= items.size()) {
            return -1;
        }

        if (selectable) {
            selected = index;
        }

        return index;
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        if (mouseX < x || mouseX >= x + width || mouseY < y || mouseY >= y + height) {
            return false;
        }

        firstRow -= (int) Math.signum(amount) * 3;
        clampScroll();
        return true;
    }

    private int visibleRows() {
        return (height - 4) / ROW_HEIGHT;
    }

    private void clampScroll() {
        int max = Math.max(0, items.size() - visibleRows());
        firstRow = Math.max(0, Math.min(max, firstRow));
    }

    private static String fit(Gfx gfx, String text, int maxWidth) {
        if (gfx.width(text) <= maxWidth) {
            return text;
        }

        String trimmed = text;

        while (trimmed.length() > 1 && gfx.width(trimmed + "...") > maxWidth) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }

        return trimmed + "...";
    }

}
