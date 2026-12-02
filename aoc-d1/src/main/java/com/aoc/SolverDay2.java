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

    /**
     * Computes the total distance traveled by following the program string.
     * The robot starts on 'r'. Each character in the program is a target color;
     * the robot moves forward to the next waypoint of that color.
     * Non-color characters (e.g. newlines) are silently skipped.
     */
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
}
