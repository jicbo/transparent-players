package com.transparent_players.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides worn heads (player/mob heads, carved pumpkins, etc.) while transparency
 * is enabled, revealing the player's own (already transparent) head underneath.
 */
@Mixin(CustomHeadLayer.class)
public class CustomHeadLayerMixin {
	@Inject(method = "submit", at = @At("HEAD"), cancellable = true)
	private void transparent_players$hideWornHead(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
		if (TransparentPlayersClient.shouldApplyArmorWearables()) {
			ci.cancel();
		}
	}
}