/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.murgiclient.murgiboost.injection.mixins.map_atlas_generation;

import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.resources.Identifier;
import net.murgiclient.murgiboost.injection.interfaces.IMapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapRenderState.class)
public abstract class MixinMapRenderState implements IMapRenderState {

    @Unique
    private Identifier murgiBoost$atlasTextureId;

    @Unique
    private int murgiBoost$atlasX;

    @Unique
    private int murgiBoost$atlasY;

    @Override
    public Identifier murgiBoost$getAtlasTextureId() {
        return this.murgiBoost$atlasTextureId;
    }

    @Override
    public void murgiBoost$setAtlasTextureId(final Identifier identifier) {
        this.murgiBoost$atlasTextureId = identifier;
    }

    @Override
    public int murgiBoost$getAtlasX() {
        return this.murgiBoost$atlasX;
    }

    @Override
    public void murgiBoost$setAtlasX(final int x) {
        this.murgiBoost$atlasX = x;
    }

    @Override
    public int murgiBoost$getAtlasY() {
        return this.murgiBoost$atlasY;
    }

    @Override
    public void murgiBoost$setAtlasY(final int y) {
        this.murgiBoost$atlasY = y;
    }
}
