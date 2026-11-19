package scqffold.qfoldmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import scqffold.qfoldmod.features.foraging.mechanics.render.Render;

@Mixin(SectionCompiler.class)
public class SectionCompilerMixin {
    @WrapOperation(
            method = "compile",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;get(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;")
    )
    private BlockStateModel qfold$renderTweaks(
            BlockStateModelSet instance, BlockState state, Operation<BlockStateModel> original,
            @Local(name = "pos") BlockPos pos) {
        BlockStateModel model = original.call(instance, state);
        return Render.wrapModel(state, pos.getX(), pos.getY(), pos.getZ(), model);
    }
}
