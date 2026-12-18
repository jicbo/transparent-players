package com.transparent_players.client;

import com.transparent_players.TransparentPlayers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Client entrypoint. Registers the toggle keybind (default {@code H}) and keeps
 * track of whether a player avatar is currently being rendered so the render
 * mixins know when to apply transparency.
 */
public class TransparentPlayersClient implements ClientModInitializer {
	private static final String KEY_TOGGLE = "key.transparent-players.toggle";

	private static KeyMapping toggleKey;
	/** Depth counter of nested player-avatar renders (see LivingEntityRendererMixin). */
	private static int renderPlayerDepth = 0;
	/** Depth counter of nested held-item renders (see ItemInHandLayerMixin). */
	private static int renderHeldItemDepth = 0;
	/** ItemQuads submitted while rendering a player's held items, cleared after ItemFeatureRenderer.buildGroup. */
	private static final Set<Object> translucentItemQuads = Collections.newSetFromMap(new IdentityHashMap<>());

	@Override
	public void onInitializeClient() {
		TransparentPlayersConfig.get();

		KeyMapping.Category category = KeyMapping.Category.register(TransparentPlayers.id("main"));
		toggleKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(KEY_TOGGLE, InputConstants.Type.KEYBOARD, InputConstants.KEY_H, category)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.consumeClick()) {
				TransparentPlayersConfig.get().toggle();
			}
		});
	}

	/** Called by the mixin when a player avatar begins rendering. */
	public static void beginPlayerRender() {
		renderPlayerDepth++;
	}

	/** Called by the mixin when a player avatar finishes rendering. */
	public static void endPlayerRender() {
		if (renderPlayerDepth > 0) {
			renderPlayerDepth--;
		}
	}

	/** Whether a player avatar is currently being rendered on this thread. */
	public static boolean isRenderingPlayer() {
		return renderPlayerDepth > 0;
	}

	/** Whether player model transparency should be applied right now. */
	public static boolean shouldApplyPlayerModels() {
		TransparentPlayersConfig config = TransparentPlayersConfig.get();
		return isRenderingPlayer() && config.enabled && config.playerModelsEnabled;
	}

	/** Current configured player model opacity, clamped to [0, 1]. */
	public static float playerModelsOpacity() {
		return TransparentPlayersConfig.get().playerModelsOpacity;
	}

	/** Whether armor and wearable transparency should be applied right now. */
	public static boolean shouldApplyArmorWearables() {
		TransparentPlayersConfig config = TransparentPlayersConfig.get();
		return isRenderingPlayer() && config.enabled && config.armorWearablesEnabled;
	}

	/** Current configured armor and wearable opacity, clamped to [0, 1]. */
	public static float armorWearablesOpacity() {
		return TransparentPlayersConfig.get().armorWearablesOpacity;
	}

	/** Whether held item hiding/transparency should be applied right now. */
	public static boolean shouldApplyHeldItems() {
		TransparentPlayersConfig config = TransparentPlayersConfig.get();
		return isRenderingPlayer() && config.enabled && config.heldItemsEnabled;
	}

	/** Current configured held item opacity, clamped to [0, 1]. */
	public static float heldItemsOpacity() {
		return TransparentPlayersConfig.get().heldItemsOpacity;
	}

	/** Called by ItemInHandLayerMixin when a player's held item begins rendering. */
	public static void beginHeldItemRender() {
		renderHeldItemDepth++;
	}

	/** Called by ItemInHandLayerMixin when a player's held item finishes rendering. */
	public static void endHeldItemRender() {
		if (renderHeldItemDepth > 0) {
			renderHeldItemDepth--;
		}
	}

	/** Whether a player's held item is currently being submitted. */
	public static boolean isRenderingHeldItem() {
		return renderHeldItemDepth > 0 && shouldApplyHeldItems();
	}

	/** Marks an ItemQuads instance as belonging to a translucent held item. */
	public static void markTranslucentItemQuads(Object quads) {
		if (quads != null) {
			translucentItemQuads.add(quads);
		}
	}

	/** Returns whether the given ItemQuads instance should render translucently. */
	public static boolean isTranslucentItemQuads(Object quads) {
		return quads != null && translucentItemQuads.contains(quads);
	}

	/** Clears tracked translucent ItemQuads after the item feature batch is built. */
	public static void clearTranslucentItemQuads() {
		translucentItemQuads.clear();
	}
}