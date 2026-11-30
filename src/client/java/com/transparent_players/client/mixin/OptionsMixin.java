package com.transparent_players.client.mixin;

import com.transparent_players.client.TransparentPlayersConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

/**
 * Applies the config's "Force Improved Transparency (OIT)" value to the vanilla
 * option at startup. Without OIT, translucent terrain (nether portals, glass,
 * water) is composited incorrectly around transparent players.
 */
@Mixin(Options.class)
public class OptionsMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void transparent_players$applyImprovedTransparency(Minecraft minecraft, File file, CallbackInfo ci) {
		Options options = (Options) (Object) this;
		options.improvedTransparency().set(TransparentPlayersConfig.get().forceImprovedTransparency);
	}
}