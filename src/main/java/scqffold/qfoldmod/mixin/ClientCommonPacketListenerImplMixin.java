package scqffold.qfoldmod.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack;

@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerImplMixin {
    @Inject(
            method = "handleResourcePackPush",
            at = @At("HEAD"),
            cancellable = true
    )
    private void qfm$onPackPush(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
        if (!ResourcePack.INSTANCE.shouldHandle(packet)) return;

        ClientCommonPacketListenerImpl impl = (ClientCommonPacketListenerImpl) (Object) this;
        ResourcePack.INSTANCE.handlePush(packet, impl);
        ci.cancel();
    }
}
