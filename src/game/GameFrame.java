package game;

import java.awt.*;
import java.awt.image.BufferStrategy;

import static game.Main.squareWidth;

public class GameFrame extends Canvas {
    /** The master GUI object which initialized this. */
    private final GUI gui;
    /** Whether the game loop is currently active. */
    private boolean looping = false;
    /** Whether the game loop shuold be terminated ASAP. */
    private boolean terminate = false;
    /** The current Board. */
    private Board board;
    /** The current player ID, either 0 or 1. */
    private int currPlayerID;
    /** The Players of the game. */
    private final Player[] players = new Player[2];

    /** Initializes the Game Frame with a InputKey processor. */
    public GameFrame(GUI g) {
        gui = g;
        setFocusable(true);
        requestFocus();
        setVisible(true);
        setIgnoreRepaint(true);
        addMouseListener(new InputMouse());
    }

    /** (Re)sets infrastructure, draws the whole frame, then starts a new round.
     * Starts with player=startPlayer, and numPlayers human players.
     * Assumes these values are valid. */
    public void newRound(int numPlayers, int startPlayer) {
        stopLoop();
        board = new Board();
        currPlayerID = startPlayer;
        players[0] = new HumanPlayer();
        if (numPlayers == 1) {
            players[1] = new MachinePlayer();
        } else {
            players[1] = new HumanPlayer();
        }
        startFrame();
        gameLoop();
    }

    /** Runs the game until someone wins, or it is terminated.
     * Alternates between players, each time asking for a move.
     * Verifies that this move is valid, and executes it if possible,
     * else asks for another. Displays the win when done. */
    private void gameLoop() {
        looping = true;
        while (board.winner() < 0 && !terminate) {
            int[] moveCoords = players[currPlayerID].getMove(board);
            boolean moveMade = board.makeMove(moveCoords, currPlayerID);
            while (!moveMade) {
                moveCoords = players[currPlayerID].getMove(board);
                moveMade = board.makeMove(moveCoords, currPlayerID);
            }
            drawSquare(moveCoords);
            currPlayerID = 1 - currPlayerID;
        }
        looping = false;
        if (!terminate) {
            displayWinner();
        }
    }

    /** Draws every single sprite at the start of a game, and redraws the menu. */
    private void startFrame() {
        if (getBufferStrategy() == null) {
            createBufferStrategy(2);
        }
        BufferStrategy bs = getBufferStrategy();
        Graphics g = bs.getDrawGraphics();
        g.setColor(Main.bgColor);
        g.fillRect(0, 0, gui.windowWidth(), gui.windowHeight());
        board.drawAll(g);
        bs.show();
        g.dispose();
        gui.makeMenuBar();
    }

    /** Draws exactly one square at coords = [x, y, z]. */
    private void drawSquare(int[] coords) {
        BufferStrategy bs = getBufferStrategy();
        Graphics g = bs.getDrawGraphics();
        board.draw(coords, g);
        bs.show();
        g.dispose();
    }

    /** Draws the winner on screen, assuming their winning line has already been
     * changed in board. */
    private void displayWinner() {
        BufferStrategy bs = getBufferStrategy();
        Graphics g = bs.getDrawGraphics();
        board.drawAll(g);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        int width = gui.windowWidth();
        if (board.winner() == 0) {
            g.drawString("Player 1 wins!", width * 11 / 30, squareWidth * 4 / 5);
        } else {
            g.drawString("Player 2 wins!", width * 11 / 30, squareWidth * 4 / 5);
        }
        bs.show();
        g.dispose();
    }

    /** Interrupts the game loop if it is running. */
    private void stopLoop() {
        while (looping) {
            terminate = true;
        }
        terminate = false;
    }

    /** Send the given move to the current player, if human. */
    public void sendMove(int[] coords) {
        Player curr = players[currPlayerID];
        if (curr instanceof HumanPlayer) {
            ((HumanPlayer) curr).saveMove(coords);
        }
    }
}

