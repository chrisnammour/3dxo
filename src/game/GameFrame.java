package game;

import java.awt.*;
import java.awt.image.BufferStrategy;
import java.util.Arrays;

import static game.Main.squareWidth;

/** Manages how the game runs. Contains the main game loop, from which
 * it calls for moves, and responds to commands to undo them.
 * Controls starting/stopping the game. */
public class GameFrame extends Canvas implements Runnable {
    /** The master GUI object which initialized this. */
    private final GUI gui;
    /** Whether the game loop is currently active. */
    private boolean looping = false;
    /** Whether the game loop should be terminated ASAP. */
    private boolean terminate = false;
    /** The current Board. */
    private Board board;
    /** The current player ID, either 0 or 1. */
    private int currPlayerID;
    /** The Players of the game. */
    private final Player[] players = new Player[2];

    /** Initializes the Game Frame with a mouse-click processor. */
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
    public void newRound(int numPlayers, int startPlayer, Board b) {
        System.out.println("New round!");
        stopLoop();
        board = b;
        currPlayerID = startPlayer;
        switch (numPlayers) {
            case 0:
                players[0] = new MachinePlayer(0);
                players[1] = new MachinePlayer(1);
                break;
            case 1:
                players[0] = new HumanPlayer();
                players[1] = new MachinePlayer(1);
                break;
            default:
                players[0] = new HumanPlayer();
                players[1] = new HumanPlayer();
        }
        startFrame();
        Thread gameLoop = new Thread(this);
        gameLoop.start();
    }

    /** Runs the game until someone wins, or it is terminated.
     * Alternates between players, each time asking for a move.
     * Verifies that this move is valid, and executes it if possible,
     * else asks for another. Displays the win when done. */
    @Override
    public void run() {
        looping = true;
        while (board.winner() < 0 && !terminate) {
            int[] moveCoords = players[currPlayerID].getMove(board);
            boolean moveMade = board.makeMove(moveCoords, currPlayerID);
            while (!moveMade && !terminate) {
                moveCoords = players[currPlayerID].getMove(board);
                moveMade = board.makeMove(moveCoords, currPlayerID);
            }
            System.out.println("Player " + currPlayerID + ": " + Arrays.toString(moveCoords));
            if (moveMade) {
                drawSquare(moveCoords);
                currPlayerID = 1 - currPlayerID;
            }
        }
        looping = false;
        if (!terminate) {
            displayWinner();
        }
        terminate = false;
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

    /** Draws the winner on screen, assuming their winning squares have
     *  already been changed in the board. */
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

    /** Interrupts the game loop if it is running. Forces human move search to stop. */
    private void stopLoop() {
        if (looping) {
            terminate = true;
            players[currPlayerID].giveUp();
        }
    }

    /** Send the given move to the current player, if human. */
    public void sendMove(int[] coords) {
        Player curr = players[currPlayerID];
        if (curr instanceof HumanPlayer) {
            ((HumanPlayer) curr).saveMove(coords);
        }
    }

    /** Undoes moves according to which players are playing.
     * If single-player, and it's the human's turn, undoes two moves.
     * Otherwise, only undoes 1. Only happens if board.undo() returns true. */
    public void undoMoves() {
        BufferStrategy bs = getBufferStrategy();
        Graphics g = bs.getDrawGraphics();
        boolean succeeded = false;
        int startPlayer = currPlayerID;
        int numPlayers = 1;
        if (players[1] instanceof HumanPlayer) {
            succeeded = board.undo(1);
            startPlayer = 1 - currPlayerID;
            numPlayers = 2;
        } else if (currPlayerID == 0) {
            succeeded = board.undo(2);
        }
        if (succeeded) {
            stopLoop();
            newRound(numPlayers, startPlayer, board);
            bs.show();
            g.dispose();
        }
    }
}

