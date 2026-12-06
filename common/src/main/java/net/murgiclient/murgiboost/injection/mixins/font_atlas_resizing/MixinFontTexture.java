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
package net.murgiclient.murgiboost.injection.mixins.font_atlas_resizing;

import net.minecraft.client.gui.font.FontTexture;
import net.murgiclient.murgiboost.MurgiBoost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Modifies the size of the font atlas texture.
 * <p>
 * Vanilla uses a 256x256 texture, which is too small for high resolution fonts.
 * If the texture is too small, there may only be under ten glyphs per texture which causes a lot of texture switching when rendering text.
 */
@Mixin(FontTexture.class)
public abstract class MixinFontTexture {

    @Unique
    private boolean murgiBoost$shouldResizeFontAtlas;

    @Unique
    private int murgiBoost$fontAtlasSize;

    @Inject(method = "<init>", at = @At(value = "CTOR_HEAD"))
    private void cacheConfigState(final CallbackInfo ci) {
        this.murgiBoost$shouldResizeFontAtlas = MurgiBoost.runtimeConfig.font_atlas_resizing;
        this.murgiBoost$fontAtlasSize = MurgiBoost.config.font_atlas_size;
    }

    @ModifyConstant(method = "*", constant = @Constant(intValue = 256))
    private int modifyTextureSize(final int original) {
        return this.murgiBoost$shouldResizeFontAtlas ? this.murgiBoost$fontAtlasSize : 256;
    }

    @SuppressWarnings("MixinAnnotationTarget")
    @ModifyConstant(method = "*", constant = @Constant(floatValue = 256F))
    private float modifyTextureSize(final float original) {
        return this.murgiBoost$shouldResizeFontAtlas ? this.murgiBoost$fontAtlasSize : 256F;
    }

}
