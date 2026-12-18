package com.transparent_players.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.transparent_players.TransparentPlayers;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent client-side configuration for the transparency feature.
 * Stored as JSON at {@code config/transparent-players.json}.
 */
public final class TransparentPlayersConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve(TransparentPlayers.MOD_ID + ".json");

	/** Whether transparency is currently enabled. */
	public boolean enabled = false;
	/** Whether player model transparency is enabled. */
	public boolean playerModelsEnabled = true;
	/** Opacity of transparent player models, from 0.0 (invisible) to 1.0 (opaque). */
	public float playerModelsOpacity = 0.5f;
	/** Whether armor and wearable item transparency is enabled. */
	public boolean armorWearablesEnabled = true;
	/** Opacity of transparent armor and wearables, from 0.0 (invisible) to 1.0 (opaque). */
	public float armorWearablesOpacity = 0.5f;
	/** Whether held item hiding/transparency is enabled. */
	public boolean heldItemsEnabled = true;
	/** Opacity of held items, from 0.0 (hidden) to 1.0 (opaque). */
	public float heldItemsOpacity = 0.5f;
	/** Whether to force vanilla Improved Transparency (OIT) so translucent terrain sorts correctly. */
	public boolean forceImprovedTransparency = true;

	private static TransparentPlayersConfig instance;

	private TransparentPlayersConfig() {
	}

	public static TransparentPlayersConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static TransparentPlayersConfig load() {
		TransparentPlayersConfig config;
		if (Files.exists(CONFIG_PATH)) {
			try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
				config = GSON.fromJson(reader, TransparentPlayersConfig.class);
			} catch (IOException e) {
				TransparentPlayers.LOGGER.error("Failed to read config, using defaults", e);
				config = null;
			}
		} else {
			config = null;
		}

		if (config == null) {
			config = new TransparentPlayersConfig();
		}
		config.clampOpacity();
		return config;
	}

	public void save() {
		clampOpacity();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(CONFIG_PATH, GSON.toJson(this));
		} catch (IOException e) {
			TransparentPlayers.LOGGER.error("Failed to save config", e);
		}
	}

	public void clampOpacity() {
		playerModelsOpacity = clamp01(playerModelsOpacity);
		armorWearablesOpacity = clamp01(armorWearablesOpacity);
		heldItemsOpacity = clamp01(heldItemsOpacity);
	}

	private static float clamp01(float value) {
		if (value < 0.0f) {
			return 0.0f;
		}
		if (value > 1.0f) {
			return 1.0f;
		}
		return value;
	}

	public void toggle() {
		enabled = !enabled;
		save();
	}
}