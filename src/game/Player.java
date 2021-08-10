package game;

/** Represents a Player object that can be prompted for a move. */
public abstract class Player {
    /** Returns the move to be made by this player, on B. */
    public abstract int[] getMove(Board b);

    /** Stops searching for a move. */
    public abstract void giveUp();
}
