package net.bitbylogic.soundlogger.export;

import java.util.ArrayList;
import java.util.List;
import net.bitbylogic.soundlogger.capture.Capture;
import net.bitbylogic.soundlogger.capture.CapturedSound;
import net.minecraft.core.Direction;

public final class CommandBlockExporter {

    public static final int MAX_BLOCKS = 600;
    private static final int ROW_LENGTH = 24;
    private static final Direction[] HORIZONTALS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    private CommandBlockExporter() {
    }

    public static boolean isTooLarge(Capture capture) {
        return capture.getSounds().size() > MAX_BLOCKS;
    }

    public static List<String> build(Capture capture, ExportOptions options, int playerX, int playerY, int playerZ, Direction forward) {
        List<String> commands = new ArrayList<>();
        String objective = "soundlogger";
        String timer = "#t" + capture.getId();
        String playing = "#p" + capture.getId();

        List<String> sequence = new ArrayList<>();
        sequence.add("execute if score " + playing + " " + objective + " matches 1 run scoreboard players add " + timer + " " + objective + " 1");

        int count = Math.min(capture.getSounds().size(), MAX_BLOCKS);
        int lastDelay = 0;

        for (int i = 0; i < count; i++) {
            CapturedSound sound = capture.getSounds().get(i);
            int delay = capture.delayOf(sound);
            lastDelay = delay;

            sequence.add("execute if score " + playing + " " + objective + " matches 1 if score " + timer + " " + objective
                    + " matches " + delay + " run " + CommandExporter.playsound(capture, sound, options));
        }

        sequence.add("execute if score " + timer + " " + objective + " matches " + (lastDelay + 1) + ".. run scoreboard players set "
                + playing + " " + objective + " 0");

        Direction side = forward.getClockWise();
        int startX = playerX + forward.getStepX() * 2;
        int startY = playerY;
        int startZ = playerZ + forward.getStepZ() * 2;

        commands.add("scoreboard objectives add " + objective + " dummy");
        commands.add("scoreboard players set " + timer + " " + objective + " -1");
        commands.add("scoreboard players set " + playing + " " + objective + " 0");

        for (int i = 0; i < sequence.size(); i++) {
            int[] position = snake(i, forward, side, startX, startZ);
            int[] next = snake(i + 1, forward, side, startX, startZ);
            Direction facing = facing(position, next, forward);

            String block = "chain_command_block";

            if (i == 0) {
                block = "repeating_command_block";
            }

            commands.add(setBlock(position[0], startY, position[1], block, facing, true, sequence.get(i)));
        }

        int triggerX = startX - side.getStepX() * 2;
        int triggerZ = startZ - side.getStepZ() * 2;

        commands.add(setBlock(triggerX, startY, triggerZ, "command_block", forward, false,
                "scoreboard players set " + timer + " " + objective + " -1"));
        commands.add(setBlock(triggerX + forward.getStepX(), startY, triggerZ + forward.getStepZ(), "chain_command_block", forward, true,
                "scoreboard players set " + playing + " " + objective + " 1"));
        commands.add("setblock " + triggerX + " " + (startY + 1) + " " + triggerZ + " minecraft:stone_button[face=floor] replace");

        return commands;
    }

    private static int[] snake(int index, Direction forward, Direction side, int startX, int startZ) {
        int row = index / ROW_LENGTH;
        int column = index % ROW_LENGTH;

        if (row % 2 == 1) {
            column = ROW_LENGTH - 1 - column;
        }

        return new int[]{
                startX + forward.getStepX() * column + side.getStepX() * row,
                startZ + forward.getStepZ() * column + side.getStepZ() * row
        };
    }

    private static Direction facing(int[] from, int[] to, Direction fallback) {
        int dx = to[0] - from[0];
        int dz = to[1] - from[1];

        for (Direction direction : HORIZONTALS) {
            if (direction.getStepX() == dx && direction.getStepZ() == dz) {
                return direction;
            }
        }

        return fallback;
    }

    private static String setBlock(int x, int y, int z, String block, Direction facing, boolean auto, String command) {
        String autoFlag = "0b";

        if (auto) {
            autoFlag = "1b";
        }

        return "setblock " + x + " " + y + " " + z + " minecraft:" + block + "[facing=" + facing.getName() + "]{auto:" + autoFlag
                + ",TrackOutput:0b,Command:\"" + escape(command) + "\"} replace";
    }

    private static String escape(String command) {
        return command.replace("\\", "\\\\").replace("\"", "\\\"");
    }

}
