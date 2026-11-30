package net.bitbylogic.soundlogger.export;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.SoundLoggerClient;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CaptureStore;

public final class ExportService {

    private ExportService() {
    }

    public static List<String> lines(Capture capture, ExportOptions options) {
        if (options.getFormat() == ExportFormat.COMMANDS) {
            return CommandExporter.lines(capture, options);
        }

        if (options.getFormat() == ExportFormat.COMMAND_BLOCKS) {
            List<String> lines = new ArrayList<>();

            for (String command : CommandBlockPlacer.build(capture, options)) {
                lines.add("/" + command);
            }

            return lines;
        }

        return List.of(PluginCodeExporter.generate(capture, options).split("\n"));
    }

    public static Path save(Capture capture, ExportOptions options, List<String> lines) {
        String base = PluginCodeExporter.className(capture);
        String suffix = options.getFormat().name().toLowerCase(java.util.Locale.ROOT);
        Path file = CaptureStore.directory().resolve("exports").resolve(base + "-" + suffix + "." + options.getFormat().extension());

        if (options.getFormat() == ExportFormat.PLUGIN_CODE) {
            file = file.resolveSibling(base + ".java");
        }

        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
            return file;
        } catch (IOException exception) {
            SoundLoggerClient.LOGGER.warn("Could not write export file", exception);
            return null;
        }
    }

}
