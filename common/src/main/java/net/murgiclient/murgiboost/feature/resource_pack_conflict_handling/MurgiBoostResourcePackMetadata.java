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
package net.murgiclient.murgiboost.feature.resource_pack_conflict_handling;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionType;

import java.util.Collections;
import java.util.List;

public record MurgiBoostResourcePackMetadata(List<String> compatibleFeatures, List<String> incompatibleFeatures) {

    public static final MurgiBoostResourcePackMetadata DEFAULT = new MurgiBoostResourcePackMetadata(Collections.emptyList(), Collections.emptyList());
    public static final Codec<MurgiBoostResourcePackMetadata> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.STRING.listOf().optionalFieldOf("compatible_features", Collections.emptyList()).forGetter(MurgiBoostResourcePackMetadata::compatibleFeatures),
            Codec.STRING.listOf().optionalFieldOf("incompatible_features", Collections.emptyList()).forGetter(MurgiBoostResourcePackMetadata::incompatibleFeatures)
        ).apply(instance, MurgiBoostResourcePackMetadata::new)
    );
    public static final MetadataSectionType<MurgiBoostResourcePackMetadata> SERIALIZER = new MetadataSectionType<>("murgiboost", CODEC);

}
