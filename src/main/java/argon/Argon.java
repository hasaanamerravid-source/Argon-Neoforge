package argon;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mod entry point.
 *
 * <p>The layout mixins run on whichever side generates chunks, so the mod itself is loaded on
 * both the client and the dedicated server. The frame cadence and the debug line are client
 * only and are kept in their own client mixins.
 */
@Mod(Argon.MOD_ID)
public final class Argon {
    public static final String MOD_ID = "argon";
    public static final String VERSION = "0.6.0+26.4.1";
    public static final Logger LOGGER = LoggerFactory.getLogger("Argon");

    public Argon() {
        LOGGER.info("Argon {} layout optimizer ({})", VERSION, LoaderNames.current());
        logSwitches();
    }

    private static void logSwitches() {
        if (!ArgonOptions.LAYOUT) {
            LOGGER.warn("Argon layout fast path is off ({}=false); jigsaw layout runs vanilla", ArgonOptions.LAYOUT_PROPERTY);
        }
        if (!ArgonOptions.FRAME_CADENCE) {
            LOGGER.warn("Argon frame cadence is off ({}=false); the frame limiter runs vanilla", ArgonOptions.FRAME_CADENCE_PROPERTY);
        }
    }
}
