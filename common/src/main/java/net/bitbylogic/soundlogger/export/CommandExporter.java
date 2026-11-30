package net.bitbylogic.soundlogger.export;

import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CapturedSound;
import net.bitbylogic.soundlogger.util.Numbers;

public final class CommandExporter {

    private CommandExporter() {
    }

    public static String playsound(Capture capture, CapturedSound sound, ExportOptions options) {
        return "playsound " + sound.sound() + " " + sound.source() + " " + options.getTargets() + " "
                + position(capture, sound, options.getPosition()) + " "
                + Numbers.format(Numbers.volume(sound.volume())) + " "
                + Numbers.format(Numbers.pitch(sound.pitch()));
    }

    public static String position(Capture capture, CapturedSound sound, PositionMode mode) {
        if (mode == PositionMode.SAME_SPOT || sound.flat()) {
            return "~ ~ ~";
        }

        if (mode == PositionMode.ABSOLUTE) {
            return Numbers.format(sound.x()) + " " + Numbers.format(sound.y()) + " " + Numbers.format(sound.z());
        }

        return Numbers.relative(capture.offsetX(sound)) + " "
                + Numbers.relative(capture.offsetY(sound)) + " "
                + Numbers.relative(capture.offsetZ(sound));
    }

    public static List<String> lines(Capture capture, ExportOptions options) {
        List<String> lines = new ArrayList<>();
        int lastDelay = -1;

        for (CapturedSound sound : capture.getSounds()) {
            int delay = capture.delayOf(sound);

            if (options.isDelayComments() && delay != lastDelay) {
                lines.add("# tick " + delay + " (" + Numbers.format(delay / 20.0) + "s)");
            }

            lastDelay = delay;

            String command = playsound(capture, sound, options);

            if (options.isSlashPrefix()) {
                command = "/" + command;
            }

            lines.add(command);
        }

        return lines;
    }

}
