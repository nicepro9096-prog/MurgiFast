/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Compatibility hook for the dispatcher path used by vanilla and older
 * renderer implementations.  New state-based renderers still get the same
 * predicate from their extraction mixins when that overload is present.
 */
@Mixin(targets = "net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher")
public abstract class MixinBlockEntityRenderDispatcher {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void murgiBoost$skipDistantBlockEntity(final BlockEntity blockEntity, final float tickDelta, final PoseStack poseStack, final MultiBufferSource bufferSource, final CallbackInfo ci) {
        if (blockEntity != null) {
            final var camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            if (!MurgiBoostRenderHooks.shouldRenderBlockEntity(blockEntity, camera.x, camera.y, camera.z)) {
                ci.cancel();
            }
        }
    }

}
