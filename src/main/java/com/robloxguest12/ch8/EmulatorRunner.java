package com.robloxguest12.ch8;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Emulator runner thread.
 * Runs the CHIP-8 emulator cycle at a configurable frequency.
 * Handles the separation between CPU execution and GUI rendering.
 */
public class EmulatorRunner extends Thread {

    private final Chip8 chip8;
    private final Keyboard keyboard;
    private final int targetFrequency; // Target CPU cycles per second
    private volatile boolean running = true;
    private volatile boolean paused = false;
    private long lastTimerTick = 0;
    private long cycleCount = 0;

    // PropertyChangeSupport for firing property change events
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    public EmulatorRunner(Chip8 chip8, Keyboard keyboard, int targetFrequency) {
        this.chip8 = chip8;
        this.keyboard = keyboard;
        this.targetFrequency = targetFrequency;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    public void run() {
        // Calculate the delay between cycles in nanoseconds
        long nanosPerCycle = 1_000_000_000L / targetFrequency;

        long lastTime = System.nanoTime();

        while (running) {
            // Wait until not paused
            while (paused && running) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            if (!running) break;

            long now = System.nanoTime();
            long elapsed = now - lastTime;

            // Execute cycles based on elapsed time
            if (elapsed >= nanosPerCycle) {
                // Run one cycle (not multiple, to keep timing smooth)
                int opcode = chip8.cycle();
                cycleCount++;

                // Fire property change event for PC update
                // Save PC before it was incremented by cycle()
                int oldPC = chip8.getPc() - 2; // PC was just incremented by 2 in cycle()
                pcs.firePropertyChange("pc", oldPC, chip8.getPc());
            }

            // Handle timer ticks at 60 Hz
            long currentTime = System.nanoTime();
            if (currentTime - lastTimerTick >= 1_000_000_000L / 60) {
                chip8.tickTimers();
                lastTimerTick = currentTime;
                pcs.firePropertyChange("timerTick", null, null);
            }

            lastTime = System.nanoTime();

            // Small sleep to prevent busy-waiting when caught up
            if (elapsed < nanosPerCycle) {
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * Pause the emulator.
     */
    public void pause() {
        paused = !paused;
    }

    /**
     * Check if the emulator is paused.
     *
     * @return true if paused
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Stop the emulator thread.
     */
    public void stopRunner() {
        running = false;
        interrupt();
    }

    /**
     * Get the number of cycles executed.
     *
     * @return cycle count
     */
    public long getCycleCount() {
        return cycleCount;
    }
}