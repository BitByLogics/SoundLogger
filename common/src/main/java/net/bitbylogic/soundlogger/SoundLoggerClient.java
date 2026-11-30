package net.bitbylogic.soundlogger;

import com.mojang.blaze3d.platform.InputConstants;
import net.bitbylogic.soundlogger.capture.CaptureStore;
import net.bitbylogic.soundlogger.capture.SoundRecorder;
import net.bitbylogic.soundlogger.export.CommandBlockPlacer;
import net.bitbylogic.soundlogger.gui.CaptureHistoryScreen;
import net.bitbylogic.soundlogger.playback.CapturePlayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.bitbylogic.soundlogger.util.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SoundLoggerClient implements ClientModInitializer {

    public static final String MOD_ID = "soundlogger";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping recordKey;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        CaptureStore.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        recordKey = Keys.register(new KeyMapping("key.soundlogger.record", InputConstants.KEY_R, category));
        menuKey = Keys.register(new KeyMapping("key.soundlogger.menu", InputConstants.KEY_Y, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SoundRecorder.stop();
            CapturePlayer.stop();
            CommandBlockPlacer.cancel();
        });
    }

    private void onTick(Minecraft client) {
        while (recordKey.consumeClick()) {
            SoundRecorder.toggle();
        }

        while (menuKey.consumeClick()) {
            if (client.player != null) {
                client.setScreenAndShow(new CaptureHistoryScreen());
            }
        }

        SoundRecorder.tick();
        CapturePlayer.tick();
        CommandBlockPlacer.tick();
    }

}
