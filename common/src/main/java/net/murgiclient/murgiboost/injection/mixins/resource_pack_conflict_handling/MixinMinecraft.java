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
package net.murgiclient.murgiboost.injection.mixins.resource_pack_conflict_handling;

import com.mojang.renderpearl.api.pipeline.ShaderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.resources.MapTextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.murgiclient.murgiboost.MurgiBoost;
import net.murgiclient.murgiboost.feature.core.MurgiBoostAtlasCache;
import net.murgiclient.murgiboost.feature.resource_pack_conflict_handling.CoreShaderBlacklist;
import net.murgiclient.murgiboost.feature.resource_pack_conflict_handling.MurgiBoostResourcePackMetadata;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {

    @Shadow
    @Final
    private ReloadableResourceManager resourceManager;

    @Shadow
    public abstract VanillaPackResources getVanillaPackResources();

    @Shadow
    @Final
    private FontManager fontManager;

    @Shadow
    @Final
    public Options options;

    @Shadow
    public abstract MapTextureManager getMapTextureManager();

    @Inject(method = "onResourceLoadFinished", at = @At("RETURN"))
    private void checkResourcePackCompatibility(CallbackInfo ci) {
        MurgiBoostAtlasCache.invalidate();
        PackResources resourcePackWhichBreaksFontAtlasResizing = null;
        PackResources resourcePackWhichBreaksMapAtlasGeneration = null;
        try {
            final Set<PackResources> breakingResourcePacks = new HashSet<>();
            for (Identifier shaderIdentifier : CoreShaderBlacklist.getBlacklist()) {
                final Identifier vertexShaderIdentifier = ShaderType.VERTEX.idConverter().idToFile(shaderIdentifier);
                final PackResources vertexShaderResourcePack = this.resourceManager.getResource(vertexShaderIdentifier).map(Resource::source).orElse(null);
                if (vertexShaderResourcePack != null && !murgiBoost$arePackResourcesEqual(vertexShaderResourcePack, this.getVanillaPackResources().fullResources())) {
                    breakingResourcePacks.add(vertexShaderResourcePack);
                }
                final Identifier fragmentShaderIdentifier = ShaderType.FRAGMENT.idConverter().idToFile(shaderIdentifier);
                final PackResources fragmentShaderResourcePack = this.resourceManager.getResource(fragmentShaderIdentifier).map(Resource::source).orElse(null);
                if (fragmentShaderResourcePack != null && !murgiBoost$arePackResourcesEqual(fragmentShaderResourcePack, this.getVanillaPackResources().fullResources())) {
                    breakingResourcePacks.add(fragmentShaderResourcePack);
                }
            }
            for (PackResources resourcePack : breakingResourcePacks) {
                MurgiBoostResourcePackMetadata metadata = resourcePack.getMetadataSection(MurgiBoostResourcePackMetadata.SERIALIZER);
                if (metadata == null) {
                    metadata = MurgiBoostResourcePackMetadata.DEFAULT;
                }
                if (!metadata.compatibleFeatures().contains("font_atlas_resizing")) {
                    resourcePackWhichBreaksFontAtlasResizing = resourcePack;
                }
                if (metadata.incompatibleFeatures().contains("map_atlas_generation")) {
                    resourcePackWhichBreaksMapAtlasGeneration = resourcePack;
                }
            }
        } catch (IOException e) {
            MurgiBoost.LOGGER.error("Failed to check for core shader modifications", e);
        }

        if (MurgiBoost.config.font_atlas_resizing) {
            if (resourcePackWhichBreaksFontAtlasResizing != null) {
                MurgiBoost.LOGGER.warn("Resource pack " + resourcePackWhichBreaksFontAtlasResizing.packId() + " is not compatible with font atlas resizing. Temporarily disabling font atlas resizing.");
                if (MurgiBoost.runtimeConfig.font_atlas_resizing) {
                    MurgiBoost.runtimeConfig.font_atlas_resizing = false;
                    this.murgiBoost$reloadFontStorages();
                }
            } else if (!MurgiBoost.runtimeConfig.font_atlas_resizing) {
                MurgiBoost.LOGGER.info("Re-enabling font atlas resizing because no incompatible resource packs are loaded.");
                MurgiBoost.runtimeConfig.font_atlas_resizing = true;
                this.murgiBoost$reloadFontStorages();
            }
        }
        if (MurgiBoost.config.map_atlas_generation) {
            if (resourcePackWhichBreaksMapAtlasGeneration != null) {
                MurgiBoost.LOGGER.warn("Resource pack " + resourcePackWhichBreaksMapAtlasGeneration.packId() + " is not compatible with map atlas generation. Temporarily disabling map atlas generation.");
                if (MurgiBoost.runtimeConfig.map_atlas_generation) {
                    MurgiBoost.runtimeConfig.map_atlas_generation = false;
                    this.murgiBoost$reloadMapTextures();
                }
            } else if (!MurgiBoost.runtimeConfig.map_atlas_generation) {
                MurgiBoost.LOGGER.info("Re-enabling map atlas generation because no incompatible resource packs are loaded.");
                MurgiBoost.runtimeConfig.map_atlas_generation = true;
                this.murgiBoost$reloadMapTextures();
            }
        }
    }

    @Unique
    private void murgiBoost$reloadFontStorages() {
        this.fontManager.updateOptions(this.options); // Force reload the font manager to rebuild the font atlas textures
    }

    @Unique
    private void murgiBoost$reloadMapTextures() {
        this.getMapTextureManager().resetData(); // Force reset the map texture manager
    }

    @Unique
    private static boolean murgiBoost$arePackResourcesEqual(final PackResources a, final PackResources b) {
        return a.location().equals(b.location());
    }

}
