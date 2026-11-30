package net.bitbylogic.soundlogger.gui;

import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CaptureStore;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RenameScreen extends LoggerScreen {

    private static final int BUTTON_WIDTH = 110;

    private final Capture capture;
    private final Screen parent;

    private EditBox nameBox;

    public RenameScreen(Capture capture, Screen parent) {
        super(Component.translatable("soundlogger.screen.rename"));
        this.capture = capture;
        this.parent = parent;
    }

    @Override
    protected void init() {
        nameBox = new EditBox(font, width / 2 - 110, height / 2 - 10, 220, 20, Component.translatable("soundlogger.field.name"));
        nameBox.setMaxLength(48);
        nameBox.setValue(capture.getName());
        addRenderableWidget(nameBox);
        setInitialFocus(nameBox);

        int start = rowStart(2, BUTTON_WIDTH);
        int row = height / 2 + 20;

        addButton(Component.translatable("soundlogger.button.save"), slot(start, 0, BUTTON_WIDTH), row, BUTTON_WIDTH, this::save);
        addButton(Component.translatable("soundlogger.button.cancel"), slot(start, 1, BUTTON_WIDTH), row, BUTTON_WIDTH, this::onClose);
    }

    @Override
    protected void draw(Gfx gfx, int mouseX, int mouseY, float delta) {
        centered(gfx, title.getString(), height / 2 - 36, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void save() {
        String value = nameBox.getValue().trim();

        if (!value.isEmpty()) {
            capture.setName(value);
            CaptureStore.save();
        }

        onClose();
    }

}
