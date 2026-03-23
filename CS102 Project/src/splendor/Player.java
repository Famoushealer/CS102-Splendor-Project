package src.splendor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Player {

    public static final int MAX_TOKENS = 10;
    public static final int MAX_RESERVED_CARDS = 3;

    private final String name;
    private final int age;
    private final PlayerType type;

    // Tokens held by the player: GemColor -> count (includes GOLD jokers)
    private final Map<GemColor, Integer> tokens;

    private final List<DevelopmentCard> purchasedCards;
    private final List<DevelopmentCard> reservedCards;
    private final List<NobleTile> nobles;

    public Player(String name, int age) {
        this(name, age, PlayerType.HUMAN);
    }

    public Player(String name, int age, PlayerType type) {
        this.name = name;
        this.age = age;
        this.type = type;
        this.tokens = new EnumMap<>(GemColor.class);
        for (GemColor color : GemColor.values()) {
            this.tokens.put(color, 0);
        }
        this.purchasedCards = new ArrayList<>();
        this.reservedCards = new ArrayList<>();
        this.nobles = new ArrayList<>();
    }

    // -------------------------------------------------------------------------
    // Prestige & Bonuses
    // -------------------------------------------------------------------------

    /**
     * Total prestige points = points from purchased cards + points from nobles.
     */
    public int getPrestigePoints() {
        int total = 0;
        for (DevelopmentCard card : purchasedCards) {
            total += card.getPrestigePoints();
        }
        for (NobleTile noble : nobles) {
            total += noble.getPrestigePoints();
        }
        return total;
    }

    /**
     * Bonuses come from the color of each purchased development card.
     * Returns a map of GemColor -> count of that bonus.
     */
    public Map<GemColor, Integer> getBonuses() {
        Map<GemColor, Integer> bonuses = new EnumMap<>(GemColor.class);
        for (GemColor color : GemColor.gemColors()) {
            bonuses.put(color, 0);
        }
        for (DevelopmentCard card : purchasedCards) {
            GemColor bonus = card.getBonus();
            bonuses.put(bonus, bonuses.getOrDefault(bonus, 0) + 1);
        }
        return bonuses;
    }

    // -------------------------------------------------------------------------
    // Token Management
    // -------------------------------------------------------------------------

    public int getTokenCount() {
        int total = 0;
        for (int count : tokens.values()) {
            total += count;
        }
        return total;
    }

    public Map<GemColor, Integer> getTokens() {
        return new EnumMap<>(tokens);
    }

    /**
     * Adds a single token of the given color to the player's supply.
     * Caller must ensure the 10-token limit is enforced before/after.
     */
    public void addToken(GemColor color, int amount) {
        tokens.put(color, tokens.getOrDefault(color, 0) + amount);
    }

    /**
     * Removes tokens from the player's supply.
     * Throws IllegalArgumentException if the player doesn't have enough.
     */
    public void removeToken(GemColor color, int amount) {
        int current = tokens.getOrDefault(color, 0);
        if (current < amount) {
            throw new IllegalArgumentException(
                    String.format("Player %s does not have %d %s tokens (has %d).",
                            name, amount, color, current));
        }
        tokens.put(color, current - amount);
    }

    // -------------------------------------------------------------------------
    // Card Management
    // -------------------------------------------------------------------------

    /**
     * Reserves a card and places it in the player's hand.
     * Returns false if the player already has 3 reserved cards.
     */
    public boolean reserveCard(DevelopmentCard card) {
        if (reservedCards.size() >= MAX_RESERVED_CARDS) {
            return false;
        }
        reservedCards.add(card);
        return true;
    }

    /**
     * Attempts to purchase a card (either face-up or from reserved hand).
     * Deducts tokens from this player. Gold jokers fill any remaining cost.
     * Returns true on success, false if the player cannot afford it.
     *
     * @param card         The card to purchase.
     * @param fromReserved Whether the card is being taken from the reserved hand.
     */
    public boolean purchaseCard(DevelopmentCard card, boolean fromReserved) {
        if (!canAfford(card)) {
            return false;
        }

        Map<GemColor, Integer> payment = calculateCost(card);

        // Deduct tokens
        for (Map.Entry<GemColor, Integer> entry : payment.entrySet()) {
            removeToken(entry.getKey(), entry.getValue());
        }

        if (fromReserved) {
            reservedCards.remove(card);
        }

        purchasedCards.add(card);
        return true;
    }

    /**
     * Determines whether the player can afford a given card,
     * taking bonuses and gold jokers into account.
     */
    public boolean canAfford(DevelopmentCard card) {
        Map<GemColor, Integer> bonuses = getBonuses();
        int goldNeeded = 0;

        for (Map.Entry<GemColor, Integer> entry : card.getCost().entrySet()) {
            GemColor color = entry.getKey();
            int required = entry.getValue();
            int bonus = bonuses.getOrDefault(color, 0);
            int available = tokens.getOrDefault(color, 0);

            int remaining = required - bonus;
            if (remaining <= 0) continue;

            int deficit = remaining - available;
            if (deficit > 0) {
                goldNeeded += deficit;
            }
        }

        return goldNeeded <= tokens.getOrDefault(GemColor.GOLD, 0);
    }

    /**
     * Calculates the actual tokens the player must spend to buy a card,
     * after applying bonuses and substituting gold jokers for any shortfall.
     *
     * @return A map of GemColor -> tokens to spend (including GOLD jokers used).
     */
    public Map<GemColor, Integer> calculateCost(DevelopmentCard card) {
        Map<GemColor, Integer> bonuses = getBonuses();
        Map<GemColor, Integer> payment = new EnumMap<>(GemColor.class);
        int goldUsed = 0;

        for (Map.Entry<GemColor, Integer> entry : card.getCost().entrySet()) {
            GemColor color = entry.getKey();
            int required = entry.getValue();
            int bonus = bonuses.getOrDefault(color, 0);
            int remaining = Math.max(0, required - bonus);
            int available = tokens.getOrDefault(color, 0);

            int tokensPaid = Math.min(remaining, available);
            int jokersPaid = remaining - tokensPaid;

            if (tokensPaid > 0) payment.put(color, tokensPaid);
            goldUsed += jokersPaid;
        }

        if (goldUsed > 0) {
            payment.put(GemColor.GOLD, goldUsed);
        }

        return payment;
    }

    // -------------------------------------------------------------------------
    // Noble Management
    // -------------------------------------------------------------------------

    public void receiveNoble(NobleTile tile) {
        nobles.add(tile);
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public String getName() { return name; }
    public int getAge() { return age; }
    public PlayerType getType() { return type; }
    public boolean isComputer() { return type == PlayerType.COMPUTER; }
    public List<DevelopmentCard> getPurchasedCards() { return new ArrayList<>(purchasedCards); }
    public List<DevelopmentCard> getReservedCards() { return new ArrayList<>(reservedCards); }
    public List<NobleTile> getNobles() { return new ArrayList<>(nobles); }

    @Override
    public String toString() {
        return String.format("Player[name=%s, pts=%d, tokens=%d, purchased=%d, reserved=%d, nobles=%d]",
                name, getPrestigePoints(), getTokenCount(),
                purchasedCards.size(), reservedCards.size(), nobles.size());
    }
}
