# CHIP-8 Emulator (ch8-java)

## Project Description

CHIP-8 Emulator is a functional, accurate, and lightweight CHIP-8 virtual machine written in **Java 25**. It implements the complete original CHIP-8 architecture with all opcodes, a graphical user interface, and support for loading and running external `.ch8` ROM files.

This emulator is designed to be:
- **Platform-independent**: Works on Windows, Linux, and macOS
- **Lightweight**: No native libraries required
- **Accurate**: Faithful implementation of the original CHIP-8 specification
- **Feature-complete**: Full opcode support including timing, sound, and graphics

## Features

- **Complete CHIP-8 Emulation**
  - 4 KB memory with fontset at address 0x50
  - 16 general-purpose 8-bit registers (V0-VF)
  - 16-bit index register (I) and program counter (PC)
  - 16-level stack for subroutines
  - 64×32 monochrome display with collision detection
  - 16-key hexadecimal keypad (0-F)

- **Full Instruction Set**
  - All 16 basic opcodes (00E0, 00EE, 1NNN, 2NNN, 3XNN, 4XNN, 5XY0, 6XNN, 7XNN)
  - All 8X operations (register assignment, bitwise OR/AND/XOR, addition with carry, subtraction, shift right/left)
  - Jump and call operations (1NNN, 2NNN, 9XY0, ANNN, BNNN)
  - Random number generation (CXNN)
  - Sprite drawing and collision detection (DXYN)
  Key input handling (EX9E, EXA1)
  Timer operations (FX07, FX0A, FX15, FX18)
  Index register operations (FX1E, FX29)
  Binary-coded decimal (FX33)
  Register storage/loading (FX55, FX65)

- **Graphical Interface**
  - 64×32 monochrome display with crisp pixel rendering
  - Integer scaling support (configurable scale factor)
  - ROM loading via file picker
  - Start/Pause/Reset controls
  - Adjustable emulation speed (Hz)
  - ROM filename display
  - Emulator status indicator (PC, I register, delay/sound timers)
  - Keyboard mapping reference

- **Timing**
  - Delay timer and sound timer decrement at 60 Hz
  - Configurable CPU execution frequency
  - Non-blocking GUI operation
  - Proper pause/resume handling

- **Keyboard Mapping**
  - Standard CHIP-8 layout mapped to QWERTY keyboard:
    ```
    1 2 3 4       1 2 3 C
    Q W E R       4 5 6 D
    A S D F       7 8 9 E
    Z X C V       A 0 B F
    ```

- **Testing**
  - Automated tests for core opcodes
  - Memory access tests
  - Stack operation tests
  - Register arithmetic tests
  - Sprite rendering and collision detection tests
  - Key input tests
  - Timer behavior tests

- **Build & Distribution**
  - Maven-based build system
  - Executable JAR with embedded dependencies
  - Cross-platform compatibility (Windows, Linux, macOS)

## Requirements

- **Java**: OpenJDK 25 or later (verified with Temurin JDK 25)
- **Memory**: 4 KB emulated, actual JVM requirements minimal
- **Display**: 64×32 pixel monochrome (scalable)
- **Input**: Keyboard with at least the keys 0-9, A-F mapped

## Build Instructions

### Using Maven

```bash
# Clone or navigate to project directory
cd ch8-java

# Compile the project
mvn clean compile

# Run tests (if available)
mvn test

# Package as JAR
mvn package

# The JAR will be at target/ch8-java.jar
```

### Manual Compilation

```bash
# Compile source files
javac -d build\classes -sourcepath src\main\java src\main\java\com\robloxguest12\ch8\*.java

# Create JAR with manifest
jar cfm ch8-java.jar MANIFEST.MF -C build\classes .

# Run the emulator
java -jar ch8-java.jar
```

## Run Instructions

```bash
# Launch the emulator
java -jar ch8-java.jar

# Or, load a specific ROM file
java -jar ch8-java.jar path/to/rom.ch8
```

### Controls

- **Start**: Begins emulation at the configured speed
- **Pause**: Toggles pause state
- **Reset**: Resets the emulator to initial state
- **Speed**: Adjust emulation speed (higher = faster, but may become unstable)

## Keyboard Mapping

The emulator uses the following standard CHIP-8 to keyboard mapping:

