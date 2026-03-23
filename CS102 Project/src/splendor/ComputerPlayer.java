package src.splendor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * AI decision engine for a computer-controlled Splendor player.
 *
 * Strategy priority (evaluated each turn):
 *   1. Purchase a card if affordable — prefer highest prestige, then best bonus value
 *   2. Reserve a high-value card it can't yet afford (if hand not full)
 *   3. Take tokens that most efficiently close the gap toward its target card
 *   4. Fall back to taking 3 different tokens of the most needed colors
 *
 * The AI scores every face-up and reserved card, picks a "target" card,
 * and all other decisions flow from that target.
 */
public class ComputerPlayer {

    private static final Random RANDOM = new Random();

    // Weight multipliers for scoring candidate cards
    private static final double PRESTIGE_WEIGHT  = 3.0;
    private static final double BONUS_WEIGHT      = 1.5;
    private static final double AFFORDABILITY_WEIGHT = 2.0;

    /**
     * Main entry point — decides and executes one full turn action for the computer.
     * Returns a human-readable description of what it did.
     */
    public String takeTurn(Player player, Game game) {
        // 1. Try to purchase any affordable card (best value first)
        String purchaseResult = tryPurchase(player, game);
        if (purchaseResult != null) return purchaseResult;

        // 2. Try to reserve a high-value target card if hand not full
        String reserveResult = tryReserve(player, game);
        if (reserveResult != null) return reserveResult;

        // 3. Take tokens toward the best target card
        String tokenResult = tryTakeTokens(player, game);
        if (tokenResult != null) return tokenResult;

        // 4. Absolute fallback: take any 3 available tokens
        return fallbackTakeTokens(player, game);
    }

    // -------------------------------------------------------------------------
    // Action 1: Purchase
    // -------------------------------------------------------------------------

    private String tryPurchase(Player player, Game game) {
        List<DevelopmentCard> candidates = new ArrayList<>();

        // Face-up cards
        for (int level = 1; level <= 3; level++) {
            for (DevelopmentCard card : game.getBoard().getFaceUpCards(level)) {
                if (card != null && player.canAfford(card)) candidates.add(card);
            }
        }

        // Reserved cards
        for (DevelopmentCard card : player.getReservedCards()) {
            if (player.canAfford(card)) candidates.add(card);
        }

        if (candidates.isEmpty()) return null;

        // Pick best by score
        DevelopmentCard best = scoreCards(candidates, player, game).get(0);

        boolean fromReserved = player.getReservedCards().contains(best);
        boolean success = fromReserved
                ? game.purchaseReservedCard(player, best)
                : game.purchaseFaceUpCard(player, best);

        if (!success) return null;

        return String.format("purchases a Level %d card (+%d bonus %s, +%d pts)",
                best.getLevel(),
                1, best.getBonus(),
                best.getPrestigePoints());
    }

    // -------------------------------------------------------------------------
    // Action 2: Reserve
    // -------------------------------------------------------------------------

    private String tryReserve(Player player, Game game) {
        if (player.getReservedCards().size() >= Player.MAX_RESERVED_CARDS) return null;

        // Find the highest-scoring unaffordable face-up card to target
        List<DevelopmentCard> allFaceUp = new ArrayList<>();
        for (int level = 1; level <= 3; level++) {
            for (DevelopmentCard card : game.getBoard().getFaceUpCards(level)) {
                if (card != null && !player.canAfford(card)) allFaceUp.add(card);
            }
        }

        if (allFaceUp.isEmpty()) return null;

        // Only reserve if the best card has substantial value (2+ prestige or level 3)
        List<DevelopmentCard> scored = scoreCards(allFaceUp, player, game);
        DevelopmentCard target = scored.get(0);

        if (target.getPrestigePoints() < 2 && target.getLevel() < 3) return null;

        boolean success = game.reserveFaceUpCard(player, target);
        if (!success) return null;

        return String.format("reserves a Level %d card (%d pts, %s bonus)%s",
                target.getLevel(), target.getPrestigePoints(), target.getBonus(),
                player.getTokens().getOrDefault(GemColor.GOLD, 0) > 0 ? " and takes a gold token" : "");
    }

