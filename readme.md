# Word Frequency Counter Using Multithreading

## Overview

This program reads a text file, splits it into multiple segments, and uses separate threads to count word frequencies in each segment. The main thread then consolidates all thread results into a final word frequency count.

## Requirements

- Java 8 or higher
- Any text file to analyze

## How to Compile

Open a terminal or command prompt in the directory containing the Java file and run:

```bash
javac WordFrequencyApp.java
```

## How to Run

### Basic Usage

```bash
java WordFrequencyApp <filename> <number_of_segments>
```

### Example

```bash
java WordFrequencyApp sample.txt 4
```

## Create a Sample Text File

If you do not have a text file, create one called `sample.txt`:

```bash
echo "This is a sample text file for testing. This file has repeated words." > sample.txt
```

## Expected Output

The program will display:

1. **Thread Results** - Word frequencies from each thread
2. **Final Consolidated Results** - Combined word frequencies from all threads
3. **Statistics** - Total unique words, total occurrences, and processing time

## Command Line Arguments

| Argument | Description | Example |
|---|---|---|
| `filename` | Path to the text file to analyze | `sample.txt` |
| `number_of_segments` | Number of segments/threads to use | `4` |

## Troubleshooting

### File Not Found Error

```text
Error: File 'sample.txt' not found!
```

**Solution:** Make sure the file exists in the same directory as the Java program, or provide the full file path.

### Wrong Number of Arguments

```text
Usage: java WordFrequencyApp <filename> <number_of_segments>
```

**Solution:** Provide both arguments as shown in the example.

## How It Works

1. **Read File** - Loads the entire text file into memory.
2. **Split Text** - Divides the text into `N` segments and tries to break at word boundaries.
3. **Create Threads** - Creates one thread per segment.
4. **Process Segments** - Each thread counts words in its assigned segment.
5. **Wait for Completion** - The main thread waits for all threads to finish.
6. **Consolidate Results** - Combines all thread results into one final count.
7. **Display Output** - Shows intermediate thread results and final consolidated results.


## Author

Bigyan Devkota

## License

This project is for educational purposes.