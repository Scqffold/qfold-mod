package scqffold.qfoldmod.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter; // Verified name match

@Mixin(Gui.class)
public class GuiMixin {

	@Inject(method = "setTitle", at = @At("HEAD"), cancellable = true)
	private void onSetTitle(Component title, CallbackInfo ci) {
		if (!TerminalTitleFilter.INSTANCE.processTitle(title, "TITLE")) {
			ci.cancel();
		}
	}

	@Inject(method = "setSubtitle", at = @At("HEAD"), cancellable = true)
	private void onSetSubtitle(Component subtitle, CallbackInfo ci) {
		if (!TerminalTitleFilter.INSTANCE.processTitle(subtitle, "SUBTITLE")) {
			ci.cancel();
		}
	}
}