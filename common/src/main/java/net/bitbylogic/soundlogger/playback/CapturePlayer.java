package net.bitbylogic.soundlogger.playback;

import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CapturedSound;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

public final class CapturePlayer {

    private static final List<ReplaySoundInstance> STARTED = new ArrayList<>();

    private static Capture active;
    private static boolean positional;
    private static int tick;
    private static int index;

    private CapturePlayer() {
    }

    public static boolean isPlaying() {
        return active != null;
    }

    public static void play(Capture capture, boolean positionalPlayback) {
        stop();

        if (capture.getSounds().isEmpty()) {
            return;
        }

        active = capture;
        positional = positionalPlayback;
        tick = 0;
        index = 0;
    }

    public static void stop() {
        active = null;

        for (ReplaySoundInstance instance : STARTED) {
            Minecraft.getInstance().getSoundManager().stop(instance);
        }

        STARTED.clear();
    }

    public static void tick() {
        if (active == null) {
            return;
        }

        List<CapturedSound> sounds = active.getSounds();

        while (index < sounds.size() && active.delayOf(sounds.get(index)) <= tick) {
            playOne(active, sounds.get(index), positional);
            index++;
        }

        tick++;

        if (index >= sounds.size()) {
            active = null;
        }
    }

    public static void playOne(Capture capture, CapturedSound sound, boolean positionalPlayback) {
        LocalPlayer player = Minecraft.getInstance().player;
        Identifier id = Identifier.tryParse(sound.sound());

        if (id == null) {
            return;
        }

        double x = 0;
        double y = 0;
        double z = 0;
        boolean flat = true;

        if (positionalPlayback && player != null && !sound.flat()) {
            x = player.getX() + capture.offsetX(sound);
            y = player.getY() + capture.offsetY(sound);
            z = player.getZ() + capture.offsetZ(sound);
            flat = false;
        }

        ReplaySoundInstance instance = new ReplaySoundInstance(id, sourceOf(sound.source()), sound.volume(), sound.pitch(), x, y, z, flat);
        STARTED.add(instance);
        Minecraft.getInstance().getSoundManager().play(instance);
    }

    private static SoundSource sourceOf(String name) {
        for (SoundSource source : SoundSource.values()) {
            if (source.getName().equals(name)) {
                return source;
            }
        }

        return SoundSource.MASTER;
    }

}
