/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Drops distant/tiny shadows and avoids the expensive multi-block shadow ray. */
@Mixin(targets = "net.minecraft.client.renderer.entity.EntityRenderDispatcher")
public abstract class MixinEntityRenderDispatcher {

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true, require = 0)
    private void murgiBoost$fastEntityShadow(
        final PoseStack poseStack,
        final MultiBufferSource bufferSource,
        final Entity entity,
        final float shadowRadius,
        final float shadowStrength,
        final Level level,
        final float tickDelta,
        final CallbackInfo ci
    ) {
        final var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (!MurgiBoostRenderHooks.shouldRenderEntityShadow(entity, camera.x, camera.y, camera.z)
            || !MurgiBoostRenderHooks.hasFastGroundSupport(entity)) {
            ci.cancel();
        }
    }

}
