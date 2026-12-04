package com.aoc;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main
{

    public static void main(String[] args)
    {
        if (args.length < 2)
        {
            System.err.println("Usage: java -jar aoc-d1.jar --day <number> <input-file>");
            System.exit(1);
        }

        int day = 0;
        String filename = null;

        for (int i = 0; i < args.length; i++)
        {
            if (args[i].equals("--day") && i + 1 < args.length)
            {
                try
                {
                    day = Integer.parseInt(args[++i]);
                }
                catch (NumberFormatException e)
                {
                    System.err.println("Invalid day number: " + args[i]);
                    System.exit(1);
                }
            }
            else
            {
                filename = args[i];
            }
        }

        if (day == 0)
        {
            System.err.println("Missing --day argument.");
            System.exit(1);
        }

        if (filename == null)
        {
            System.err.println("Missing input file argument.");
            System.exit(1);
        }

        switch (day)
        {
            case 1 -> ProblemDay1(filename);
            case 2 -> ProblemDay2(filename);
            case 3 -> ProblemDay3(filename);
            case 4 -> ProblemDay4(filename);
            default ->
            {
                System.err.println("No implementation for day " + day);
                System.exit(1);
            }
        }
    }

    private static void ProblemDay1(String filename)
    {
        Path inputPath = Path.of(filename);
        if (!Files.exists(inputPath))
        {
            System.err.println("File not found: " + inputPath);
            System.exit(1);
        }

        Map<Long, Integer> counts = new HashMap<>();
        long mostCommonKeyValue = 0;
        long leastCommonKeyValue = 0;

        try (BufferedReader reader = Files.newBufferedReader(inputPath))
        {
            SolverDay1 solver = new SolverDay1();
            solver.solve(reader, counts);
            mostCommonKeyValue = solver.computeMostCommonValue(counts, 3);
            leastCommonKeyValue = solver.computeLeastCommonValue(counts, 3);
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
        }

        System.out.println("Unique numbers: " + counts.size());
        System.out.println("Most common keys product: " + mostCommonKeyValue);
        System.out.println("Least common keys product: " + leastCommonKeyValue);
    }

    private static void ProblemDay2(String filename)
    {
        Path inputPath = Path.of(filename);
        if (!Files.exists(inputPath))
        {
            System.err.println("File not found: " + inputPath);
            System.exit(1);
        }

        String program;
        try
        {
            program = Files.readString(inputPath);
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
            return;
        }

        SolverDay2 solver = new SolverDay2();
        long total = solver.totalDistance(program);
        System.out.println("Total distance: " + total);
        
        String longProgram = solver.reorder(program);
        total = solver.totalDistance(longProgram);
        System.out.println("Maximum distance: " + total);
    }

    private static void ProblemDay3(String filename)
    {
        Path inputPath = Path.of(filename);
        if (!Files.exists(inputPath))
        {
            System.err.println("File not found: " + inputPath);
            System.exit(1);
        }

        List<boolean[]> grid = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(inputPath))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                boolean[] row = new boolean[line.length()];
                for (int i = 0; i < line.length(); i++)
                {
                    row[i] = line.charAt(i) == '#';
                }
                grid.add(row);
            }
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
        }

        SolverDay3 solver = new SolverDay3();
        long count = solver.computeSquareCount(grid);
        System.out.println("Square count: " + count);
        long rotatedCount = solver.computeRotatedSquareCount(grid);
        System.out.println("Rotated square count: " + rotatedCount);
    }

    private static void ProblemDay4(String filename)
    {
        Path inputPath = Path.of(filename);
        if (!Files.exists(inputPath))
        {
            System.err.println("File not found: " + inputPath);
            System.exit(1);
        }

        SolverDay4 solver = new SolverDay4();

        try (BufferedReader reader = Files.newBufferedReader(inputPath))
        {
            long total = solver.totalInstructions(reader);
            System.out.println("Total instructions: " + total);
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
        }

        try (BufferedReader reader = Files.newBufferedReader(inputPath))
        {
            long total = solver.totalSingleBarcodeInstructions(reader);
            System.out.println("Total single barcode instructions: " + total);
        }
        catch (IOException e)
        {
            System.err.println("Failed to read file: " + e.getMessage());
            System.exit(1);
        }
    }
}
