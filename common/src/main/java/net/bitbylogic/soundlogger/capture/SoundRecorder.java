package net.bitbylogic.soundlogger.capture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.bitbylogic.soundlogger.playback.ReplaySoundInstance;
import net.bitbylogic.soundlogger.util.Messages;
import net.bitbylogic.soundlogger.util.Sounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;

public final class SoundRecorder {

    private static final int MAX_SOUNDS = 5000;

    private static Capture current;
    private static int tick;

    private SoundRecorder() {
    }

    public static boolean isRecording() {
        return current != null;
    }

    public static int soundCount() {
        if (current == null) {
            return 0;
        }

        return current.getSounds().size();
    }

    public static int elapsedTicks() {
        return tick;
    }

    public static void toggle() {
        if (isRecording()) {
            stop();
            return;
        }

        start();
    }

    public static void start() {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null || isRecording()) {
            return;
        }

        long now = System.currentTimeMillis();
        String name = "Capture " + new SimpleDateFormat("MMM d HH:mm:ss").format(new Date(now));

        current = new Capture(Long.toString(now, 36), name, now, player.getX(), player.getY(), player.getZ());
        tick = 0;

        Messages.chat(Component.translatable("soundlogger.message.recording_started"));
    }

    public static Capture stop() {
        if (current == null) {
            return null;
        }

        Capture finished = current;
        current = null;
        finished.setDurationTicks(tick);

        if (finished.getSounds().isEmpty()) {
            Messages.chat(Component.translatable("soundlogger.message.recording_empty"));
            return null;
        }

        CaptureStore.add(finished);
        Messages.chat(Component.translatable("soundlogger.message.recording_saved", finished.getSounds().size(), formatSeconds(tick)));
        return finished;
    }

    public static void tick() {
        if (current == null) {
            return;
        }

        tick++;

        if (tick % 10 == 0) {
            Messages.overlay(Component.translatable("soundlogger.message.recording_status", formatSeconds(tick), current.getSounds().size()));
        }
    }

    public static void onSound(SoundInstance instance) {
        if (current == null || instance instanceof ReplaySoundInstance) {
            return;
        }

        if (current.getSounds().size() >= MAX_SOUNDS) {
            stop();
            return;
        }

        if (!Sounds.resolve(instance)) {
            return;
        }

        boolean flat = instance.isRelative() || instance.getAttenuation() == SoundInstance.Attenuation.NONE;

        double x = 0;
        double y = 0;
        double z = 0;

        if (!flat) {
            x = instance.getX();
            y = instance.getY();
            z = instance.getZ();

            LocalPlayer player = Minecraft.getInstance().player;

            if (player != null && instance.getSound() != null) {
                float range = Math.max(instance.getVolume(), 1.0F) * instance.getSound().getAttenuationDistance();

                if (player.distanceToSqr(x, y, z) > (double) range * range) {
                    return;
                }
            }
        }

        current.getSounds().add(new CapturedSound(
                tick,
                instance.getIdentifier().toString(),
                instance.getSource().getName(),
                instance.getVolume(),
                instance.getPitch(),
                x, y, z,
                flat
        ));
    }

    public static String formatSeconds(int ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0);
    }

}
