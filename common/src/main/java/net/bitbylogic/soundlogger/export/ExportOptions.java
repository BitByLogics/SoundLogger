package net.bitbylogic.soundlogger.export;

public final class ExportOptions {

    private ExportFormat format = ExportFormat.COMMANDS;
    private PositionMode position = PositionMode.RELATIVE;
    private String targets = "@a";
    private boolean delayComments = true;
    private boolean slashPrefix = true;

    public ExportFormat getFormat() {
        return format;
    }

    public void setFormat(ExportFormat format) {
        this.format = format;
    }

    public PositionMode getPosition() {
        return position;
    }

    public void setPosition(PositionMode position) {
        this.position = position;
    }

    public String getTargets() {
        if (targets.isBlank()) {
            return "@a";
        }

        return targets.trim();
    }

    public void setTargets(String targets) {
        this.targets = targets;
    }

    public boolean isDelayComments() {
        return delayComments;
    }

    public void setDelayComments(boolean delayComments) {
        this.delayComments = delayComments;
    }

    public boolean isSlashPrefix() {
        return slashPrefix;
    }

    public void setSlashPrefix(boolean slashPrefix) {
        this.slashPrefix = slashPrefix;
    }

}
