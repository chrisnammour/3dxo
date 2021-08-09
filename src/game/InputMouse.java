package game;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Arrays;

import static game.Main.cubeLength;
import static game.Main.squareWidth;

public class InputMouse implements MouseListener {

    /** Tracks the last square clicked, to be compared to release.
     * Stores null if not clicked on a valid square. */
    private static int[] clickCoords = null;

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        Point p = e.getPoint();
        clickCoords = squareCoords(p.x, p.y);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        Point p = e.getPoint();
        int[] releaseCoords = squareCoords(p.x, p.y);
        if (Arrays.equals(releaseCoords, clickCoords)) {
            gameFrame().sendMove(clickCoords);
        }
        clickCoords = null;
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    /** Returns the integer coordinates [x, y, z] corresponding to the given
     * pixel coordinates (px, py). Null if not on a square. */
    public static int[] squareCoords(int px, int py) {
        int x, y, z = -1;
        for (int i = 0; i < cubeLength; i += 1) {
            if (px > squareWidth + squareWidth * (cubeLength + 1) * i
                    && px <= squareWidth * (cubeLength + 1) * (i + 1)) {
                z = i;
            }
        }
        if (z < 0) {
            return null;
        }

        y = py / squareWidth - 1;
        if (y < 0 || y >= cubeLength) {
            return null;
        }

        int startOfGrid = squareWidth + squareWidth * (cubeLength + 1) * z;
        x = (px - startOfGrid) / squareWidth;
        if (x >= cubeLength) {
            return null;
        }

        return new int[]{x, y, z};
    }

    /** Returns the current gameFrame in use. */
    private static GameFrame gameFrame() {
        return Main.getGUI().getGameFrame();
    }
}
