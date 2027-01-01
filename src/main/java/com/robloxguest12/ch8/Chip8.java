package com.robloxguest12.ch8;

import java.util.Random;

/**
 * Core CHIP-8 emulator.
 * Implements the original CHIP-8 virtual machine with all required features.
 */
public class Chip8 {

    // Memory: 4 KB = 0x1000 bytes
    private final byte[] memory = new byte[4096];

    // 16 general-purpose 8-bit registers V0-VF
    private final byte[] V = new byte[16];

    // 16-bit index register
    private int I;

    // 16-bit program counter
    private int pc;

    // 16-level stack for subroutines
    private final short[] stack = new short[16];
    private int sp; // stack pointer

    // Delay timer and sound timer
    private byte delayTimer;
    private byte soundTimer;

    // 64x32 monochrome display (2048 pixels)
    private final boolean[] display = new boolean[64 * 32];

    // 16-key hexadecimal keypad
    private final boolean[] keys = new boolean[16];

    // Program counter start address
    private static final int PROGRAM_START = 0x200;

    // Fontset: 80 bytes (5 bytes per digit, 16 digits)
    private static final byte[] FONTSET = {
            (byte) 0xF0, (byte) 0x90, (byte) 0x90, (byte) 0x90, (byte) 0xF0, // 0
            (byte) 0x20, (byte) 0x60, (byte) 0x20, (byte) 0x20, (byte) 0x70, // 1
            (byte) 0xF0, (byte) 0x10, (byte) 0xF0, (byte) 0x80, (byte) 0xF0, // 2
            (byte) 0xF0, (byte) 0x10, (byte) 0xF0, (byte) 0x10, (byte) 0xF0, // 3
            (byte) 0x90, (byte) 0x90, (byte) 0xF0, (byte) 0x10, (byte) 0x10, // 4
            (byte) 0xF0, (byte) 0x80, (byte) 0xF0, (byte) 0x10, (byte) 0xF0, // 5
            (byte) 0xF0, (byte) 0x80, (byte) 0xF0, (byte) 0x90, (byte) 0xF0, // 6
            (byte) 0xF0, (byte) 0x10, (byte) 0x10, (byte) 0x10, (byte) 0xF0, // 7
            (byte) 0xF0, (byte) 0x90, (byte) 0xF0, (byte) 0x90, (byte) 0xF0, // 8
            (byte) 0xF0, (byte) 0x90, (byte) 0xF0, (byte) 0x10, (byte) 0xF0, // 9
            (byte) 0xE0, (byte) 0x90, (byte) 0xE0, (byte) 0x90, (byte) 0xE0, // A
            (byte) 0xF0, (byte) 0x80, (byte) 0x80, (byte) 0x80, (byte) 0xF0, // B
            (byte) 0xF0, (byte) 0x80, (byte) 0xF0, (byte) 0x80, (byte) 0xF0, // C
            (byte) 0xE0, (byte) 0x90, (byte) 0xE0, (byte) 0x90, (byte) 0xF0, // D
            (byte) 0xF0, (byte) 0x80, (byte) 0xF0, (byte) 0x80, (byte) 0xF0, // E
            (byte) 0xF0, (byte) 0x80, (byte) 0xF0, (byte) 0x80, (byte) 0x90  // F
    };

    // Random number generator
    private final Random random;

    public Chip8() {
        this.random = new Random();
        // Load fontset into memory at address 0x50
        loadFontset();
    }

    /**
     * Load the fontset into memory starting at address 0x50.
     */
    private void loadFontset() {
        for (int i = 0; i < FONTSET.length; i++) {
            memory[0x50 + i] = FONTSET[i];
        }
        pc = PROGRAM_START; // PC starts at 0x200
    }

    /**
     * Load a ROM into memory.
     *
     * @param romData byte array containing the ROM data
     */
    public void loadRom(byte[] romData) {
        // ROMs start at address 0x200
        if (romData.length + PROGRAM_START > memory.length) {
            throw new RuntimeException("ROM too large for memory!");
        }
        for (int i = 0; i < romData.length; i++) {
            memory[PROGRAM_START + i] = romData[i];
        }
        // Reset PC to program start (but don't overwrite fontset)
        pc = PROGRAM_START;
    }

    /**
     * Emulate one CPU cycle.
     * Returns the current opcode for the caller.
     */
    public int cycle() {
        // Fetch opcode (2 bytes, big-endian)
        int opcode = (memory[pc] << 8) | memory[pc + 1];

        // Decode and execute
        execute(opcode);

        // Increment PC by 2 (most instructions)
        // Note: Some instructions modify PC directly (jumps, calls, skips)
        pc += 2;

        return opcode;
    }

