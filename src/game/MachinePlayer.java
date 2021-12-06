package game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static game.Main.cubeLength;

/** Generates moves intelligently based on the state of the board.
 * Always assumes it is playing O's. */
public class MachinePlayer extends Player {
    /** A magnitude greater than a normal value. */
    private static final int INFTY = Integer.MAX_VALUE;
    /** Whether this player should stop searching for a move. */
    private boolean terminate = false;


    public int[] getMove(Board b, int k) {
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
    public int[] getMove(Board b) {
        int x = 0, y = 0, z = 0;
        Board newBoard = new Board(b);
        int maxDepth =  7 - 4 * b.emptySquares().size() / ((int) Math.pow(cubeLength, 3));
        findMaxMove(newBoard, maxDepth, true, -INFTY, INFTY);
        return new int[]{x, y, z};
    }

    /** Find a move from position BOARD and return its value, assuming
     *  the player is White. The function records the move found in _foundMove
     *  iff SAVEMOVE. The move should have maximal value and have value < BETA.
     *  Subsequent moves test for ALPHA as they call findMaxMove on Black.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set _foundMove. */
    private float findMaxMove(Board board, int depth, boolean saveMove,
                              int alpha, int beta) {
        if (board.gameOver()) {
            return boardWinner(board, depth);
        }
        if (depth == 0) {
            return evaluateBoard(board);
        }
        float score;
        float maxMove = -INFTY;
        List<Move> moves = board.legalMoves();
        for (Move move : moves) {
            board.makeMove(move);
            score = findMinMove(board, depth - 1, false, alpha, beta);
            if (score > maxMove) {
                alpha = maxMove = score;
                if (saveMove) {
                    _foundMove = move;
                }
            }
            board.retract();
            if (alpha >= beta) {
                return score;
            }
        }
        if (saveMove && (_foundMove == null
                || _foundMove == twoMovesAgo(board))) {
            int randint = getGame().randInt(moves.size());
            _foundMove = moves.get(randint);
        }
        return maxMove;
    }

    /** Find a move from position BOARD and return its value, assuming
     *  the player is Black. The function records the move found in _foundMove
     *  iff SAVEMOVE. The move should have minimal value and have value > ALPHA.
     *  Subsequent moves test for BETA as they call findMaxMove on White.
     *  Searches up to DEPTH levels. Searching at level 0 simply returns
     *  a static estimate of the board value and does not set _foundMove. */
    private float findMinMove(Board board, int depth, boolean saveMove,
                              float alpha, float beta) {
        if (board.gameOver()) {
            return boardWinner(board, depth);
        }
        if (depth == 0) {
            return evaluateBoard(board);
        }
        float score;
        float minMove = INFTY;
        List<Move> moves = board.legalMoves();
        for (Move move : moves) {
            board.makeMove(move);
            score = findMaxMove(board, depth - 1, false, alpha, beta);
            if (score < minMove) {
                beta = minMove = score;
                if (saveMove) {
                    _foundMove = move;
                }
            }
            board.retract();
            if (alpha >= beta) {
                return score;
            }
        }
        if (saveMove && (_foundMove == null
                || _foundMove == twoMovesAgo(board))) {
            int randint = getGame().randInt(moves.size());
            _foundMove = moves.get(randint);
        }
        return minMove;
    }

    /** Return an extreme value based on BOARD's winner, or 0 in case of a tie.
     * Assumes BOARD.winner() >= 0. Weights value by DEPTH from the present.
     */
    private static int boardWinner(Board board, int depth) {
        switch (board.winner()) {
            case 0:
                return Integer.MIN_VALUE + depth;
            case 1:
                return Integer.MAX_VALUE - depth;
            default:
                return 0;
        }
    }

    /** Assigns a score to the board, more positive if in O's favor.
     * Sums up all valid two-sequences of O's (one point each) and
     * three-sequences (five points each), and subtracts the total for X's. */
    private static int evaluateBoard(Board b) {
        int score = 0;
        for (Line l : Line.lines()) {
            int s = l.getScore(b);
            if (s == Integer.MAX_VALUE || s == Integer.MIN_VALUE) {
                return s;
            }
            score += s;
        }
        return score;
    }

    @Override
    public void giveUp() {
        terminate = true;
    }
}
