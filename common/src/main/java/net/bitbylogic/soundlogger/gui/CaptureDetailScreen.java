package net.bitbylogic.soundlogger.gui;

import java.util.ArrayList;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CapturedSound;
import net.bitbylogic.soundlogger.capture.CaptureStore;
import net.bitbylogic.soundlogger.capture.SoundRecorder;
import net.bitbylogic.soundlogger.export.CommandExporter;
import net.bitbylogic.soundlogger.playback.CapturePlayer;
import net.bitbylogic.soundlogger.util.Numbers;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class CaptureDetailScreen extends LoggerScreen {

    private static final int BUTTON_WIDTH = 110;

    private final Capture capture;
    private final Screen parent;
    private final ListPane<CapturedSound> list;

    private EditBox nameBox;
    private Button replayButton;
    private Button positionalButton;
    private Button playSelectedButton;
    private Button removeButton;
    private Button removeLikeButton;
    private boolean positional;

    public CaptureDetailScreen(Capture capture, Screen parent) {
        super(Component.translatable("soundlogger.screen.detail"));
        this.capture = capture;
        this.parent = parent;
        this.list = new ListPane<>(this::label, true);
    }

    @Override
    protected void init() {
        nameBox = new EditBox(font, width / 2 - 110, 10, 220, 18, Component.translatable("soundlogger.field.name"));
        nameBox.setMaxLength(48);
        nameBox.setValue(capture.getName());
        nameBox.setResponder(value -> {
            if (!value.isBlank()) {
                capture.setName(value.trim());
            }
        });
        addRenderableWidget(nameBox);

        list.setBounds(20, 52, width - 40, height - 118);
        list.setItems(capture.getSounds());

        int rowOne = height - 56;
        int rowTwo = height - 30;
        int start = rowStart(4, BUTTON_WIDTH);

        replayButton = addButton(Component.empty(), slot(start, 0, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::toggleReplay);
        positionalButton = addButton(Component.empty(), slot(start, 1, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::togglePositional);
        playSelectedButton = addButton(Component.translatable("soundlogger.button.play_selected"), slot(start, 2, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::playSelected);
        addButton(Component.translatable("soundlogger.button.export"), slot(start, 3, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::openExport);

        removeButton = addButton(Component.translatable("soundlogger.button.remove_selected"), slot(start, 0, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH, this::removeSelected);
        removeLikeButton = addButton(Component.translatable("soundlogger.button.remove_like"), slot(start, 1, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH * 2 + BUTTON_GAP, this::removeLikeSelected);
        addButton(Component.translatable("soundlogger.button.back"), slot(start, 3, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH, this::onClose);

        refreshButtons();
    }

    @Override
    public void tick() {
        refreshButtons();
    }

    @Override
    protected void draw(Gfx gfx, int mouseX, int mouseY, float delta) {
        String info = SoundRecorder.formatSeconds(capture.getDurationTicks()) + "s  -  " + capture.getSounds().size() + " sounds";
        centered(gfx, info, 34, 0xFFAAAAAA);
        list.draw(gfx, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int clicked = list.click(event.x(), event.y());

        if (clicked >= 0) {
            if (doubleClick) {
                playSelected();
            }

            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (list.scroll(mouseX, mouseY, scrollY)) {
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        CapturePlayer.stop();
        CaptureStore.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void refreshButtons() {
        boolean hasSelection = list.getSelected() != null;

        if (CapturePlayer.isPlaying()) {
            replayButton.setMessage(Component.translatable("soundlogger.button.stop"));
        } else {
            replayButton.setMessage(Component.translatable("soundlogger.button.replay_all"));
        }

        if (positional) {
            positionalButton.setMessage(Component.translatable("soundlogger.button.positional_on"));
        } else {
            positionalButton.setMessage(Component.translatable("soundlogger.button.positional_off"));
        }

        playSelectedButton.active = hasSelection;
        removeButton.active = hasSelection;
        removeLikeButton.active = hasSelection;
    }

    private void toggleReplay() {
        if (CapturePlayer.isPlaying()) {
            CapturePlayer.stop();
            return;
        }

        CapturePlayer.play(capture, positional);
    }

    private void togglePositional() {
        positional = !positional;
    }

    private void playSelected() {
        CapturedSound selected = list.getSelected();

        if (selected == null) {
            return;
        }

        CapturePlayer.playOne(capture, selected, positional);
    }

    private void removeSelected() {
        int index = list.getSelectedIndex();

        if (index < 0) {
            return;
        }

        capture.getSounds().remove(index);
        list.setItems(capture.getSounds());
        list.select(Math.min(index, capture.getSounds().size() - 1));
    }

    private void removeLikeSelected() {
        CapturedSound selected = list.getSelected();

        if (selected == null) {
            return;
        }

        String id = selected.sound();
        capture.getSounds().removeIf(sound -> sound.sound().equals(id));
        list.setItems(new ArrayList<>(capture.getSounds()));
        list.select(-1);
    }

    private void openExport() {
        CapturePlayer.stop();
        CaptureStore.save();
        minecraft.setScreenAndShow(new ExportScreen(capture, this));
    }

    private String label(CapturedSound sound) {
        return "+" + capture.delayOf(sound) + "t  " + shortName(sound.sound()) + "  [" + sound.source() + "]  v"
                + Numbers.format(sound.volume()) + " p" + Numbers.format(sound.pitch())
                + "  " + CommandExporter.position(capture, sound, net.bitbylogic.soundlogger.export.PositionMode.RELATIVE);
    }

}
