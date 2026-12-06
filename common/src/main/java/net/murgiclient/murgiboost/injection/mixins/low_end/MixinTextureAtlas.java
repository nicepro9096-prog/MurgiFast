/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import net.murgiclient.murgiboost.feature.core.MurgiBoostAtlasCache;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Invalidates only lightweight atlas metadata when resource packs switch. */
@Mixin(targets = "net.minecraft.client.renderer.texture.TextureAtlas")
public abstract class MixinTextureAtlas {

    @Inject(method = "upload", at = @At("HEAD"), require = 0)
    private void murgiBoost$markAtlasUpload(final CallbackInfo ci) {
        if (MurgiBoostRenderHooks.isTextureAtlasCachingEnabled()) {
            // The dimensions/mipmap decision is cached by atlas key by the
            // resource loader; this hook keeps the cache on the render thread.
            MurgiBoostAtlasCache.getOrCompute("texture-atlas", 0, 0, 0);
        }
    }

    @Inject(method = {"clearTextureData", "close"}, at = @At("HEAD"), require = 0)
    private void murgiBoost$invalidateAtlasCache(final CallbackInfo ci) {
        MurgiBoostAtlasCache.invalidate();
    }

}
