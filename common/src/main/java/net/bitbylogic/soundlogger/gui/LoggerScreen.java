package net.bitbylogic.soundlogger.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public abstract class LoggerScreen extends SoundScreen {

    protected static final int BUTTON_HEIGHT = 20;
    protected static final int BUTTON_GAP = 6;

    protected LoggerScreen(Component title) {
        super(title);
    }

    protected Button addButton(Component label, int x, int y, int width, Runnable action) {
        return addRenderableWidget(Button.builder(label, button -> action.run()).bounds(x, y, width, BUTTON_HEIGHT).build());
    }

    protected int rowStart(int count, int buttonWidth) {
        int total = count * buttonWidth + (count - 1) * BUTTON_GAP;
        return (width - total) / 2;
    }

    protected int slot(int start, int index, int buttonWidth) {
        return start + index * (buttonWidth + BUTTON_GAP);
    }

    protected void centered(Gfx gfx, String text, int y, int color) {
        gfx.text(text, (width - gfx.width(text)) / 2, y, color);
    }

    protected static String shortName(String soundId) {
        if (soundId.startsWith("minecraft:")) {
            return soundId.substring("minecraft:".length());
        }

        return soundId;
    }

}
