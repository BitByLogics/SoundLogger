package net.bitbylogic.soundlogger.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiGfx implements Gfx {

    private final GuiGraphicsExtractor graphics;
    private final Font font;

    public GuiGfx(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    @Override
    public void text(String text, int x, int y, int color) {
        graphics.text(font, text, x, y, color);
    }

    @Override
    public void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    @Override
    public int width(String text) {
        return font.width(text);
    }

    @Override
    public int lineHeight() {
        return font.lineHeight;
    }

}
