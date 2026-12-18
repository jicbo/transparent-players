package com.transparent_players.client.gui;

import com.transparent_players.client.TransparentPlayersConfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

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
		int fullWidth = 260;
		int colWidth = 125;
		int gap = 10;
		int leftX = this.width / 2 - fullWidth / 2;
		int rightX = leftX + colWidth + gap;

		TransparentPlayersConfig config = TransparentPlayersConfig.get();

		this.addRenderableWidget(
				Button.builder(toggleMessage("options.transparent_players.enabled", config.enabled), button -> {
					config.enabled = !config.enabled;
					button.setMessage(toggleMessage("options.transparent_players.enabled", config.enabled));
				}).bounds(leftX, 36, fullWidth, 20).build()
		);

		addCategoryRow(
				leftX, rightX, 64, colWidth,
				"options.transparent_players.player_models",
				"options.transparent_players.player_models.opacity",
				() -> config.playerModelsEnabled,
				() -> config.playerModelsEnabled = !config.playerModelsEnabled,
				config.playerModelsOpacity,
				val -> config.playerModelsOpacity = val
		);

		addCategoryRow(
				leftX, rightX, 90, colWidth,
				"options.transparent_players.armor_wearables",
				"options.transparent_players.armor_wearables.opacity",
				() -> config.armorWearablesEnabled,
				() -> config.armorWearablesEnabled = !config.armorWearablesEnabled,
				config.armorWearablesOpacity,
				val -> config.armorWearablesOpacity = val
		);

		addCategoryRow(
				leftX, rightX, 116, colWidth,
				"options.transparent_players.held_items",
				"options.transparent_players.held_items.opacity",
				() -> config.heldItemsEnabled,
				() -> config.heldItemsEnabled = !config.heldItemsEnabled,
				config.heldItemsOpacity,
				val -> config.heldItemsOpacity = val
		);

		this.addRenderableWidget(
				Button.builder(toggleMessage("options.transparent_players.force_oit", config.forceImprovedTransparency), button -> {
					config.forceImprovedTransparency = !config.forceImprovedTransparency;
					button.setMessage(toggleMessage("options.transparent_players.force_oit", config.forceImprovedTransparency));
					if (this.minecraft != null) {
						this.minecraft.options.improvedTransparency().set(config.forceImprovedTransparency);
					}
				})
						.tooltip(Tooltip.create(Component.translatable("options.transparent_players.force_oit.tooltip")))
						.bounds(leftX, 144, fullWidth, 20)
						.build()
		);

		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose()).bounds(leftX, 172, fullWidth, 20).build());
	}

	private void addCategoryRow(
			int leftX,
			int rightX,
			int y,
			int colWidth,
			String toggleKey,
			String sliderKey,
			BooleanSupplier getter,
			Runnable toggler,
			float initialOpacity,
			Consumer<Float> onOpacityChange
	) {
		this.addRenderableWidget(
				Button.builder(toggleMessage(toggleKey, getter.getAsBoolean()), button -> {
					toggler.run();
					button.setMessage(toggleMessage(toggleKey, getter.getAsBoolean()));
				}).bounds(leftX, y, colWidth, 20).build()
		);

		this.addRenderableWidget(
				new OpacitySlider(rightX, y, colWidth, 20, Component.translatable(sliderKey), initialOpacity, onOpacityChange)
		);
	}

	private static Component toggleMessage(String key, boolean value) {
		return Component.translatable(key, value
				? Component.translatable("options.transparent_players.on")
				: Component.translatable("options.transparent_players.off"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(guiGraphics, mouseX, mouseY, delta);
		guiGraphics.text(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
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
		private final Consumer<Float> onValueChange;

		OpacitySlider(int x, int y, int width, int height, Component prefix, double value, Consumer<Float> onValueChange) {
			super(x, y, width, height, Component.empty(), value);
			this.prefix = prefix;
			this.onValueChange = onValueChange;
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(this.prefix.copy().append(": ").append((int) (this.value * 100) + "%"));
		}

		@Override
		protected void applyValue() {
			this.onValueChange.accept((float) this.value);
		}
	}
}
