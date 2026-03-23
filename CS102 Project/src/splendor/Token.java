package src.splendor;

public class Token {

    private final GemColor color;
    private final boolean isJoker;

    public Token(GemColor color) {
        this.color = color;
        this.isJoker = (color == GemColor.GOLD);
    }

    public GemColor getColor() {
        return color;
    }

    public boolean isJoker() {
        return isJoker;
    }

    @Override
    public String toString() {
        return isJoker ? "GOLD(Joker)" : color.toString();
    }
}
