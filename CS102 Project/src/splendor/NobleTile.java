package src.splendor;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class NobleTile {

    public static final int NOBLE_PRESTIGE_POINTS = 3;

    private final int id;
    private final Map<GemColor, Integer> requirements;

    public NobleTile(int id, Map<GemColor, Integer> requirements) {
        this.id = id;
        Map<GemColor, Integer> reqCopy = new EnumMap<>(GemColor.class);
        for (Map.Entry<GemColor, Integer> entry : requirements.entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                reqCopy.put(entry.getKey(), entry.getValue());
            }
        }
        this.requirements = Collections.unmodifiableMap(reqCopy);
    }

    public int getId() {
        return id;
    }

    public int getPrestigePoints() {
        return NOBLE_PRESTIGE_POINTS;
    }

    public Map<GemColor, Integer> getRequirements() {
        return requirements;
    }

    /**
     * Checks whether a player's bonus map satisfies this noble's requirements.
     * A player must have AT LEAST the required number of bonuses per color.
     *
     * @param playerBonuses Map of GemColor -> bonus count the player currently has.
     * @return true if the player qualifies for this noble's visit.
     */
    public boolean canVisit(Map<GemColor, Integer> playerBonuses) {
        for (Map.Entry<GemColor, Integer> req : requirements.entrySet()) {
            int playerBonus = playerBonuses.getOrDefault(req.getKey(), 0);
            if (playerBonus < req.getValue()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return String.format("Noble[id=%d, pts=%d, req=%s]", id, NOBLE_PRESTIGE_POINTS, requirements);
    }
}
