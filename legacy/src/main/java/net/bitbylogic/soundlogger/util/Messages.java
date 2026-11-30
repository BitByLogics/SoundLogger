package net.bitbylogic.soundlogger.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public final class Messages {

    private Messages() {
    }

    public static void chat(Component message) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) {
            return;
        }

        player.displayClientMessage(message, false);
    }

    public static void overlay(Component message) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) {
            return;
        }

        player.displayClientMessage(message, true);
    }

}
