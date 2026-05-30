import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

/**
 * WordFrequencyCounter class counts word frequencies in a text segment using a separate thread.
 * Each thread processes one segment of the file independently.
 */
class WordFrequencyCounter implements Runnable 
{
    private String segment;
    private int threadId;
    private Map<String, Integer> wordCount;
    private static final Object printLock = new Object();
    
    /**
     * Constructor for WordFrequencyCounter
     * @param segment The text segment to process
     * @param threadId The ID number for this thread
     */
    public WordFrequencyCounter(String segment, int threadId) 
    {
        this.segment = segment;
        this.threadId = threadId;
        this.wordCount = new HashMap<>();
    }
    
    /**
     * Returns the word count map from this thread
     * @return HashMap containing word frequencies
     */
    public Map<String, Integer> getWordCount() 
    {
        return wordCount;
    }
    
    /**
     * Run method called when thread starts - processes the segment and counts words
     */
    @Override
    public void run() 
    {
        // Pattern to match only alphabetic words (a-z)
        Pattern pattern = Pattern.compile("\\b[a-z]+\\b");
        Matcher matcher = pattern.matcher(segment.toLowerCase());
        
        // Count frequency of each word in the segment
        while (matcher.find()) 
        {
            String word = matcher.group();
            wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
        }
        
        // Synchronize to prevent threads from mixing their output
        synchronized (printLock) 
        {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("Thread " + threadId + " - Intermediate Word Frequencies:");
            System.out.println("=".repeat(50));
            
            // Sort words by frequency (highest first)
            List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(wordCount.entrySet());
            sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue()));
            
            // Display top 10 words from this thread
            int count = 0;
            for (Map.Entry<String, Integer> entry : sortedList) 
            {
                if (count++ >= 10) break;
                System.out.printf("  %-15s : %d%n", entry.getKey(), entry.getValue());
            }
            
            if (wordCount.size() > 10) 
            {
                System.out.printf("  ... and %d more words%n", wordCount.size() - 10);
            }
        }
    }
}

/**
 * Main application class for Word Frequency Counter using Multithreading
 * Reads file, creates threads, and consolidates results
 */
public class WordFrequencyApp 
{
    
    /**
     * Main method - entry point of the application
     * @param args Command line arguments: [0] filename, [1] number of segments
     */
    public static void main(String[] args) 
    {
        // Validate command line arguments
        if (args.length < 2) 
        {
            System.out.println("Usage: java WordFrequencyApp <filename> <number_of_segments>");
            System.out.println("Example: java WordFrequencyApp sample.txt 4");
            System.exit(1);
        }
        
        String filename = args[0];
        int numSegments = Integer.parseInt(args[1]);
        
        // Display program header
        System.out.println("=".repeat(60));
        System.out.println("WORD FREQUENCY COUNTER USING MULTITHREADING");
        System.out.println("=".repeat(60));
        System.out.println("Input File: " + filename);
        System.out.println("Number of Segments: " + numSegments);
        System.out.println("=".repeat(60));
        
        WordFrequencyApp app = new WordFrequencyApp();
        app.processFile(filename, numSegments);
    }
    
