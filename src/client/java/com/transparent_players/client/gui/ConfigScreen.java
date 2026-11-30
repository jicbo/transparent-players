package com.transparent_players.client.gui;

import com.transparent_players.client.TransparentPlayersConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Standalone configuration screen. Opened from Mod Menu when it is installed;
 * the mod itself remains fully usable without Mod Menu (via the {@code H} toggle
 * and the JSON config file).
 */
public class ConfigScreen extends Screen {
	private final Screen parent;

	public ConfigScreen(Screen parent) {
		super(Component.translatable("options.transparent_players.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int width = 150;
		int x = this.width / 2 - width / 2;

		this.addRenderableWidget(
				Button.builder(enabledMessage(), button -> {
					TransparentPlayersConfig config = TransparentPlayersConfig.get();
					config.enabled = !config.enabled;
					button.setMessage(enabledMessage());
				}).bounds(x, 45, width, 20).build()
		);

		this.addRenderableWidget(
				new OpacitySlider(x, 75, width, 20, Component.translatable("options.transparent_players.opacity"), TransparentPlayersConfig.get().opacity)
		);

		this.addRenderableWidget(
				Button.builder(oitMessage(), button -> {
					TransparentPlayersConfig config = TransparentPlayersConfig.get();
					config.forceImprovedTransparency = !config.forceImprovedTransparency;
					button.setMessage(oitMessage());
					if (this.minecraft != null) {
						this.minecraft.options.improvedTransparency().set(config.forceImprovedTransparency);
					}
				})
						.tooltip(Tooltip.create(Component.translatable("options.transparent_players.force_oit.tooltip")))
						.bounds(x, 105, width, 20)
						.build()
		);

		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose()).bounds(x, 135, width, 20).build());
	}

	private static Component enabledMessage() {
		return Component.translatable("options.transparent_players.enabled", enabledText());
	}

	private static Component enabledText() {
		return TransparentPlayersConfig.get().enabled
				? Component.translatable("options.transparent_players.on")
				: Component.translatable("options.transparent_players.off");
	}

	private static Component oitMessage() {
		return Component.translatable("options.transparent_players.force_oit", oitText());
	}

	private static Component oitText() {
		return TransparentPlayersConfig.get().forceImprovedTransparency
				? Component.translatable("options.transparent_players.on")
				: Component.translatable("options.transparent_players.off");
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.text(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
	}

	@Override
	public void onClose() {
		TransparentPlayersConfig.get().save();
		if (this.minecraft != null) {
			if (this.parent != null) {
				this.minecraft.setScreenAndShow(this.parent);
			} else {
				super.onClose();
			}
		}
	}

	private static class OpacitySlider extends AbstractSliderButton {
		private final Component prefix;

		OpacitySlider(int x, int y, int width, int height, Component prefix, double value) {
			super(x, y, width, height, Component.empty(), value);
			this.prefix = prefix;
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(this.prefix.copy().append(": ").append((int) (this.value * 100) + "%"));
		}

		@Override
		protected void applyValue() {
			TransparentPlayersConfig.get().opacity = (float) this.value;
		}
	}
}