package com.github.pkovacs.aoc.y2026;

public class Day02 extends AbstractDay {

    private static final String COLOR_ORDER = "roygbv";
    private static final int N = COLOR_ORDER.length();

    public static void main(String[] args) {
        var input = readString(getInputPath()).trim();

        System.out.println("Part 1: " + solve(input.toCharArray(), false));
        System.out.println("Part 2: " + solve(input.toCharArray(), true));
    }

    private static long solve(char[] str, boolean rearrange) {
        int pos = 0;
        for (int i = 0; i < str.length; i++) {
            int from = pos % N;
            int max = -1;
            int maxIndex = -1;
            for (int j = i, end = rearrange ? str.length : i + 1; j < end; j++) {
                int to = COLOR_ORDER.indexOf(str[j]);
                int step = to > from ? to - from : to - from + N;
                if (step > max) {
                    max = step;
                    maxIndex = j;
                }
            }
            str[maxIndex] = str[i]; // only this step is needed from the swap
            pos += max;
        }
        return pos;
    }

}
