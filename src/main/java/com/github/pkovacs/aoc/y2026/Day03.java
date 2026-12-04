package com.github.pkovacs.aoc.y2026;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.github.pkovacs.util.CharTable;
import com.github.pkovacs.util.Pos;

public class Day03 extends AbstractDay {

    public static void main(String[] args) {
        var lines = readLines(getInputPath());

        System.out.println("Part 1: " + findSquares(lines, false));
        System.out.println("Part 2: " + findSquares(lines, true));
    }

    private static long findSquares(List<String> input, boolean allowRotation) {
        var table = new CharTable(input);
        var trees = table.findAll('#').collect(Collectors.toSet());

        var squares = new HashSet<List<Pos>>();
        for (var a : trees) {
            for (var b : trees) {
                if (a.compareTo(b) >= 0) {
                    continue;
                }
                if (allowRotation || a.y == b.y) {
                    var v = b.minus(a).rotateRight();
                    var c = b.plus(v);
                    var d = a.plus(v);
                    if (trees.contains(c) && trees.contains(d)) {
                        squares.add(Stream.of(a, b, c, d).sorted().toList());
                    }
                }
            }
        }

        return squares.size();
    }

}
