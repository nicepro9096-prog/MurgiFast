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
package net.murgiclient.murgiboost;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.murgiclient.murgiboost.feature.core.MurgiBoostConfig;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRuntimeConfig;
import net.murgiclient.murgiboost.feature.sign_text_buffering.SignTextCache;
import net.murgiclient.murgiboost.service.PlatformService;
import org.lwjgl.system.MathUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class MurgiBoost {

    public static final Logger LOGGER = LoggerFactory.getLogger("MurgiBoost");
    public static String VERSION;
    public static MurgiBoostConfig config;
    public static MurgiBoostRuntimeConfig runtimeConfig;

    public static SignTextCache signTextCache;

    public static void earlyInit() {
        if (MurgiBoost.config != null) {
            return;
        }
        MurgiBoost.loadConfig();
        MurgiBoost.createRuntimeConfig();
        VERSION = PlatformService.INSTANCE.getModVersion("murgiboost").orElseThrow(NullPointerException::new);

        if (!MurgiBoost.config.debug_only_and_not_recommended_disable_mod_conflict_handling) {
            if (MurgiBoost.config.experimental_sign_text_buffering) {
                if (PlatformService.INSTANCE.getModVersion("iris").isPresent()) {
                    LOGGER.warn("Iris detected. Force disabling sign text buffering optimization.");
                    MurgiBoost.config.experimental_sign_text_buffering = false;
                }
            }
        }

        //System.load("C:\\Program Files\\RenderDoc\\renderdoc.dll");
    }

    public static void onRenderSystemInit() {
        final DeviceInfo deviceInfo = RenderSystem.getDevice().getDeviceInfo();
        final String gpuVendor = deviceInfo.vendorName();
        final String gpuModel = deviceInfo.name();
        final String backendName = deviceInfo.backendName();
        final String backendVersion = deviceInfo.driverInfo();
        LOGGER.info("Initializing MurgiBoost " + VERSION + " on " + gpuModel + " (" + gpuVendor + ") with " + backendName + " " + backendVersion);

        final String gpuVendorLower = gpuVendor.toLowerCase();
        final boolean isIntel = gpuVendorLower.startsWith("intel");
        final boolean isApple = gpuVendorLower.startsWith("apple");

        Objects.requireNonNull(MurgiBoost.config, "Config not loaded yet");
        Objects.requireNonNull(MurgiBoost.runtimeConfig, "Runtime config not created yet");

        MurgiBoost.runtimeConfig.fix_slow_buffer_upload_on_apple_gpu &= isApple && backendName.equals("OpenGL") && !(deviceInfo.underlyingExtensions().contains("GL_ARB_direct_state_access") || deviceInfo.underlyingExtensions().contains("GL_ARB_buffer_storage"));
        if (MurgiBoost.runtimeConfig.avoid_redundant_framebuffer_switching && !MurgiBoost.config.debug_only_and_not_recommended_disable_hardware_conflict_handling && isIntel && backendName.equals("OpenGL") && (gpuModel.contains("UHD Graphics") || gpuModel.contains("Xe Graphics"))) {
            LOGGER.warn("Intel UHD Graphics or Intel Xe Graphics detected. Force disabling redundant framebuffer switching optimization.");
            MurgiBoost.runtimeConfig.avoid_redundant_framebuffer_switching = false;
        }
    }

    public static void lateInit() {
        if (MurgiBoost.config.experimental_sign_text_buffering) {
            MurgiBoost.signTextCache = new SignTextCache();
            if (PlatformService.INSTANCE.getModVersion("neoforge").isEmpty()) { // NeoForge uses an event. Handled in MurgiBoostNeoForge
                ((ReloadableResourceManager) Minecraft.getInstance().getResourceManager()).registerReloadListener(MurgiBoost.signTextCache);
            }
        }
    }

    public static void onLevelChange() {
        if (MurgiBoost.signTextCache != null) {
            MurgiBoost.signTextCache.clearCache();
        }
    }

    public static void loadConfig() {
        final Path configFile = PlatformService.INSTANCE.getConfigDirectory().resolve("murgiboost.json");
        if (Files.isRegularFile(configFile)) {
            try {
                MurgiBoost.config = new Gson().fromJson(Files.readString(configFile), MurgiBoostConfig.class);
            } catch (Throwable e) {
                LOGGER.error("Failed to load MurgiBoost config. Resetting it.", e);
            }
        }
        if (MurgiBoost.config == null) {
            MurgiBoost.config = new MurgiBoostConfig();
        }
        MurgiBoost.config.sanitize();

        if (!MathUtil.mathIsPoT(MurgiBoost.config.font_atlas_size)) {
            LOGGER.warn("Font atlas size " + MurgiBoost.config.font_atlas_size + " is not a power of two! Rounding up to the next power of two.");
            MurgiBoost.config.font_atlas_size = MathUtil.mathRoundPoT(MurgiBoost.config.font_atlas_size);
        }
        if (!MathUtil.mathIsPoT(MurgiBoost.config.map_atlas_size)) {
            LOGGER.warn("Map atlas size " + MurgiBoost.config.map_atlas_size + " is not a power of two! Rounding up to the next power of two.");
            MurgiBoost.config.map_atlas_size = MathUtil.mathRoundPoT(MurgiBoost.config.map_atlas_size);
        }
        if (!MathUtil.mathIsPoT(MurgiBoost.config.experimental_sign_atlas_size)) {
            LOGGER.warn("Sign atlas size " + MurgiBoost.config.experimental_sign_atlas_size + " is not a power of two! Rounding up to the next power of two.");
            MurgiBoost.config.experimental_sign_atlas_size = MathUtil.mathRoundPoT(MurgiBoost.config.experimental_sign_atlas_size);
        }

        try {
            Files.writeString(configFile, new GsonBuilder().setPrettyPrinting().create().toJson(MurgiBoost.config));
        } catch (Throwable e) {
            LOGGER.error("Failed to save MurgiBoost config.", e);
        }
    }

    public static void createRuntimeConfig() {
        MurgiBoost.runtimeConfig = new MurgiBoostRuntimeConfig(MurgiBoost.config);
    }

}
