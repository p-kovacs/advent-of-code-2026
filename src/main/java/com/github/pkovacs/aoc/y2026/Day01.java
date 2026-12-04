package com.github.pkovacs.aoc.y2026;

import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day01 extends AbstractDay {

    public static void main(String[] args) {
        var input = readLines(getInputPath());

        System.out.println("Part 1: " + solve(input, -1));
        System.out.println("Part 2: " + solve(input, 1));
    }

    private static long solve(List<String> input, int factor) {
        return input.stream()
                .map(Integer::parseInt)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Comparator.comparing(e -> factor * e.getValue()))
                .mapToLong(Entry::getKey)
                .limit(3)
                .reduce(1L, (a, b) -> a * b);
    }

}
