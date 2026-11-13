package scqffold.qfoldmod.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import scqffold.qfoldmod.features.foraging.mechanics.HideTreeBlocks;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void qfold$hideTreeStands(
            E entity, Frustum culler, double camX, double camY, double camZ,
            CallbackInfoReturnable<Boolean> cir) {
        if (HideTreeBlocks.shouldHide(entity)) cir.setReturnValue(false);
    }
}
