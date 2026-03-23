package src.splendor;

import java.util.List;
import java.util.Map;

/**
 * Handles all console output for the game.
 * Keeps display logic entirely separate from game logic.
 */
public class GameRenderer {

    // ANSI color codes
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String DIM    = "\u001B[2m";

    private static final String WHITE  = "\u001B[97m";
    private static final String BLUE   = "\u001B[94m";
    private static final String GREEN  = "\u001B[92m";
    private static final String RED    = "\u001B[91m";
    private static final String BLACK  = "\u001B[90m";
    private static final String YELLOW = "\u001B[93m";
    private static final String CYAN   = "\u001B[96m";
    private static final String PURPLE = "\u001B[95m";

    private static final int CARD_WIDTH = 28;

    // -------------------------------------------------------------------------
    // Board Display
    // -------------------------------------------------------------------------

    public void renderBoard(Game game) {
        GameBoard board = game.getBoard();
        System.out.println();
        printDivider("═", 72);
        System.out.println(BOLD + centerText("B O A R D", 72) + RESET);
        printDivider("═", 72);

        renderTokenSupply(board);
        renderNobles(board);
        System.out.println();
        renderCards(board);
        printDivider("─", 72);
    }

    private void renderTokenSupply(GameBoard board) {
        System.out.println(BOLD + "\n  Token Supply:" + RESET);
        System.out.print("  ");
        for (GemColor color : GemColor.gemColors()) {
            int count = board.getAvailableTokens(color);
            System.out.printf("  %s%s%-3s%s:%s%2d%s",
                    BOLD, gemColor(color), gemSymbol(color), RESET,
                    gemColor(color), count, RESET);
        }
        int gold = board.getAvailableTokens(GemColor.GOLD);
        System.out.printf("  %s★ Gold%s:%2d%s\n", YELLOW + BOLD, RESET, gold, RESET);
    }

    private void renderNobles(GameBoard board) {
        List<NobleTile> nobles = board.getNobleTiles();
        if (nobles.isEmpty()) return;
        System.out.println(BOLD + "\n  Nobles:" + RESET);
        for (int i = 0; i < nobles.size(); i++) {
            NobleTile noble = nobles.get(i);
            System.out.printf("  [N%d] %s3pts %s  Requires: %s\n",
                    i + 1, PURPLE + BOLD, RESET, formatRequirements(noble.getRequirements()));
        }
    }

