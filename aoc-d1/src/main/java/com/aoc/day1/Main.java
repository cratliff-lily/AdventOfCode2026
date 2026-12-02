package com.aoc.day1;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Main
{

    public static void main(String[] args)
    {
        if (args.length != 1)
        {
            System.err.println("Usage: java -jar aoc-d1.jar <input-file>");
            System.exit(1);
        }

        Path inputPath = Path.of(args[0]);
        if (!Files.exists(inputPath))
        {
            System.err.println("File not found: " + inputPath);
            System.exit(1);
        }

        Map<Long, Integer> counts = new HashMap<>();
        long keyCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(inputPath))
        {
            Solver solver = new Solver();
            solver.solve(reader, counts);
            keyCount = solver.computeValue(counts, 3);
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
        }

        // TODO: compute and print your answer from counts
        System.out.println("Unique numbers: " + counts.size());
        System.out.println("Key calculation: " + keyCount);
    }
}