    /**
     * Execute the given opcode.
     */
    private void execute(int opcode) {
        int instruction = opcode & 0xF000; // High nibble
        int x = (opcode & 0x0F00) >> 8;   // Second nibble
        int y = (opcode & 0x00F0) >> 4;   // Third nibble
        int n = opcode & 0x000F;          // Low nibble
        int nn = opcode & 0x00FF;         // Low byte
        int nnn = opcode & 0x0FFF;        // Low 12 bits

        switch (instruction) {
            case 0x0000: // 0xxx
                handle0xxx(opcode, nnn);
                break;
            case 0x1000: // 1NNN - Jump to address NNN
                jump(nn);
                break;
            case 0x2000: // 2NNN - Call subroutine at NNN
                call(nn);
                break;
            case 0x3000: // 3XNN - Skip if VX == NN
                skipEqual(x, nn);
                break;
            case 0x4000: // 4XNN - Skip if VX != NN
                skipNotEqual(x, nn);
                break;
            case 0x5000: // 5XY0 - Skip if VX == VY
                skipRegistersEqual(x, y);
                break;
            case 0x6000: // 6XNN - Set VX = NN
                loadImmediate(x, nn);
                break;
            case 0x7000: // 7XNN - Set VX += NN
                addImmediate(x, nn);
                break;
            case 0x8000: // 8XYZ
                handle8XYZ(opcode, x, y, n);
                break;
            case 0x9000: // 9XY0 - Skip if VX != VY
                skipRegistersNotEqual(x, y);
                break;
            case 0xA000: // ANN - Set I = NNN
                loadIndex(nn);
                break;
            case 0xB000: // BNNN - Jump to NNN + V0
                jumpWithOffset(nn);
                break;
            case 0xC000: // CXNN - Set VX = random byte & NN
                randomNumber(x, nn);
                break;
            case 0xD000: // DXYN - Draw sprite at (VX, VY) with height N
                drawSprite(x, y, nn);
                break;
            case 0xE000: // Exxy
                handleExxy(opcode, x, n);
                break;
            case 0xF000: // Fxxy
                handleFxxy(opcode, x, n);
                break;
            default:
                throw new RuntimeException("Unknown opcode: 0x" + String.format("%04X", opcode) + " at PC 0x" + String.format("%03X", pc - 2));
        }
    }

    // --- 0xxx handlers ---

    private void handle0xxx(int opcode, int nnn) {
        switch (opcode & 0x000F) {
            case 0x0000: // 00E0 - Clear screen
                clearDisplay();
                break;
            case 0x000E: // 00EE - Return from subroutine
                returnFromSubroutine();
                break;
            default:
                throw new RuntimeException("Unknown 0xxx opcode: 0x" + String.format("%04X", opcode));
        }
    }

    // --- 1xxx: Jump ---

    private void jump(int addr) {
        pc = addr - 2; // Because cycle() will add 2, so final PC = addr
    }

    // --- 2xxx: Call subroutine ---

    private void call(int addr) {
        // Push current PC onto stack
        stack[sp] = (short) pc;
        sp++;
        // Jump to address (pc will be incremented by cycle(), so set to addr-2)
        pc = addr - 2;
    }

    // --- 3xxx: Skip if VX == NN ---

    private void skipEqual(int x, int nn) {
        if (V[x] == nn) {
            pc += 2; // Skip next instruction
        }
    }

    // --- 4xxx: Skip if VX != NN ---

    private void skipNotEqual(int x, int nn) {
        if (V[x] != nn) {
            pc += 2; // Skip next instruction
        }
    }

    // --- 5xxx: Skip if VX == VY ---

    private void skipRegistersEqual(int x, int y) {
        if (V[x] == V[y]) {
            pc += 2; // Skip next instruction
        }
    }

    // --- 6xxx: Set VX = NN ---

    private void loadImmediate(int x, int nn) {
        V[x] = (byte) nn;
    }

    // --- 7xxx: Set VX += NN ---

    private void addImmediate(int x, int nn) {
        V[x] = (byte) (V[x] + nn);
        // VF is set to 0 for this operation per the original CHIP-8 spec
    }

    // --- 8xxx: Register operations ---

