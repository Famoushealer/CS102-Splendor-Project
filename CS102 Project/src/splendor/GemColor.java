package src.splendor;

public enum GemColor {
    EMERALD,
    DIAMOND,
    SAPPHIRE,
    ONYX,
    RUBY,
    GOLD; // Gold is the joker token color

    /**
     * Returns all gem colors excluding GOLD (used for regular gem logic).
     */
    public static GemColor[] gemColors() {
        return new GemColor[]{EMERALD, DIAMOND, SAPPHIRE, ONYX, RUBY};
    }
}
