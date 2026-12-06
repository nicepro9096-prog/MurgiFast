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
package net.murgiclient.murgiboost.injection.mixins.print_additional_error_information;

import com.mojang.renderpearl.backend.opengl.GlDebug;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GlDebug.class)
public abstract class MixinGlDebug {

    @Unique
    private static long murgiBoost$lastTime;

    @ModifyVariable(method = "enableDebugCallback", at = @At("HEAD"), name = "debugSynchronousGlLogs", argsOnly = true)
    private static boolean enableSyncDebug(final boolean debugSynchronousGlLogs) {
        return true;
    }

    @Redirect(method = "printDebugLog", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;)V"))
    private void appendStackTrace(final Logger instance, final String message, final Object argument) {
        if (System.currentTimeMillis() - murgiBoost$lastTime > 1000) {
            murgiBoost$lastTime = System.currentTimeMillis();
            instance.info(message, argument, new Exception());
        } else {
            instance.info(message, argument);
        }
    }

}
