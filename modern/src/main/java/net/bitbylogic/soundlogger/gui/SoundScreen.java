package net.bitbylogic.soundlogger.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class SoundScreen extends Screen {

    protected SoundScreen(Component title) {
        super(title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        draw(new GuiGfx(graphics, font), mouseX, mouseY, delta);
    }

    protected abstract void draw(Gfx gfx, int mouseX, int mouseY, float delta);

}
