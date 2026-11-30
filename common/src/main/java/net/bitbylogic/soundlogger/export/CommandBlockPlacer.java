package net.bitbylogic.soundlogger.export;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.util.Messages;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class CommandBlockPlacer {

    private static final int COMMANDS_PER_TICK = 2;
    private static final Queue<String> QUEUE = new ArrayDeque<>();

    private static int total;

    private CommandBlockPlacer() {
    }

    public static boolean isBusy() {
        return !QUEUE.isEmpty();
    }

    public static List<String> build(Capture capture, ExportOptions options) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) {
            return List.of();
        }

        BlockPos pos = player.blockPosition();
        return CommandBlockExporter.build(capture, options, pos.getX(), pos.getY(), pos.getZ(), player.getDirection());
    }

    public static void place(Capture capture, ExportOptions options) {
        List<String> commands = build(capture, options);

        if (commands.isEmpty()) {
            return;
        }

        QUEUE.clear();
        QUEUE.addAll(commands);
        total = commands.size();

        Messages.chat(Component.translatable("soundlogger.message.placing", total));
    }

    public static void cancel() {
        QUEUE.clear();
    }

    public static void tick() {
        if (QUEUE.isEmpty()) {
            return;
        }

        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) {
            QUEUE.clear();
            return;
        }

        for (int i = 0; i < COMMANDS_PER_TICK && !QUEUE.isEmpty(); i++) {
            player.connection.sendCommand(QUEUE.poll());
        }

        if (QUEUE.isEmpty()) {
            Messages.chat(Component.translatable("soundlogger.message.placed"));
            return;
        }

        Messages.overlay(Component.translatable("soundlogger.message.placing_progress", total - QUEUE.size(), total));
    }

}
