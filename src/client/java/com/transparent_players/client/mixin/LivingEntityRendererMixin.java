package com.transparent_players.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes player avatars (and, through the shared submit collector, their armor)
 * render translucently while the feature is enabled.
 *
 * <p>The render-context flag is set for the duration of {@link LivingEntityRenderer#submit}
 * so that nested layer rendering (armor, elytra, etc.) is also treated as "player".
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	@Shadow
	public abstract Identifier getTextureLocation(LivingEntityRenderState state);

	@Inject(method = "submit", at = @At("HEAD"))
	private void transparent_players$beginPlayerRender(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		if (state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState) {
			TransparentPlayersClient.beginPlayerRender();
		}
	}

	@Inject(method = "submit", at = @At("RETURN"))
	private void transparent_players$endPlayerRender(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		if (state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState) {
			TransparentPlayersClient.endPlayerRender();
		}
	}

	@Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
	private void transparent_players$translucentRenderType(LivingEntityRenderState state, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing, CallbackInfoReturnable<RenderType> cir) {
		if (TransparentPlayersClient.shouldApplyPlayerModels()) {
			cir.setReturnValue(RenderTypes.entityTranslucentCull(this.getTextureLocation(state)));
		}
	}

	@ModifyReturnValue(method = "getModelTint", at = @At("RETURN"))
	private int transparent_players$fadeTint(int original) {
		if (TransparentPlayersClient.shouldApplyPlayerModels()) {
			return ARGB.multiplyAlpha(original, TransparentPlayersClient.playerModelsOpacity());
		}
		return original;
	}
}