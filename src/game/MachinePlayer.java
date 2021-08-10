package game;

public class MachinePlayer extends Player {
    @Override
    public int[] getMove(Board b) {
        return new int[]{-1, -1, -1};
    }
}
