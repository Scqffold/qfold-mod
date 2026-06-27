package scqffold.qfoldmod.mixin;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker;

@Mixin(ClientPacketListener.class)
public class ClientPacketMixin {

    /**
     * Keeps our clock synchronized directly to the server's master world age timeline.
     */
    @Inject(method = "handleSetTime", at = @At("HEAD"))
    private void onHandleSetTime(ClientboundSetTimePacket packet, CallbackInfo ci) {
        LastBreathTracker.INSTANCE.updateServerTime(packet.gameTime());
    }

    /**
     * Catches the exact millisecond an arrow entity packet crosses the net channel.
     */
    @Inject(method = "handleAddEntity", at = @At("HEAD"))
    private void onHandleAddEntity(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        LastBreathTracker.INSTANCE.handleIncomingEntity(packet);
    }
}