package src.splendor;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Drives the full interactive console game loop.
 * Human players get input prompts; computer players run through ComputerPlayer AI.
 */
public class GameLoop {

    private final Game game;
    private final GameRenderer renderer;
    private final Scanner scanner;
    private final ComputerPlayer ai;
    private int turnNumber = 1;
    private boolean finalRoundAnnounced = false;

    // Pause time (ms) after printing each AI action so humans can read it
    private static final long AI_PAUSE_MS = 1200;

    public GameLoop(Game game, Scanner scanner) {
        this.game = game;
        this.renderer = new GameRenderer();
        this.scanner = scanner;
        this.ai = new ComputerPlayer();
    }

    // -------------------------------------------------------------------------
    // Main Loop
    // -------------------------------------------------------------------------

    public void run() {
        renderer.renderBoard(game);

        while (!game.isGameOver()) {
            Player current = game.getCurrentPlayer();
            renderer.renderTurnHeader(current, turnNumber);

            if (current.isComputer()) {
                runComputerTurn(current);
            } else {
                renderer.renderPlayerStatus(current);
                runHumanTurn(current);
            }

            // Noble visits at end of turn
            handleNobleVisits(current);

            // Final round warning (only once)
            if (game.isFinalRoundTriggered() && !finalRoundAnnounced) {
                renderer.renderFinalRoundWarning(current);
                finalRoundAnnounced = true;
            }

            renderer.renderAllPlayerScores(game.getPlayers());

            game.nextTurn();
            turnNumber++;
        }

        renderer.renderGameOver(game);
    }

    // -------------------------------------------------------------------------
    // Computer Turn
    // -------------------------------------------------------------------------

    private void runComputerTurn(Player player) {
        renderer.renderPlayerStatus(player);
        System.out.println();
        renderer.printInfo(player.getName() + " (CPU) is thinking...");
        pause(AI_PAUSE_MS);

        String action = ai.takeTurn(player, game);

        // Handle token discard if AI went over 10
        while (player.getTokenCount() > Player.MAX_TOKENS) {
            GemColor discard = ai.chooseTokenToDiscard(player, game);
            player.removeToken(discard, 1);
            game.getBoard().addTokens(discard, 1);
            renderer.printInfo(player.getName() + " (CPU) returns 1x " + discard + " token.");
            pause(600);
        }

        renderer.printSuccess(player.getName() + " (CPU) " + action);
        pause(AI_PAUSE_MS);
    }

    // -------------------------------------------------------------------------
    // Human Turn
    // -------------------------------------------------------------------------

