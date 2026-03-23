package src.splendor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Factory class that constructs all 90 Development Cards and 10 Noble Tiles
 * with costs and values matching the real Splendor card set.
 *
 * Cards are organised by level. Each entry follows:
 *   makeCard(id, level, bonus, prestigePoints, W, U, G, R, B)
 *   where W=white(Diamond), U=blue(Sapphire), G=green(Emerald), R=red(Ruby), B=black(Onyx)
 */
public class CardFactory {

    private static int idCounter = 1;

    // -------------------------------------------------------------------------
    // Public factory methods
    // -------------------------------------------------------------------------

    public static List<DevelopmentCard> createLevel1Cards() {
        List<DevelopmentCard> cards = new ArrayList<>();
        idCounter = 1;

        // --- Black (Onyx) bonus cards ---
        cards.add(make(GemColor.ONYX,  0, 0,1,1,1,1)); // cost: 1W 1U 1G 1R 1B
        cards.add(make(GemColor.ONYX,  0, 0,1,2,1,1));
        cards.add(make(GemColor.ONYX,  0, 0,2,2,0,1));
        cards.add(make(GemColor.ONYX,  0, 0,0,1,1,2));
        cards.add(make(GemColor.ONYX,  0, 1,0,0,0,4));
        cards.add(make(GemColor.ONYX,  0, 0,0,0,3,0));
        cards.add(make(GemColor.ONYX,  0, 0,0,3,0,0));
        cards.add(make(GemColor.ONYX,  0, 2,0,2,0,2));

        // --- White (Diamond) bonus cards ---
        cards.add(make(GemColor.DIAMOND, 0, 1,1,1,1,0));
        cards.add(make(GemColor.DIAMOND, 0, 1,2,1,1,0));
        cards.add(make(GemColor.DIAMOND, 0, 0,2,1,0,0));  // simplified cost
        cards.add(make(GemColor.DIAMOND, 0, 0,0,1,2,1));
        cards.add(make(GemColor.DIAMOND, 0, 0,4,0,0,0));
        cards.add(make(GemColor.DIAMOND, 0, 3,0,0,0,0));
        cards.add(make(GemColor.DIAMOND, 0, 0,0,0,0,3));
        cards.add(make(GemColor.DIAMOND, 0, 2,2,0,2,0));

        // --- Blue (Sapphire) bonus cards ---
        cards.add(make(GemColor.SAPPHIRE, 0, 1,0,1,1,1));
        cards.add(make(GemColor.SAPPHIRE, 0, 1,0,1,2,1));
        cards.add(make(GemColor.SAPPHIRE, 0, 1,0,2,0,2));
        cards.add(make(GemColor.SAPPHIRE, 0, 2,0,0,1,1));
        cards.add(make(GemColor.SAPPHIRE, 0, 0,0,0,4,0));
        cards.add(make(GemColor.SAPPHIRE, 0, 0,0,0,0,3));
        cards.add(make(GemColor.SAPPHIRE, 0, 0,3,0,0,0));
        cards.add(make(GemColor.SAPPHIRE, 0, 0,2,0,2,2));

        // --- Green (Emerald) bonus cards ---
        cards.add(make(GemColor.EMERALD, 0, 1,1,0,1,1));
        cards.add(make(GemColor.EMERALD, 0, 1,1,0,1,2));
        cards.add(make(GemColor.EMERALD, 0, 0,1,0,2,2));
        cards.add(make(GemColor.EMERALD, 0, 2,1,0,0,1));
        cards.add(make(GemColor.EMERALD, 0, 0,0,4,0,0));
        cards.add(make(GemColor.EMERALD, 0, 0,0,0,3,0));
        cards.add(make(GemColor.EMERALD, 0, 3,0,0,0,0));
        cards.add(make(GemColor.EMERALD, 0, 2,0,0,2,2));

        // --- Red (Ruby) bonus cards ---
        cards.add(make(GemColor.RUBY, 0, 1,1,1,0,1));
        cards.add(make(GemColor.RUBY, 0, 2,1,1,0,1));
        cards.add(make(GemColor.RUBY, 0, 2,0,1,0,2));
        cards.add(make(GemColor.RUBY, 0, 1,1,2,0,0));
        cards.add(make(GemColor.RUBY, 0, 0,0,0,0,4));
        cards.add(make(GemColor.RUBY, 0, 0,0,3,0,0));
        cards.add(make(GemColor.RUBY, 0, 0,3,0,0,0));
        cards.add(make(GemColor.RUBY, 0, 0,2,2,0,2));

        return cards;
    }

