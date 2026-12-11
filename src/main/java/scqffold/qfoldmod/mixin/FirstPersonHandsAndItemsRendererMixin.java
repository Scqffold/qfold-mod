package scqffold.qfoldmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scqffold.qfoldmod.core.mixinhelpers.ArmPoseHooks;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {
    @Inject(
            method = "submitArmWithItem",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;currentSwing:Lnet/minecraft/world/entity/LivingEntity$SwingDescription;", opcode = Opcodes.GETFIELD)
    )
    private void qfold$swordBlockPose(
            PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot,
            InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci,
            @Local(name = "arm") HumanoidArm arm) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !ArmPoseHooks.shouldBlock(player, itemStack, hand)) return;
        int invert = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(invert * -0.14142136F, 0.08F, 0.14142136F);
        poseStack.rotateDegrees(Axis.XP, -102.25F);
        poseStack.rotateDegrees(Axis.YP, invert * 13.365F);
        poseStack.rotateDegrees(Axis.ZP, invert * 78.05F);
    }
}
