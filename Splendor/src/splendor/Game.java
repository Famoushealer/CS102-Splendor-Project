package splendor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Central game controller. Manages the game loop, validates actions,
 * and coordinates between players and the board.
 */
public class Game {

    public static final int PRESTIGE_TO_WIN = 15;

    private final List<Player> players;
    private final GameBoard board;
    private int currentPlayerIndex;
    private boolean gameOver;
    private boolean finalRoundTriggered;
    private int finalRoundStartIndex; // The player who triggered the final round

    public Game(List<Player> players, GameBoard board) {
        if (players == null || players.size() < 2 || players.size() > 4) {
            throw new IllegalArgumentException("Splendor requires 2–4 players.");
        }
        this.players = new ArrayList<>(players);
        this.board = board;
        this.gameOver = false;
        this.finalRoundTriggered = false;
        this.finalRoundStartIndex = -1;

        // Youngest player goes first (pre-sort assumed before passing in,
        // or sort here by age ascending)
        this.players.sort(Comparator.comparingInt(Player::getAge));
        this.currentPlayerIndex = 0;
    }

    // -------------------------------------------------------------------------
    // Game Loop
    // -------------------------------------------------------------------------

    /**
     * Advances to the next player. Triggers end-game logic when appropriate.
     * After the last player of the final round has gone, the game ends.
     */
    public void nextTurn() {
        if (gameOver) return;

        // Check if end-of-turn noble visits should be awarded
        checkNobleVisits(getCurrentPlayer());

        // Advance to next player
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();

        // If we've lapped back to the player who triggered the final round, game ends
        if (finalRoundTriggered && currentPlayerIndex == finalRoundStartIndex) {
            gameOver = true;
        }
    }