    // -------------------------------------------------------------------------
    // Action 3: Take tokens
    // -------------------------------------------------------------------------

    private String tryTakeTokens(Player player, Game game) {
        // Find the best target card (highest-scored unaffordable card)
        DevelopmentCard target = findBestTarget(player, game);
        if (target == null) return null;

        // Calculate which colors we still need for that card
        Map<GemColor, Integer> deficit = calculateDeficit(player, target);
        if (deficit.isEmpty()) return null;

        GameBoard board = game.getBoard();

        // Build a sorted list of needed colors (most needed first)
        List<GemColor> needed = new ArrayList<>(deficit.keySet());
        needed.sort(Comparator.comparingInt(c -> -deficit.get(c)));

        // Try take-2 first if we need 2+ of a color and 4+ are available
        for (GemColor color : needed) {
            if (deficit.getOrDefault(color, 0) >= 2
                    && board.getAvailableTokens(color) >= 4
                    && player.getTokenCount() <= Player.MAX_TOKENS - 2) {
                boolean ok = game.takeTwoSameTokens(player, color);
                if (ok) return "takes 2x " + colorName(color) + " tokens";
            }
        }

        // Try take-3-different from most-needed colors available on the board
        List<GemColor> available = new ArrayList<>();
        for (GemColor color : needed) {
            if (board.getAvailableTokens(color) >= 1) available.add(color);
        }

        // Pad with any available color if we have fewer than 3 needed
        if (available.size() < 3) {
            for (GemColor color : GemColor.gemColors()) {
                if (!available.contains(color) && board.getAvailableTokens(color) >= 1) {
                    available.add(color);
                    if (available.size() == 3) break;
                }
            }
        }

        if (available.size() >= 3) {
            List<GemColor> pick = available.subList(0, 3);
            boolean ok = game.takeThreeDifferentTokens(player, new ArrayList<>(pick));
            if (ok) return String.format("takes 1x %s, 1x %s, 1x %s",
                    colorName(pick.get(0)), colorName(pick.get(1)), colorName(pick.get(2)));
        }

        return null;
    }

    private String fallbackTakeTokens(Player player, Game game) {
        GameBoard board = game.getBoard();
        List<GemColor> available = new ArrayList<>();
        for (GemColor color : GemColor.gemColors()) {
            if (board.getAvailableTokens(color) >= 1) available.add(color);
        }

        Collections.shuffle(available, RANDOM);

        if (available.size() >= 3) {
            List<GemColor> pick = available.subList(0, 3);
            game.takeThreeDifferentTokens(player, new ArrayList<>(pick));
            return String.format("takes 1x %s, 1x %s, 1x %s (fallback)",
                    colorName(pick.get(0)), colorName(pick.get(1)), colorName(pick.get(2)));
        }

        if (available.size() >= 1) {
            GemColor pick = available.get(0);
            game.takeThreeDifferentTokens(player, List.of(pick));
            return "takes 1x " + colorName(pick) + " (only option)";
        }

        return "skips turn (no tokens available)";
    }

    // -------------------------------------------------------------------------
    // Token Discard (called by GameLoop when AI exceeds 10 tokens)
    // -------------------------------------------------------------------------

    /**
     * Returns the color of one token the AI should discard.
     * Strategy: discard the color it has the most of and needs least.
     */
    public GemColor chooseTokenToDiscard(Player player, Game game) {
        DevelopmentCard target = findBestTarget(player, game);
        Map<GemColor, Integer> tokens = player.getTokens();
        Map<GemColor, Integer> deficit = target != null
                ? calculateDeficit(player, target)
                : new EnumMap<>(GemColor.class);

        // Score each color: (amount held) - (deficit needed) — discard highest scorer
        GemColor worst = null;
        int worstScore = Integer.MIN_VALUE;

        for (GemColor color : GemColor.gemColors()) {
            int held = tokens.getOrDefault(color, 0);
            if (held == 0) continue;
            int need = deficit.getOrDefault(color, 0);
            int score = held - need;
            if (score > worstScore) {
                worstScore = score;
                worst = color;
            }
        }

        // Only discard gold as a last resort
        if (worst == null) worst = GemColor.GOLD;
        return worst;
    }

