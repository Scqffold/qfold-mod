package scqffold.qfoldmod.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker;

@Mixin(ClientPacketListener.class)
public class ClientPacketMixin {
    @Inject(method = "handleAddEntity", at = @At("HEAD"))
    private void onHandleAddEntity(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        LastBreathTracker.INSTANCE.handleIncomingEntity(packet);
    }
}