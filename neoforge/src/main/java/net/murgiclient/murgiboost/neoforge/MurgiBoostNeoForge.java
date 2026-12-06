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
package net.murgiclient.murgiboost.neoforge;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.murgiclient.murgiboost.MurgiBoost;

@Mod("murgiboost")
@EventBusSubscriber(modid = "murgiboost")
public class MurgiBoostNeoForge {

    private static final Identifier SIGN_TEXT_CACHE_RELOAD_LISTENER_ID = Identifier.fromNamespaceAndPath("murgiboost", "sign_text_cache_reload_listener");

    @SubscribeEvent
    private static void onAddClientReloadListeners(final AddClientReloadListenersEvent event) {
        if (MurgiBoost.config.experimental_sign_text_buffering) {
            event.addListener(SIGN_TEXT_CACHE_RELOAD_LISTENER_ID, (ResourceManagerReloadListener) manager -> MurgiBoost.signTextCache.onResourceManagerReload(manager));
        }
    }

}
