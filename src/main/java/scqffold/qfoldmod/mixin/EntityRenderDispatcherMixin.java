package scqffold.qfoldmod.mixin;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import scqffold.qfoldmod.core.mixinhelpers.EntityRenderHooks;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void qfold$hideEntities(
            E entity, Frustum culler, double camX, double camY, double camZ, float partialTicks,
            CallbackInfoReturnable<Boolean> cir) {
        if (EntityRenderHooks.shouldHide(entity)) cir.setReturnValue(false);
    }
}
