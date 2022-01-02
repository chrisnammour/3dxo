package game;

import java.util.ArrayList;
import static game.Main.cubeLength;
import static game.Main.randomizer;
import static game.Board.SquareFill;

/** Generates moves intelligently based on the state of the board.
 * Always assumes it is playing O's. */
public class MachinePlayer extends Player {
    /** A magnitude greater than a normal value. */
    private static final int INFTY = Integer.MAX_VALUE;
    /** Whether this player should stop searching for a move. */
    private boolean terminate = false;
    /** The ID of this player; 0 for X (goes first), 1 for O's (goes second). */
    private final int pid;
    /** Saves moves discovered by findMove. */
    private int[] foundMove;

    public MachinePlayer(int pid) {
        this.pid = pid;
    }

    @Override
    public int[] getMove(Board b) {
        foundMove = searchForThreeLine(b);
        if (foundMove != null) {
            return foundMove;
        }
        Board newBoard = new Board(b);
        int numPossibilities = b.emptySquares().size();
        if (pid == 0) {
            findMinMove(newBoard, getDepth(b), true, -INFTY, INFTY);
        } else {
            findMaxMove(newBoard, getDepth(b), true, -INFTY, INFTY);
        }

        int[] decision = foundMove;
        foundMove = null;
        if (decision == null) {
            int i = randomizer.nextInt(numPossibilities);
            decision = b.emptySquares().get(i);
        }
        terminate = false;
        return decision;
    }

    /** Searches for a line where three of the squares are of one type, and the
     * fourth is empty. Returns the empty square, or null if none exist.
     * If multiple are found, returns one corresponding to this player's PID
     * (if possible -- otherwise any of the remaining ones.) */
    private int[] searchForThreeLine(Board b) {
        int[] lastX = null, lastO = null;
        for (Line l : Line.lines()) {
            int[] e = l.lastEmpty(b);
            SquareFill lType = SquareFill.EMPTY;
            if (e != null) {
                for (int[] s : l) {
                    if (s != e) {
                        lType = b.getSquare(s);
                    }
                }
                if (lType == SquareFill.X) {
                    lastX = e;
                } else if (lType == SquareFill.O) {
                    lastO = e;
                }
            }
        }
        if (pid == 0) {
            return lastX != null ? lastX : lastO;
        } else {
            return lastO != null ? lastO : lastX;
        }
    }

    /** Find a move from position BOARD and return its value, assuming
     *  the player is O. The function records the move found in foundMove
     *  iff SAVEMOVE. The move should have maximal value and have value < BETA.
     *  Subsequent moves test for ALPHA as they call findMaxMove on Black.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set foundMove.
     *  To terminate the search, returns the worst possible max. */
    private int findMaxMove(Board board, int depth, boolean saveMove,
                              int alpha, int beta) {
        if (terminate) {
            return -INFTY;
        }
        switch (board.getWinner()) {
            case 0:
                return -INFTY + depth;
            case 1:
                return INFTY - depth;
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
                    foundMove = move;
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
     *  the player is X. The function records the move found in foundMove
     *  iff SAVEMOVE. The move should have minimal value and have value > ALPHA.
     *  Subsequent moves test for BETA as they call findMaxMove on White.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set foundMove.
     *  To terminate the search, returns the worst possible min. */
    private int findMinMove(Board board, int depth, boolean saveMove,
                              int alpha, int beta) {
        if (terminate) {
            return INFTY;
        }
        switch (board.getWinner()) {
            case 0:
                return -INFTY + depth;
            case 1:
                return INFTY - depth;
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
                    foundMove = move;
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
                    SquareFill s = b.getSquare(x, y, z);
                    if (s == SquareFill.O || s == SquareFill.O_WIN) {
                        score += 1.5;
                    } else if (s == SquareFill.X || s == SquareFill.X_WIN) {
                        score -= 1.5;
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
        return  7 - 4 * numPossibilities / ((int) Math.pow(cubeLength, 3));
    }

    @Override
    public void giveUp() {
        terminate = true;
    }
}
