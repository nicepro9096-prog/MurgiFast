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
package net.murgiclient.murgiboost.feature.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.murgiclient.murgiboost.MurgiBoost;
import net.murgiclient.murgiboost.feature.batch_animated_item_updates.AnimatedItemAtlas;
import net.murgiclient.murgiboost.feature.map_atlas_generation.MapAtlas;
import net.murgiclient.murgiboost.injection.interfaces.IGuiRenderer;
import net.murgiclient.murgiboost.injection.interfaces.IMapTextureManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MurgiBoostDebugScreenEntry implements DebugScreenEntry {

    public static final Identifier ENTRY_ID = Identifier.fromNamespaceAndPath("murgiboost", "murgiboost");
    private static final Identifier SECTION_ID = ENTRY_ID;

    @Override
    public void display(final DebugScreenDisplayer displayer, final Level level, final LevelChunk clientChunk, final LevelChunk serverChunk) {
        final List<String> lines = new ArrayList<>();
        lines.add("MurgiBoost " + MurgiBoost.VERSION);
        if (Minecraft.getInstance().getMapTextureManager() instanceof IMapTextureManager mapTextureManager) {
            final Collection<MapAtlas> atlasTextures = mapTextureManager.murgiBoost$getAtlases();
            final int totalMapCount = atlasTextures.stream().mapToInt(MapAtlas::getMapCount).sum();
            lines.add("Map Atlas: " + atlasTextures.size() + "x" + MapAtlas.ATLAS_SIZE + "x" + MapAtlas.ATLAS_SIZE + " (" + totalMapCount + " maps)");
        }
        if (Minecraft.getInstance().gameRenderer.guiRenderer instanceof IGuiRenderer guiRenderer) {
            final AnimatedItemAtlas animatedItemAtlas = guiRenderer.murgiBoost$getAnimatedItemAtlas();
            if (animatedItemAtlas != null) {
                lines.add("Animated Item Atlas: " + animatedItemAtlas.textureSize() + "x" + animatedItemAtlas.textureSize() + " (" + animatedItemAtlas.getLastUsedSlotCount() + " items)");
            } else {
                lines.add("Animated Item Atlas: Not allocated");
            }
        }
        if (MurgiBoost.signTextCache != null) {
            lines.add("Sign Text Cache: " + MurgiBoost.signTextCache.slotCache.size() + " entries");
        }
        displayer.addToGroup(SECTION_ID, lines);
    }

    @Override
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }

}
