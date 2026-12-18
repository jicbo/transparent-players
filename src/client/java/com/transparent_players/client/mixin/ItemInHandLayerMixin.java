package com.transparent_players.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides or marks as translucent items held in a player's hands.
 */
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ArmedEntityRenderState;FF)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void transparent_players$beginHeldItems(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, ArmedEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
		if (TransparentPlayersClient.shouldApplyHeldItems()) {
			float opacity = TransparentPlayersClient.heldItemsOpacity();
			if (opacity <= 0.001f) {
				ci.cancel();
				return;
			}
			if (opacity < 0.999f) {
				TransparentPlayersClient.beginHeldItemRender();
			}
		}
	}

	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ArmedEntityRenderState;FF)V",
			at = @At("RETURN")
	)
	private void transparent_players$endHeldItems(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, ArmedEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
		TransparentPlayersClient.endHeldItemRender();
	}
}
