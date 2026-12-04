package com.aoc;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;

public class SolverDay4
{

    /**
     * Reads one barcode per line and returns the total of the fewest
     * instructions needed to reprint every barcode. Blank lines are skipped.
     */
    public long totalInstructions(BufferedReader reader) throws IOException
    {
        long total = 0;

        String line;
        while ((line = reader.readLine()) != null)
        {
            String barcode = line.trim();
            if (barcode.isEmpty())
            {
                continue;
            }
            total += fewestInstructions(barcode);
        }

        return total;
    }

    /**
     * Read the entire file, but strip the newlines and turn the whole thing into a
     * single, giant bardcode. Then count that!
     */
    public long totalSingleBarcodeInstructions(BufferedReader reader) throws IOException
    {
        StringBuilder giantBarcode = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null)
        {
            giantBarcode.append(line.trim());
        }

        return fewestInstructions(giantBarcode.toString());
    }

    /**
     * Returns the length of the shortest instruction list that reproduces
     * the barcode. Tries each length from 1 upward and returns the first one
     * that works. The full barcode length always works, so the loop always
     * returns.
     */
    public int fewestInstructions(String barcode)
    {
        for (int length = 1; length < barcode.length(); length++)
        {
            if (fits(barcode, length))
            {
                return length;
            }
        }

        return Math.max(barcode.length(), 1);
    }

    /**
     * Checks whether an instruction list of the given length can print the
     * barcode. Position i of the barcode is printed by instruction i % length,
     * so every known color that maps to the same instruction must agree.
     * A '?' agrees with anything.
     */
    private boolean fits(String barcode, int length)
    {
        // slots[k] is the color instruction k must be, or '?' if not yet known.
        char[] slots = new char[length];
        Arrays.fill(slots, '?');

        for (int i = 0; i < barcode.length(); i++)
        {
            char c = barcode.charAt(i);

            // illegible: any color is fine here
            if (c == '?')
            {
                continue;
            }

            int k = i % length;
            // first known color for this instruction
            if (slots[k] == '?')
            {
                slots[k] = c;
            }
            // two known colors need the same instruction
            else if (slots[k] != c)
            {
                return false;
            }
        }

        return true;
    }
}
