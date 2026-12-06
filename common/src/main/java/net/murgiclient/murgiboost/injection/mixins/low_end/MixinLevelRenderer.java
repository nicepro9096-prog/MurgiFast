/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tightens weather work and skips sky/cloud setup under fully enclosed roofs. */
@Mixin(targets = "net.minecraft.client.renderer.LevelRenderer")
public abstract class MixinLevelRenderer {

    @ModifyConstant(method = "renderSnowAndRain", constant = @Constant(intValue = 10), require = 0)
    private int murgiBoost$weatherRadius(final int original) {
        return MurgiBoostRenderHooks.weatherRadius(original);
    }

    @Inject(method = {"renderSky", "renderClouds"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void murgiBoost$skipUndergroundSky(final CallbackInfo ci) {
        if (MurgiBoostRenderHooks.shouldSkipSkyAndClouds()) {
            ci.cancel();
        }
    }

}
