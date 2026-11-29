package com.transparent_players.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.transparent_players.client.gui.ConfigScreen;

import net.minecraft.client.gui.screens.Screen;

/**
 * Mod Menu integration. This class is only loaded by Mod Menu (via the
 * {@code modmenu} entrypoint), so the mod works fine when Mod Menu is absent.
 */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new ConfigScreen(parent);
	}
}