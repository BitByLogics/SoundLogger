package net.bitbylogic.soundlogger.export;

public enum ExportFormat {

    COMMANDS("soundlogger.export.format.commands", "txt"),
    COMMAND_BLOCKS("soundlogger.export.format.command_blocks", "txt"),
    PLUGIN_CODE("soundlogger.export.format.plugin_code", "java");

    private final String translationKey;
    private final String extension;

    ExportFormat(String translationKey, String extension) {
        this.translationKey = translationKey;
        this.extension = extension;
    }

    public String translationKey() {
        return translationKey;
    }

    public String extension() {
        return extension;
    }

    public ExportFormat next() {
        ExportFormat[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

}