    /**
     * Main processing method - reads file, creates threads, and consolidates results
     * @param filename Name of the input text file
     * @param numSegments Number of segments to split the file into
     */
    public void processFile(String filename, int numSegments) 
    {
        try 
        {
            // Read entire file content
            String content = new String(Files.readAllBytes(Paths.get(filename)));
            
            // Clean the text: remove punctuation and extra spaces
            content = content.replaceAll("[^a-zA-Z\\s]", " ").replaceAll("\\s+", " ");
            
            // Split file content into N segments
            List<String> segments = splitIntoSegments(content, numSegments);
            
            List<Thread> threads = new ArrayList<>();
            List<WordFrequencyCounter> counters = new ArrayList<>();
            
            System.out.println("\nProcessing segments with " + numSegments + " threads...\n");
            
            // Start timing
            long startTime = System.currentTimeMillis();
            
            // Create and start a thread for each segment
            for (int i = 0; i < numSegments; i++) 
            {
                WordFrequencyCounter counter = new WordFrequencyCounter(segments.get(i), i + 1);
                counters.add(counter);
                Thread thread = new Thread(counter);
                threads.add(thread);
                thread.start();  // Thread begins processing its segment
            }
            
            // Wait for all threads to complete
            for (Thread thread : threads) 
            {
                thread.join();  // Main thread waits for this thread to finish
            }
            
            long endTime = System.currentTimeMillis();
            
            // Consolidate results from all threads
            System.out.println("\n\n" + "=".repeat(60));
            System.out.println("CONSOLIDATING RESULTS FROM ALL THREADS...");
            System.out.println("=".repeat(60));
            
            Map<String, Integer> finalWordCount = consolidateResults(counters);
            
            // Display final results
            printFinalResults(finalWordCount, endTime - startTime);
            
        } 
        catch (FileNotFoundException e) 
        {
            System.out.println("Error: File '" + filename + "' not found!");
            System.exit(1);
        } 
        catch (IOException e) 
        {
            System.out.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } 
        catch (InterruptedException e) 
        {
            System.out.println("Thread interrupted: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Splits text into approximately equal segments, trying to break at word boundaries
     * @param text The full text to split
     * @param numSegments Number of segments to create
     * @return List of text segments
     */
    private List<String> splitIntoSegments(String text, int numSegments) 
    {
        List<String> segments = new ArrayList<>();
        int totalLength = text.length();
        int segmentSize = totalLength / numSegments;
        
        for (int i = 0; i < numSegments; i++) 
        {
            int start = i * segmentSize;
            int end;
            
            if (i == numSegments - 1) 
            {
                end = totalLength;  // Last segment takes everything remaining
            } 
            else 
            {
                end = (i + 1) * segmentSize;
                // Find a space to avoid cutting words in half
                while (end < totalLength && end < text.length() && 
                       text.charAt(end) != ' ' && end < start + segmentSize + 100) 
                {
                    end++;
                }
            }
            
            if (end > totalLength) 
            {
                end = totalLength;
            }
            
            segments.add(text.substring(start, end));
        }
        
        return segments;
    }
    
    /**
     * Combines word counts from all threads into a single frequency map
     * @param counters List of WordFrequencyCounter objects from all threads
     * @return HashMap containing final consolidated word frequencies
     */
    private Map<String, Integer> consolidateResults(List<WordFrequencyCounter> counters) 
    {
        Map<String, Integer> finalCount = new HashMap<>();
        
        // Add each thread's counts to the final total
        for (WordFrequencyCounter counter : counters) 
        {
            Map<String, Integer> threadCount = counter.getWordCount();
            for (Map.Entry<String, Integer> entry : threadCount.entrySet()) 
            {
                finalCount.put(entry.getKey(), 
                    finalCount.getOrDefault(entry.getKey(), 0) + entry.getValue());
            }
        }
        
        return finalCount;
    }
    
    /**
     * Prints final consolidated results and statistics
     * @param finalCount HashMap containing final word frequencies
     * @param processingTime Time taken for processing in milliseconds
     */
    private void printFinalResults(Map<String, Integer> finalCount, long processingTime) 
    {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("FINAL CONSOLIDATED WORD FREQUENCIES");
        System.out.println("=".repeat(60));
        
        // Sort words by frequency (highest first)
        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(finalCount.entrySet());
        sortedList.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        
        // Display top 20 words
        int rank = 1;
        System.out.printf("%-5s %-20s %-10s%n", "Rank", "Word", "Frequency");
        System.out.println("-".repeat(40));
        
        int displayCount = Math.min(20, sortedList.size());
        for (int i = 0; i < displayCount; i++) 
        {
            Map.Entry<String, Integer> entry = sortedList.get(i);
            System.out.printf("%-5d %-20s %-10d%n", rank++, entry.getKey(), entry.getValue());
        }
        
        if (sortedList.size() > 20) 
        {
            System.out.printf("%n... and %d more words%n", sortedList.size() - 20);
        }
        
        // Display statistics
        System.out.println("\n" + "=".repeat(60));
        System.out.println("STATISTICS");
        System.out.println("=".repeat(60));
        System.out.println("Total unique words: " + finalCount.size());
        System.out.println("Total word occurrences: " + finalCount.values().stream().mapToInt(Integer::intValue).sum());
        System.out.println("Processing time: " + processingTime + " ms");
        System.out.println("=".repeat(60));
        System.out.println("\nALL THREADS COMPLETED SUCCESSFULLY!");
    }
}