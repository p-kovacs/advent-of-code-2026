package com.github.pkovacs.aoc.y2026;

public class Day08 extends AbstractDay {

    public static void main(String[] args) {
        var lines = readLines(getInputPath());

        String seed = lines.get(0).split(" ")[1];
        long start = parseInt(lines.get(1).split(" ")[2]) - 1;
        int length = parseInt(lines.get(2).split(" ")[2]);

        System.out.println("Part 1: " + getPassword(seed, start, length));
        System.out.println("Part 2: " + getPassword(seed, start + 100000000000000L, length));
    }

    private static String getPassword(String seed, long start, long length) {
        var sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(charAt(seed, start + i));
        }
        return sb.toString();
    }

    private static char charAt(String seed, long index) {
        if (index < seed.length()) {
            return seed.charAt((int) index);
        }

        // Find the block of the requested character (end index and step number).
        // N steps adds N*(N+1)/2 characters to the seed, and we need minimum K=index-seed.length()+1 of them, so
        // minimum sqrt(2*K) steps are clearly required. Let's start the loop from this limit to make it faster.
        long step = (long) Math.sqrt(2 * (index - seed.length() + 1));
        long end = seed.length() - 1 + step * (step + 1) / 2;
        while (end < index) {
            end += ++step;
        }

        // Recursive call by calculating the index this character was copied from (in the last step)
        return charAt(seed, (step - 1) + (end - index));
    }

}
