package scqffold.qfoldmod.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.blockentity.state.SkullBlockRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain;

@Mixin(SkullBlockRenderer.class)
public class SkullBlockRendererMixin {
    @Shadow @Final private Function<SkullBlock.Type, SkullModelBase> modelByType;

    @Inject(
            method = "submit(Lnet/minecraft/client/renderer/blockentity/state/SkullBlockRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void qfold$monochromeHead(
            SkullBlockRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
            CallbackInfo ci) {
        int color = MonochromeTerrain.blockEntityColor(state.blockPos);
        if (color == 0) return;

        SkullModelBase model = modelByType.apply(state.skullType);
        SkullModelBase.State modelState = new SkullModelBase.State();
        modelState.animationPos = state.animationProgress;
        poseStack.pushPose();
        poseStack.mulPose(state.transformation);
        collector.submitModel(model, modelState, poseStack, MonochromeTerrain.flatEntityRenderType(),
                state.lightCoords, OverlayTexture.NO_OVERLAY, color, null, 0, state.breakProgress);
        poseStack.popPose();
        ci.cancel();
    }
}
