package net.raphimc.immediatelyfast;

import net.murgiclient.murgiboost.MurgiBoost;
import net.murgiclient.murgiboost.feature.core.MurgiBoostConfig;
import net.murgiclient.murgiboost.feature.core.MurgiBoostRuntimeConfig;
import net.murgiclient.murgiboost.feature.sign_text_buffering.SignTextCache;
import org.slf4j.Logger;

/**
 * Binary/source compatibility facade for integrations that referenced the
 * original public entry point.  The loaded mod, logger, config file, and all
 * user-facing metadata are MurgiBoost; this class contains no old runtime
 * implementation.
 */
@Deprecated(forRemoval = false)
public final class ImmediatelyFast {

    public static final Logger LOGGER = MurgiBoost.LOGGER;
    public static String VERSION;
    public static MurgiBoostConfig config;
    public static MurgiBoostRuntimeConfig runtimeConfig;
    public static SignTextCache signTextCache;

    private ImmediatelyFast() {
    }

    public static void earlyInit() {
        MurgiBoost.earlyInit();
        sync();
    }

    public static void onRenderSystemInit() {
        MurgiBoost.onRenderSystemInit();
        sync();
    }

    public static void lateInit() {
        MurgiBoost.lateInit();
        sync();
    }

    public static void onLevelChange() {
        MurgiBoost.onLevelChange();
        sync();
    }

    public static void loadConfig() {
        MurgiBoost.loadConfig();
        sync();
    }

    public static void createRuntimeConfig() {
        MurgiBoost.createRuntimeConfig();
        sync();
    }

    public static MurgiBoostConfig config() {
        sync();
        return config;
    }

    public static MurgiBoostRuntimeConfig runtimeConfig() {
        sync();
        return runtimeConfig;
    }

    public static SignTextCache signTextCache() {
        sync();
        return signTextCache;
    }

    private static void sync() {
        VERSION = MurgiBoost.VERSION;
        config = MurgiBoost.config;
        runtimeConfig = MurgiBoost.runtimeConfig;
        signTextCache = MurgiBoost.signTextCache;
    }

}
