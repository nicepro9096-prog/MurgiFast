/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 */
package net.murgiclient.murgiboost.feature.core;

import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.murgiclient.murgiboost.MurgiBoost;

/** Fast, allocation-free predicates used by the rendering mixins. */
public final class MurgiBoostRenderHooks {

    private MurgiBoostRenderHooks() {
    }

    public static void beginFrame() {
        if (MurgiBoost.config != null && MurgiBoost.config.zero_allocation_frame_loop) {
            MurgiBoostFrameState.beginFrame();
        }
    }

    public static void beginParticleFrame() {
        if (MurgiBoost.config != null && MurgiBoost.config.aggressive_particle_culling) {
            MurgiBoostFrameState.beginFrame();
        }
    }

    public static boolean shouldRenderParticle(final Particle particle, final Camera camera) {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.aggressive_particle_culling) {
            return true;
        }
        if (!MurgiBoostFrameState.claimParticleSlot(config.max_active_particles)) {
            return false;
        }

        final Vec3 position = particle.getPos();
        final Minecraft minecraft = Minecraft.getInstance();
        final Entity cameraEntity = minecraft.getCameraEntity();
        final double originX = cameraEntity == null ? position.x : cameraEntity.getX();
        final double originY = cameraEntity == null ? position.y : cameraEntity.getY();
        final double originZ = cameraEntity == null ? position.z : cameraEntity.getZ();
        final double dx = position.x - originX;
        final double dy = position.y - originY;
        final double dz = position.z - originZ;
        if (dx * dx + dy * dy + dz * dz > config.particle_culling_distance * config.particle_culling_distance) {
            return false;
        }

        // A cheap cone test removes particles behind the camera without
        // allocating a Frustum or an AABB for every particle.
        if (camera != null) {
            final Vec3 cameraPosition = camera.getPosition();
            final Vec3 look = camera.getLookVector();
            final double cameraDx = position.x - cameraPosition.x;
            final double cameraDy = position.y - cameraPosition.y;
            final double cameraDz = position.z - cameraPosition.z;
            final double distance = Math.sqrt(cameraDx * cameraDx + cameraDy * cameraDy + cameraDz * cameraDz);
            if (distance > 0.001D && (cameraDx * look.x + cameraDy * look.y + cameraDz * look.z) < 0.05D * distance) {
                return false;
            }
        }
        return true;
    }

    /** Only named, expensive decorative entities are distance culled. */
    public static boolean shouldRenderEntity(final Entity entity, final double cameraX, final double cameraY, final double cameraZ) {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.smart_entity_distance_culling || !isExpensiveDecorativeEntity(entity)) {
            return true;
        }
        return distanceSquared(entity.getX(), entity.getY(), entity.getZ(), cameraX, cameraY, cameraZ) <= config.entity_culling_distance * config.entity_culling_distance;
    }

    public static boolean shouldRenderBlockEntity(final BlockEntity blockEntity, final double cameraX, final double cameraY, final double cameraZ) {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.smart_entity_distance_culling || !isExpensiveBlockEntity(blockEntity)) {
            return true;
        }
        final double distance = distanceSquared(blockEntity.getBlockPos().getX() + 0.5D, blockEntity.getBlockPos().getY() + 0.5D, blockEntity.getBlockPos().getZ() + 0.5D, cameraX, cameraY, cameraZ);
        final double limit = isGlowingSign(blockEntity) ? config.glowing_sign_text_distance : config.entity_culling_distance;
        return distance <= limit * limit;
    }

    public static boolean shouldRenderEntityShadow(final Entity entity, final double cameraX, final double cameraY, final double cameraZ) {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.fast_entity_shadow_culling) {
            return true;
        }
        if (isTinyEntity(entity)) {
            return false;
        }
        return distanceSquared(entity.getX(), entity.getY(), entity.getZ(), cameraX, cameraY, cameraZ) <= config.entity_shadow_distance * config.entity_shadow_distance;
    }

    /** One vertical block lookup replaces a multi-block shadow ray on low-end hardware. */
    public static boolean hasFastGroundSupport(final Entity entity) {
        if (entity.level() == null) {
            return false;
        }
        final BlockPos feet = BlockPos.containing(entity.getX(), entity.getBoundingBox().minY - 0.01D, entity.getZ());
        return entity.level().getBlockState(feet.below()).isSolidRender(entity.level(), feet.below());
    }

    public static boolean shouldCullLeafFace(final BlockState state, final BlockState adjacentState, final Direction direction) {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.interior_leaf_face_culling || direction == null || !isFancyGraphics()) {
            return false;
        }
        return state.is(BlockTags.LEAVES) && adjacentState.is(BlockTags.LEAVES);
    }

    public static boolean shouldSkipSkyAndClouds() {
        final MurgiBoostConfig config = MurgiBoost.config;
        if (config == null || !config.weather_vertex_optimization) {
            return false;
        }
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.player.getY() >= config.underground_sky_height) {
            return false;
        }
        return minecraft.level.getBrightness(LightLayer.SKY, minecraft.player.blockPosition()) == 0;
    }

    public static int weatherRadius(final int original) {
        final MurgiBoostConfig config = MurgiBoost.config;
        return config != null && config.weather_vertex_optimization ? Math.min(original, config.weather_radius) : original;
    }

    public static boolean shouldLimitUnfocusedWindow() {
        final MurgiBoostConfig config = MurgiBoost.config;
        return config != null && config.unfocused_fps_saver && !Minecraft.getInstance().getWindow().isActive();
    }

    public static boolean isTextureAtlasCachingEnabled() {
        return MurgiBoost.config != null && MurgiBoost.config.texture_atlas_caching;
    }

    private static boolean isExpensiveDecorativeEntity(final Entity entity) {
        return entity instanceof ItemFrame || entity instanceof Painting || entity instanceof ArmorStand;
    }

    private static boolean isExpensiveBlockEntity(final BlockEntity blockEntity) {
        return blockEntity instanceof SignBlockEntity
            || blockEntity instanceof HangingSignBlockEntity
            || blockEntity instanceof BannerBlockEntity
            || blockEntity instanceof EnchantmentTableBlockEntity
            || blockEntity instanceof ChestBlockEntity;
    }

    private static boolean isGlowingSign(final BlockEntity blockEntity) {
        // Text distance is intentionally conservative: glowing front/back text
        // uses the shorter range while ordinary sign geometry keeps 32 blocks.
        if (blockEntity instanceof SignBlockEntity sign) {
            return sign.getFrontText().hasGlowingText() || sign.getBackText().hasGlowingText();
        }
        return blockEntity instanceof HangingSignBlockEntity;
    }

    private static boolean isTinyEntity(final Entity entity) {
        return entity instanceof ExperienceOrb || entity instanceof ItemEntity || entity.getBbWidth() <= 0.25F;
    }

    private static boolean isFancyGraphics() {
        final Minecraft minecraft = Minecraft.getInstance();
        return minecraft.options.graphicsMode().get() == GraphicsStatus.FANCY;
    }

    private static double distanceSquared(final double x, final double y, final double z, final double cameraX, final double cameraY, final double cameraZ) {
        final double dx = x - cameraX;
        final double dy = y - cameraY;
        final double dz = z - cameraZ;
        return dx * dx + dy * dy + dz * dz;
    }

}
