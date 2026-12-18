package com.transparent_players.client.mixin;

import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Clears tracked translucent held-item submits once every feature group of the
 * frame has been prepared, so all groups (solid, translucent, outline) still
 * see the marks while they are being built.
 */
@Mixin(FeatureRenderDispatcher.class)
public class FeatureRenderDispatcherMixin {
	@Inject(method = "prepareFrame", at = @At("RETURN"))
	private void transparent_players$clearTranslucentItemSubmits(SubmitNodeStorage storage, CallbackInfoReturnable<FeatureRenderDispatcher.PreparedFrame> cir) {
		TransparentPlayersClient.clearTranslucentItemSubmits();
	}
}
