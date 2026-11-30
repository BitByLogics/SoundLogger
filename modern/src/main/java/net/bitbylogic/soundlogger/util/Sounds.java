package net.bitbylogic.soundlogger.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;

public final class Sounds {

    private Sounds() {
    }

    public static boolean resolve(SoundInstance instance) {
        return instance.getOrResolve(Minecraft.getInstance().getSoundManager()) != null;
    }

}
