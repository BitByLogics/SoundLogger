package net.bitbylogic.soundlogger.gui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.export.CommandBlockExporter;
import net.bitbylogic.soundlogger.export.CommandBlockPlacer;
import net.bitbylogic.soundlogger.export.ExportFormat;
import net.bitbylogic.soundlogger.export.ExportOptions;
import net.bitbylogic.soundlogger.export.ExportService;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ExportScreen extends LoggerScreen {

    private static final ExportOptions OPTIONS = new ExportOptions();
    private static final int BUTTON_WIDTH = 110;

    private final Capture capture;
    private final Screen parent;
    private final ListPane<String> preview = new ListPane<>(line -> line, false);

    private List<String> lines = new ArrayList<>();
    private Component status = Component.empty();

    private Button formatButton;
    private Button positionButton;
    private Button commentsButton;
    private Button slashButton;
    private Button placeButton;
    private EditBox targetBox;

    public ExportScreen(Capture capture, Screen parent) {
        super(Component.translatable("soundlogger.screen.export"));
        this.capture = capture;
        this.parent = parent;
    }

    @Override
    protected void init() {
        formatButton = addButton(Component.empty(), width / 2 - 156, 28, 150, () -> {
            OPTIONS.setFormat(OPTIONS.getFormat().next());
            refresh();
        });
        positionButton = addButton(Component.empty(), width / 2 + 6, 28, 150, () -> {
            OPTIONS.setPosition(OPTIONS.getPosition().next());
            refresh();
        });

        targetBox = new EditBox(font, width / 2 - 156, 54, 90, 18, Component.translatable("soundlogger.field.targets"));
        targetBox.setMaxLength(64);
        targetBox.setValue(OPTIONS.getTargets());
        targetBox.setResponder(value -> {
            OPTIONS.setTargets(value);
            refresh();
        });
        addRenderableWidget(targetBox);

        commentsButton = addButton(Component.empty(), width / 2 - 60, 53, 100, () -> {
            OPTIONS.setDelayComments(!OPTIONS.isDelayComments());
            refresh();
        });
        slashButton = addButton(Component.empty(), width / 2 + 46, 53, 110, () -> {
            OPTIONS.setSlashPrefix(!OPTIONS.isSlashPrefix());
            refresh();
        });

        preview.setBounds(20, 80, width - 40, height - 150);

        int start = rowStart(4, BUTTON_WIDTH);
        int row = height - 30;

        addButton(Component.translatable("soundlogger.button.copy"), slot(start, 0, BUTTON_WIDTH), row, BUTTON_WIDTH, this::copy);
        addButton(Component.translatable("soundlogger.button.save_file"), slot(start, 1, BUTTON_WIDTH), row, BUTTON_WIDTH, this::saveFile);
        placeButton = addButton(Component.translatable("soundlogger.button.place"), slot(start, 2, BUTTON_WIDTH), row, BUTTON_WIDTH, this::place);
        addButton(Component.translatable("soundlogger.button.back"), slot(start, 3, BUTTON_WIDTH), row, BUTTON_WIDTH, this::onClose);

        refresh();
    }

    @Override
    protected void draw(Gfx gfx, int mouseX, int mouseY, float delta) {
        centered(gfx, title.getString() + ": " + capture.getName(), 10, 0xFFFFFFFF);
        gfx.text(Component.translatable("soundlogger.field.targets").getString() + ":", width / 2 - 156, 44, 0xFFAAAAAA);

        preview.draw(gfx, mouseX, mouseY);

        gfx.text(status.getString(), 20, height - 64, 0xFFFFFF55);

        if (OPTIONS.getFormat() == ExportFormat.COMMAND_BLOCKS) {
            gfx.text(Component.translatable("soundlogger.export.blocks_hint").getString(), 20, height - 52, 0xFFAAAAAA);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (preview.scroll(mouseX, mouseY, scrollY)) {
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void refresh() {
        lines = ExportService.lines(capture, OPTIONS);
        preview.setItems(lines);

        formatButton.setMessage(Component.translatable("soundlogger.export.format", Component.translatable(OPTIONS.getFormat().translationKey())));
        positionButton.setMessage(Component.translatable("soundlogger.export.position", Component.translatable(OPTIONS.getPosition().translationKey())));
        commentsButton.setMessage(Component.translatable("soundlogger.export.comments", onOff(OPTIONS.isDelayComments())));
        slashButton.setMessage(Component.translatable("soundlogger.export.slash", onOff(OPTIONS.isSlashPrefix())));

        boolean commandFormat = OPTIONS.getFormat() == ExportFormat.COMMANDS;
        boolean codeFormat = OPTIONS.getFormat() == ExportFormat.PLUGIN_CODE;

        commentsButton.active = commandFormat;
        slashButton.active = commandFormat;
        targetBox.active = !codeFormat;
        placeButton.active = OPTIONS.getFormat() == ExportFormat.COMMAND_BLOCKS;

        if (CommandBlockExporter.isTooLarge(capture) && OPTIONS.getFormat() == ExportFormat.COMMAND_BLOCKS) {
            status = Component.translatable("soundlogger.export.too_large", CommandBlockExporter.MAX_BLOCKS, capture.getSounds().size());
        } else {
            status = Component.empty();
        }
    }

    private Component onOff(boolean value) {
        if (value) {
            return Component.translatable("soundlogger.value.on");
        }

        return Component.translatable("soundlogger.value.off");
    }

    private void copy() {
        minecraft.keyboardHandler.setClipboard(String.join("\n", lines));
        status = Component.translatable("soundlogger.export.copied", lines.size());
    }

    private void saveFile() {
        Path file = ExportService.save(capture, OPTIONS, lines);

        if (file == null) {
            status = Component.translatable("soundlogger.export.save_failed");
            return;
        }

        status = Component.translatable("soundlogger.export.saved", file.toString());
    }

    private void place() {
        minecraft.setScreenAndShow(null);
        CommandBlockPlacer.place(capture, OPTIONS);
    }

}
