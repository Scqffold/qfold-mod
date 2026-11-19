package scqffold.qfoldmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain;

@Mixin(ChestRenderer.class)
public class ChestRendererMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @WrapOperation(
            method = "submit(Lnet/minecraft/client/renderer/blockentity/state/ChestRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
    )
    private void qfold$monochromeChest(
            SubmitNodeCollector collector, Model model, Object modelState, PoseStack poseStack,
            int lightCoords, int overlayCoords, int tintedColor, SpriteId sprite, SpriteGetter sprites,
            int outlineColor, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original,
            @Local(argsOnly = true, name = "state") ChestRenderState state) {
        int color = MonochromeTerrain.blockEntityColor(state.blockPos);
        if (color == 0) {
            original.call(collector, model, modelState, poseStack, lightCoords, overlayCoords, tintedColor, sprite, sprites, outlineColor, crumbling);
            return;
        }
        collector.submitModel(model, modelState, poseStack, MonochromeTerrain.flatEntityRenderType(),
                lightCoords, overlayCoords, color, null, outlineColor, crumbling);
    }
}
