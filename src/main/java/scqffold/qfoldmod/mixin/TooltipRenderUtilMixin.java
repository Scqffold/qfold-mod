package scqffold.qfoldmod.mixin;

import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack;

@Mixin(TooltipRenderUtil.class)
public class TooltipRenderUtilMixin {
    @Shadow
    @Final
    private static Identifier BACKGROUND_SPRITE;

    @Shadow
    @Final
    private static Identifier FRAME_SPRITE;

    @Inject(method = "getBackgroundSprite", at = @At("RETURN"), cancellable = true)
    private static void qfm$getBackgroundSprite(Identifier style, CallbackInfoReturnable<Identifier> cir) {
        Identifier computed = cir.getReturnValue();
        if (computed == null || !computed.getNamespace().equals("hypixel_skyblock")) return;
        if (ResourcePack.INSTANCE.shouldBlockTooltip(computed)) {
            cir.setReturnValue(BACKGROUND_SPRITE);
        }
    }

    @Inject(method = "getFrameSprite", at = @At("RETURN"), cancellable = true)
    private static void qfm$getFrameSprite(Identifier style, CallbackInfoReturnable<Identifier> cir) {
        Identifier computed = cir.getReturnValue();
        if (computed == null || !computed.getNamespace().equals("hypixel_skyblock")) return;
        if (ResourcePack.INSTANCE.shouldBlockTooltip(computed)) {
            cir.setReturnValue(FRAME_SPRITE);
        }
    }
}