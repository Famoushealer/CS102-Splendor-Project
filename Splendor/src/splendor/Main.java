package splendor;

import java.util.Arrays;
import java.util.List;

/**
 * Example entry point demonstrating how to set up and run a game of Splendor.
 * In a real application, the game loop and player input would be driven by
 * a UI layer (console, GUI, or network).
 */
public class Main {

    public static void main(String[] args) {

        // 1. Create players (youngest goes first — Game sorts by age)
        List<Player> players = Arrays.asList(
                new Player("Alice", 24),
                new Player("Bob",   30),
                new Player("Carol", 27)
        );

        // 2. Build the game using the factory
        Game game = GameFactory.createGame(players);

        System.out.println("=== SPLENDOR STARTED ===");
        System.out.println(game.getBoard());
        System.out.println("Turn order (youngest first):");
        game.getPlayers().forEach(p -> System.out.println("  " + p.getName() + " (age " + p.getAge() + ")"));

        // 3. Example of a single turn for demonstration
        Player current = game.getCurrentPlayer();
        System.out.println("\n--- " + current.getName() + "'s turn ---");

        // Try to take 3 different tokens
        List<GemColor> threeColors = Arrays.asList(GemColor.EMERALD, GemColor.RUBY, GemColor.SAPPHIRE);
        boolean success = game.takeThreeDifferentTokens(current, threeColors);
        System.out.println("Take 3 tokens (E/R/S): " + (success ? "success" : "failed"));
        System.out.println(current);

        // Check for noble visits, then advance the turn
        game.checkNobleVisits(current);
        game.nextTurn();

        System.out.println("\nNext player: " + game.getCurrentPlayer().getName());
        System.out.println("\n=== Game is ready — plug in your UI/game loop! ===");
    }
}
