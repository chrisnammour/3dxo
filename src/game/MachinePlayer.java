package game;

import java.util.ArrayList;
import static game.Main.cubeLength;
import static game.Main.randomizer;

/** Generates moves intelligently based on the state of the board.
 * Always assumes it is playing O's. */
public class MachinePlayer extends Player {
    /** A magnitude greater than a normal value. */
    private static final int INFTY = Integer.MAX_VALUE;
    /** Whether this player should stop searching for a move. */
    private boolean terminate = false;
    /** Saves moves discovered by findMove. */
    private int[] _foundMove;

    public int[] getMove(Board b, int k) {
        int x = 0, y = 0, z = 0;
        if (!terminate) {
            x = randomizer.nextInt(cubeLength);
            y = randomizer.nextInt(cubeLength);
            z = randomizer.nextInt(cubeLength);
        }
        terminate = false;
        return new int[]{x, y, z};
    }

    @Override
    public int[] getMove(Board b) {
        Board newBoard = new Board(b);
        int numPossibilities = b.emptySquares().size();
        findMaxMove(newBoard, getDepth(b), true, -INFTY, INFTY);
        int[] decision = _foundMove;
        _foundMove = null;
        if (decision == null) {
            int i = randomizer.nextInt(numPossibilities);
            decision = b.emptySquares().get(i);
        }
        return decision;
    }

    /** Find a move from position BOARD and return its value, assuming
     *  the player is O. The function records the move found in _foundMove
     *  iff SAVEMOVE. The move should have maximal value and have value < BETA.
     *  Subsequent moves test for ALPHA as they call findMaxMove on Black.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set _foundMove. */
    private int findMaxMove(Board board, int depth, boolean saveMove,
                              int alpha, int beta) {
        switch (board.getWinner()) {
            case 0:
                return Integer.MIN_VALUE + depth;
            case 1:
                return Integer.MAX_VALUE - depth;
        }
        if (depth == 0) {
            return evaluateBoard(board);
        }
        int score;
        int maxMove = -INFTY;
        ArrayList<int[]> moves = board.emptySquares();
        for (int[] move : moves) {
            board.makeMove(move, 1);
            score = findMinMove(board, depth - 1, false, alpha, beta);
            if (score > maxMove) {
                alpha = maxMove = score;
                if (saveMove) {
                    _foundMove = move;
                }
            }
            board.undo(1);
            if (alpha >= beta) {
                return score;
            }
        }
        return maxMove;
    }

    /** Find a move from position BOARD and return its value, assuming
     *  the player is X. The function records the move found in _foundMove
     *  iff SAVEMOVE. The move should have minimal value and have value > ALPHA.
     *  Subsequent moves test for BETA as they call findMaxMove on White.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set _foundMove. */
    private int findMinMove(Board board, int depth, boolean saveMove,
                              int alpha, int beta) {
        switch (board.getWinner()) {
            case 0:
                return Integer.MIN_VALUE + depth;
            case 1:
                return Integer.MAX_VALUE - depth;
        }
        if (depth == 0) {
            return evaluateBoard(board);
        }
        int score;
        int minMove = INFTY;
        ArrayList<int[]> moves = board.emptySquares();
        for (int[] move : moves) {
            board.makeMove(move, 0);
            score = findMaxMove(board, depth - 1, false, alpha, beta);
            if (score < minMove) {
                beta = minMove = score;
                if (saveMove) {
                    _foundMove = move;
                }
            }
            board.undo(1);
            if (alpha >= beta) {
                return score;
            }
        }
        return minMove;
    }

    /** Assigns a score to the board, more positive if in O's favor.
     * Sums up all valid two-sequences of O's (one point each) and
     * three-sequences (five points each). Also, adds 2 points for every O in
     * the center squares. Subtracts respectively for X's. */
    private static int evaluateBoard(Board b) {
        int score = 0;
        for (Line l : Line.lines()) {
            int s = l.getScore(b);
            if (s == Integer.MAX_VALUE || s == Integer.MIN_VALUE) {
                return s;
            }
            score += s;
        }
        for (int x = 1; x < cubeLength - 1; x += 1) {
            for (int y = 1; y < cubeLength - 1; y += 1) {
                for (int z = 1; z < cubeLength - 1; z += 1) {
                    Board.SquareFill s = b.getSquare(x, y, z);
                    if (s == Board.SquareFill.O || s == Board.SquareFill.O_WIN) {
                        score += 2;
                    } else if (s == Board.SquareFill.X || s == Board.SquareFill.X_WIN) {
                        score -= 2;
                    }
                }
            }
        }
        return score;
    }

    /** Returns the max search depth, calculated from the number of empty
     * squares still remaining in B. */
    private static int getDepth(Board b) {
        int numPossibilities = b.emptySquares().size();
        return  5 - 4 * numPossibilities / ((int) Math.pow(cubeLength, 3));
    }

    @Override
    public void giveUp() {
        terminate = true;
    }
}
