# MurgiBoost

MurgiBoost is an ultra-aggressive client FPS, rendering batcher, and low-end PC optimization mod by Murgi Client.
It targets integrated graphics and older CPUs while remaining compatible with Sodium and Lithium.

## What it changes

- Keeps immediate-mode HUD, text, map, entity, block-entity, and fast-upload batching enabled by default.
- Culls particles outside the camera cone, beyond 24 blocks, or after the 1,500-particle frame budget.
- Distance-culls expensive item frames, paintings, signs, hanging signs, banners, enchanting-table books, chests, and armor stands.
- Uses a 16-block entity-shadow budget and a single vertical ground-support check for shadows.
- Limits rain and snow work to a five-block/chunk weather radius and skips enclosed sky/cloud setup.
- Removes interior faces between adjacent leaf blocks on Fancy graphics.
- Reuses render-thread math and staging storage to keep common HUD and render paths allocation-light.
- Caps an unfocused or minimized window at 15 FPS and immediately restores the normal limit on focus.
- Caches safe texture-atlas preparation decisions and avoids redundant low-resolution mipmap work.

## Compatibility

MurgiBoost is a client-only mod. It declares the compatibility alias `immediatelyfast` for integrations that probe the original API, but its user-facing metadata, logger, config, and Mod Menu entry are all MurgiBoost.

MurgiBoost is designed to run alongside Sodium and Lithium. If a resource pack or another renderer conflicts with an optimization, disable that feature in the generated config rather than removing the whole mod.

## Configuration

After the first client launch, edit `config/murgiboost.json`. Every new low-end optimization is enabled by default and can be disabled independently:

- `aggressive_particle_culling`, `particle_culling_distance`, and `max_active_particles`
- `smart_entity_distance_culling`, `entity_culling_distance`, and `glowing_sign_text_distance`
- `fast_entity_shadow_culling` and `entity_shadow_distance`
- `weather_vertex_optimization`, `weather_radius`, and `underground_sky_height`
- `interior_leaf_face_culling`
- `zero_allocation_frame_loop`
- `unfocused_fps_saver` and `unfocused_fps`
- `texture_atlas_caching`

The original batching and atlas options remain available in the same file for compatibility with existing MurgiBoost profiles.

## Building

Use Java 25 and run:

```sh
./gradlew :fabric:build
```

The Fabric release artifact is `fabric/build/libs/MurgiBoost-1.0.0-fabric.jar`. The NeoForge build produces `MurgiBoost-1.0.0-neoforge.jar`.
