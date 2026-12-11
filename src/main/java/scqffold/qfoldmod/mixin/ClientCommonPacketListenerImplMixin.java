package scqffold.qfoldmod.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.core.mixinhelpers.ClientCommonPacketListenerHooks;

@Mixin(ClientCommonPacketListenerImpl.class)
public class ClientCommonPacketListenerImplMixin {
    @Inject(
            method = "handleResourcePackPush",
            at = @At("HEAD"),
            cancellable = true
    )
    private void qfm$onPackPush(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
        ClientCommonPacketListenerImpl impl = (ClientCommonPacketListenerImpl) (Object) this;
        if (ClientCommonPacketListenerHooks.handleResourcePackPush(packet, impl)) ci.cancel();
    }
}
