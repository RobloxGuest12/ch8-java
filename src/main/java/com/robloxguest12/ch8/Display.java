package com.robloxguest12.ch8;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * CHIP-8 display renderer.
 * 64x32 monochrome display with integer scaling support.
 */
public class Display extends JPanel {

    // Display dimensions
    private static final int WIDTH = 64;
    private static final int HEIGHT = 32;

    // Scaling factor (pixels per CHIP-8 pixel)
    private int scale = 10;

    // BufferedImage for off-screen rendering
    private BufferedImage image;

    // Array tracking display state (from Chip8)
    private boolean[] display;

    public Display() {
        // Initialize the display image
        image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        // Set background to black
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                image.setRGB(x, y, 0xFF000000); // Black
            }
        }
        setPreferredSize(new Dimension(
                WIDTH * scale,
                HEIGHT * scale));
    }

    /**
     * Set the display state from the emulator.
     *
     * @param display boolean array representing the 64x32 display
     */
    public void setDisplay(boolean[] display) {
        this.display = display;
        refresh();
    }

    /**
     * Get the current display state.
     *
     * @return boolean array representing the 64x32 display
     */
    public boolean[] getDisplay() {
        return display;
    }

    /**
     * Set the scale factor for rendering.
     *
     * @param scale pixels per CHIP-8 pixel (must be >= 1)
     */
    public void setScale(int scale) {
        this.scale = Math.max(1, scale);
        setPreferredSize(new Dimension(
                WIDTH * scale,
                HEIGHT * scale));
        refresh();
        revalidate();
        repaint();
    }

    /**
     * Get the current scale factor.
     *
     * @return pixels per CHIP-8 pixel
     */
    public int getScale() {
        return scale;
    }

    /**
     * Refresh the display image based on current display state.
     */
    private void refresh() {
        // Fill background with black
        Graphics2D g = image.createGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Draw pixels
        if (display != null) {
            g.setColor(Color.WHITE);
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    if (display[y * WIDTH + x]) {
                        g.fillRect(x * scale, y * scale, scale, scale);
                    }
                }
            }
        }

        g.dispose();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null) {
            g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
        }
    }
}