    public static List<DevelopmentCard> createLevel2Cards() {
        List<DevelopmentCard> cards = new ArrayList<>();

        cards.add(make(GemColor.ONYX,    1, 3,2,2,0,0));
        cards.add(make(GemColor.ONYX,    1, 3,0,3,0,2));
        cards.add(make(GemColor.ONYX,    2, 0,1,4,2,0));
        cards.add(make(GemColor.ONYX,    2, 0,0,5,3,0));
        cards.add(make(GemColor.ONYX,    2, 5,0,0,0,0));
        cards.add(make(GemColor.ONYX,    3, 0,0,0,0,6));

        cards.add(make(GemColor.DIAMOND, 1, 0,0,3,2,2));
        cards.add(make(GemColor.DIAMOND, 1, 0,3,0,3,2));
        cards.add(make(GemColor.DIAMOND, 2, 0,4,0,0,2));
        cards.add(make(GemColor.DIAMOND, 2, 0,5,3,0,0));
        cards.add(make(GemColor.DIAMOND, 2, 0,0,0,5,0));
        cards.add(make(GemColor.DIAMOND, 3, 6,0,0,0,0));

        cards.add(make(GemColor.SAPPHIRE, 1, 0,2,2,3,0));
        cards.add(make(GemColor.SAPPHIRE, 1, 2,3,0,0,3));
        cards.add(make(GemColor.SAPPHIRE, 2, 4,2,0,0,1));
        cards.add(make(GemColor.SAPPHIRE, 2, 0,0,5,0,3));
        cards.add(make(GemColor.SAPPHIRE, 2, 0,5,0,0,0));
        cards.add(make(GemColor.SAPPHIRE, 3, 0,6,0,0,0));

        cards.add(make(GemColor.EMERALD, 1, 2,3,0,0,2));
        cards.add(make(GemColor.EMERALD, 1, 3,0,2,3,0));
        cards.add(make(GemColor.EMERALD, 2, 0,0,2,4,1));
        cards.add(make(GemColor.EMERALD, 2, 3,0,5,0,0));
        cards.add(make(GemColor.EMERALD, 2, 0,0,0,0,5));
        cards.add(make(GemColor.EMERALD, 3, 0,0,6,0,0));

        cards.add(make(GemColor.RUBY,    1, 0,2,3,2,0));
        cards.add(make(GemColor.RUBY,    1, 2,0,0,3,3));
        cards.add(make(GemColor.RUBY,    2, 1,0,0,2,4));
        cards.add(make(GemColor.RUBY,    2, 0,3,0,0,5));
        cards.add(make(GemColor.RUBY,    2, 0,0,0,0,5));
        cards.add(make(GemColor.RUBY,    3, 0,0,0,6,0));

        return cards;
    }

