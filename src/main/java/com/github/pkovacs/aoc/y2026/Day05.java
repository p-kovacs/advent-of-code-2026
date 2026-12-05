package com.github.pkovacs.aoc.y2026;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongUnaryOperator;

public class Day05 extends AbstractDay {

    public static void main(String[] args) {
        var input = readString(getInputPath());

        System.out.println("Part 1: " + solve(input, 3, Long.MAX_VALUE));
        System.out.println("Part 2: " + solve(input, Integer.MAX_VALUE, 9999));
    }

    private static long solve(String input, int maxSteps, long maxValue) {
        var terms = input.replace("[bksp]", "[/10]").trim().split(" "); // [bksp] is equivalent to [/10]
        var buttons = Arrays.stream(terms)
                .map(Day05::getButtonTransformation)
                .toList();

        List<Long> queue = List.of(0L);
        Set<Long> reached = new HashSet<Long>();
        reached.add(0L);
        for (int i = 1; !queue.isEmpty() && i <= maxSteps; i++) {
            var newQueue = new ArrayList<Long>();
            for (long value : queue) {
                for (var b : buttons) {
                    long next = b.applyAsLong(value);
                    if (next <= maxValue && reached.add(next)) {
                        newQueue.add(next);
                    }
                }
            }
            queue = newQueue;
        }

        return reached.stream().mapToLong(i -> i).sum();
    }

    private static LongUnaryOperator getButtonTransformation(String button) {
        if (button.length() == 3) {
            int digit = parseInt(button.charAt(1));
            return i -> i * 10 + digit;
        } else if (button.startsWith("[*")) {
            int value = parseInt(button.substring(2, button.length() - 1));
            return i -> i * value;
        } else if (button.startsWith("[/")) {
            int value = parseInt(button.substring(2, button.length() - 1));
            return i -> i / value;
        } else if (button.contains("->")) {
            return i -> Long.parseLong(Long.toString(i).replace(button.charAt(1), button.charAt(4)));
        } else if (button.equals("[oct]")) {
            return i -> Long.parseLong(Long.toString(i, 8));
        } else {
            throw new IllegalArgumentException("Invalid button: " + button);
        }
    }

}
