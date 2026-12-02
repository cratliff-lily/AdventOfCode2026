package com.aoc.day1;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Solver
{

    /**
     * Receives the puzzle input as an open BufferedReader and a map to populate.
     * Parses each line as a Long and tallies occurrences into counts.
     * Replace this implementation with your solution.
     */
    public void solve(BufferedReader reader, Map<Long, Integer> counts) throws IOException
    {
        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null)
        {
            lineNumber++;
            String item = line.trim();
            if (item.isEmpty())
            {
                continue; // skip blank lines
            }
            try
            {
                long number = Long.parseLong(item);
                counts.merge(number, 1, Integer::sum);
            }
            catch (NumberFormatException e)
            {
                // parseLong throws if the line is not a valid integer.
                // Report the bad line and keep reading.
                System.err.println("Skipping line " + lineNumber + ": '" + item + "'");
            }
        }
    }

    public long computeMostCommonValue(Map<Long, Integer> count, Integer keyCount)
    {
        int keyValue;

        // Turn the map into a list ordered by the value.
        List<Map.Entry<Long, Integer>> top =
            count.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(keyCount)
                .toList();

        // Multiply the counts of the first three entries.
        long product = top.stream().limit(keyCount)
        .mapToLong(Map.Entry::getKey)   // use long so the product has room to grow
        .reduce(1L, (a, b) -> a * b);     // start at 1, multiply each count in

        System.out.println("Most Common Key Map: " + top.toString());
   
        return product;
    }

        public long computeLeastCommonValue(Map<Long, Integer> count, Integer keyCount)
    {
        int keyValue;

        // Ordered from least common to most common.
        List<Map.Entry<Long, Integer>> bottom =
            count.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(keyCount)
                .toList();
                
        // Multiply the counts of the first three entries.
        long product = bottom.stream().limit(keyCount)
        .mapToLong(Map.Entry::getKey)   // use long so the product has room to grow
        .reduce(1L, (a, b) -> a * b);     // start at 1, multiply each count in

        System.out.println("Least Common Key Map: " + bottom.toString());
   
        return product;
    }

}
