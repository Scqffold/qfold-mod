package scqffold.qfoldmod.mixin; // your mixin package

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import scqffold.qfoldmod.core.mixinhelpers.ItemModelResolverHooks;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @WrapOperation(
            method = { "appendItemLayers", "shouldPlaySwapAnimation", "swapAnimationScale" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
    )
    private Object qfm$onGetModelId(ItemStack instance, DataComponentType<?> type, Operation<Object> original) {
        Object result = original.call(instance, type);
        if (!(result instanceof Identifier modelId)) return result;
        Identifier replacement = ItemModelResolverHooks.resolveItemModel(instance, modelId);
        return replacement != null ? replacement : modelId;
    }
}