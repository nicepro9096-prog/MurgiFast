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

/**
 * The on-disk MurgiBoost configuration.
 *
 * <p>The deliberately conservative-looking names are kept stable so a config
 * editor can toggle every aggressive optimization without having to understand
 * the mixin layout.  All performance switches are enabled for the low-end
 * profile by default.</p>
 */
public class MurgiBoostConfig {

    // Regular config values
    private String REGULAR_INFO = "----- Regular config values below -----";
    public boolean enhanced_batching = true;
    public boolean font_atlas_resizing = true;
    public int font_atlas_size = 1024;
    public boolean map_atlas_generation = true;
    public int map_atlas_size = 2048;
    public boolean skip_text_translucency_sorting = true;
    public boolean fast_text_lookup = true;
    public boolean avoid_redundant_framebuffer_switching = true;
    public boolean fix_slow_buffer_upload_on_apple_gpu = true;
    public boolean batch_animated_item_updates = true;
    public boolean fast_gui_layer_lookup = true;

    // MurgiBoost low-end rendering profile
    private String LOW_END_INFO = "----- MurgiBoost low-end rendering profile (enabled by default) -----";
    public boolean aggressive_particle_culling = true;
    public double particle_culling_distance = 24.0D;
    public int max_active_particles = 1500;
    public boolean smart_entity_distance_culling = true;
    public double entity_culling_distance = 32.0D;
    public double glowing_sign_text_distance = 16.0D;
    public boolean fast_entity_shadow_culling = true;
    public double entity_shadow_distance = 16.0D;
    public boolean weather_vertex_optimization = true;
    public int weather_radius = 5;
    public int underground_sky_height = 50;
    public boolean interior_leaf_face_culling = true;
    public boolean zero_allocation_frame_loop = true;
    public boolean unfocused_fps_saver = true;
    public int unfocused_fps = 15;
    public boolean texture_atlas_caching = true;

    // Experimental config values
    private String EXPERIMENTAL_INFO = "----- Experimental config values below (rendering glitches may occur) -----";
    public boolean experimental_disable_resource_pack_conflict_handling = false;
    public boolean experimental_sign_text_buffering = false;
    public int experimental_sign_atlas_size = 4096;

    // Debug config values
    private String DEBUG_INFO = "----- Debug only config values below (do not touch) -----";
    public boolean debug_only_and_not_recommended_disable_mod_conflict_handling = false;
    public boolean debug_only_and_not_recommended_disable_hardware_conflict_handling = false;
    public boolean debug_only_print_additional_error_information = false;

    public boolean getBoolean(final String key, final boolean defaultValue) {
        return switch (key) {
            case "enhanced_batching" -> this.enhanced_batching;
            case "font_atlas_resizing" -> this.font_atlas_resizing;
            case "map_atlas_generation" -> this.map_atlas_generation;
            case "skip_text_translucency_sorting" -> this.skip_text_translucency_sorting;
            case "fast_text_lookup" -> this.fast_text_lookup;
            case "avoid_redundant_framebuffer_switching" -> this.avoid_redundant_framebuffer_switching;
            case "fix_slow_buffer_upload_on_apple_gpu" -> this.fix_slow_buffer_upload_on_apple_gpu;
            case "batch_animated_item_updates" -> this.batch_animated_item_updates;
            case "fast_gui_layer_lookup" -> this.fast_gui_layer_lookup;
            case "aggressive_particle_culling" -> this.aggressive_particle_culling;
            case "smart_entity_distance_culling" -> this.smart_entity_distance_culling;
            case "fast_entity_shadow_culling" -> this.fast_entity_shadow_culling;
            case "weather_vertex_optimization" -> this.weather_vertex_optimization;
            case "interior_leaf_face_culling" -> this.interior_leaf_face_culling;
            case "zero_allocation_frame_loop" -> this.zero_allocation_frame_loop;
            case "unfocused_fps_saver" -> this.unfocused_fps_saver;
            case "texture_atlas_caching" -> this.texture_atlas_caching;
            case "experimental_disable_resource_pack_conflict_handling" -> this.experimental_disable_resource_pack_conflict_handling;
            case "experimental_sign_text_buffering" -> this.experimental_sign_text_buffering;
            case "debug_only_and_not_recommended_disable_mod_conflict_handling" -> this.debug_only_and_not_recommended_disable_mod_conflict_handling;
            case "debug_only_and_not_recommended_disable_hardware_conflict_handling" -> this.debug_only_and_not_recommended_disable_hardware_conflict_handling;
            case "debug_only_print_additional_error_information" -> this.debug_only_print_additional_error_information;
            default -> defaultValue;
        };
    }

    public int getInt(final String key, final int defaultValue) {
        return switch (key) {
            case "font_atlas_size" -> this.font_atlas_size;
            case "map_atlas_size" -> this.map_atlas_size;
            case "max_active_particles" -> this.max_active_particles;
            case "weather_radius" -> this.weather_radius;
            case "underground_sky_height" -> this.underground_sky_height;
            case "unfocused_fps" -> this.unfocused_fps;
            case "experimental_sign_atlas_size" -> this.experimental_sign_atlas_size;
            default -> defaultValue;
        };
    }

    public double getDouble(final String key, final double defaultValue) {
        return switch (key) {
            case "particle_culling_distance" -> this.particle_culling_distance;
            case "entity_culling_distance" -> this.entity_culling_distance;
            case "glowing_sign_text_distance" -> this.glowing_sign_text_distance;
            case "entity_shadow_distance" -> this.entity_shadow_distance;
            default -> defaultValue;
        };
    }

    public long getLong(final String key, final long defaultValue) {
        return defaultValue;
    }

    public String getString(final String key, final String defaultValue) {
        return defaultValue;
    }

    /** Keep hand-edited values inside safe bounds before a mixin reads them. */
    public void sanitize() {
        this.font_atlas_size = clampPowerOfTwoInput(this.font_atlas_size, 256, 8192);
        this.map_atlas_size = clampPowerOfTwoInput(this.map_atlas_size, 256, 8192);
        this.experimental_sign_atlas_size = clampPowerOfTwoInput(this.experimental_sign_atlas_size, 256, 8192);
        this.particle_culling_distance = clamp(this.particle_culling_distance, 1.0D, 256.0D, 24.0D);
        this.max_active_particles = clamp(this.max_active_particles, 64, 10000, 1500);
        this.entity_culling_distance = clamp(this.entity_culling_distance, 1.0D, 256.0D, 32.0D);
        this.glowing_sign_text_distance = clamp(this.glowing_sign_text_distance, 1.0D, 128.0D, 16.0D);
        this.entity_shadow_distance = clamp(this.entity_shadow_distance, 1.0D, 128.0D, 16.0D);
        this.weather_radius = clamp(this.weather_radius, 1, 10, 5);
        this.underground_sky_height = clamp(this.underground_sky_height, -64, 320, 50);
        this.unfocused_fps = clamp(this.unfocused_fps, 1, 60, 15);
    }

    private static int clampPowerOfTwoInput(final int value, final int min, final int max) {
        return Math.clamp(value == 0 ? min : value, min, max);
    }

    private static int clamp(final int value, final int min, final int max, final int fallback) {
        return value == 0 ? fallback : Math.clamp(value, min, max);
    }

    private static double clamp(final double value, final double min, final double max, final double fallback) {
        return value == 0.0D ? fallback : Math.clamp(value, min, max);
    }

}
