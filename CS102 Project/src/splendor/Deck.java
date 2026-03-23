package src.splendor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {

    private final int level;
    private final List<DevelopmentCard> cards;

    public Deck(int level, List<DevelopmentCard> cards) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Deck level must be 1, 2, or 3.");
        }
        this.level = level;
        this.cards = new ArrayList<>(cards);
    }

    /**
     * Shuffles the deck randomly.
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Draws (removes and returns) the top card from the deck.
     *
     * @return The top DevelopmentCard, or null if the deck is empty.
     */
    public DevelopmentCard draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(cards.size() - 1);
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public int getLevel() {
        return level;
    }

    @Override
    public String toString() {
        return String.format("Deck[level=%d, remaining=%d]", level, cards.size());
    }
}
