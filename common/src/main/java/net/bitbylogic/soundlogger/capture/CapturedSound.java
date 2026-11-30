package net.bitbylogic.soundlogger.capture;

public record CapturedSound(int tick, String sound, String source, float volume, float pitch, double x, double y, double z, boolean flat) {

}
