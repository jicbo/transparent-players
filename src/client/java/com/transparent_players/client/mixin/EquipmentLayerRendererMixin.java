package com.transparent_players.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.transparent_players.client.TransparentPlayersClient;

import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes worn armor (and its trim) render translucently for players while the
 * feature is enabled. The render type and color are decided here, at submit
 * time, so the shared render-context flag set by {@code LivingEntityRendererMixin}
 * is sufficient to know we are drawing a player.
 */
@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
	private static final String RENDER_LAYERS = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

	@Redirect(
			method = RENDER_LAYERS,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
	)
	private RenderType transparent_players$translucentArmor(Identifier texture) {
		if (TransparentPlayersClient.shouldApplyArmorWearables()) {
			return RenderTypes.entityTranslucentCull(texture);
		}
		return RenderTypes.armorCutoutNoCull(texture);
	}

	@Redirect(
			method = RENDER_LAYERS,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCullGlint(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
	)
	private RenderType transparent_players$translucentArmorGlint(Identifier texture) {
		if (TransparentPlayersClient.shouldApplyArmorWearables()) {
			return RenderTypes.entityTranslucentCull(texture);
		}
		return RenderTypes.armorCutoutNoCullGlint(texture);
	}

	@ModifyExpressionValue(
			method = RENDER_LAYERS,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;getColorForLayer(Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;I)I")
	)
	private int transparent_players$fadeArmorColor(int original) {
		if (TransparentPlayersClient.shouldApplyArmorWearables()) {
			return ARGB.multiplyAlpha(original, TransparentPlayersClient.armorWearablesOpacity());
		}
		return original;
	}
}