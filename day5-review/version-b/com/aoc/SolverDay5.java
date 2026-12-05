package com.aoc;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SolverDay5
{

    private static final int MAX_PRESSES = 3;

    /**
     * Returns the sum of every distinct value the screen can show
     * after at most MAX_PRESSES button presses, starting from 0.
     */
    public BigInteger sumReachable(String input)
    {
        List<String> buttons = readButtons(input);

        // Every distinct value reached so far. The screen starts at 0.
        // BigInteger is used instead of long because three appends or
        // multiplications can go past the range of a long, and a long
        // would wrap around silently instead of reporting an error.
        Set<BigInteger> allValues = new HashSet<>();
        allValues.add(BigInteger.ZERO);

        // The values the screen can show after the presses so far.
        Set<BigInteger> currentValues = new HashSet<>();
        currentValues.add(BigInteger.ZERO);

        for (int press = 1; press <= MAX_PRESSES; press++)
        {
            // Press every button on every value from the previous round.
            Set<BigInteger> nextValues = new HashSet<>();
            for (BigInteger value : currentValues)
            {
                for (String button : buttons)
                {
                    nextValues.add(press(button, value));
                }
            }

            allValues.addAll(nextValues);
            currentValues = nextValues;
        }

        BigInteger sum = BigInteger.ZERO;
        for (BigInteger value : allValues)
        {
            sum = sum.add(value);
        }
        return sum;
    }

    /**
     * Collects the button labels from the input. Each button is written as
     * [label], for example [9], [*9], [/2], [1->9], [oct] or [bksp].
     * The brackets are removed, so the list holds "9", "*9", "/2" and so on.
     */
    private List<String> readButtons(String input)
    {
        List<String> buttons = new ArrayList<>();
        int start = input.indexOf('[');
        while (start >= 0)
        {
            int end = input.indexOf(']', start);
            if (end < 0)
            {
                break; // no closing bracket; ignore the rest
            }
            String label = input.substring(start + 1, end).trim();
            if (!label.isEmpty())
            {
                buttons.add(label);
            }
            start = input.indexOf('[', end);
        }
        return buttons;
    }

    /**
     * Returns the value the screen shows after pressing the button
     * with the given label while the screen shows value.
     */
    private BigInteger press(String button, BigInteger value)
    {
        String text = value.toString();

        if (button.equals("oct"))
        {
            // Write the value in base 8, then read those digits as base 10.
            return new BigInteger(value.toString(8));
        }

        if (button.equals("bksp"))
        {
            if (text.length() <= 1)
            {
                return BigInteger.ZERO; // a single digit becomes 0
            }
            return new BigInteger(text.substring(0, text.length() - 1));
        }

        if (button.startsWith("*"))
        {
            BigInteger a = new BigInteger(button.substring(1));
            return value.multiply(a);
        }

        if (button.startsWith("/"))
        {
            // The value is never negative, so divide() rounds down.
            BigInteger a = new BigInteger(button.substring(1));
            return value.divide(a);
        }

        int arrow = button.indexOf("->");
        if (arrow >= 0)
        {
            String from = button.substring(0, arrow);
            String to = button.substring(arrow + 2);
            // new BigInteger drops leading zeros, so "012" becomes 12.
            return new BigInteger(text.replace(from, to));
        }

        // Any other label is a number to append.
        if (value.equals(BigInteger.ZERO))
        {
            return new BigInteger(button); // the 0 is replaced
        }
        return new BigInteger(text + button);
    }
}
