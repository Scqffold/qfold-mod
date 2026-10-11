package scqffold.qfoldmod.mixin;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter; // Verified name match

@Mixin(Hud.class)
public class HudMixin {

	@Inject(method = "setTitle", at = @At("HEAD"), cancellable = true)
	private void onSetTitle(Component title, CallbackInfo ci) {
		if (!TerminalTitleFilter.INSTANCE.processTitle(title)) {
			ci.cancel();
		}
	}

	@Inject(method = "setSubtitle", at = @At("HEAD"), cancellable = true)
	private void onSetSubtitle(Component subtitle, CallbackInfo ci) {
		if (!TerminalTitleFilter.INSTANCE.processTitle(subtitle)) {
			ci.cancel();
		}
	}
}