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

import java.util.HashMap;
import java.util.Map;

/**
 * Small render-thread atlas preparation cache.
 *
 * <p>The cache stores only dimensions and mip decisions, never resource-pack
 * objects.  It is therefore safe to invalidate on a pack switch and cannot
 * retain a closed texture or resource-pack class loader.</p>
 */
public final class MurgiBoostAtlasCache {

    private static final Map<String, AtlasInfo> PREPARATIONS = new HashMap<>();
    private static long resourceGeneration;

    private MurgiBoostAtlasCache() {
    }

    public static AtlasInfo getOrCompute(final String key, final int width, final int height, final int requestedMipLevels) {
        final AtlasInfo cached = PREPARATIONS.get(key);
        if (cached != null && cached.width() == width && cached.height() == height && cached.requestedMipLevels() == requestedMipLevels) {
            return cached;
        }
        final AtlasInfo value = new AtlasInfo(width, height, requestedMipLevels, computeMipLevels(width, height, requestedMipLevels), resourceGeneration);
        PREPARATIONS.put(key, value);
        return value;
    }

    /** Low-resolution packs do not benefit from a full mip recalculation. */
    public static int computeMipLevels(final int width, final int height, final int requestedMipLevels) {
        if (width <= 512 && height <= 512) {
            return 0;
        }
        return Math.max(0, requestedMipLevels);
    }

    public static void invalidate() {
        PREPARATIONS.clear();
        resourceGeneration++;
    }

    public static int size() {
        return PREPARATIONS.size();
    }

    public record AtlasInfo(int width, int height, int requestedMipLevels, int mipLevels, long resourceGeneration) {
    }

}
