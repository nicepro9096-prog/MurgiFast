/*
 * This file is part of MurgiBoost - https://github.com/MurgiClient/MurgiBoost
 * Copyright (C) 2023-2026 Murgi Client and contributors
 */
package net.murgiclient.murgiboost.injection.mixins.low_end;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRenderHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Removes faces completely buried inside dense leaf volumes on Fancy graphics. */
@Mixin(targets = "net.minecraft.client.renderer.block.ModelBlockRenderer")
public abstract class MixinModelBlockRenderer {

    @Redirect(
        method = "tesselateBlock",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z"),
        require = 0
    )
    private static boolean murgiBoost$cullInteriorLeafFace(final BlockState state, final BlockState adjacentState, final Direction direction) {
        if (MurgiBoostRenderHooks.shouldCullLeafFace(state, adjacentState, direction)) {
            return false;
        }
        return Block.shouldRenderFace(state, adjacentState, direction);
    }

}
