package scqffold.qfoldmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter; // Verified name match
import scqffold.qfoldmod.features.foraging.mechanics.miria.ContestPace;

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

	@ModifyExpressionValue(
			method = "displayScoreboardSidebar",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/scores/Scoreboard;listPlayerScores(Lnet/minecraft/world/scores/Objective;)Ljava/util/Collection;")
	)
	private Collection<PlayerScoreEntry> qfold$filterSidebar(Collection<PlayerScoreEntry> entries,
															  @Local(argsOnly = true, name = "objective") Objective objective) {
		return ContestPace.filterSidebar(entries, objective.getScoreboard());
	}

	@ModifyExpressionValue(
			method = "lambda$displayScoreboardSidebar$1",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/scores/PlayerTeam;formatNameForTeam(Lnet/minecraft/world/scores/Team;Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/MutableComponent;")
	)
	private MutableComponent qfold$replaceSidebarLine(MutableComponent line) {
		return ContestPace.replaceSidebarLine(line);
	}
}