    private void renderCards(GameBoard board) {
        System.out.println(BOLD + "  Development Cards:" + RESET);
        for (int level = 3; level >= 1; level--) {
            DevelopmentCard[] cards = board.getFaceUpCards(level);
            int remaining = board.getDeck(level).size();
            System.out.printf("\n  %sLevel %d%s  %s[%d in deck]%s\n",
                    BOLD, level, RESET, DIM, remaining, RESET);
            for (int i = 0; i < cards.length; i++) {
                if (cards[i] != null) {
                    System.out.printf("    %s[%d-%d]%s %s\n",
                            DIM, level, i + 1, RESET, formatCard(cards[i], true));
                } else {
                    System.out.printf("    %s[%d-%d]%s  (empty)\n", DIM, level, i + 1, RESET);
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Player Display
    // -------------------------------------------------------------------------

    public void renderPlayerStatus(Player player) {
        System.out.println();
        printDivider("─", 72);
        System.out.printf(BOLD + "  %s's Status" + RESET + "   %s%d prestige pts%s\n",
                player.getName(), CYAN + BOLD, player.getPrestigePoints(), RESET);
        printDivider("─", 72);

        // Tokens
        System.out.print("  Tokens: ");
        Map<GemColor, Integer> tokens = player.getTokens();
        for (GemColor color : GemColor.gemColors()) {
            int count = tokens.getOrDefault(color, 0);
            System.out.printf("%s%s:%d%s  ", gemColor(color) + BOLD, gemSymbol(color), count, RESET);
        }
        System.out.printf("%s★ Gold:%d%s\n",
                YELLOW + BOLD, tokens.getOrDefault(GemColor.GOLD, 0), RESET);

        // Bonuses from purchased cards
        System.out.print("  Bonuses: ");
        Map<GemColor, Integer> bonuses = player.getBonuses();
        boolean anyBonus = false;
        for (GemColor color : GemColor.gemColors()) {
            int b = bonuses.getOrDefault(color, 0);
            if (b > 0) {
                System.out.printf("%s%s+%d%s  ", gemColor(color) + BOLD, gemSymbol(color), b, RESET);
                anyBonus = true;
            }
        }
        if (!anyBonus) System.out.print(DIM + "none yet" + RESET);
        System.out.println();

        // Reserved cards
        List<DevelopmentCard> reserved = player.getReservedCards();
        if (!reserved.isEmpty()) {
            System.out.println("  Reserved cards:");
            for (int i = 0; i < reserved.size(); i++) {
                System.out.printf("    [R%d] %s\n", i + 1, formatCard(reserved.get(i), true));
            }
        }

        // Nobles
        List<NobleTile> nobles = player.getNobles();
        if (!nobles.isEmpty()) {
            System.out.print("  Nobles: ");
            for (NobleTile n : nobles) {
                System.out.printf("%s♦ +%dpts%s  ", PURPLE + BOLD, n.getPrestigePoints(), RESET);
            }
            System.out.println();
        }

        System.out.printf("  %sPurchased: %d cards%s   %sTotal tokens: %d/10%s\n",
                DIM, player.getPurchasedCards().size(), RESET,
                DIM, player.getTokenCount(), RESET);
    }

    public void renderAllPlayerScores(List<Player> players) {
        System.out.println(BOLD + "\n  All Players:" + RESET);
        for (Player p : players) {
            System.out.printf("    %-16s  %s%2d pts%s  (%d cards, %d nobles)\n",
                    p.getName(),
                    CYAN + BOLD, p.getPrestigePoints(), RESET,
                    p.getPurchasedCards().size(),
                    p.getNobles().size());
        }
    }

    // -------------------------------------------------------------------------
    // Turn Header
    // -------------------------------------------------------------------------

    public void renderTurnHeader(Player player, int turnNumber) {
        System.out.println();
        printDivider("═", 72);
        System.out.println(BOLD + GREEN
                + centerText("TURN " + turnNumber + " — " + player.getName().toUpperCase(), 72)
                + RESET);
        printDivider("═", 72);
    }

    public void renderActionMenu(Player player, GameBoard board) {
        System.out.println(BOLD + "\n  Choose an action:" + RESET);
        System.out.println("  1) Take 3 gem tokens of different colors");
        System.out.println("  2) Take 2 gem tokens of the same color");

        if (player.getReservedCards().size() < Player.MAX_RESERVED_CARDS) {
            System.out.println("  3) Reserve a card (+ take 1 gold if available)");
        } else {
            System.out.println(DIM + "  3) Reserve a card (hand full — max 3)" + RESET);
        }
        System.out.println("  4) Purchase a card");
        System.out.println("  5) View board again");
        System.out.println("  6) View my full status");
        System.out.print("\n  Enter choice: ");
    }

    // -------------------------------------------------------------------------
    // End of Game
    // -------------------------------------------------------------------------

    public void renderGameOver(Game game) {
        Player winner = game.getWinner();
        System.out.println();
        printDivider("═", 72);
        System.out.println(BOLD + YELLOW + centerText("G A M E   O V E R", 72) + RESET);
        printDivider("═", 72);
        System.out.println();

        List<Player> scoreboard = game.getScoreboard();
        System.out.println(BOLD + "  Final Scoreboard:" + RESET);
        System.out.println();
        for (int i = 0; i < scoreboard.size(); i++) {
            Player p = scoreboard.get(i);
            String medal = i == 0 ? YELLOW + "🥇" : i == 1 ? DIM + "🥈" : DIM + "🥉";
            System.out.printf("  %s  %-16s%s  %s%2d pts%s  (%d cards, %d nobles)\n",
                    medal, p.getName(), RESET,
                    CYAN + BOLD, p.getPrestigePoints(), RESET,
                    p.getPurchasedCards().size(),
                    p.getNobles().size());
        }

        System.out.println();
        if (winner != null) {
            System.out.println(BOLD + YELLOW
                    + centerText("★  " + winner.getName().toUpperCase() + " WINS!  ★", 72)
                    + RESET);
        }
        printDivider("═", 72);
    }

    // -------------------------------------------------------------------------
    // Noble Visit
    // -------------------------------------------------------------------------

    public void renderNobleVisit(Player player, NobleTile noble) {
        System.out.printf("\n  %s★ Noble Visit!%s %s received a noble worth %d prestige pts!%s\n",
                PURPLE + BOLD, RESET, player.getName(), noble.getPrestigePoints(), RESET);
    }

    public void renderMultipleNoblesChoice(Player player, List<NobleTile> qualifying) {
        System.out.printf("\n  %s★ Noble Visit!%s %s qualifies for multiple nobles — choose one:%s\n",
                PURPLE + BOLD, RESET, player.getName(), RESET);
        for (int i = 0; i < qualifying.size(); i++) {
            System.out.printf("    [%d] %s\n", i + 1,
                    formatRequirements(qualifying.get(i).getRequirements()) + " → +3 pts");
        }
    }

    // -------------------------------------------------------------------------
    // Final Round Warning
    // -------------------------------------------------------------------------

    public void renderFinalRoundWarning(Player trigger) {
        System.out.println();
        System.out.println(YELLOW + BOLD
                + "  ⚠  " + trigger.getName() + " has reached 15 prestige points!"
                + RESET);
        System.out.println(YELLOW
                + "     Complete the round so all players have the same number of turns."
                + RESET);
    }

    // -------------------------------------------------------------------------
    // Utility / Formatting
    // -------------------------------------------------------------------------

    public String formatCard(DevelopmentCard card, boolean showIndex) {
        String bonusStr = String.format("%s%s%s", gemColor(card.getBonus()) + BOLD,
                gemSymbol(card.getBonus()), RESET);
        String ptsStr = card.getPrestigePoints() > 0
                ? CYAN + BOLD + card.getPrestigePoints() + "pts" + RESET : "";
        String costStr = formatCost(card.getCost());
        return String.format("Lv%d %s %-5s  Cost: %s",
                card.getLevel(), bonusStr, ptsStr, costStr);
    }

    private String formatCost(Map<GemColor, Integer> cost) {
        if (cost.isEmpty()) return DIM + "free" + RESET;
        StringBuilder sb = new StringBuilder();
        for (GemColor color : GemColor.gemColors()) {
            int v = cost.getOrDefault(color, 0);
            if (v > 0) sb.append(gemColor(color) + BOLD)
                         .append(v).append(gemSymbol(color)).append(RESET).append(" ");
        }
        return sb.toString();
    }

    private String formatRequirements(Map<GemColor, Integer> req) {
        StringBuilder sb = new StringBuilder();
        for (GemColor color : GemColor.gemColors()) {
            int v = req.getOrDefault(color, 0);
            if (v > 0) sb.append(gemColor(color) + BOLD)
                         .append(v).append(gemSymbol(color)).append(RESET).append(" ");
        }
        return sb.toString();
    }

    public String gemSymbol(GemColor color) {
        switch (color) {
            case DIAMOND:  return "◆(W)";
            case SAPPHIRE: return "◆(U)";
            case EMERALD:  return "◆(G)";
            case RUBY:     return "◆(R)";
            case ONYX:     return "◆(B)";
            case GOLD:     return "★(Au)";
            default:       return "?";
        }
    }

    public String gemColor(GemColor color) {
        switch (color) {
            case DIAMOND:  return WHITE;
            case SAPPHIRE: return BLUE;
            case EMERALD:  return GREEN;
            case RUBY:     return RED;
            case ONYX:     return BLACK;
            case GOLD:     return YELLOW;
            default:       return RESET;
        }
    }

    public void printDivider(String ch, int width) {
        System.out.println(ch.repeat(width));
    }

    public void printError(String message) {
        System.out.println(RED + "  ✗ " + message + RESET);
    }

    public void printSuccess(String message) {
        System.out.println(GREEN + "  ✓ " + message + RESET);
    }

    public void printInfo(String message) {
        System.out.println(CYAN + "  ℹ " + message + RESET);
    }

    private String centerText(String text, int width) {
        int pad = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(pad) + text;
    }
}
