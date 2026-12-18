package com.transparent_players.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Applies translucency to held-item quads marked by {@link SubmitNodeCollectionMixin}.
 */
@Mixin(ItemFeatureRenderer.class)
public class ItemFeatureRendererMixin {
	@Unique
	private boolean transparent_players$currentTranslucent = false;

	@Inject(method = "prepareMainSubmit", at = @At("HEAD"))
	private void transparent_players$checkTranslucent(ItemFeatureRenderer.Submit submit, CallbackInfo ci) {
		this.transparent_players$currentTranslucent = TransparentPlayersClient.isTranslucentItemQuads(submit.quads());
	}

	@ModifyArg(
			method = "prepareMainSubmit",
			at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/QuadInstance;setColor(I)V"),
			index = 0
	)
	private int transparent_players$fadeItemColor(int color) {
		if (this.transparent_players$currentTranslucent) {
			return ARGB.multiplyAlpha(color, TransparentPlayersClient.heldItemsOpacity());
		}
		return color;
	}

	@ModifyExpressionValue(
			method = "prepareMainSubmit",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
	)
	private RenderType transparent_players$translucentItemRenderType(RenderType original, ItemFeatureRenderer.Submit submit) {
		if (this.transparent_players$currentTranslucent) {
			List<BakedQuad> quads = submit.quads();
			if (!quads.isEmpty()) {
				return RenderTypes.entityTranslucentCull(quads.getFirst().materialInfo().sprite().atlasLocation());
			}
		}
		return original;
	}

	@Inject(method = "buildGroup", at = @At("RETURN"))
	private void transparent_players$clearTrackedQuads(FeatureFrameContext context, List<ItemFeatureRenderer.Submit> submits, CallbackInfo ci) {
		TransparentPlayersClient.clearTranslucentItemQuads();
	}
}
