package scqffold.qfoldmod.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils;
import scqffold.qfoldmod.features.foraging.mechanics.MuteForagingSounds;
import scqffold.qfoldmod.features.foraging.mechanics.TreeGifts;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void qfold$muteSounds(SoundInstance instance,
                                  CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (SoundUtils.isModSound(instance)) return;
        Identifier id = instance.getIdentifier();
        if (MuteForagingSounds.shouldMute(id) || TreeGifts.shouldMute(id)) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }
}
