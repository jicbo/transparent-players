package com.transparent_players.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides player capes entirely while transparency is enabled. Elytra wings are
 * left alone (they become translucent through the shared equipment render path).
 */
@Mixin(CapeLayer.class)
public class CapeLayerMixin {
	@Inject(method = "submit", at = @At("HEAD"), cancellable = true)
	private void transparent_players$hideCape(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
		if (TransparentPlayersClient.shouldApplyArmorWearables()) {
			ci.cancel();
		}
	}
}