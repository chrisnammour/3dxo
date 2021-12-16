package game;

import java.awt.*;
import java.util.Random;

/** 3D naughts and crosses.
 * @author Christopher Nammour.
 * Here I manage initialization of the game, with one master GUI window,
 * and its inner GameFrame for the game mechanics and updating graphics.
 * This class also stores global setting that can only be changed by manually
 * editing the code. */
public class Main {
    /** The dimension of the cube: how many unit squares per side. */
    public static final int cubeLength = 4;
    /** The width of each unit square in pixels. */
    public static final int squareWidth = 60;
    /** The background color of the board. */
    public static final Color bgColor = new Color(230, 230, 230);
    /** The entire game's randomizer object, for reproducible results. */
    public static final Random randomizer = new Random(17);
    /** Stores the current game's GUI controller. */
    private static GUI gui;

    /** Parses ARGS to set the number of players, and the starting player.*/
    public static void main(String[] args) {
        int players = 1, starts = 0;
        boolean terminate = false;
        switch (args.length) {
            case 0:
                break;
            case 1:
                if (args[0].equals("0") || args[0].equals("1") || args[0].equals("2")) {
                    players = Integer.parseInt(args[0]);
                } else {
                    System.out.println("Number of players must be 0, 1 or 2.");
                    terminate = true;
                }
                break;
            case 2:
                if ((args[0].equals("0") || args[0].equals("1") || args[0].equals("2"))
                        && (args[1].equals("1") || args[1].equals("2"))) {
                    players = Integer.parseInt(args[0]);
                    starts = Integer.parseInt(args[1]) - 1;
                } else {
                    System.out.println("Number of players must be 0, 1 or 2.");
                    System.out.println("Starting player must be either 1 or 2.");
                    terminate = true;
                }
                break;
            default:
                System.out.println("Please use two arguments.");
                System.out.println("1: Number of players, must be either 0, 1 or 2.");
                System.out.println("2: Starting player, must be either 1 or 2.");
                terminate = true;
        }
        if (!terminate) {
            gui = new GUI();
            gui.getGameFrame().newRound(players, starts, new Board());
        }
    }

    /** Returns the current GUI object. */
    public static GUI getGUI() {
        return gui;
    }
}