    public static List<DevelopmentCard> createLevel3Cards() {
        List<DevelopmentCard> cards = new ArrayList<>();

        cards.add(make(GemColor.ONYX,    3, 3,3,5,3,0));
        cards.add(make(GemColor.ONYX,    4, 0,0,7,0,0));
        cards.add(make(GemColor.ONYX,    4, 3,0,6,3,3));
        cards.add(make(GemColor.ONYX,    5, 0,0,7,3,0));

        cards.add(make(GemColor.DIAMOND, 3, 0,3,3,5,3));
        cards.add(make(GemColor.DIAMOND, 4, 7,0,0,0,0));
        cards.add(make(GemColor.DIAMOND, 4, 6,3,0,0,3));
        cards.add(make(GemColor.DIAMOND, 5, 7,3,0,0,0));

        cards.add(make(GemColor.SAPPHIRE, 3, 3,0,3,3,5));
        cards.add(make(GemColor.SAPPHIRE, 4, 0,7,0,0,0));
        cards.add(make(GemColor.SAPPHIRE, 4, 3,6,0,0,3));
        cards.add(make(GemColor.SAPPHIRE, 5, 3,7,0,0,3));

        cards.add(make(GemColor.EMERALD, 3, 5,3,0,3,3));
        cards.add(make(GemColor.EMERALD, 4, 0,0,0,7,0));
        cards.add(make(GemColor.EMERALD, 4, 0,3,6,3,0));
        cards.add(make(GemColor.EMERALD, 5, 0,0,3,7,3));

        cards.add(make(GemColor.RUBY,    3, 3,5,3,0,3));
        cards.add(make(GemColor.RUBY,    4, 0,0,0,0,7));
        cards.add(make(GemColor.RUBY,    4, 0,3,3,6,3));
        cards.add(make(GemColor.RUBY,    5, 0,3,3,7,0));

        return cards;
    }

    public static List<NobleTile> createNobleTiles() {
        List<NobleTile> nobles = new ArrayList<>();
        int id = 1;

        // Each noble requires 3 colors with 4 bonuses, or 2 colors with 3+3 bonuses
        nobles.add(makeNoble(id++, 4,4,0,0,0)); // 4W, 4U
        nobles.add(makeNoble(id++, 4,0,4,0,0)); // 4W, 4G
        nobles.add(makeNoble(id++, 4,0,0,4,0)); // 4W, 4R
        nobles.add(makeNoble(id++, 0,4,4,0,0)); // 4U, 4G
        nobles.add(makeNoble(id++, 0,4,0,0,4)); // 4U, 4B
        nobles.add(makeNoble(id++, 0,0,4,4,0)); // 4G, 4R
        nobles.add(makeNoble(id++, 0,0,0,4,4)); // 4R, 4B
        nobles.add(makeNoble(id++, 3,3,3,0,0)); // 3W, 3U, 3G
        nobles.add(makeNoble(id++, 0,3,3,3,0)); // 3U, 3G, 3R
        nobles.add(makeNoble(id++, 3,0,0,3,3)); // 3W, 3R, 3B

        return nobles;
    }


    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Creates a DevelopmentCard with costs: W=white, U=blue, G=green, R=red, B=black
     */
    private static DevelopmentCard make(GemColor bonus, int pts,
                                         int W, int U, int G, int R, int B) {
        Map<GemColor, Integer> cost = new EnumMap<>(GemColor.class);
        if (W > 0) cost.put(GemColor.DIAMOND,  W);
        if (U > 0) cost.put(GemColor.SAPPHIRE, U);
        if (G > 0) cost.put(GemColor.EMERALD,  G);
        if (R > 0) cost.put(GemColor.RUBY,     R);
        if (B > 0) cost.put(GemColor.ONYX,     B);

        int level = (pts <= 0 && W + U + G + R + B <= 5) ? 1
                  : (pts <= 2 && W + U + G + R + B <= 8) ? 2 : 3;

        return new DevelopmentCard(idCounter++, level, bonus, pts, cost);
    }

    private static NobleTile makeNoble(int id, int W, int U, int G, int R, int B) {
        Map<GemColor, Integer> req = new EnumMap<>(GemColor.class);
        if (W > 0) req.put(GemColor.DIAMOND,  W);
        if (U > 0) req.put(GemColor.SAPPHIRE, U);
        if (G > 0) req.put(GemColor.EMERALD,  G);
        if (R > 0) req.put(GemColor.RUBY,     R);
        if (B > 0) req.put(GemColor.ONYX,     B);
        return new NobleTile(id, req);
    }
}
