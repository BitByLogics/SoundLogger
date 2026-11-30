package net.bitbylogic.soundlogger.util;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public final class Keys {

    private Keys() {
    }

    public static KeyMapping register(KeyMapping mapping) {
        return KeyMappingHelper.registerKeyMapping(mapping);
    }

}
