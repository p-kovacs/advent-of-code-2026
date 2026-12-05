package com.github.pkovacs.aoc.y2026;

import java.util.Arrays;

public class Day04 extends AbstractDay {

    public static void main(String[] args) {
        var lines = readLines(getInputPath());

        System.out.println("Part 1: " + lines.stream().mapToInt(Day04::solve).sum());
        System.out.println("Part 2: " + solve(String.join("", lines)));
    }

    private static int solve(String line) {
        for (int n = 1; n < line.length(); n++) {
            char[] pattern = new char[n];
            Arrays.fill(pattern, '?');
            boolean valid = true;
            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (ch == '?') {
                    continue;
                }
                int j = i % n;
                if (pattern[j] != '?' && pattern[j] != ch) {
                    valid = false;
                    break;
                }
                pattern[j] = ch;
            }
            if (valid) {
                return n;
            }
        }

        return line.length(); // the trivial solution
    }

}
