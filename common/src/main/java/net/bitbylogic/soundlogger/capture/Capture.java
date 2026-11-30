package net.bitbylogic.soundlogger.capture;

import java.util.ArrayList;
import java.util.List;

public final class Capture {

    private String id;
    private String name;
    private long createdAt;
    private double originX;
    private double originY;
    private double originZ;
    private int durationTicks;
    private List<CapturedSound> sounds = new ArrayList<>();

    public Capture(String id, String name, long createdAt, double originX, double originY, double originZ) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public double getOriginX() {
        return originX;
    }

    public double getOriginY() {
        return originY;
    }

    public double getOriginZ() {
        return originZ;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    public void setDurationTicks(int durationTicks) {
        this.durationTicks = durationTicks;
    }

    public List<CapturedSound> getSounds() {
        return sounds;
    }

    public int firstTick() {
        if (sounds.isEmpty()) {
            return 0;
        }

        return sounds.get(0).tick();
    }

    public int delayOf(CapturedSound sound) {
        return sound.tick() - firstTick();
    }

    public int lastDelay() {
        if (sounds.isEmpty()) {
            return 0;
        }

        return sounds.get(sounds.size() - 1).tick() - firstTick();
    }

    public double offsetX(CapturedSound sound) {
        if (sound.flat()) {
            return 0;
        }

        return sound.x() - originX;
    }

    public double offsetY(CapturedSound sound) {
        if (sound.flat()) {
            return 0;
        }

        return sound.y() - originY;
    }

    public double offsetZ(CapturedSound sound) {
        if (sound.flat()) {
            return 0;
        }

        return sound.z() - originZ;
    }

}
