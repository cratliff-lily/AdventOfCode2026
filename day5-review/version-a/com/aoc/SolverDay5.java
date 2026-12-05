package com.aoc;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SolverDay5
{

    // Matches one button label such as [9], [*9], [/2], [1->9], [oct] or [bksp].
    // The text between the brackets is captured as group 1.
    private static final Pattern BUTTON = Pattern.compile("\\[([^\\]]+)\\]");

    private static final int MAX_PRESSES = 3;

    /**
     * Returns the sum of every distinct value reachable from 0
     * in at most MAX_PRESSES button presses.
     */
    public BigInteger sumReachable(String input)
    {
        List<UnaryOperator<BigInteger>> buttons = parseButtons(input);

        // Every value seen so far, after 0, 1, 2 ... presses.
        Set<BigInteger> reached = new HashSet<>();
        reached.add(BigInteger.ZERO);

        // The values first reached on the previous round. Only these need to be
        // expanded; older values were already expanded in an earlier round.
        Set<BigInteger> frontier = Set.of(BigInteger.ZERO);

        for (int press = 1; press <= MAX_PRESSES; press++)
        {
            Set<BigInteger> next = new HashSet<>();
            for (BigInteger value : frontier)
            {
                for (UnaryOperator<BigInteger> button : buttons)
                {
                    BigInteger result = button.apply(value);
                    // add() returns false if the value was already reached.
                    if (reached.add(result))
                    {
                        next.add(result);
                    }
                }
            }
            frontier = next;
        }

        BigInteger sum = BigInteger.ZERO;
        for (BigInteger value : reached)
        {
            sum = sum.add(value);
        }
        return sum;
    }

    /**
     * Turns every [label] in the input into a function that maps the
     * displayed value to the new displayed value.
     */
    private List<UnaryOperator<BigInteger>> parseButtons(String input)
    {
        List<UnaryOperator<BigInteger>> buttons = new ArrayList<>();
        Matcher m = BUTTON.matcher(input);
        while (m.find())
        {
            buttons.add(toButton(m.group(1).trim()));
        }
        return buttons;
    }

    private UnaryOperator<BigInteger> toButton(String label)
    {
        if (label.equals("oct"))
        {
            // Write the value in base 8, then read those digits as base 10.
            return v -> new BigInteger(v.toString(8));
        }
        if (label.equals("bksp"))
        {
            return v ->
            {
                String s = v.toString();
                return s.length() <= 1 ? BigInteger.ZERO : new BigInteger(s.substring(0, s.length() - 1));
            };
        }
        if (label.startsWith("*"))
        {
            BigInteger a = new BigInteger(label.substring(1));
            return v -> v.multiply(a);
        }
        if (label.startsWith("/"))
        {
            // Values are never negative, so divide() already rounds down.
            BigInteger a = new BigInteger(label.substring(1));
            return v -> v.divide(a);
        }
        int arrow = label.indexOf("->");
        if (arrow >= 0)
        {
            String from = label.substring(0, arrow);
            String to = label.substring(arrow + 2);
            // new BigInteger drops leading zeros, so "012" becomes 12.
            return v -> new BigInteger(v.toString().replace(from, to));
        }

        // Otherwise the label is a number to append.
        String digits = label;
        return v -> v.signum() == 0 ? new BigInteger(digits) : new BigInteger(v.toString() + digits);
    }
}
