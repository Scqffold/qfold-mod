package scqffold.qfoldmod.mixin;

import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.core.events.PacketReceiveEvent;

@Mixin(Connection.class)
public class ConnectionMixin {
    @Inject(
            method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;genericsFtw(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;)V")
    )
    private void channelRead0(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
        try {
            PacketReceiveEvent.INSTANCE.fire(packet);
        } catch (Throwable t) {
            org.slf4j.LoggerFactory.getLogger("qfold-packets").error("Error handling packet {}", packet.getClass().getSimpleName(), t);
        }
    }
}