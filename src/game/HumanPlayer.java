package game;

/** Represents a player controlled by a real life person, e.g. you.
 * Records and submits human mouse input as game moves, when prompted. */
public class HumanPlayer extends Player {
    /** Saves the current move sent by the mouse input. */
    private int[] currMove = null;
    /** Whether the player should stop waiting for a move. */
    private boolean terminate = false;

    @Override
    public synchronized int[] getMove(Board b) {
        while (currMove == null && !terminate) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        terminate = false;
        int[] move = currMove;
        currMove = null;
        return move;
    }

    /** Accepts a move to be saved as the next move to be made. */
    public synchronized void saveMove(int[] coords) {
        currMove = coords;
        notifyAll();
    }

    /** Stops waiting for a move. */
    public synchronized void giveUp() {
        terminate = true;
        notifyAll();
    }
}
