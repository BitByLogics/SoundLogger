package net.bitbylogic.soundlogger.util;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;

public final class Keys {

    private Keys() {
    }

    public static KeyMapping register(KeyMapping mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }

}
