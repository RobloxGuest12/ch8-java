package com.robloxguest12.ch8;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Main emulator window GUI.
 * Contains the display, controls, and status information.
 */
public class EmulatorWindow extends JFrame {

    private Chip8 chip8;
    private final Keyboard keyboard;
    private EmulatorRunner runner;

    // UI Components
    private Display chip8Display;
    private JLabel romLabel;
    private JTextField speedField;
    private JButton startButton;
    private JButton pauseButton;
    private JButton resetButton;
    private JLabel statusLabel;

    public EmulatorWindow(Chip8 chip8) {
        this.chip8 = chip8;
        this.keyboard = new Keyboard();

        // Set up the main window
        setTitle("CHIP-8 Emulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Create the menu bar
        createMenuBar();

        // Create the center panel (display + controls)
        createCenterPanel();

        // Create the bottom panel (status and controls)
        createBottomPanel();

                // Pack and show
        pack();
        setLocationRelativeTo(null); // Center on screen
        setResizable(false);
        setVisible(true);
    }


    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");

        JMenuItem loadItem = new JMenuItem("Load ROM...");
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(e -> loadRom());

        JMenuItem resetItem = new JMenuItem("Reset");
        resetItem.addActionListener(e -> reset());

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(loadItem);
        fileMenu.add(resetItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "CHIP-8 Emulator\nVersion 1.0.0\n\nA functional CHIP-8 emulator written in Java 25.",
                        "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void loadRom() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "CHIP-8 ROM files (*.ch8, *.rom)", "ch8", "rom"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = chooser.getSelectedFile();
            try {
                RomLoader.loadRomInto(chip8, selectedFile.getAbsolutePath());
                romLabel.setText("ROM: " + selectedFile.getName());
                statusLabel.setText("Ready - " + selectedFile.getName());
                keyboard.reset();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error loading ROM: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void reset() {
        chip8 = new Chip8();
        keyboard.reset();
        chip8Display.setDisplay(chip8.getDisplay());
        if (runner != null) {
            runner.stopRunner();
            runner = null;
        }
        updateUIState();
        pack();
        setTitle("CHIP-8 Emulator");
    }

    private void createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Create the CHIP-8 display
        chip8Display = new Display();
        // The display reads from chip8.getDisplay() directly in paintComponent
        // No direct callback needed - EmulatorRunner will fire property changes

        // Add display to center panel with a titled border
        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setBorder(BorderFactory.createTitledBorder("Display"));
        displayPanel.add(chip8Display, BorderLayout.CENTER);

        // Add key instructions below the display
        JPanel keyPanel = new JPanel(new GridLayout(4, 4));
        keyPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        String[] keyLabels = {"1", "2", "3", "C",
                "4", "5", "6", "D",
                "7", "8", "9", "E",
                "A", "0", "B", "F"};
        for (String label : keyLabels) {
            JButton button = new JButton(label);
            button.setFocusable(false);
            button.setEnabled(false);
            keyPanel.add(button);
        }
        displayPanel.add(keyPanel, BorderLayout.SOUTH);

        centerPanel.add(displayPanel, BorderLayout.CENTER);

        // Add key bindings panel on the right
        JPanel bindingPanel = new JPanel(new BorderLayout());
        bindingPanel.setBorder(BorderFactory.createTitledBorder("Keyboard Controls"));
        JTextArea keyInfo = new JTextArea(
                "CHIP-8 -> Keyboard\n" +
                        "1 -> 1\n" +
                        "2 -> 2\n" +
                        "3 -> 3\n" +
                        "C -> Q\n" +
                        "4 -> 4\n" +
                        "5 -> 5\n" +
                        "6 -> 6\n" +
                        "D -> W\n" +
                        "7 -> 7\n" +
                        "8 -> 8\n" +
                        "9 -> 9\n" +
                        "E -> E\n" +
                        "A -> A\n" +
                        "0 -> 0\n" +
                        "B -> S\n" +
                        "F -> F");
        keyInfo.setEditable(false);
        keyInfo.setFont(new Font("Monospaced", Font.PLAIN, 11));
        bindingPanel.add(keyInfo, BorderLayout.CENTER);
        bindingPanel.setPreferredSize(new Dimension(150, 0));

        // Add both panels
        JPanel combined = new JPanel(new BorderLayout());
        combined.add(centerPanel, BorderLayout.CENTER);
        combined.add(bindingPanel, BorderLayout.EAST);

        add(combined, BorderLayout.CENTER);
    }

    private void refreshDisplay() {
        chip8Display.repaint();
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Status panel (left)
        statusLabel = new JLabel("No ROM loaded");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        // Control panel (center)
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        // Speed control
        JLabel speedLabel = new JLabel("Speed (Hz):");
        speedField = new JTextField("500", 6);
        speedField.setHorizontalAlignment(JTextField.CENTER);
        speedField.setToolTipText("Emulation speed - higher = faster but may be unstable");

        startButton = new JButton("Start");
        startButton.setActionCommand("start");
        startButton.addActionListener(e -> startEmulation());

        pauseButton = new JButton("Pause");
        pauseButton.setActionCommand("pause");
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> pauseEmulation());

        resetButton = new JButton("Reset");
        resetButton.setActionCommand("reset");
        resetButton.addActionListener(e -> reset());

        controlPanel.add(speedLabel);
        controlPanel.add(speedField);
        controlPanel.add(startButton);
        controlPanel.add(pauseButton);
        controlPanel.add(resetButton);

        bottomPanel.add(controlPanel, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        updateUIState();
    }

    private void updateUIState() {
        // Check if a ROM is loaded by checking if memory beyond 0x200 has content
        boolean hasRom = false;
        for (int i = 0x200; i < chip8.getMemory().length; i++) {
            if (chip8.getMemory()[i] != 0) {
                hasRom = true;
                break;
            }
        }

        startButton.setEnabled(hasRom && runner == null);
        pauseButton.setEnabled(runner != null && !runner.isPaused());
        resetButton.setEnabled(hasRom);
    }

    private void startEmulation() {
        int speed;
        try {
            speed = Integer.parseInt(speedField.getText());
            if (speed < 10) speed = 10;
            if (speed > 2000) speed = 2000;
        } catch (NumberFormatException e) {
            speed = 500;
            speedField.setText("500");
        }

        keyboard.reset();

        runner = new EmulatorRunner(chip8, keyboard, speed);
        runner.addPropertyChangeListener(e -> {
            if ("pc".equals(e.getPropertyName()) || "timerTick".equals(e.getPropertyName())) {
                // Sync display state from chip8 and repaint
                chip8Display.setDisplay(chip8.getDisplay());
                chip8Display.repaint();
                updateStatus();
            }
        });

        runner.start();
        updateUIState();
        setTitle("CHIP-8 Emulator - Running");
    }

    private void pauseEmulation() {
        if (runner != null) {
            runner.pause();
            updateUIState();
        }
    }

    private void updateStatus() {
        int pc = chip8.getPc();
        int i = chip8.getI();
        byte dt = chip8.getDelayTimer();
        byte st = chip8.getSoundTimer();
        String romName = "No ROM";
        if (romLabel.getText() != null && romLabel.getText().startsWith("ROM:")) {
            romName = romLabel.getText().substring(4);
        }
        statusLabel.setText("PC: 0x" + String.format("%03X", pc) +
                " | I: 0x" + String.format("%03X", i) +
                " | DT: " + (dt & 0xFF) +
                " | ST: " + (st & 0xFF) +
                " | ROM: " + romName);
    }

    // Inner class for consistency
    private static class StyledLabel extends JLabel {
        StyledLabel(String text) {
            setText(text);
            setFont(new Font("SansSerif", Font.PLAIN, 11));
        }
    }
}