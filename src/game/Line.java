package game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

import game.Board.SquareFill;

import static game.Main.cubeLength;

/** Represents a sequence of squares on the board, which could potentially be winners.
 * The class keeps track of all possible such lines by caching them statically,
 * with easy iteration. Each Line instance can check if it is already a winner,
 * or can manually be iterated over its squares' coordinates. */
public class Line implements Iterable<int[]> {
    /** The coordinates of the squares in this Line. */
    private final int[][] squares = new int[cubeLength][3];

    /** Creates a Line starting at (x, y, z) and moving in the directions
     * specified by dx, dy, dz. */
    private Line(int x, int y, int z, int dx, int dy, int dz) {
        for (int i = 0; i < cubeLength; i += 1) {
            squares[i] = new int[]{x + dx * i, y + dy * i, z + dz * i};
        }
    }

    /** Returns whether this line is a winner on B. */
    public boolean isWinner(Board b) {
        SquareFill start = b.getSquare(squares[0]);
        if (start != SquareFill.EMPTY) {
            for (int i = 1; i < cubeLength; i += 1) {
                SquareFill next =  b.getSquare(squares[i]);
                if (next != start) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    /** If this line has exactly one empty square in B, and the others are of the
     * same type, returns the coords of the empty square. Otherwise, returns null. */
    public int[] lastEmpty(Board b) {
        int countOs = 0, countXs = 0;
        int[] emptyCoords = null;
        for (int i = 0; i < cubeLength; i += 1) {
            SquareFill next =  b.getSquare(squares[i]);
            if (next == SquareFill.O || next == SquareFill.O_WIN) {
                countOs += 1;
            } else if (next == SquareFill.X || next == SquareFill.X_WIN) {
                countXs += 1;
            } else {
                emptyCoords = squares[i];
            }
        }
        if ((countOs == 3 && countXs == 0) || (countOs == 0 && countXs == 3))  {
            return emptyCoords;
        }
        return null;
    }

    /** Assigns a score to this line, based on its contents:
     * 1 if there are two O's and no X's;
     * 5 if there are 3 such O's and no X;
     * INFTY if there is a full line of O's;
     * And the negative corresponding values for X's. */
    public int getScore(Board b) {
        int countOs = 0, countXs = 0;
        for (int i = 0; i < cubeLength; i += 1) {
            SquareFill next =  b.getSquare(squares[i]);
            if (next == SquareFill.O || next == SquareFill.O_WIN) {
                countOs += 1;
            } else if (next == SquareFill.X || next == SquareFill.X_WIN) {
                countXs += 1;
            }
        }

        if (countOs == 4) {
            return Integer.MAX_VALUE;
        }else if (countOs == 3 && countXs == 0) {
            return 5;
        } else if (countOs == 2 && countXs == 0) {
            return 1;
        } else if (countOs == 0 && countXs == 2) {
            return -1;
        } else if (countOs == 0 && countXs == 3) {
            return -5;
        } else if (countXs == 4) {
            return Integer.MIN_VALUE;
        }
        return 0;
    }

    /** Returns the square type of its first square on B. */
    public SquareFill headType(Board b) {
        return b.getSquare(squares[0]);
    }

    @Override
    public Iterator<int[]> iterator() {
        return Arrays.stream(squares).iterator();
    }

    /** Stores all possible lines for easy access. */
    private static final ArrayList<Line> LINES = new ArrayList<>();

    static {
        for (int x = 0; x < cubeLength; x += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                LINES.add(new Line(x, y, 0, 0, 0, 1));
            }
        }
        for (int x = 0; x < cubeLength; x += 1) {
            for (int z = 0; z < cubeLength; z += 1) {
                LINES.add(new Line(x, 0, z, 0, 1, 0));
            }
        }
        for (int y = 0; y < cubeLength; y += 1) {
            for (int z = 0; z < cubeLength; z += 1) {
                LINES.add(new Line(0, y, z, 1, 0, 0));
            }
        }
        for (int x = 0; x < cubeLength; x += 1) {
            LINES.add(new Line(x, 0, 0, 0, 1, 1));
            LINES.add(new Line(x, cubeLength - 1, 0, 0, -1, 1));
        }
        for (int y = 0; y < cubeLength; y += 1) {
            LINES.add(new Line(0, y, 0, 1, 0, 1));
            LINES.add(new Line(cubeLength - 1, y, 0, -1, 0, 1));
        }
        for (int z = 0; z < cubeLength; z += 1) {
            LINES.add(new Line(0, 0, z, 1, 1, 0));
            LINES.add(new Line(cubeLength - 1, 0, z, -1, 1, 0));
        }
        LINES.add(new Line(0, 0, 0, 1, 1, 1));
        LINES.add(new Line(cubeLength - 1, 0, 0, -1, 1, 1));
        LINES.add(new Line(0, cubeLength - 1, 0, 1, -1, 1));
        LINES.add(new Line(0, 0, cubeLength - 1, 1, 1, -1));
    }

    /** Returns the statically saved list of Lines. */
    public static ArrayList<Line> lines() {
        return LINES;
    }

    @Override
    public String toString() {
        String s = "";
        for (int[] sq : squares) {
            s += Arrays.toString(sq) + ", ";
        }
        return s;
    }
}
