package net.bitbylogic.soundlogger.export;

public enum PositionMode {

    RELATIVE("soundlogger.export.position.relative"),
    ABSOLUTE("soundlogger.export.position.absolute"),
    SAME_SPOT("soundlogger.export.position.same_spot");

    private final String translationKey;

    PositionMode(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public PositionMode next() {
        PositionMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

}
