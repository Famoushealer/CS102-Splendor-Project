package src.splendor;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point for Splendor.
 * Handles player/CPU setup, then hands off to GameLoop for the full game.
 */
public class Main {

    private static final String[] CPU_NAMES = {"Claudia", "Maximus", "Seraphina", "Viktor"};

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        printWelcome();

        // Step 1: Choose game mode
        int mode = chooseGameMode(scanner);

        List<Player> players;
        switch (mode) {
            case 1: players = setupHumansOnly(scanner);   break;
            case 2: players = setupVsComputer(scanner);   break;
            case 3: players = setupComputerOnly(scanner); break;
            default: players = setupVsComputer(scanner);
        }

        // Confirm turn order before starting
        System.out.println("\n  Turn order (youngest first):");
        players.stream()
               .sorted((a, b) -> Integer.compare(a.getAge(), b.getAge()))
               .forEach(p -> System.out.printf("    → %-16s %s%n",
                       p.getName(), p.isComputer() ? "[CPU]" : "[Human]"));

        System.out.print("\n  Ready to start? Press Enter...");
        scanner.nextLine();

        // Build and run
        Game game = GameFactory.createGame(players);
        new GameLoop(game, scanner).run();

        scanner.close();
    }

    // -------------------------------------------------------------------------
    // Mode selection
    // -------------------------------------------------------------------------

    private static int chooseGameMode(Scanner scanner) {
        System.out.println();
        System.out.println("  Select game mode:");
        System.out.println("    1) Human vs Human   (2–4 human players)");
        System.out.println("    2) Human vs CPU      (1+ humans vs 1+ CPU opponents)");
        System.out.println("    3) CPU vs CPU        (watch the computers play)");
        System.out.print("\n  Enter choice (1–3): ");

        while (true) {
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1": return 1;
                case "2": return 2;
                case "3": return 3;
                default: System.out.print("  Please enter 1, 2, or 3: ");
            }
        }
    }

    // -------------------------------------------------------------------------
    // Mode 1: Humans only
    // -------------------------------------------------------------------------

    private static List<Player> setupHumansOnly(Scanner scanner) {
        int count = promptInt(scanner,
                "\n  How many human players? (2–4): ", 2, 4);

        List<Player> players = new ArrayList<>();
        System.out.println();
        for (int i = 1; i <= count; i++) {
            players.add(collectHumanPlayer(scanner, i));
        }
        return players;
    }

    // -------------------------------------------------------------------------
    // Mode 2: Human(s) vs CPU(s)
    // -------------------------------------------------------------------------

    private static List<Player> setupVsComputer(Scanner scanner) {
        int humans = promptInt(scanner,
                "\n  How many human players? (1–3): ", 1, 3);

        int maxCpu = 4 - humans;
        int cpus   = promptInt(scanner,
                "  How many CPU opponents? (1–" + maxCpu + "): ", 1, maxCpu);

        List<Player> players = new ArrayList<>();

        System.out.println();
        for (int i = 1; i <= humans; i++) {
            players.add(collectHumanPlayer(scanner, i));
        }

        // Assign CPU names and placeholder ages spread above human ages
        // so youngest human always goes first (age 1–humans for CPU clarity)
        int cpuAge = 99; // CPU players are "oldest" — they go last in ties
        for (int i = 0; i < cpus; i++) {
            String name = CPU_NAMES[i % CPU_NAMES.length];
            players.add(new Player(name, cpuAge + i, PlayerType.COMPUTER));
            System.out.println("  Added CPU opponent: " + name);
        }

        return players;
    }

    // -------------------------------------------------------------------------
    // Mode 3: CPU vs CPU
    // -------------------------------------------------------------------------

    private static List<Player> setupComputerOnly(Scanner scanner) {
        int count = promptInt(scanner,
                "\n  How many CPU players? (2–4): ", 2, 4);

        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = CPU_NAMES[i % CPU_NAMES.length];
            players.add(new Player(name, 20 + i, PlayerType.COMPUTER));
            System.out.println("  Added CPU: " + name);
        }
        return players;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Player collectHumanPlayer(Scanner scanner, int number) {
        System.out.println("  Player " + number + ":");

        String name = "";
        while (name.isEmpty()) {
            System.out.print("    Name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty()) System.out.println("    Name cannot be blank.");
        }

        int age = -1;
        while (age < 0) {
            System.out.print("    Age:  ");
            try {
                age = Integer.parseInt(scanner.nextLine().trim());
                if (age < 0) {
                    System.out.println("    Age must be positive.");
                    age = -1;
                }
            } catch (NumberFormatException e) {
                System.out.println("    Invalid — please enter a number.");
            }
        }

        System.out.println("    ✓ Added " + name + "\n");
        return new Player(name, age, PlayerType.HUMAN);
    }

    private static int promptInt(Scanner scanner, String prompt, int min, int max) {
        System.out.print(prompt);
        while (true) {
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.printf("  Please enter a number between %d and %d: ", min, max);
            } catch (NumberFormatException e) {
                System.out.print("  Invalid — enter a number: ");
            }
        }
    }

    private static void printWelcome() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║                                              ║");
        System.out.println("║          ✦  W E L C O M E  T O  ✦           ║");
        System.out.println("║                S P L E N D O R               ║");
        System.out.println("║                                              ║");
        System.out.println("║   Acquire gems. Purchase cards. Impress      ║");
        System.out.println("║   nobles. First to 15 prestige points wins.  ║");
        System.out.println("║                                              ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
