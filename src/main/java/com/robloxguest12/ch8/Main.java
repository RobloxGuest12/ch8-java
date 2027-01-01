package com.robloxguest12.ch8;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point for the CHIP-8 emulator.
 * Creates and shows the GUI window.
 */
public class Main {

    public static void main(String[] args) {
        // Run GUI creation on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Create the emulator instance
            Chip8 chip8 = new Chip8();

            // Create and show the main window
            EmulatorWindow window = new EmulatorWindow(chip8);

            // If a ROM path was provided as command-line argument, load it
            if (args.length > 0) {
                try {
                    RomLoader.loadRomInto(chip8, args[0]);
                    window.setTitle("CHIP-8 Emulator - " + new java.io.File(args[0]).getName());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(window,
                            "Error loading ROM: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}