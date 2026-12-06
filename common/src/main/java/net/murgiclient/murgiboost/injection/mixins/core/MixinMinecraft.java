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
package net.murgiclient.murgiboost.injection.mixins.core;

import net.minecraft.client.Minecraft;
import net.murgiclient.murgiboost.MurgiBoost;
import net.murgiclient.murgiboost.feature.core.MurgiBoostFrameState;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;initRenderer(Lcom/mojang/renderpearl/api/device/GpuDevice;)V", shift = At.Shift.AFTER))
    private static void hookRendererInit(final CallbackInfo ci) {
        MurgiBoost.onRenderSystemInit();
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void hookConstructor(final CallbackInfo ci) {
        MurgiBoost.lateInit();
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void hookLevelChange(final CallbackInfo ci) {
        MurgiBoost.onLevelChange();
    }

    /** Minecraft already consults this method every frame before presenting. */
    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true, require = 0)
    private void murgiBoost$unfocusedFpsSaver(final CallbackInfoReturnable<Integer> cir) {
        if (MurgiBoostRenderHooks.shouldLimitUnfocusedWindow()) {
            cir.setReturnValue(MurgiBoost.config.unfocused_fps);
        }
    }

    @Inject(method = "runTick", at = @At("HEAD"), require = 0)
    private void murgiBoost$beginFrame(final CallbackInfo ci) {
        if (MurgiBoost.config != null && MurgiBoost.config.zero_allocation_frame_loop) {
            MurgiBoostFrameState.beginFrame();
        }
    }

}
