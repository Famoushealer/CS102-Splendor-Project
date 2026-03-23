package src.splendor;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class DevelopmentCard {

    private final int id;
    private final int level;
    private final GemColor bonus;
    private final int prestigePoints;
    private final Map<GemColor, Integer> cost;

    public DevelopmentCard(int id, int level, GemColor bonus, int prestigePoints,
                           Map<GemColor, Integer> cost) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Card level must be 1, 2, or 3.");
        }
        this.id = id;
        this.level = level;
        this.bonus = bonus;
        this.prestigePoints = prestigePoints;
        // Defensive copy — store only non-zero entries
        Map<GemColor, Integer> costCopy = new EnumMap<>(GemColor.class);
        for (Map.Entry<GemColor, Integer> entry : cost.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                costCopy.put(entry.getKey(), entry.getValue());
            }
        }
        this.cost = Collections.unmodifiableMap(costCopy);
    }

    public int getId() {
        return id;
    }

    public int getLevel() {
        return level;
    }

    public GemColor getBonus() {
        return bonus;
    }

    public int getPrestigePoints() {
        return prestigePoints;
    }

    /**
     * Returns an unmodifiable view of the card's gem cost.
     * Only colors with cost > 0 are included.
     */
    public Map<GemColor, Integer> getCost() {
        return cost;
    }

    @Override
    public String toString() {
        return String.format("Card[id=%d, lvl=%d, bonus=%s, pts=%d, cost=%s]",
                id, level, bonus, prestigePoints, cost);
    }
}
