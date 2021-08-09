package game;

/** Represents a player controlled by a real life person, e.g. you.
 * Records and submits human mouse input as game moves, when prompted. */
public class HumanPlayer extends Player {
    /** Saves the current move sent by the mouse input. */
    private int[] currMove = null;

    @Override
    public synchronized int[] getMove(Board b) {
        while (currMove == null) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        return currMove;
    }

    /** Accepts a move to be saved as the next move to be made. */
    public synchronized void saveMove(int[] coords) {
        currMove = coords;
        notifyAll();
    }
}
