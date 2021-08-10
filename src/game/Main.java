package game;

import java.awt.*;

/** 3D naughts and crosses.
 * Here I manage initialization of each game round, */
public class Main {
    /** The only two settings in the game: the dimension of the cube,
     * and the width of each square in pixels. */
    public static final int cubeLength = 4;
    public static final int squareWidth = 60;
    /** The background color of the board. */
    public static final Color bgColor = new Color(230, 230, 230);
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
                if (args[0].equals("1") || args[0].equals("2")) {
                    players = Integer.parseInt(args[0]);
                } else {
                    System.out.println("Number of players must be either 1 or 2.");
                    terminate = true;
                }
                break;
            case 2:
                if ((args[0].equals("1") || args[0].equals("2"))
                        && (args[1].equals("1") || args[1].equals("2"))) {
                    players = Integer.parseInt(args[0]);
                    starts = Integer.parseInt(args[1]) - 1;
                } else {
                    System.out.println("Number of players must be either 1 or 2.");
                    System.out.println("Starting player must be either 1 or 2.");
                    terminate = true;
                }
                break;
            default:
                System.out.println("Please use two arguments.");
                System.out.println("1: Number of players, must be either 1 or 2.");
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
