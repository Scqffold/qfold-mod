package scqffold.qfoldmod.mixin;

import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack;

@Mixin(TooltipRenderUtil.class)
public class TooltipRenderUtilMixin {
    @Inject(method = "getBackgroundSprite", at = @At("RETURN"), cancellable = true)
    private static void qfm$getBackgroundSprite(Identifier style, CallbackInfoReturnable<Identifier> cir) {
        Identifier replacement = ResourcePack.INSTANCE.tooltipSprite(cir.getReturnValue(), "background");
        if (replacement != null) cir.setReturnValue(replacement);
    }

    @Inject(method = "getFrameSprite", at = @At("RETURN"), cancellable = true)
    private static void qfm$getFrameSprite(Identifier style, CallbackInfoReturnable<Identifier> cir) {
        Identifier replacement = ResourcePack.INSTANCE.tooltipSprite(cir.getReturnValue(), "frame");
        if (replacement != null) cir.setReturnValue(replacement);
    }
}