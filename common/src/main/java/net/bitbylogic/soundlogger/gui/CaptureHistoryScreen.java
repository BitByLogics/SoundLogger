package net.bitbylogic.soundlogger.gui;

import java.util.ArrayList;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CaptureStore;
import net.bitbylogic.soundlogger.capture.SoundRecorder;
import net.bitbylogic.soundlogger.playback.CapturePlayer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class CaptureHistoryScreen extends LoggerScreen {

    private static final int BUTTON_WIDTH = 110;

    private final ListPane<Capture> list = new ListPane<>(CaptureHistoryScreen::label, true);

    private Button recordButton;
    private Button openButton;
    private Button replayButton;
    private Button deleteButton;
    private Button clearButton;
    private Button renameButton;
    private boolean confirmClear;

    public CaptureHistoryScreen() {
        super(Component.translatable("soundlogger.screen.history"));
    }

    @Override
    protected void init() {
        list.setBounds(20, 32, width - 40, height - 98);
        list.setItems(new ArrayList<>(CaptureStore.all()));

        int firstRow = rowStart(4, BUTTON_WIDTH);
        int rowOne = height - 56;
        int rowTwo = height - 30;

        recordButton = addButton(Component.empty(), slot(firstRow, 0, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::toggleRecording);
        openButton = addButton(Component.translatable("soundlogger.button.open"), slot(firstRow, 1, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::openSelected);
        replayButton = addButton(Component.empty(), slot(firstRow, 2, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::toggleReplay);
        deleteButton = addButton(Component.translatable("soundlogger.button.delete"), slot(firstRow, 3, BUTTON_WIDTH), rowOne, BUTTON_WIDTH, this::deleteSelected);

        int secondRow = rowStart(3, BUTTON_WIDTH);
        renameButton = addButton(Component.translatable("soundlogger.button.rename"), slot(secondRow, 0, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH, this::renameSelected);
        clearButton = addButton(Component.empty(), slot(secondRow, 1, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH, this::clearHistory);
        addButton(Component.translatable("soundlogger.button.done"), slot(secondRow, 2, BUTTON_WIDTH), rowTwo, BUTTON_WIDTH, this::onClose);

        refreshButtons();
    }

    @Override
    public void tick() {
        refreshButtons();
    }

    @Override
    protected void draw(Gfx gfx, int mouseX, int mouseY, float delta) {
        centered(gfx, title.getString(), 12, 0xFFFFFFFF);
        list.draw(gfx, mouseX, mouseY);

        if (CaptureStore.all().isEmpty()) {
            centered(gfx, Component.translatable("soundlogger.history.empty").getString(), height / 2 - 4, 0xFFAAAAAA);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int clicked = list.click(event.x(), event.y());

        if (clicked >= 0) {
            confirmClear = false;

            if (doubleClick) {
                openSelected();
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
        minecraft.setScreenAndShow(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void refreshButtons() {
        boolean hasSelection = list.getSelected() != null;

        if (SoundRecorder.isRecording()) {
            recordButton.setMessage(Component.translatable("soundlogger.button.stop_recording"));
        } else {
            recordButton.setMessage(Component.translatable("soundlogger.button.start_recording"));
        }

        if (CapturePlayer.isPlaying()) {
            replayButton.setMessage(Component.translatable("soundlogger.button.stop"));
        } else {
            replayButton.setMessage(Component.translatable("soundlogger.button.replay"));
        }

        if (confirmClear) {
            clearButton.setMessage(Component.translatable("soundlogger.button.confirm_clear"));
        } else {
            clearButton.setMessage(Component.translatable("soundlogger.button.clear_history"));
        }

        openButton.active = hasSelection;
        renameButton.active = hasSelection;
        replayButton.active = hasSelection || CapturePlayer.isPlaying();
        deleteButton.active = hasSelection;
        clearButton.active = !CaptureStore.all().isEmpty();
    }

    private void toggleRecording() {
        confirmClear = false;
        boolean wasRecording = SoundRecorder.isRecording();
        SoundRecorder.toggle();

        if (wasRecording) {
            list.setItems(new ArrayList<>(CaptureStore.all()));
            list.select(0);
        }
    }

    private void openSelected() {
        Capture selected = list.getSelected();

        if (selected == null) {
            return;
        }

        CapturePlayer.stop();
        minecraft.setScreenAndShow(new CaptureDetailScreen(selected, this));
    }

    private void renameSelected() {
        Capture selected = list.getSelected();

        if (selected == null) {
            return;
        }

        confirmClear = false;
        minecraft.setScreenAndShow(new RenameScreen(selected, this));
    }

    private void toggleReplay() {
        confirmClear = false;

        if (CapturePlayer.isPlaying()) {
            CapturePlayer.stop();
            return;
        }

        Capture selected = list.getSelected();

        if (selected == null) {
            return;
        }

        CapturePlayer.play(selected, false);
    }

    private void deleteSelected() {
        Capture selected = list.getSelected();

        if (selected == null) {
            return;
        }

        confirmClear = false;
        CaptureStore.remove(selected);
        list.setItems(new ArrayList<>(CaptureStore.all()));
    }

    private void clearHistory() {
        if (!confirmClear) {
            confirmClear = true;
            return;
        }

        confirmClear = false;
        CapturePlayer.stop();
        CaptureStore.clear();
        list.setItems(new ArrayList<>());
        list.select(-1);
    }

    private static String label(Capture capture) {
        return capture.getName() + "  -  " + SoundRecorder.formatSeconds(capture.getDurationTicks()) + "s  -  "
                + capture.getSounds().size() + " sounds";
    }

}
