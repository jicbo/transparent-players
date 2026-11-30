package com.transparent_players.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

/**
 * Enables vanilla "Improved Transparency" (order-independent transparency) at
 * startup. Without OIT, translucent terrain (nether portals, glass, water) is
 * composited over/under transparent players incorrectly. Enabling it before the
 * first frame avoids the runtime-toggle crash.
 */
@Mixin(Options.class)
public class OptionsMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void transparent_players$enableImprovedTransparency(Minecraft minecraft, File file, CallbackInfo ci) {
		Options options = (Options) (Object) this;
		if (!options.improvedTransparency().get()) {
			options.improvedTransparency().set(true);
		}
	}
}