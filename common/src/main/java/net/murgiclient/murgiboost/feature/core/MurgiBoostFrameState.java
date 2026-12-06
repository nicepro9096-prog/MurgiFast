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

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Render-thread scratch storage shared by the hot paths.
 *
 * <p>Vanilla's immediate GUI and entity paths are allowed to allocate small
 * math objects every frame.  Keeping these objects here makes the common
 * MurgiBoost paths allocation-free without sharing mutable state with game
 * logic.  This class is only touched from the client render thread.</p>
 */
public final class MurgiBoostFrameState {

    private static final Matrix4f FRAME_MATRIX = new Matrix4f();
    private static final Vector3f FRAME_VECTOR = new Vector3f();
    private static final StringBuilder STRING_BUILDER = new StringBuilder(512);
    private static final ByteBuffer VERTEX_STAGING_BUFFER = ByteBuffer.allocateDirect(64 * 1024).order(ByteOrder.nativeOrder());

    private static int renderedParticles;
    private static long frame;

    private MurgiBoostFrameState() {
    }

    public static void beginFrame() {
        frame++;
        renderedParticles = 0;
        FRAME_MATRIX.identity();
        FRAME_VECTOR.zero();
        STRING_BUILDER.setLength(0);
        VERTEX_STAGING_BUFFER.clear();
    }

    public static long frame() {
        return frame;
    }

    public static Matrix4f matrix() {
        return FRAME_MATRIX;
    }

    public static Vector3f vector() {
        return FRAME_VECTOR;
    }

    public static StringBuilder stringBuilder() {
        STRING_BUILDER.setLength(0);
        return STRING_BUILDER;
    }

    /** Return the preallocated staging storage used by optional batched uploads. */
    public static ByteBuffer vertexStagingBuffer() {
        return VERTEX_STAGING_BUFFER;
    }

    public static boolean claimParticleSlot(final int maximum) {
        if (renderedParticles >= maximum) {
            return false;
        }
        renderedParticles++;
        return true;
    }

    public static int renderedParticleCount() {
        return renderedParticles;
    }

}