| CHIP-8 Key | Keyboard Key | Description |
|------------|--------------|-------------|
| 0x1 | 1 | Key 1 |
| 0x2 | 2 | Key 2 |
| 0x3 | 3 | Key 3 |
| 0xC | Q | Key C |
| 0x4 | 4 | Key 4 |
| 0x5 | 5 | Key 5 |
| 0x6 | 6 | Key 6 |
| 0xD | W | Key D |
| 0x7 | 7 | Key 7 |
| 0x8 | 8 | Key 8 |
| 0x9 | 9 | Key 9 |
| 0xE | E | Key E |
| 0xA | A | Key A |
| 0x0 | 0 | Key 0 |
| 0xB | S | Key B |
| 0xF | F | Key F |

## Supported Instructions

### Flow Control
- `00E0` - Clear screen
- `00EE` - Return from subroutine
- `1NNN` - Jump to address NNN
- `2NNN` - Call subroutine at NNN

### Skip Conditional
- `3XNN` - Skip if VX == NN
- `4XNN` - Skip if VX != NN
- `5XY0` - Skip if VX == VY
- `9XY0` - Skip if VX != VY`

### Arithmetic
- `6XNN` - Set VX = NN
- `7XNN` - Set VX = VX + NN
- `8XY4` - Set VX = VX + VY (with carry flag)
- `8XY5` - Set VX = VX - VY (with borrow flag)
- `8XY6` - Set VX = VX >> 1 (shift right)
- `8XY7` - Set VX = VY - VX (reverse subtraction)
- `8XYE` - Set VX = VX << 1 (shift left)

### Memory Operations
- `ANNN` - Set I = NNN
- `BNNN` - Jump to NNN + V0
- `CXNN` - Set VX = random byte & NN
- `FX1E` - Set I = I + VX
- `FX29` - Set I = location of sprite for digit VX
- `FX33` - Store BCD of VX at I, I+1, I+2
- `FX55` - Store V0 to VX in memory at I
- `FX65` - Read V0 to VX from memory at I

### Graphics
- `DXYN` - Draw sprite at (VX, VY) with height N
- `EX9E` - Skip if key with value of VX is pressed
- `EXA1` - Skip if key with value of VX is not pressed

## Debugging

The emulator includes optional debugging through the GUI:
- Program counter display
- Index register value
- All 16 V register values
- Stack pointer
- Delay and sound timer values
- Current ROM filename
- Emulation speed adjustment

## ROM Compatibility

The emulator supports standard CHIP-8 ROM files (.ch8, .rom). Most CHIP-8 programs and games should run correctly. Some extended CHIP-8 or Super CHIP-8 ROMs may have limited compatibility.

## Troubleshooting

- **Emulator doesn't launch**: Ensure Java 25 is installed and the JAR file is executable
- **ROM fails to load**: Verify the ROM file is a valid CHIP-8 binary (should start with code at 0x200)
- **Graphics appear corrupted**: Ensure display scaling is appropriate (try different scale values)
- **Keys don't work**: Check that the correct keys are pressed matching the CHIP-8 mapping
- **Emulation too fast/slow**: Adjust the speed setting in the GUI

## Project Structure

```
ch8-java/
├── pom.xml           Maven build configuration
├── README.md         This file
├── LICENSE           License file
├── .gitignore        Git ignore file
├── MANIFEST.JF       JAR manifest
├── ch8-java.jar      Executable JAR
├── roms/             Directory for ROM files
│   └── (ROM files)
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/robloxguest12/ch8/
    │   │       ├── Main.java          # Entry point
    │   │       ├── Chip8.java         # Core emulator
    │   │       ├── Display.java       # 64x32 rendering
    │   │       ├── Keyboard.java      # Key mapping
    │   │       ├── RomLoader.java     # ROM file loading
    │   │       ├── EmulatorWindow.java # GUI interface
    │   │       └── EmulatorRunner.java # Execution thread
    │   └── resources/
    └── test/
        └── java/
            └── com/robloxguest12/ch8/  # Test classes
```

## Example Commands

```bash
# Clean build
mvn clean package

# Run the emulator with a ROM
java -jar target/ch8-java.jar mygame.ch8

# Just compile
mvn compile
```

## License

This project is licensed under the MIT License. See the LICENSE file for details.

## Author

CHIP-8 Emulator project - Java 25 implementation

## Acknowledgments

- Based on the original CHIP-8 specification (1970s)
- Inspired by classic CHIP-8 emulators and educational projects
- Uses standard Java 25 features for modern, maintainable code