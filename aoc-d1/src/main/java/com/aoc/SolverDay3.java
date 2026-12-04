package com.aoc;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SolverDay3
{

    /**
     * Counts the number of axis-aligned squares whose four corners are all trees.
     * Each row is a boolean array where true = '#' and false = '.'.
     */
    public long computeSquareCount(List<boolean[]> grid)
    {
        long count = 0;

        for (int row = 0; row < grid.size(); row++)
        {
            for (int col = 0; col < grid.get(row).length; col++)
            {
                // If this is a tree cell, then walk the rest of this line
                // to see if there are trees in the same offset (a square).
                if (grid.get(row)[col])
                {
                    for (int offset = 1; (offset+col) < grid.get(row).length &&
                     (offset + row) < grid.size(); offset++)
                     {
                        if (grid.get(row)[(col+offset)] &&
                         grid.get(row+offset)[col] &&
                         grid.get(row+offset)[(col+offset)])
                         {
                            count++;
                         }
                     }
                }
            }
        }

        return count;
    }

    /**
     * Counts all squares (including rotated) whose four corners are all trees.
     * For every pair of trees, treat them as one edge of a square, compute the
     * other two corners by rotating the edge vector 90 degrees, and check if
     * those corners are also trees. Each square is found 4 times (once per edge),
     * so the raw count is divided by 4.
     */
    public long computeRotatedSquareCount(List<boolean[]> grid)
    {
        int rows = grid.size();

        // Build a set of all tree positions for quick lookup.
        Set<String> trees = new HashSet<>();
        for (int row = 0; row < rows; row++)
        {
            for (int col = 0; col < grid.get(row).length; col++)
            {
                if (grid.get(row)[col])
                {
                    trees.add(row + "," + col);
                }
            }
        }

        long count = 0;

        for (int r1 = 0; r1 < rows; r1++)
        {
            for (int c1 = 0; c1 < grid.get(r1).length; c1++)
            {
                if (!grid.get(r1)[c1])
                {
                    continue;
                }

                // Treat (r1, c1) as one corner and walk every other tree
                // as the second corner of an edge.
                for (int r2 = 0; r2 < rows; r2++)
                {
                    for (int c2 = 0; c2 < grid.get(r2).length; c2++)
                    {
                        if (r2 == r1 && c2 == c1)
                        {
                            continue;
                        }

                        if (!grid.get(r2)[c2])
                        {
                            continue;
                        }

                        // Vector from corner 1 to corner 2.
                        int dr = r2 - r1;
                        int dc = c2 - c1;

                        // Rotate the vector 90 degrees to find the other two corners.
                        // Corner 3 is adjacent to corner 1; corner 4 is adjacent to corner 2.
                        int r3 = r1 + dc;
                        int c3 = c1 - dr;
                        int r4 = r2 + dc;
                        int c4 = c2 - dr;

                        if (trees.contains(r3 + "," + c3) &&
                            trees.contains(r4 + "," + c4))
                        {
                            count++;
                        }
                    }
                }
            }
        }

        // Each square is counted 4 times (once per corner as the starting point).
        return count / 4;
    }
}
