# Developer API documentation

## Main class

The public entry point is `net.murgiclient.murgiboost.MurgiBoost`. It exposes the loaded `MurgiBoostConfig`, runtime configuration, version, and sign-text cache.

The historical `net.raphimc.immediatelyfast.ImmediatelyFast` class remains as a small deprecated forwarding facade so integrations compiled against the old entry point can continue to initialize safely. It does not create a second mod, logger, or config file.

## Gradle integration

MurgiBoost is built as a normal Fabric or NeoForge mod. For local development, depend on the platform jar produced by this repository:

```groovy
dependencies {
    modImplementation files("fabric/build/libs/MurgiBoost-1.0.0-fabric.jar")
}
```

The runtime mod id is `murgiboost`. Fabric metadata also provides the compatibility alias `immediatelyfast`.
