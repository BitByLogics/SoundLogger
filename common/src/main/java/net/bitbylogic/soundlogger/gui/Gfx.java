package net.bitbylogic.soundlogger.gui;

public interface Gfx {

    void text(String text, int x, int y, int color);

    void fill(int x1, int y1, int x2, int y2, int color);

    int width(String text);

    int lineHeight();

}
