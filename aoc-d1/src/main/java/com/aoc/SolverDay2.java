package com.aoc;

import java.util.Map;
import static java.util.Map.entry;

public class SolverDay2
{

    // Precomputed lookup table: key is two characters (from-color + to-color),
    // value is the distance from the current waypoint to the next waypoint of that color.
    // Same-color pairs are 6 because the robot always moves to the NEXT waypoint of that color.
    private static final Map<String, Integer> DISTANCES = Map.ofEntries(
        entry("rr", 6), entry("ro", 1), entry("ry", 2), entry("rg", 3), entry("rb", 4), entry("rv", 5),
        entry("or", 5), entry("oo", 6), entry("oy", 1), entry("og", 2), entry("ob", 3), entry("ov", 4),
        entry("yr", 4), entry("yo", 5), entry("yy", 6), entry("yg", 1), entry("yb", 2), entry("yv", 3),
        entry("gr", 3), entry("go", 4), entry("gy", 5), entry("gg", 6), entry("gb", 1), entry("gv", 2),
        entry("br", 2), entry("bo", 3), entry("by", 4), entry("bg", 5), entry("bb", 6), entry("bv", 1),
        entry("vr", 1), entry("vo", 2), entry("vy", 3), entry("vg", 4), entry("vb", 5), entry("vv", 6)
    );
    // Precomputed lookup table for distance maximization: key is the current color,
    // value is every color ordered from the farthest move to the nearest (distance 6
    // down to 1). Each value is the current color followed by the cycle "roygbv"
    // read backwards.
    private static final Map<Character, String> FARTHEST_FIRST = Map.ofEntries(
        entry('r', "rvbgyo"),
        entry('o', "orvbgy"),
        entry('y', "yorvbg"),
        entry('g', "gyorvb"),
        entry('b', "bgyorv"),
        entry('v', "vbgyor")
    );

    /**
     * Computes the total distance traveled by following the program string.
     * The robot starts on 'r'. Each character in the program is a target color;
     * the robot moves forward to the next waypoint of that color.
     * Non-color characters (e.g. newlines) are silently skipped.
     **/
    public long totalDistance(String program)
    {
        char current = 'r';
        long total = 0;

        for (int i = 0; i < program.length(); i++)
        {
            char c = program.charAt(i);
            Integer distance = DISTANCES.get(String.valueOf(current) + c);
            if (distance != null)
            {
                total += distance;
                current = c;
            }
        }

        return total;
    }

    /**
     * Reorders the program so that every move is as long as possible.
     * The robot starts on 'r'. Before each move, the colors are tried in
     * farthest first order for the current color. The first one still present
     * in the remaining program is removed from it and appended to the result.
     **/
    public String reorder(String program)
    {
        // Copy only the color letters, so the loop below always ends.
        StringBuilder remaining = new StringBuilder(program.length());
        for (int i = 0; i < program.length(); i++)
        {
            char c = program.charAt(i);
            if (FARTHEST_FIRST.containsKey(c))
            {
                remaining.append(c);
            }
        }

        StringBuilder result = new StringBuilder(remaining.length());
        char current = 'r';

        while (remaining.length() > 0)
        {
            String candidates = FARTHEST_FIRST.get(current);
            for (int i = 0; i < candidates.length(); i++)
            {
                char next = candidates.charAt(i);
                int pos = remaining.indexOf(String.valueOf(next));
                if (pos >= 0)
                {
                    remaining.deleteCharAt(pos);
                    result.append(next);
                    current = next;
                    break; // farthest available color found; make the move
                }
            }
        }

        return result.toString();
    }

}
