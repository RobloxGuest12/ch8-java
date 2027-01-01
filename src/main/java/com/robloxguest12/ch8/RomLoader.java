package com.robloxguest12.ch8;

import javax.swing.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * ROM loader for CHIP-8 .ch8 files.
 * Handles loading ROM binary data into the emulator's memory.
 */
public class RomLoader {

    /**
     * Load a ROM file from the given path into a byte array.
     *
     * @param path the file path to the ROM
     * @return byte array containing the ROM data
     * @throws IOException if the file cannot be read
     */
    public static byte[] loadRomFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException("ROM file not found: " + path);
        }
        if (!file.isFile()) {
            throw new IOException("Not a file: " + path);
        }
        byte[] data = Files.readAllBytes(file.toPath());
        return data;
    }

    /**
     * Load a ROM and pass it to the emulator's loadRom method.
     * ROMs are placed at address 0x200 in memory.
     *
     * @param chip8 the Chip8 emulator instance
     * @param path  the file path to the ROM
     * @throws IOException if the file cannot be read
     * @throws RuntimeException if the ROM is too large for memory
     */
    public static void loadRomInto(Chip8 chip8, String path) throws IOException {
        byte[] romData = loadRomFile(path);
        if (romData.length + 0x200 > chip8.getMemory().length) {
            throw new RuntimeException("ROM too large for memory! Size: " + romData.length + " bytes");
        }
        chip8.loadRom(romData);
    }
}