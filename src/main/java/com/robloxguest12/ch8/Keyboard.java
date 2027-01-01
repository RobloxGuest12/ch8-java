package com.robloxguest12.ch8;

import java.awt.event.KeyEvent;

/**
 * CHIP-8 keyboard input handler.
 * Maps the standard QWERTY keyboard to the CHIP-8 hexadecimal keypad.
 * <p>
 * CHIP-8 Keypad Layout:
 *   1 2 3 C
 *   4 5 6 D
 *   7 8 9 E
 *   A 0 B F
 * <p>
 * Recommended keyboard mapping (most common):
 *   Keyboard:       1 2 3 4    Q W E R    A S D F    Z X C V
 *   CHIP-8:         1 2 3 C    4 5 6 D    7 8 9 E    A 0 B F
 * <p>
 * This mapping is used by most CHIP-8 emulators and provides good ergonomics.
 */
public class Keyboard {

    // CHIP-8 key values (0x0 - 0xF) mapped to Java KeyCodes
    // Index = CHIP-8 key value, Value = KeyCode
    private final int[] chip8ToKeyCode;

    // Track which CHIP-8 keys are currently pressed
    private final boolean[] keysPressed = new boolean[16];

    public Keyboard() {
        chip8ToKeyCode = new int[16];

        // Standard CHIP-8 to keyboard mapping:
        // 0x1 -> VK_1
        // 0x2 -> VK_2
        // 0x3 -> VK_3
        // 0xC -> VK_Q
        // 0x4 -> VK_4
        // 0x5 -> VK_5
        // 0x6 -> VK_6
        // 0xD -> VK_W
        // 0x7 -> VK_7
        // 0x8 -> VK_8
        // 0x9 -> VK_9
        // 0xE -> VK_E
        // 0xA -> VK_A
        // 0x0 -> VK_0
        // 0xB -> VK_S
        // 0xF -> VK_F
        chip8ToKeyCode[0x1] = KeyEvent.VK_1;
        chip8ToKeyCode[0x2] = KeyEvent.VK_2;
        chip8ToKeyCode[0x3] = KeyEvent.VK_3;
        chip8ToKeyCode[0xC] = KeyEvent.VK_Q;
        chip8ToKeyCode[0x4] = KeyEvent.VK_4;
        chip8ToKeyCode[0x5] = KeyEvent.VK_5;
        chip8ToKeyCode[0x6] = KeyEvent.VK_6;
        chip8ToKeyCode[0xD] = KeyEvent.VK_W;
        chip8ToKeyCode[0x7] = KeyEvent.VK_7;
        chip8ToKeyCode[0x8] = KeyEvent.VK_8;
        chip8ToKeyCode[0x9] = KeyEvent.VK_9;
        chip8ToKeyCode[0xE] = KeyEvent.VK_E;
        chip8ToKeyCode[0xA] = KeyEvent.VK_A;
        chip8ToKeyCode[0x0] = KeyEvent.VK_0;
        chip8ToKeyCode[0xB] = KeyEvent.VK_S;
        chip8ToKeyCode[0xF] = KeyEvent.VK_F;
    }

    /**
     * Check if the given KeyCode corresponds to a CHIP-8 key.
     *
     * @param keyCode the Java KeyCode to check
     * @return true if this key maps to a CHIP-8 key
     */
    public boolean isMappedKey(int keyCode) {
        for (int i = 0; i < chip8ToKeyCode.length; i++) {
            if (chip8ToKeyCode[i] == keyCode) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get the CHIP-8 key value (0x0-0xF) for a given KeyCode.
     *
     * @param keyCode the Java KeyCode
     * @return the CHIP-8 key value, or -1 if not mapped
     */
    public int getChip8Key(int keyCode) {
        for (int i = 0; i < chip8ToKeyCode.length; i++) {
            if (chip8ToKeyCode[i] == keyCode) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Mark a key as pressed.
     * Called when a key is pressed down.
     *
     * @param keyCode the Java KeyCode
     */
    public void keyPressed(int keyCode) {
        int chip8Key = getChip8Key(keyCode);
        if (chip8Key >= 0) {
            keysPressed[chip8Key] = true;
        }
    }

    /**
     * Mark a key as released.
     * Called when a key is released.
     *
     * @param keyCode the Java KeyCode
     */
    public void keyReleased(int keyCode) {
        int chip8Key = getChip8Key(keyCode);
        if (chip8Key >= 0) {
            keysPressed[chip8Key] = false;
        }
    }

    /**
     * Get whether a specific CHIP-8 key is currently pressed.
     *
     * @param chip8Key the CHIP-8 key value (0x0-0xF)
     * @return true if the key is pressed
     */
    public boolean isPressed(int chip8Key) {
        if (chip8Key < 0 || chip8Key > 15) {
            return false;
        }
        return keysPressed[chip8Key];
    }

    /**
     * Get all currently pressed CHIP-8 key values.
     *
     * @return array of currently pressed CHIP-8 key values (0x0-0xF)
     */
    public int[] getPressedKeys() {
        java.util.ArrayList<Integer> pressed = new java.util.ArrayList<>();
        for (int i = 0; i < 16; i++) {
            if (keysPressed[i]) {
                pressed.add(i);
            }
        }
        int[] result = new int[pressed.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = pressed.get(i);
        }
        return result;
    }

    /**
     * Reset all key states (for reset functionality).
     */
    public void reset() {
        java.util.Arrays.fill(keysPressed, false);
    }
}