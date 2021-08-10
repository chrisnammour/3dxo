package game;

import java.util.Random;

import static game.Main.cubeLength;

/** Generates moves intelligently based on the state of the board. */
public class MachinePlayer extends Player {
    @Override
    public int[] getMove(Board b) {
        Random r = new Random();
        int x = r.nextInt(cubeLength),
            y = r.nextInt(cubeLength),
            z = r.nextInt(cubeLength);
        return new int[]{x, y, z};
    }
}
