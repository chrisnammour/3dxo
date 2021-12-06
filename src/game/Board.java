package game;

import java.awt.*;
import java.util.ArrayList;
import java.util.Stack;

import static game.Main.*;

/** Represents the current state of the board, with (Main.cubeLength)^3 squares.
 * Each square can be empty, X, or O -- or a winning square.
 * Handles making moves, undoing them, and checking for a winning position.
 * Also draws squares. Can be copied to simulate moves. */
public class Board {
    /** All squares in this Board, saved as a 3d array. */
    private final SquareFill[][][] squares
            = new SquareFill[cubeLength][cubeLength][cubeLength];
    /** A list of square coordinates, in order of the moves made on them. */
    private final Stack<int[]> moves = new Stack<>();
    /** The winner player's ID. Negative if neither player has won. */
    private int winner = -1;

    /** Initializes a game Board by making all squares empty. */
    public Board() {
        for (int x = 0; x < cubeLength; x += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                for (int z = 0; z < cubeLength; z += 1) {
                    squares[x][y][z] = SquareFill.EMPTY;
                }
            }
        }
    }

    /** Initializes a new board by deep-copying all attributes of an existing Board. */
    public Board(Board b) {
        for (int x = 0; x < cubeLength; x += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                for (int z = 0; z < cubeLength; z += 1) {
                    squares[x][y][z] = b.getSquare(x, y, z);
                }
            }
        }
        winner = b.getWinner();
    }

    /** Sets the current fill to X or O, depending on player ID, assumed 0 or 1.
     * Only changes if possible; returns whether it was changed. */
    public boolean makeMove(int[] coords, int pid) {
        if (isEmpty(coords)) {
            if (pid == 0) {
                squares[coords[0]][coords[1]][coords[2]] = SquareFill.X;
            } else {
                squares[coords[0]][coords[1]][coords[2]] = SquareFill.O;
            }
            moves.add(coords);
            return true;
        }
        return false;
    }

    /** Undoes the last N moves made, if not in a winning state.
     * Returns whether the operation was successful. */
    public boolean undo(int n) {
        if (moves.size() >= n && winner < 0) {
            for (int i = 0; i < n; i += 1) {
                int[] last = moves.pop();
                squares[last[0]][last[1]][last[2]] = SquareFill.EMPTY;
            }
            return true;
        }
        return false;
    }

    /** Returns the player ID of the player who has won the game.
     * Returns -1 if there are no winners yet. If there is a winner,
     * changes the appropriate line to WIN_X or WIN_O, and saves the ID. */
    public int winner() {
        if (winner >= 0) return winner;
        ArrayList<Line> winningLines = new ArrayList<>();
        for (Line l : Line.lines()) {
            if (l.isWinner(this)) {
                winningLines.add(l);
            }
        }
        if (!winningLines.isEmpty()) {
            SquareFill winType = winningLines.get(0).headType(this);
            if (winType == SquareFill.X) {
                winner = 0;
            } else if (winType == SquareFill.O) {
                winner = 1;
            }
            for (Line l : winningLines) {
                for (int[] coords : l) {
                    makeWinSquare(coords);
                }
            }
        }
        return winner;
    }

    /** Returns the current winner, without modifying the board or 'winner'. */
    public int getWinner() {
        if (winner >= 0) return winner;
        for (Line l : Line.lines()) {
            if (l.isWinner(this)) {
                SquareFill winType = l.headType(this);
                if (winType == SquareFill.X) {
                    winner = 0;
                } else if (winType == SquareFill.O) {
                    winner = 1;
                }
            }
        }
        return -1;
    }

    /** Changes the type of the square at [x, y, z] to its winner version. */
    private void makeWinSquare(int[] coords) {
        SquareFill s = getSquare(coords);
        if (s == SquareFill.X) {
            squares[coords[0]][coords[1]][coords[2]] = SquareFill.X_WIN;
        } else if (s == SquareFill.O) {
            squares[coords[0]][coords[1]][coords[2]] = SquareFill.O_WIN;
        }
    }

    /** Returns whether the square at [x, y, z] is currently empty.
     * Returns false otherwise, or if the coordinates are invalid. */
    private boolean isEmpty(int[] coords) {
        if (coords == null || coords.length != 3) {
            return false;
        }
        int x = coords[0], y = coords[1], z = coords[2];
        if (validSquare(x, y, z)) {
            return squares[x][y][z] == SquareFill.EMPTY;
        }
        return false;
    }

    /** Draws all squares at their locations. */
    public void drawAll(Graphics g) {
        for (int x = 0; x < cubeLength; x += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                for (int z = 0; z < cubeLength; z += 1) {
                    draw(new int[]{x, y, z}, g);
                }
            }
        }
    }

    /** Draws the square at [x, y, z] on G, depending on its SquareFill. */
    public void draw(int[] coords, Graphics g) {
        int[] corner = squarePixels(coords);
        int px = corner[0], py = corner[1];

        SquareFill s = getSquare(coords);
        switch (s) {
            case X:
                g.setColor(bgColor);
                g.fillRect(px, py, squareWidth, squareWidth);
                drawX(px, py, g); break;
            case X_WIN:
                g.setColor(new Color(255, 255, 0));
                g.fillRect(px, py, squareWidth, squareWidth);
                drawX(px, py, g); break;
            case O:
                g.setColor(bgColor);
                g.fillRect(px, py, squareWidth, squareWidth);
                drawO(px, py, g, bgColor); break;
            case O_WIN:
                Color yellow = new Color(255, 255, 0);
                g.setColor(yellow);
                g.fillRect(px, py, squareWidth, squareWidth);
                drawO(px, py, g, yellow); break;
            case EMPTY:
                g.setColor(bgColor);
                g.fillRect(px, py, squareWidth, squareWidth);
        }

        int x = coords[0], y = coords[1];
        g.setColor(new Color(0, 0, 0));
        if (x > 0) {
            g.drawLine(px, py, px, py + squareWidth);
        }
        if (y > 0) {
            g.drawLine(px, py, px + squareWidth, py);
        }
        if (x < 3) {
            g.drawLine(px + squareWidth, py, px + squareWidth, py + squareWidth);
        }
        if (y < 3) {
            g.drawLine(px, py + squareWidth, px + squareWidth, py + squareWidth);
        }
    }

    /** Draws an O at pixels PX and PY, on G. Its center is colored BG. */
    private void drawO(int px, int py, Graphics g, Color bg) {
        int outerDelta = squareWidth / 5,
            outerDiameter = outerDelta * 3,
            innerDelta = squareWidth / 4,
            innerDiameter = squareWidth / 2;
        g.setColor(new Color(0, 0, 150));
        g.fillOval(px + outerDelta, py + outerDelta, outerDiameter, outerDiameter);
        g.setColor(bg);
        g.fillOval(px + innerDelta, py + innerDelta, innerDiameter, innerDiameter);
        g.setColor(new Color(0, 0, 0));
        g.drawOval(px + outerDelta, py + outerDelta, outerDiameter, outerDiameter);
        g.drawOval(px + innerDelta, py + innerDelta, innerDiameter, innerDiameter);
    }

    /** Draws an X at pixels PX and PY, on G. */
    private void drawX(int px, int py, Graphics g) {
        int bigDelta = squareWidth / 4,
            smallDelta = squareWidth / 5,
            diff = bigDelta - smallDelta;
        int x1 = px + bigDelta,
            x2 = px + (squareWidth/2),
            x3 = px + squareWidth - bigDelta,
            x4 = px + squareWidth - smallDelta,
            x5 = x2 + diff,
            x6 = x4,
            x7 = x3,
            x8 = x2,
            x9 = x1,
            x10 = px + smallDelta,
            x11 = x2 - diff,
            x12 = x10;
        int y1 = py + smallDelta,
                y2 = py + (squareWidth/2) - diff,
                y3 = y1,
                y4 = py + bigDelta,
                y5 = py + (squareWidth/2),
                y6 = py + squareWidth - bigDelta,
                y7 = py + squareWidth - smallDelta,
                y8 = y5 + diff,
                y9 = y7,
                y10 = y6,
                y11 = y5,
                y12 = y4;
        g.setColor(new Color(150, 0, 0));
        g.fillPolygon(new int[]{x1, x6, x7, x12},
                        new int[]{y1, y6, y7, y12}, 4);
        g.fillPolygon(new int[]{x3, x4, x9, x10},
                        new int[]{y3, y4, y9, y10}, 4);

        int[] xs = new int[]{x1, x2, x3, x4, x5, x6, x7, x8, x9, x10, x11, x12, x1},
            ys = new int[]{y1, y2, y3, y4, y5, y6, y7, y8, y9, y10, y11, y12, y1};
        g.setColor(new Color(0, 0, 0));
        for (int i = 0; i < 12; i += 1) {
            g.drawLine(xs[i], ys[i], xs[i+1], ys[i+1]);
        }
    }

    /** Returns the top-left pixel for the square at [x, y, z]. */
    private static int[] squarePixels(int[] coords) {
        int x = coords[0], y = coords[1], z = coords[2];

        int startOfGrid = squareWidth + squareWidth * (cubeLength + 1) * z;
        int px = startOfGrid + squareWidth * x;
        int py = squareWidth * (y + 1);

        return new int[]{px, py};
    }

    /** Returns the square type at (x, y, z). Null if invalid. */
    public SquareFill getSquare(int x, int y, int z) {
        if (validSquare(x, y, z)) {
            return squares[x][y][z];
        }
        return null;
    }

    /** Returns the square type at coords = [x, y, z]. Null if invalid. */
    public SquareFill getSquare(int[] coords) {
        if (coords == null || coords.length != 3) {
            return null;
        }
        return getSquare(coords[0], coords[1], coords[2]);
    }

    /** Returns whether the coordinates (x, y, z) are valid. */
    private boolean validSquare(int x, int y, int z) {
        return x < cubeLength && y < cubeLength && z < cubeLength
                && x >= 0 && y >= 0 && z >= 0;
    }

    /** Returns a list of all empty squares in the board. */
    public ArrayList<int[]> emptySquares() {
        ArrayList<int[]> empty = new ArrayList<>();
        for (int x = 0; x < cubeLength; x += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                for (int z = 0; z < cubeLength; z += 1) {
                    if (squares[x][y][z] == SquareFill.EMPTY) {
                        empty.add(new int[]{x, y, z});
                    }
                }
            }
        }
        return empty;
    }

    @Override
    public String toString() {
        String str = "";
        for (int z = 0; z < cubeLength; z += 1) {
            for (int y = 0; y < cubeLength; y += 1) {
                for (int x = 0; x < cubeLength; x += 1) {
                    str += getSquare(x, y, z).toString() + " ";
                }
                str += "\n";
            }
            str += "\n";
        }
        return str;
    }

    /** All possible states for a square to be in. */
    public enum SquareFill {
        EMPTY {
            public String toString() {
                return "_";
            }
        },
        O {
            public String toString() {
                return "o";
            }
        },
        O_WIN {
            public String toString() {
                return "O";
            }
        },
        X {
            public String toString() {
                return "x";
            }
        },
        X_WIN {
            public String toString() {
                return "X";
            }
        }
    }
}
