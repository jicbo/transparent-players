package com.transparent_players.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records {@link ItemQuads} submitted while rendering a player's held items so
 * {@link ItemFeatureRendererMixin} can render them translucently.
 */
@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
	@Inject(method = "submitItem", at = @At("HEAD"))
	private void transparent_players$trackHeldItemQuads(
			PoseStack poseStack,
			ItemDisplayContext displayContext,
			int lightCoords,
			int overlayCoords,
			int outlineColor,
			int[] tintLayers,
			ItemQuads quads,
			ItemStackRenderState.FoilType foilType,
			CallbackInfo ci
	) {
		if (TransparentPlayersClient.isRenderingHeldItem()) {
			TransparentPlayersClient.markTranslucentItemQuads(quads.all());
			TransparentPlayersClient.markTranslucentItemQuads(quads.solid());
			TransparentPlayersClient.markTranslucentItemQuads(quads.translucent());
		}
	}
}
