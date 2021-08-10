package game;

/** Represents a player controlled by a real life person, e.g. you.
 * Accepts and submits human mouse input as game moves, when prompted. */
public class HumanPlayer extends Player {
    /** Saves the current move sent by the mouse input. */
    private int[] currMove = null;
    /** Whether the player should stop waiting for a move. */
    private boolean terminate = false;

    /** If the player already has a saved move, returns it.
     * Else waits for a move to return, unless explicitly stopped by terminate.
     * Before returning, resets the cached move and 'terminate'. */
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

    /** Accepts a move to be saved as the next move to be made.
     * Notifies getMove() after saving it, to stop waiting and check again. */
    public synchronized void saveMove(int[] coords) {
        currMove = coords;
        notifyAll();
    }

    /** Interrupts the search by awakening the waiting thread in getMove(). */
    @Override
    public synchronized void giveUp() {
        terminate = true;
        notifyAll();
    }
}