    /**
     * Should be called after a player's action. Checks if 15 pts has been reached
     * and, if so, begins the final round countdown.
     */
    public void checkWinConditionAfterTurn(Player player) {
        if (!finalRoundTriggered && player.getPrestigePoints() >= PRESTIGE_TO_WIN) {
            finalRoundTriggered = true;
            finalRoundStartIndex = currentPlayerIndex;
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    /**
     * ACTION: Take 3 tokens of different gem colors.
     * Returns false if the action is invalid.
     */
    public boolean takeThreeDifferentTokens(Player player, List<GemColor> colors) {
        if (colors.size() != 3) return false;
        // All colors must be different
        if (colors.stream().distinct().count() != 3) return false;
        // None can be GOLD
        if (colors.contains(GemColor.GOLD)) return false;

        // Check availability (at least 1 of each)
        for (GemColor color : colors) {
            if (board.getAvailableTokens(color) < 1) return false;
        }

        // Deduct from board, add to player
        for (GemColor color : colors) {
            board.removeTokens(color, 1);
            player.addToken(color, 1);
        }

        enforceTokenLimit(player);
        return true;
    }

    /**
     * ACTION: Take 2 tokens of the same gem color.
     * Only valid if at least 4 tokens of that color are available.
     * Returns false if the action is invalid.
     */
    public boolean takeTwoSameTokens(Player player, GemColor color) {
        if (color == GemColor.GOLD) return false;
        if (board.getAvailableTokens(color) < 4) return false;

        board.removeTokens(color, 2);
        player.addToken(color, 2);

        enforceTokenLimit(player);
        return true;
    }

    /**
     * ACTION: Reserve a face-up card from the board.
     * Player receives 1 gold token if available.
     * Returns false if the player already has 3 reserved cards or card not found.
     */
    public boolean reserveFaceUpCard(Player player, DevelopmentCard card) {
        if (!board.isFaceUp(card)) return false;
        if (!player.reserveCard(card)) return false; // Already has 3 reserved

        board.removeAndReplaceCard(card);
        giveGoldIfAvailable(player);

        enforceTokenLimit(player);
        return true;
    }

    /**
     * ACTION: Reserve a blind card from the top of a deck.
     * Player receives 1 gold token if available.
     * Returns false if the deck is empty or player already has 3 reserved cards.
     */
    public boolean reserveBlindCard(Player player, int level) {
        DevelopmentCard card = board.drawFromDeck(level);
        if (card == null) return false;
        if (!player.reserveCard(card)) {
            // Can't reserve — put it back? By rule this shouldn't happen if UI is correct.
            // For safety, we just return false; caller should validate first.
            return false;
        }

        giveGoldIfAvailable(player);
        enforceTokenLimit(player);
        return true;
    }

    /**
     * ACTION: Purchase a face-up card from the board.
     * Returns false if the player can't afford it or the card isn't on the board.
     */
    public boolean purchaseFaceUpCard(Player player, DevelopmentCard card) {
        if (!board.isFaceUp(card)) return false;
        if (!player.canAfford(card)) return false;

        Map<GemColor, Integer> payment = player.calculateCost(card);
        player.purchaseCard(card, false);

        // Return spent tokens to board
        returnPaymentToBoard(payment);
        board.removeAndReplaceCard(card);

        checkWinConditionAfterTurn(player);
        return true;
    }

    /**
     * ACTION: Purchase a previously reserved card from the player's hand.
     * Returns false if the player can't afford it or doesn't have the card reserved.
     */
    public boolean purchaseReservedCard(Player player, DevelopmentCard card) {
        if (!player.getReservedCards().contains(card)) return false;
        if (!player.canAfford(card)) return false;

        Map<GemColor, Integer> payment = player.calculateCost(card);
        player.purchaseCard(card, true);

        // Return spent tokens to board
        returnPaymentToBoard(payment);

        checkWinConditionAfterTurn(player);
        return true;
    }

    // -------------------------------------------------------------------------
    // Noble Visits
    // -------------------------------------------------------------------------

    /**
     * Checks if the player qualifies for any noble visits at end of turn.
     * If multiple nobles qualify, the player must choose one (passed as parameter).
     * This overload auto-assigns if only one qualifies.
     */
    public void checkNobleVisits(Player player) {
        List<NobleTile> qualifying = getQualifyingNobles(player);
        if (qualifying.isEmpty()) return;

        // If exactly one qualifies, auto-award it
        if (qualifying.size() == 1) {
            awardNoble(player, qualifying.get(0));
        }
        // If multiple qualify, the game/UI layer must call chooseNoble()
        // This is left to the caller to handle — see chooseNoble() below.
    }

    /**
     * Awards a specific noble to a player. Called when player must choose.
     */
    public boolean chooseNoble(Player player, NobleTile tile) {
        List<NobleTile> qualifying = getQualifyingNobles(player);
        if (!qualifying.contains(tile)) return false;
        awardNoble(player, tile);
        return true;
    }

    private void awardNoble(Player player, NobleTile tile) {
        board.removeNoble(tile);
        player.receiveNoble(tile);
    }

    public List<NobleTile> getQualifyingNobles(Player player) {
        Map<GemColor, Integer> bonuses = player.getBonuses();
        List<NobleTile> qualifying = new ArrayList<>();
        for (NobleTile tile : board.getNobleTiles()) {
            if (tile.canVisit(bonuses)) {
                qualifying.add(tile);
            }
        }
        return qualifying;
    }

    // -------------------------------------------------------------------------
    // End of Game
    // -------------------------------------------------------------------------

    /**
     * Determines the winner after the game is over.
     * Tiebreaker: fewest purchased development cards wins.
     */
    public Player getWinner() {
        if (!gameOver) return null;
        return players.stream()
                .max(Comparator
                        .comparingInt(Player::getPrestigePoints)
                        .thenComparing(Comparator.comparingInt(
                                (Player p) -> p.getPurchasedCards().size()).reversed()))
                .orElse(null);
    }

    /**
     * Returns all players sorted by prestige points (descending) for a scoreboard.
     */
    public List<Player> getScoreboard() {
        List<Player> sorted = new ArrayList<>(players);
        sorted.sort(Comparator
                .comparingInt(Player::getPrestigePoints).reversed()
                .thenComparingInt(p -> p.getPurchasedCards().size()));
        return sorted;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Enforces the 10-token limit. If a player exceeds it, they must return tokens.
     * In a real game the player chooses which to return; here we return excess greedily
     * (non-gold first, to keep jokers). A real UI would prompt the player.
     */
    private void enforceTokenLimit(Player player) {
        while (player.getTokenCount() > Player.MAX_TOKENS) {
            Map<GemColor, Integer> tokens = player.getTokens();
            for (GemColor color : GemColor.gemColors()) {
                if (tokens.getOrDefault(color, 0) > 0 && player.getTokenCount() > Player.MAX_TOKENS) {
                    player.removeToken(color, 1);
                    board.addTokens(color, 1);
                }
            }
        }
    }

    /**
     * Gives the player 1 gold (joker) token if any remain on the board.
     */
    private void giveGoldIfAvailable(Player player) {
        if (board.getAvailableTokens(GemColor.GOLD) > 0) {
            board.removeTokens(GemColor.GOLD, 1);
            player.addToken(GemColor.GOLD, 1);
        }
    }

    /**
     * Returns spent tokens (from a card purchase) back to the board supply.
     */
    private void returnPaymentToBoard(Map<GemColor, Integer> payment) {
        for (Map.Entry<GemColor, Integer> entry : payment.entrySet()) {
            board.addTokens(entry.getKey(), entry.getValue());
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public GameBoard getBoard() {
        return board;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public boolean isFinalRoundTriggered() {
        return finalRoundTriggered;
    }
}
