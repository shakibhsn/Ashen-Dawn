package com.ashendawn;

/**
 * Development switches. Everything is off unless asked for when the game is started, with
 * {@code -Dashendawn.debug=true} or the environment variable {@code ASHENDAWN_DEBUG=true}.
 */
public final class DebugSettings {
    private DebugSettings() { }

    public static boolean enabled() {
        return Boolean.getBoolean("ashendawn.debug")
                || "true".equalsIgnoreCase(System.getenv("ASHENDAWN_DEBUG"));
    }
}
