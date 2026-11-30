package net.bitbylogic.soundlogger.export;

import java.util.Locale;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CapturedSound;
import net.bitbylogic.soundlogger.util.Numbers;

public final class PluginCodeExporter {

    private PluginCodeExporter() {
    }

    public static String className(Capture capture) {
        StringBuilder builder = new StringBuilder();

        for (String word : capture.getName().split("[^A-Za-z0-9]+")) {
            if (word.isEmpty()) {
                continue;
            }

            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }

        if (builder.isEmpty() || Character.isDigit(builder.charAt(0))) {
            builder.insert(0, "Sound");
        }

        return builder.toString();
    }

    public static String generate(Capture capture, ExportOptions options) {
        PositionMode mode = options.getPosition();
        String name = className(capture);
        StringBuilder code = new StringBuilder();

        code.append("package com.example.sounds;\n\n");
        code.append("import org.bukkit.Bukkit;\n");
        code.append("import org.bukkit.Location;\n");
        code.append("import org.bukkit.SoundCategory;\n");
        code.append("import org.bukkit.World;\n");
        code.append("import org.bukkit.plugin.Plugin;\n\n");
        code.append("public final class ").append(name).append(" {\n\n");
        code.append("    private record Step(int tick, String sound, SoundCategory category, float volume, float pitch, double x, double y, double z) {\n");
        code.append("    }\n\n");
        code.append("    private static final Step[] STEPS = {\n");

        for (CapturedSound sound : capture.getSounds()) {
            code.append("            ").append(step(capture, sound, mode)).append(",\n");
        }

        code.append("    };\n\n");
        code.append("    private ").append(name).append("() {\n");
        code.append("    }\n\n");

        if (mode == PositionMode.ABSOLUTE) {
            code.append("    public static void play(Plugin plugin, World world) {\n");
            code.append("        for (Step step : STEPS) {\n");
            code.append("            Location location = new Location(world, step.x(), step.y(), step.z());\n");
        } else {
            code.append("    public static void play(Plugin plugin, Location origin) {\n");
            code.append("        World world = origin.getWorld();\n\n");
            code.append("        if (world == null) {\n");
            code.append("            return;\n");
            code.append("        }\n\n");
            code.append("        for (Step step : STEPS) {\n");
            code.append("            Location location = origin.clone().add(step.x(), step.y(), step.z());\n");
        }

        code.append("\n");
        code.append("            if (step.tick() <= 0) {\n");
        code.append("                world.playSound(location, step.sound(), step.category(), step.volume(), step.pitch());\n");
        code.append("                continue;\n");
        code.append("            }\n\n");
        code.append("            Bukkit.getScheduler().runTaskLater(plugin, () -> world.playSound(location, step.sound(), step.category(), step.volume(), step.pitch()), step.tick());\n");
        code.append("        }\n");
        code.append("    }\n\n");
        code.append("}\n");

        return code.toString();
    }

    private static String step(Capture capture, CapturedSound sound, PositionMode mode) {
        double x = 0;
        double y = 0;
        double z = 0;

        if (!sound.flat() && mode == PositionMode.ABSOLUTE) {
            x = sound.x();
            y = sound.y();
            z = sound.z();
        }

        if (!sound.flat() && mode == PositionMode.RELATIVE) {
            x = capture.offsetX(sound);
            y = capture.offsetY(sound);
            z = capture.offsetZ(sound);
        }

        return "new Step(" + capture.delayOf(sound) + ", \"" + sound.sound() + "\", SoundCategory." + category(sound.source()) + ", "
                + Numbers.format(Numbers.volume(sound.volume())) + "F, "
                + Numbers.format(Numbers.pitch(sound.pitch())) + "F, "
                + Numbers.format(x) + ", " + Numbers.format(y) + ", " + Numbers.format(z) + ")";
    }

    private static String category(String source) {
        String name = source.toUpperCase(Locale.ROOT);

        return switch (name) {
            case "RECORD" -> "RECORDS";
            case "BLOCK" -> "BLOCKS";
            case "PLAYER" -> "PLAYERS";
            case "MUSIC", "WEATHER", "HOSTILE", "NEUTRAL", "AMBIENT", "VOICE" -> name;
            default -> "MASTER";
        };
    }

}
