package com.shadows.fallen;

/** Registry for bonfires discovered in the current playable world prototype. */
final class FastTravelRegistry {
    private static final String[] NAMES = {
        "ASHEN SHRINE",
        "SUNKEN ALTAR",
        "BELL TOWER BONFIRE"
    };

    private FastTravelRegistry() {}

    static int discover(int mask, int index) {
        if (index < 0 || index >= NAMES.length) return mask;
        return mask | (1 << index);
    }

    static boolean isDiscovered(int mask, int index) {
        return index >= 0 && index < NAMES.length && (mask & (1 << index)) != 0;
    }

    static String name(int index) {
        return index >= 0 && index < NAMES.length ? NAMES[index] : "UNKNOWN BONFIRE";
    }
}
