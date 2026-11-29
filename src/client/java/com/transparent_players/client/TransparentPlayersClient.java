package com.transparent_players.client;

import com.transparent_players.TransparentPlayers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;

import com.mojang.blaze3d.platform.InputConstants;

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

	/** Whether transparency should be applied right now. */
	public static boolean shouldApply() {
		return isRenderingPlayer() && TransparentPlayersConfig.get().enabled;
	}

	/** Current configured opacity, clamped to [0, 1]. */
	public static float opacity() {
		return TransparentPlayersConfig.get().opacity;
	}
}