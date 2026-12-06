/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies decorative entity distance culling before renderer state extraction. */
@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderer")
public abstract class MixinEntityRenderer {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true, require = 0)
    private void murgiBoost$skipDistantDecorativeEntity(final Entity entity, final Frustum frustum, final double cameraX, final double cameraY, final double cameraZ, final CallbackInfoReturnable<Boolean> cir) {
        if ((frustum != null && !frustum.isVisible(entity.getBoundingBox()))
            || !MurgiBoostRenderHooks.shouldRenderEntity(entity, cameraX, cameraY, cameraZ)) {
            cir.setReturnValue(false);
        }
    }

}
