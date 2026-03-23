package src.splendor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Convenience factory that builds a fully configured Game ready to play.
 *
 * Usage:
 *   List<Player> players = List.of(new Player("Alice", 28), new Player("Bob", 31));
 *   Game game = GameFactory.createGame(players);
 */
public class GameFactory {

    public static Game createGame(List<Player> players) {
        if (players == null || players.size() < 2 || players.size() > 4) {
            throw new IllegalArgumentException("Splendor requires 2–4 players.");
        }

        // Build and shuffle decks
        List<DevelopmentCard> level1 = CardFactory.createLevel1Cards();
        List<DevelopmentCard> level2 = CardFactory.createLevel2Cards();
        List<DevelopmentCard> level3 = CardFactory.createLevel3Cards();

        Deck deck1 = new Deck(1, level1);
        Deck deck2 = new Deck(2, level2);
        Deck deck3 = new Deck(3, level3);

        deck1.shuffle();
        deck2.shuffle();
        deck3.shuffle();

        // Shuffle and trim noble tiles (players + 1)
        List<NobleTile> allNobles = new ArrayList<>(CardFactory.createNobleTiles());
        Collections.shuffle(allNobles);
        List<NobleTile> activeNobles = allNobles.subList(0, players.size() + 1);

        GameBoard board = new GameBoard(
                new Deck[]{deck1, deck2, deck3},
                activeNobles,
                players.size()
        );

        return new Game(new ArrayList<>(players), board);
    }
}
