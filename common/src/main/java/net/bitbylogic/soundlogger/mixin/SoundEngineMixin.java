package net.bitbylogic.soundlogger.mixin;

import net.bitbylogic.soundlogger.capture.SoundRecorder;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

    @Inject(method = "play", at = @At("HEAD"))
    private void soundlogger$capture(SoundInstance instance, CallbackInfoReturnable<?> cir) {
        SoundRecorder.onSound(instance);
    }

}