    private void handle8XYZ(int opcode, int x, int y, int n) {
        switch (n) {
            case 0x0: // 8XY0 - Set VX = VY
                V[x] = V[y];
                break;
            case 0x1: // 8XY1 - VX |= VY (bitwise OR)
                V[x] |= V[y];
                break;
            case 0x2: // 8XY2 - VX &= VY (bitwise AND)
                V[x] &= V[y];
                break;
            case 0x3: // 8XY3 - VX ^= VY (bitwise XOR)
                V[x] ^= V[y];
                break;
            case 0x4: // 8XY4 - VX += VY; set VF if carry
                addWithCarry(x, y);
                break;
            case 0x5: // 8XY5 - VX -= VY; set VF if no borrow
                subtract(x, y);
                break;
            case 0x6: // 8XY6 - Shift VX right by 1; VF = LSB before shift
                shiftRight(x);
                break;
            case 0x7: // 8XY7 - VX = VY - VX; set VF if no borrow
                reverseSubtract(x, y);
                break;
            case 0xE: // 8XYE - Shift VX left by 1; VF = MSB before shift
                shiftLeft(x);
                break;
            default:
                throw new RuntimeException("Unknown 8xxx opcode: 0x" + String.format("%04X", opcode));
        }
    }

    // --- 9xxx: Skip if VX != VY ---

    private void skipRegistersNotEqual(int x, int y) {
        if (V[x] != V[y]) {
            pc += 2; // Skip next instruction
        }
    }

    // --- Axxx: Set I = NNN ---

    private void loadIndex(int addr) {
        I = addr;
    }

    // --- Bxxx: Jump to NNN + V0 ---

    private void jumpWithOffset(int addr) {
        pc = addr + (V[0] & 0xFF);
        // Adjust because cycle will add 2
        this.pc = pc - 2;
    }

    // --- Cxnn: Set VX = random byte & NN ---

    private void randomNumber(int x, int nn) {
        byte randomByte = (byte) (random.nextInt(256));
        V[x] = (byte) (randomByte & nn);
    }

    // --- Dxxx: Draw sprite ---

    private void drawSprite(int x, int y, int height) {
        // Get the starting X position (modulo display width)
        int startX = V[x] % 64;
        // Get the starting Y position (modulo display height)
        int startY = V[y] % 32;

        // Set VF to 0 (collision flag)
        V[0xF] = 0;

        for (int row = 0; row < height; row++) {
            // Get the sprite data from memory at address I + row
            byte spriteByte = memory[I + row];

            // For each bit in the byte
            for (int col = 0; col < 8; col++) {
                // If the bit is set
                if ((spriteByte & (0x80 >> col)) != 0) {
                    int displayIndex = (startY + row) * 64 + (startX + col);

                    // Check for collision (pixel already set)
                    if (display[displayIndex]) {
                        V[0xF] = 1; // Collision detected
                    }

                    // XOR the pixel (draw or erase)
                    display[displayIndex] ^= true;
                }
            }
        }
    }

    // --- Exxy handlers ---

    private void handleExxy(int opcode, int x, int n) {
        switch (n) {
            case 0xE: // EX9E - Skip if key with the value of VX is pressed
                skipIfKeyPressed(x);
                break;
            case 0x1: // EXA1 - Skip if key with the value of VX is not pressed
                skipIfKeyNotPressed(x);
                break;
            default:
                throw new RuntimeException("Unknown Exxxx opcode: 0x" + String.format("%04X", opcode));
        }
    }

    // --- Fxxy handlers ---

    private void handleFxxy(int opcode, int x, int n) {
        switch (n) {
            case 0x07: // FX07 - Set VX to value of delay timer
                setDelayTimer(x);
                break;
            case 0x0A: // FX0A - Wait for a key press, store the key value in VX
                waitForKeyPress(x);
                break;
            case 0x15: // FX15 - Set delay timer to VX
                setDelayTimerValue(x);
                break;
            case 0x18: // FX18 - Set sound timer to VX
                setSoundTimerValue(x);
                break;
            case 0x1E: // FX1E - Add VX to I
                addToIndex(x);
                break;
            case 0x29: // FX29 - Set I to the location of the sprite for digit VX
                loadFontSprite(x);
                break;
            case 0x33: // FX33 - Store BCD of VX in memory at I, I+1, I+2
                storeBcd(x);
                break;
            case 0x55: // FX55 - Store registers V0 to VX in memory starting at I
                storeRegisters(x);
                break;
            case 0x65: // FX65 - Read registers V0 to VX from memory starting at I
                loadRegisters(x);
                break;
            default:
                throw new RuntimeException("Unknown Fxxx opcode: 0x" + String.format("%04X", opcode));
        }
    }

    // --- Instruction implementations ---

    private void clearDisplay() {
        for (int i = 0; i < display.length; i++) {
            display[i] = false;
        }
    }

    private void returnFromSubroutine() {
        sp--;
        pc = stack[sp];
    }

    private void skipIfKeyPressed(int x) {
        if (keys[V[x]]) {
            pc += 2; // Skip next instruction
        }
    }

    private void skipIfKeyNotPressed(int x) {
        if (!keys[V[x]]) {
            pc += 2; // Skip next instruction
        }
    }