    private void runHumanTurn(Player player) {
        boolean actionTaken = false;
        while (!actionTaken) {
            renderer.renderActionMenu(player, game.getBoard());
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": actionTaken = handleTakeThreeDifferent(player); break;
                case "2": actionTaken = handleTakeTwoSame(player);        break;
                case "3": actionTaken = handleReserveCard(player);        break;
                case "4": actionTaken = handlePurchaseCard(player);       break;
                case "5": renderer.renderBoard(game);                     break;
                case "6": renderer.renderPlayerStatus(player);            break;
                default:  renderer.printError("Invalid choice. Enter 1–6.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Action 1: Take 3 different tokens
    // -------------------------------------------------------------------------

    private boolean handleTakeThreeDifferent(Player player) {
        System.out.println();
        System.out.println("  Take 3 gem tokens of DIFFERENT colors.");
        System.out.println("  Available: " + formatAvailableGems());
        System.out.println("  Colors: W=White/Diamond  U=Blue/Sapphire  G=Green/Emerald");
        System.out.println("          R=Red/Ruby        B=Black/Onyx");
        System.out.print("  Enter 3 colors (e.g. W U G): ");

        String line = scanner.nextLine().trim().toUpperCase();
        String[] parts = line.split("\\s+");

        if (parts.length != 3) {
            renderer.printError("Please enter exactly 3 color codes separated by spaces.");
            return false;
        }

        List<GemColor> colors = new ArrayList<>();
        for (String part : parts) {
            GemColor color = parseGemColor(part);
            if (color == null) {
                renderer.printError("Unknown color code: " + part + ". Use W, U, G, R, or B.");
                return false;
            }
            colors.add(color);
        }

        boolean success = game.takeThreeDifferentTokens(player, colors);
        if (success) {
            renderer.printSuccess("Took 1x " + colors.get(0) + ", 1x "
                    + colors.get(1) + ", 1x " + colors.get(2));
            warnIfOverLimit(player);
        } else {
            renderer.printError("Invalid selection — all 3 must be different gem colors "
                    + "with at least 1 token available each.");
        }
        return success;
    }

    // -------------------------------------------------------------------------
    // Action 2: Take 2 tokens of same color
    // -------------------------------------------------------------------------

    private boolean handleTakeTwoSame(Player player) {
        System.out.println();
        System.out.println("  Take 2 gem tokens of the SAME color (needs 4+ available).");
        System.out.println("  Available: " + formatAvailableGems());
        System.out.print("  Enter color (W/U/G/R/B): ");

        String input = scanner.nextLine().trim().toUpperCase();
        GemColor color = parseGemColor(input);

        if (color == null) {
            renderer.printError("Unknown color code. Use W, U, G, R, or B.");
            return false;
        }

        boolean success = game.takeTwoSameTokens(player, color);
        if (success) {
            renderer.printSuccess("Took 2x " + color);
            warnIfOverLimit(player);
        } else {
            renderer.printError("Cannot take 2x " + color
                    + " — need at least 4 available (currently: "
                    + game.getBoard().getAvailableTokens(color) + ").");
        }
        return success;
    }

    // -------------------------------------------------------------------------
    // Action 3: Reserve a card
    // -------------------------------------------------------------------------

    private boolean handleReserveCard(Player player) {
        if (player.getReservedCards().size() >= Player.MAX_RESERVED_CARDS) {
            renderer.printError("You already have 3 reserved cards. Buy one first.");
            return false;
        }

        System.out.println();
        System.out.println("  Reserve a card.");
        System.out.println("  Enter a card code like '1-2' (level-position),");
        System.out.println("  or 'D1'/'D2'/'D3' to draw blind from a deck.");
        renderer.renderBoard(game);
        System.out.print("  Enter card code: ");

        String input = scanner.nextLine().trim().toUpperCase();

        if (input.startsWith("D")) {
            return handleBlindReserve(player, input);
        }

        DevelopmentCard card = parseFaceUpCard(input);
        if (card == null) {
            renderer.printError("Invalid card code. Use format '1-2' or 'D1'/'D2'/'D3'.");
            return false;
        }

        boolean success = game.reserveFaceUpCard(player, card);
        if (success) {
            renderer.printSuccess("Reserved: " + renderer.formatCard(card, false));
            int gold = player.getTokens().getOrDefault(GemColor.GOLD, 0);
            renderer.printInfo("You now hold " + gold + " gold joker token(s).");
            warnIfOverLimit(player);
        } else {
            renderer.printError("Could not reserve that card.");
        }
        return success;
    }

    private boolean handleBlindReserve(Player player, String input) {
        int level;
        try {
            level = Integer.parseInt(input.substring(1));
        } catch (NumberFormatException e) {
            renderer.printError("Invalid deck code. Use D1, D2, or D3.");
            return false;
        }

        if (level < 1 || level > 3) {
            renderer.printError("Deck level must be 1, 2, or 3.");
            return false;
        }

        if (game.getBoard().getDeck(level).isEmpty()) {
            renderer.printError("Level " + level + " deck is empty.");
            return false;
        }

        boolean success = game.reserveBlindCard(player, level);
        if (success) {
            List<DevelopmentCard> reserved = player.getReservedCards();
            DevelopmentCard drawn = reserved.get(reserved.size() - 1);
            renderer.printSuccess("Reserved a blind Level " + level + " card: "
                    + renderer.formatCard(drawn, false));
            warnIfOverLimit(player);
        } else {
            renderer.printError("Could not reserve blind card from Level " + level + ".");
        }
        return success;
    }

    // -------------------------------------------------------------------------
    // Action 4: Purchase a card
    // -------------------------------------------------------------------------

    private boolean handlePurchaseCard(Player player) {
        System.out.println();
        System.out.println("  Purchase a card.");

        boolean anyAffordable = showAffordableCards(player);
        if (!anyAffordable) {
            renderer.printError("You can't afford any available cards right now.");
            return false;
        }

        System.out.println();
        System.out.println("  Enter card code: '1-2' for face-up (level-position),");
        System.out.println("                   'R1'/'R2'/'R3' for your reserved cards,");
        System.out.println("                   or '0' to cancel.");
        System.out.print("  Your choice: ");

        String input = scanner.nextLine().trim().toUpperCase();
        if (input.equals("0")) {
            renderer.printInfo("Purchase cancelled.");
            return false;
        }

        if (input.startsWith("R")) {
            return handlePurchaseReserved(player, input);
        }

        DevelopmentCard card = parseFaceUpCard(input);
        if (card == null) {
            renderer.printError("Invalid card code.");
            return false;
        }

        boolean success = game.purchaseFaceUpCard(player, card);
        if (success) {
            renderer.printSuccess("Purchased: " + renderer.formatCard(card, false));
        } else {
            renderer.printError("Cannot purchase that card — check if you can afford it.");
        }
        return success;
    }

    private boolean handlePurchaseReserved(Player player, String input) {
        int index;
        try {
            index = Integer.parseInt(input.substring(1)) - 1;
        } catch (NumberFormatException e) {
            renderer.printError("Invalid reserved card code. Use R1, R2, or R3.");
            return false;
        }

        List<DevelopmentCard> reserved = player.getReservedCards();
        if (index < 0 || index >= reserved.size()) {
            renderer.printError("No reserved card at position " + (index + 1) + ".");
            return false;
        }

        DevelopmentCard card = reserved.get(index);
        if (!player.canAfford(card)) {
            renderer.printError("You can't afford that reserved card yet.");
            return false;
        }

        boolean success = game.purchaseReservedCard(player, card);
        if (success) {
            renderer.printSuccess("Purchased reserved card: " + renderer.formatCard(card, false));
        }
        return success;
    }

    // -------------------------------------------------------------------------
    // Noble Visits
    // -------------------------------------------------------------------------

    private void handleNobleVisits(Player player) {
        List<NobleTile> qualifying = game.getQualifyingNobles(player);
        if (qualifying.isEmpty()) return;

        NobleTile chosen;
        if (qualifying.size() == 1) {
            chosen = qualifying.get(0);
        } else if (player.isComputer()) {
            chosen = ai.chooseNoble(qualifying);
            renderer.printInfo(player.getName() + " (CPU) selects a noble.");
        } else {
            renderer.renderMultipleNoblesChoice(player, qualifying);
            chosen = null;
            while (chosen == null) {
                System.out.print("  Enter your choice (1–" + qualifying.size() + "): ");
                String input = scanner.nextLine().trim();
                try {
                    int idx = Integer.parseInt(input) - 1;
                    if (idx >= 0 && idx < qualifying.size()) {
                        chosen = qualifying.get(idx);
                    } else {
                        renderer.printError("Enter a number between 1 and " + qualifying.size());
                    }
                } catch (NumberFormatException e) {
                    renderer.printError("Invalid input — enter a number.");
                }
            }
        }

        game.chooseNoble(player, chosen);
        renderer.renderNobleVisit(player, chosen);
    }

    // -------------------------------------------------------------------------
    // Token Limit
    // -------------------------------------------------------------------------

    private void warnIfOverLimit(Player player) {
        if (player.getTokenCount() > Player.MAX_TOKENS) {
            System.out.printf("\n  ⚠  You have %d tokens — must return down to 10.\n",
                    player.getTokenCount());
            promptReturnTokens(player);
        }
    }

    private void promptReturnTokens(Player player) {
        while (player.getTokenCount() > Player.MAX_TOKENS) {
            int excess = player.getTokenCount() - Player.MAX_TOKENS;
            System.out.printf("  Return %d more token(s). Yours: %s\n",
                    excess, formatPlayerTokens(player));
            System.out.print("  Color to return (W/U/G/R/B/Au): ");
            String input = scanner.nextLine().trim().toUpperCase();
            GemColor color = parseGemColor(input);
            if (color == null) {
                renderer.printError("Unknown color. Use W, U, G, R, B, or Au for gold.");
                continue;
            }
            if (player.getTokens().getOrDefault(color, 0) == 0) {
                renderer.printError("You don't have any " + color + " tokens.");
                continue;
            }
            player.removeToken(color, 1);
            game.getBoard().addTokens(color, 1);
            renderer.printSuccess("Returned 1x " + color);
        }
    }

    // -------------------------------------------------------------------------
    // Display helpers
    // -------------------------------------------------------------------------

    private boolean showAffordableCards(Player player) {
        boolean anyAffordable = false;
        System.out.println("  Face-up cards:");
        for (int level = 1; level <= 3; level++) {
            DevelopmentCard[] cards = game.getBoard().getFaceUpCards(level);
            for (int pos = 0; pos < cards.length; pos++) {
                DevelopmentCard card = cards[pos];
                if (card == null) continue;
                String mark = player.canAfford(card) ? " ✓" : "  ";
                System.out.printf("    [%d-%d]%s %s\n", level, pos + 1, mark,
                        renderer.formatCard(card, false));
                if (player.canAfford(card)) anyAffordable = true;
            }
        }

        List<DevelopmentCard> reserved = player.getReservedCards();
        if (!reserved.isEmpty()) {
            System.out.println("  Reserved cards:");
            for (int i = 0; i < reserved.size(); i++) {
                DevelopmentCard card = reserved.get(i);
                String mark = player.canAfford(card) ? " ✓" : "  ";
                System.out.printf("    [R%d]%s %s\n", i + 1, mark,
                        renderer.formatCard(card, false));
                if (player.canAfford(card)) anyAffordable = true;
            }
        }
        return anyAffordable;
    }

    private String formatAvailableGems() {
        GameBoard board = game.getBoard();
        StringBuilder sb = new StringBuilder();
        for (GemColor color : GemColor.gemColors()) {
            sb.append(gemShortCode(color)).append(":")
              .append(board.getAvailableTokens(color)).append("  ");
        }
        return sb.toString().trim();
    }

    private String formatPlayerTokens(Player player) {
        StringBuilder sb = new StringBuilder();
        for (GemColor color : GemColor.gemColors()) {
            int v = player.getTokens().getOrDefault(color, 0);
            if (v > 0) sb.append(gemShortCode(color)).append(":").append(v).append("  ");
        }
        int gold = player.getTokens().getOrDefault(GemColor.GOLD, 0);
        if (gold > 0) sb.append("Au:").append(gold);
        return sb.toString().trim();
    }

    // -------------------------------------------------------------------------
    // Parsing helpers
    // -------------------------------------------------------------------------

    private GemColor parseGemColor(String code) {
        switch (code) {
            case "W":               return GemColor.DIAMOND;
            case "U":               return GemColor.SAPPHIRE;
            case "G":               return GemColor.EMERALD;
            case "R":               return GemColor.RUBY;
            case "B":               return GemColor.ONYX;
            case "AU": case "GOLD": return GemColor.GOLD;
            default:                return null;
        }
    }

    private String gemShortCode(GemColor color) {
        switch (color) {
            case DIAMOND:  return "W";
            case SAPPHIRE: return "U";
            case EMERALD:  return "G";
            case RUBY:     return "R";
            case ONYX:     return "B";
            case GOLD:     return "Au";
            default:       return "?";
        }
    }

    private DevelopmentCard parseFaceUpCard(String input) {
        String[] parts = input.split("[-]");
        if (parts.length != 2) return null;
        try {
            int level = Integer.parseInt(parts[0]);
            int pos   = Integer.parseInt(parts[1]) - 1;
            if (level < 1 || level > 3 || pos < 0 || pos > 3) return null;
            return game.getBoard().getFaceUpCards(level)[pos];
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
