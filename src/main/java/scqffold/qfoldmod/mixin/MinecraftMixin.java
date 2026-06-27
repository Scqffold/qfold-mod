package scqffold.qfoldmod.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow public LocalPlayer player;

    @Inject(
            method = "handleKeybinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;releaseUsingItem(Lnet/minecraft/world/entity/player/Player;)V"
            )
    )
    private void onReleaseBowString(CallbackInfo ci) {
        if (player != null && player.getUseItem().getItem() instanceof BowItem) {
            LastBreathTracker.INSTANCE.onBowRelease();
        }
    }
}