package com.transparent_players.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.feature.phase.FeatureRenderPhase;
import net.minecraft.client.renderer.feature.phase.SimpleFeatureRenderPhase;
import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemDisplayContext;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Redirects item submits made while rendering a player's held item from the
 * solid phase into the translucent phase, and tracks those submits so
 * {@link ItemFeatureRendererMixin} can render them translucently.
 *
 * <p>Submitting item quads to the solid phase would write depth before the
 * translucent player/armor pass, hiding the player wherever the held item
 * overlaps them on screen.
 */
@Mixin(SubmitNodeCollection.class)
public class SubmitNodeCollectionMixin {
	@Shadow
	@Final
	public FeatureRenderPhase<? super TranslucentSubmit> translucentBlocksAndItems;

	@Shadow
	@Final
	public SimpleFeatureRenderPhase outline;

	@Inject(method = "submitItem", at = @At("HEAD"), cancellable = true)
	private void transparent_players$submitHeldItemTranslucently(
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
		if (!TransparentPlayersClient.isRenderingHeldItem()) {
			return;
		}

		PoseStack.Pose pose = poseStack.last().copy();
		if (!quads.translucent().isEmpty()) {
			ItemFeatureRenderer.Submit submit = new ItemFeatureRenderer.Submit(
					pose, displayContext, lightCoords, overlayCoords, 0, tintLayers, quads.translucent(), foilType
			);
			TransparentPlayersClient.markTranslucentItemSubmit(submit);
			this.translucentBlocksAndItems.submit(submit);
		}

		if (!quads.solid().isEmpty()) {
			ItemFeatureRenderer.Submit submit = new ItemFeatureRenderer.Submit(
					pose, displayContext, lightCoords, overlayCoords, 0, tintLayers, quads.solid(), foilType
			);
			TransparentPlayersClient.markTranslucentItemSubmit(submit);
			this.translucentBlocksAndItems.submit(submit);
		}

		if (outlineColor != 0) {
			this.outline.submit(
					new ItemFeatureRenderer.Submit(
							pose,
							displayContext,
							15728880,
							OverlayTexture.NO_OVERLAY,
							outlineColor,
							ItemStackRenderState.LayerRenderState.EMPTY_TINTS,
							quads.all(),
							ItemStackRenderState.FoilType.NONE
					)
			);
		}

		ci.cancel();
	}
}