    // -------------------------------------------------------------------------
    // Noble choice
    // -------------------------------------------------------------------------

    /**
     * When multiple nobles are available, pick the one requiring the fewest
     * additional bonuses to qualify for other nobles on the board (i.e., pick
     * the one that doesn't block future noble collection). In practice just pick
     * the first (they're all 3 pts, so it rarely matters).
     */
    public NobleTile chooseNoble(List<NobleTile> qualifying) {
        return qualifying.get(0);
    }

    // -------------------------------------------------------------------------
    // Scoring helpers
    // -------------------------------------------------------------------------

    /**
     * Scores and sorts cards best-first.
     * Factors: prestige points, bonus color value, and closeness to affordable.
     */
    private List<DevelopmentCard> scoreCards(List<DevelopmentCard> cards,
                                              Player player, Game game) {
        Map<GemColor, Integer> bonuses = player.getBonuses();
        Map<GemColor, Integer> tokens  = player.getTokens();

        List<DevelopmentCard> sorted = new ArrayList<>(cards);
        sorted.sort((a, b) -> Double.compare(
                scoreCard(b, player, bonuses, tokens, game),
                scoreCard(a, player, bonuses, tokens, game)));
        return sorted;
    }

    private double scoreCard(DevelopmentCard card, Player player,
                              Map<GemColor, Integer> bonuses,
                              Map<GemColor, Integer> tokens,
                              Game game) {
        double score = 0;

        // Prestige points are king
        score += card.getPrestigePoints() * PRESTIGE_WEIGHT;

        // Bonus color value: more valuable if many nobles need it
        int nobleNeed = 0;
        for (NobleTile noble : game.getBoard().getNobleTiles()) {
            nobleNeed += noble.getRequirements().getOrDefault(card.getBonus(), 0);
        }
        score += nobleNeed * BONUS_WEIGHT;

        // Affordability: how close can we afford it?
        Map<GemColor, Integer> deficit = calculateDeficit(player, card);
        int totalDeficit = deficit.values().stream().mapToInt(Integer::intValue).sum();
        score -= totalDeficit * AFFORDABILITY_WEIGHT;

        // Level bonus (higher level cards are generally better)
        score += card.getLevel() * 0.5;

        return score;
    }

    /**
     * Returns the target card (highest-scored face-up or reserved card that
     * the player can't yet afford).
     */
    private DevelopmentCard findBestTarget(Player player, Game game) {
        List<DevelopmentCard> candidates = new ArrayList<>();
        for (int level = 1; level <= 3; level++) {
            for (DevelopmentCard card : game.getBoard().getFaceUpCards(level)) {
                if (card != null) candidates.add(card);
            }
        }
        candidates.addAll(player.getReservedCards());
        if (candidates.isEmpty()) return null;
        return scoreCards(candidates, player, game).get(0);
    }

    /**
     * Calculates how many more tokens of each color are needed to buy the card,
     * after applying current bonuses and tokens already held.
     */
    private Map<GemColor, Integer> calculateDeficit(Player player, DevelopmentCard card) {
        Map<GemColor, Integer> bonuses = player.getBonuses();
        Map<GemColor, Integer> tokens  = player.getTokens();
        Map<GemColor, Integer> deficit = new EnumMap<>(GemColor.class);

        for (Map.Entry<GemColor, Integer> entry : card.getCost().entrySet()) {
            GemColor color = entry.getKey();
            int required  = entry.getValue();
            int bonus     = bonuses.getOrDefault(color, 0);
            int held      = tokens.getOrDefault(color, 0);
            int gold      = tokens.getOrDefault(GemColor.GOLD, 0);

            int still = Math.max(0, required - bonus - held);
            if (still > 0) {
                // Subtract jokers we have
                still = Math.max(0, still - gold);
                if (still > 0) deficit.put(color, still);
            }
        }
        return deficit;
    }

    private String colorName(GemColor color) {
        switch (color) {
            case DIAMOND:  return "White";
            case SAPPHIRE: return "Blue";
            case EMERALD:  return "Green";
            case RUBY:     return "Red";
            case ONYX:     return "Black";
            case GOLD:     return "Gold";
            default:       return color.toString();
        }
    }
}
