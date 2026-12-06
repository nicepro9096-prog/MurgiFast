/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Caps and culls particle submission before a particle emits any vertices. */
@Mixin(targets = "net.minecraft.client.particle.ParticleEngine")
public abstract class MixinParticleEngine {

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void murgiBoost$beginParticleFrame(final CallbackInfo ci) {
        MurgiBoostRenderHooks.beginParticleFrame();
    }

    @Redirect(
        method = "render",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"),
        require = 0
    )
    private void murgiBoost$renderParticle(final Particle particle, final VertexConsumer vertexConsumer, final Camera camera, final float tickDelta) {
        if (MurgiBoostRenderHooks.shouldRenderParticle(particle, camera)) {
            particle.render(vertexConsumer, camera, tickDelta);
        }
    }

}