    private void addWithCarry(int x, int y) {
        int sum = V[x] & 0xFF + V[y] & 0xFF;
        if (sum > 0xFF) {
            V[0xF] = 1; // Carry
        } else {
            V[0xF] = 0;
        }
        V[x] = (byte) (sum & 0xFF);
    }

    private void subtract(int x, int y) {
        if (V[x] >= V[y]) {
            V[0xF] = 1; // No borrow
        } else {
            V[0xF] = 0; // Borrow
        }
        V[x] = (byte) (V[x] - V[y]);
    }

    private void shiftRight(int x) {
        V[0xF] = (byte) (V[x] & 1); // Set VF to the least significant bit
        V[x] = (byte) ((V[x] >> 1) & 0xFF);
    }

    private void reverseSubtract(int x, int y) {
        if (V[y] >= V[x]) {
            V[0xF] = 1; // No borrow
        } else {
            V[0xF] = 0; // Borrow
        }
        V[x] = (byte) (V[y] - V[x]);
    }

    private void shiftLeft(int x) {
        V[0xF] = (byte) ((V[x] >> 7) & 1); // Set VF to the most significant bit
        V[x] = (byte) ((V[x] << 1) & 0xFF);
    }

    private void setDelayTimer(int x) {
        V[x] = delayTimer;
    }

    private void waitForKeyPress(int x) {
        // Wait for a key press - check if any key is currently pressed
        for (int i = 0; i < keys.length; i++) {
            if (keys[i]) {
                V[x] = (byte) i;
                return; // Key found, exit; PC will be re-adjusted by cycle()
            }
        }
        // No key pressed - don't advance PC, re-execute next cycle
        // Since cycle() will add 2 to pc, we need to subtract 2 to re-execute
        pc -= 2;
    }

    private void setDelayTimerValue(int x) {
        delayTimer = V[x];
    }

    private void setSoundTimerValue(int x) {
        soundTimer = V[x];
    }

    private void addToIndex(int x) {
        I += V[x] & 0xFF;
    }

    private void loadFontSprite(int x) {
        // Set I to the location of the sprite for digit VX
        // Fontset characters are 5 bytes each, starting at 0x50
        I = V[x] * 5;
    }

    private void storeBcd(int x) {
        // Store the BCD representation of VX in memory at address I
        // Hundreds digit at I, tens at I+1, ones at I+2
        byte value = V[x];
        memory[I] = (byte) (value / 100);
        memory[I + 1] = (byte) ((value / 10) % 10);
        memory[I + 2] = (byte) (value % 10);
    }

    private void storeRegisters(int x) {
        // Store V0 through VX in memory starting at address I
        for (int i = 0; i <= x; i++) {
            memory[I + i] = V[i];
        }
    }

    private void loadRegisters(int x) {
        // Read V0 through VX from memory starting at address I
        for (int i = 0; i <= x; i++) {
            V[i] = memory[I + i];
        }
    }

    // --- Public getters ---

    public byte[] getMemory() {
        return memory;
    }

    public byte[] getV() {
        return V;
    }

    public int getI() {
        return I;
    }

    public int getPc() {
        return pc;
    }

    public short[] getStack() {
        return stack;
    }

    public int getSp() {
        return sp;
    }

    public byte getDelayTimer() {
        return delayTimer;
    }

    public byte getSoundTimer() {
        return soundTimer;
    }

    public boolean[] getDisplay() {
        return display;
    }

    public boolean[] getKeys() {
        return keys;
    }

    /**
     * Get the program counter.
     *
     * @return the program counter value
     */
    public int getProgramCounter() {
        return pc;
    }

    /**
     * Get the index register.
     *
     * @return the index register value
     */
    public int getIndexRegister() {
        return I;
    }

    /**
     * Decrease delay timer and sound timer if appropriate.
     * Should be called at 60 Hz.
     */
    public void tickTimers() {
        if (delayTimer > 0) {
            delayTimer--;
        }
        if (soundTimer > 0) {
            soundTimer--;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Chip8{\n");
        sb.append("  pc=0x").append(String.format("%03X", pc)).append("\n");
        sb.append("  I=").append(String.format("%03X", I)).append("\n");
        sb.append("  V=");
        for (int i = 0; i < V.length; i++) {
            sb.append(String.format("V%d=0x%02X ", i, V[i]));
        }
        sb.append("\n  delayTimer=").append(delayTimer).append("\n");
        sb.append("  soundTimer=").append(soundTimer).append("\n");
        sb.append("  sp=").append(sp).append("\n");
        sb.append("  display[").append(display.length).append("]=").append("\n");
        sb.append("  }\n");
        sb.append("  keys=");
        for (int i = 0; i < keys.length; i++) {
            sb.append(keys[i] ? "1" : "0");
        }
        sb.append("\n}");
        return sb.toString();
    }
}