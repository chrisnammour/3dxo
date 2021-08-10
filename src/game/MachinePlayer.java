package game;

import java.util.Random;

import static game.Main.cubeLength;

/** Generates moves intelligently based on the state of the board. */
public class MachinePlayer extends Player {
    /** Whether this player should stop searching for a move. */
    private boolean terminate = false;
    @Override
    public int[] getMove(Board b) {
        int x = 0, y = 0, z = 0;
        if (!terminate) {
            Random r = new Random();
            x = r.nextInt(cubeLength);
            y = r.nextInt(cubeLength);
            z = r.nextInt(cubeLength);
        }
        terminate = false;
        return new int[]{x, y, z};
    }

    @Override
    public void giveUp() {
        terminate = true;
    }
}
