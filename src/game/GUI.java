package game;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;

import static game.Main.*;

public class GUI extends Canvas {
    /** The current master window. */
    private final JFrame window;
    /** The current Game Frame inside the master window. */
    private final GameFrame gameFrame;

    /** Initializes the outer window with a default size, centered on the screen.
     * Adds an inner GameFrame to it, which is saved and never changed. */
    GUI() {
        window = new JFrame("3D XO");

        int height = (cubeLength + 2) * squareWidth;
        int width =  (cubeLength*cubeLength + cubeLength + 1) * squareWidth;

        window.setSize(width, height);
        window.setResizable(false);
        window.setLocationRelativeTo(null);
        window.setIgnoreRepaint(true);
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        window.setBackground(bgColor);
        setIcon();

        gameFrame = new GameFrame(this);
        window.add(gameFrame);
        window.setVisible(true);
    }

    /** Sets the application's icon while running, if possible. */
    private void setIcon() {
        try {
            Image icon = ImageIO.read(new File("icon.png"));
            if (Taskbar.isTaskbarSupported()) {
                Taskbar.getTaskbar().setIconImage(icon);
            } else {
                window.setIconImage(icon);
            }
        } catch (IOException ignored) {
            System.out.println("Failed to load icon");
        }
    }

    /** Creates the outer window's menu bar, for settings and information.
     * Button clicks are processed by a shared instance of InputMenuBar. */
    public void makeMenuBar() {
        InputMenuBar listener = new InputMenuBar();

        JMenuBar menuBar = new JMenuBar();

        JMenu newGameMenu = new JMenu("New Game");
        menuBar.add(newGameMenu);

        JMenuItem newSinglePlayer = new JMenuItem("New 1-player game");
        newSinglePlayer.setActionCommand("1-player");
        newSinglePlayer.addActionListener(listener);

        newGameMenu.add(newSinglePlayer);

        JMenuItem newTwoPlayerX = new JMenuItem("New 2-player game (X starts)");
        newTwoPlayerX.setActionCommand("2-player-X");
        newTwoPlayerX.addActionListener(listener);

        newGameMenu.add(newTwoPlayerX);

        JMenuItem newTwoPlayerO = new JMenuItem("New 2-player game (O starts)");
        newTwoPlayerO.setActionCommand("2-player-O");
        newTwoPlayerO.addActionListener(listener);

        newGameMenu.add(newTwoPlayerO);

        JMenu optionsMenu = new JMenu("Options");
        menuBar.add(optionsMenu);

        JMenuItem undoButton = new JMenuItem("Undo");
        undoButton.setActionCommand("undo");
        undoButton.addActionListener(listener);

        optionsMenu.add(undoButton);

        optionsMenu.addSeparator();

        JMenuItem helpButton = new JMenuItem("Help");
        helpButton.setActionCommand("help");
        helpButton.addActionListener(listener);

        optionsMenu.add(helpButton);

        window.setJMenuBar(menuBar);
        window.pack();
    }

    /** Handles input from the Menu bar's buttons. */
    private class InputMenuBar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case "1-player":
                    newRound(1, 0); break;
                case "2-player-X":
                    newRound(2, 0); break;
                case "2-player-O":
                    newRound(2, 1); break;
                case "undo":
                    gameFrame.undoMoves(); break;
                case "help":
                    displayHelpText();
            }
        }
    }

    /** Starts a new round with the given number of humanPlayers. */
    private void newRound(int humanPlayers, int startPlayer) {
        gameFrame.newRound(humanPlayers, startPlayer, new Board());
    }

    /** Displays the help text file, src/help.html, over the current window. */
    private void displayHelpText() {
        JFrame frame = new JFrame("Help");
        JEditorPane dispPane = new JEditorPane();
        dispPane.setEditable(false);
        dispPane.setContentType("text/html");
        InputStream resource =
                GUI.class.getClassLoader().getResourceAsStream("help.html");
        StringWriter text = new StringWriter();
        try {
            for (int c = resource.read(); c >= 0; c = resource.read()) {
                text.write(c);
            }
            dispPane.setText(text.toString());
        } catch (NullPointerException | IOException e) {
            return;
        }
        JScrollPane scroller = new JScrollPane(dispPane);
        scroller.setVerticalScrollBarPolicy(scroller.VERTICAL_SCROLLBAR_ALWAYS);
        scroller.setPreferredSize(new Dimension(500, 700));
        frame.add(scroller);
        frame.pack();
        frame.setVisible(true);
    }

    /** Returns the width of the window. */
    public int windowWidth() {
        return window.getWidth();
    }

    /** Returns the height of the window. */
    public int windowHeight() {
        return window.getHeight();
    }

    /** Returns the GameFrame object in the main window. */
    public GameFrame getGameFrame() {
        return gameFrame;
    }
}

