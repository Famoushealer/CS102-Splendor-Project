package src.splendor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Represents the shared game board: decks, face-up cards, nobles, and the token supply.
 */
public class GameBoard {

    public static final int FACE_UP_CARDS_PER_LEVEL = 4;
    public static final int NUM_LEVELS = 3;

    // One deck per level (index 0 = level 1, index 1 = level 2, index 2 = level 3)
    private final Deck[] decks;

    // faceUpCards[level-1][position 0-3]
    private final DevelopmentCard[][] faceUpCards;

    private final List<NobleTile> nobleTiles;

    // Shared token supply on the table
    private final Map<GemColor, Integer> tokenSupply;

    public GameBoard(Deck[] decks, List<NobleTile> nobleTiles, int playerCount) {
        if (decks.length != NUM_LEVELS) {
            throw new IllegalArgumentException("Exactly 3 decks required (one per level).");
        }
        this.decks = decks;
        this.nobleTiles = new ArrayList<>(nobleTiles);
        this.faceUpCards = new DevelopmentCard[NUM_LEVELS][FACE_UP_CARDS_PER_LEVEL];
        this.tokenSupply = new EnumMap<>(GemColor.class);

        initTokenSupply(playerCount);
        revealInitialCards();
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    /**
     * Sets starting token counts based on player count per the rulebook:
     * 2 players: 4 of each gem, 3 players: 5, 4 players: 7. Gold always = 5.
     */
    private void initTokenSupply(int playerCount) {
        int gemCount;
        switch (playerCount) {
            case 2: gemCount = 4; break;
            case 3: gemCount = 5; break;
            default: gemCount = 7; break;
        }
        for (GemColor color : GemColor.gemColors()) {
            tokenSupply.put(color, gemCount);
        }
        tokenSupply.put(GemColor.GOLD, 5);
    }

    /**
     * Reveals 4 cards from each deck to fill the face-up card grid.
     */
    private void revealInitialCards() {
        for (int level = 1; level <= NUM_LEVELS; level++) {
            for (int pos = 0; pos < FACE_UP_CARDS_PER_LEVEL; pos++) {
                faceUpCards[level - 1][pos] = decks[level - 1].draw();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Card Operations
    // -------------------------------------------------------------------------

    /**
     * Replaces the card at a given position with a new one from the deck.
     * If the deck is empty, the slot remains null (empty space stays empty).
     *
     * @param level    Card level (1–3)
     * @param position Slot index (0–3)
     */
    public void replaceCard(int level, int position) {
        validateLevel(level);
        faceUpCards[level - 1][position] = decks[level - 1].draw(); // returns null if empty
    }

    /**
     * Removes a specific face-up card (when purchased or reserved) and replaces it.
     * Returns true if found and removed, false otherwise.
     */
    public boolean removeAndReplaceCard(DevelopmentCard card) {
        for (int level = 1; level <= NUM_LEVELS; level++) {
            for (int pos = 0; pos < FACE_UP_CARDS_PER_LEVEL; pos++) {
                if (card.equals(faceUpCards[level - 1][pos])) {
                    replaceCard(level, pos);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Draws a blind card from the top of a deck (for blind-reserve action).
     * Returns null if the deck is empty.
     */
    public DevelopmentCard drawFromDeck(int level) {
        validateLevel(level);
        return decks[level - 1].draw();
    }

    /**
     * Returns the face-up cards for a given level (may contain nulls for empty slots).
     */
    public DevelopmentCard[] getFaceUpCards(int level) {
        validateLevel(level);
        return faceUpCards[level - 1].clone();
    }

    /**
     * Checks whether a card is currently face-up on the board.
     */
    public boolean isFaceUp(DevelopmentCard card) {
        for (int level = 1; level <= NUM_LEVELS; level++) {
            for (DevelopmentCard c : faceUpCards[level - 1]) {
                if (card.equals(c)) return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Token Operations
    // -------------------------------------------------------------------------

    /**
     * Returns the number of tokens currently available for a given color.
     */
    public int getAvailableTokens(GemColor color) {
        return tokenSupply.getOrDefault(color, 0);
    }

    public Map<GemColor, Integer> getTokenSupply() {
        return new EnumMap<>(tokenSupply);
    }

    /**
     * Removes tokens from the supply. Returns false if not enough tokens exist.
     */
    public boolean removeTokens(GemColor color, int amount) {
        int current = tokenSupply.getOrDefault(color, 0);
        if (current < amount) return false;
        tokenSupply.put(color, current - amount);
        return true;
    }

    /**
     * Returns tokens to the supply (e.g., when a player spends them to buy a card).
     */
    public void addTokens(GemColor color, int amount) {
        tokenSupply.put(color, tokenSupply.getOrDefault(color, 0) + amount);
    }

    // -------------------------------------------------------------------------
    // Noble Operations
    // -------------------------------------------------------------------------

    public List<NobleTile> getNobleTiles() {
        return new ArrayList<>(nobleTiles);
    }

    /**
     * Removes a noble tile from the board (when a player claims it).
     */
    public boolean removeNoble(NobleTile tile) {
        return nobleTiles.remove(tile);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void validateLevel(int level) {
        if (level < 1 || level > NUM_LEVELS) {
            throw new IllegalArgumentException("Level must be between 1 and 3.");
        }
    }

    public Deck getDeck(int level) {
        validateLevel(level);
        return decks[level - 1];
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("GameBoard:\n");
        sb.append("  Token Supply: ").append(tokenSupply).append("\n");
        for (int level = 1; level <= NUM_LEVELS; level++) {
            sb.append("  Level ").append(level).append(" face-up: ");
            for (DevelopmentCard c : faceUpCards[level - 1]) {
                sb.append(c != null ? c.getId() : "EMPTY").append(" ");
            }
            sb.append("\n");
        }
        sb.append("  Nobles: ").append(nobleTiles.size());
        return sb.toString();
    }
}
