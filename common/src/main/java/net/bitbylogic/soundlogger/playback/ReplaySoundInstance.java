package net.bitbylogic.soundlogger.playback;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;

public final class ReplaySoundInstance extends SimpleSoundInstance {

    public ReplaySoundInstance(Identifier id, SoundSource source, float volume, float pitch, double x, double y, double z, boolean flat) {
        super(id, source, volume, pitch, SoundInstance.createUnseededRandom(), false, 0, attenuation(flat), x, y, z, flat);
    }

    private static SoundInstance.Attenuation attenuation(boolean flat) {
        if (flat) {
            return SoundInstance.Attenuation.NONE;
        }

        return SoundInstance.Attenuation.LINEAR;
    }

}
