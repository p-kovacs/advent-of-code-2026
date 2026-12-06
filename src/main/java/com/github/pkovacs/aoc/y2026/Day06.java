package com.github.pkovacs.aoc.y2026;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

import com.github.pkovacs.util.Box;
import com.github.pkovacs.util.Pos;

public class Day06 extends AbstractDay {

    public static void main(String[] args) {
        var lines = readLines(getInputPath());
        var grid = calculatePositions(lines);

        System.out.println("Part 1: " + solve1(grid));
        System.out.println("Part 2: " + solve2(grid));
    }

    private static Map<Integer, Pos> calculatePositions(List<String> lines) {
        Map<Integer, Set<Integer>> graph = buildGraph(lines);
        List<Integer> nodes = graph.keySet().stream().sorted().toList();
        int start = nodes.stream().filter(k -> graph.get(k).size() == 2).findFirst().orElseThrow();

        Map<Integer, Pos> grid = HashMap.newHashMap(nodes.size());
        var queue = new ArrayDeque<Integer>();
        queue.add(start);
        while (!queue.isEmpty()) {
            var v = queue.poll();
            if (grid.containsKey(v)) {
                continue; // already settled
            }

            // Determine position based on the parents (nodes with positions already settled)
            var parents = graph.get(v).stream().filter(grid::containsKey).toList();
            if (parents.isEmpty()) {
                // No parents: use (0,0)
                grid.put(v, Pos.ORIGIN);
            } else if (parents.size() == 1) {
                // 1 parent: select direction (go east if y == 0 unless this is the second neighbor or the first node)
                var p = grid.get(parents.getFirst());
                grid.put(v, p.y == 0 && grid.size() != 2 ? new Pos(p.x + 1, 0) : new Pos(p.x, p.y + 1));
            } else {
                // 2 parents: position is determined by parent positions
                var p1 = grid.get(parents.getFirst());
                var p2 = grid.get(parents.getLast());
                grid.put(v, new Pos(max(p1.x, p2.x), max(p1.y, p2.y)));
            }

            queue.addAll(graph.get(v));
        }

        return grid;
    }

    private static Map<Integer, Set<Integer>> buildGraph(List<String> lines) {
        var graph = new HashMap<Integer, Set<Integer>>();
        for (var line : lines) {
            var ids = parseInts(line);
            for (int i = 1; i < ids.length; i++) {
                graph.computeIfAbsent(ids[0], k -> HashSet.newHashSet(4)).add(ids[i]);
                graph.computeIfAbsent(ids[i], k -> HashSet.newHashSet(4)).add(ids[0]);
            }
        }
        return graph;
    }

    private static int solve1(Map<Integer, Pos> grid) {
        var box = Box.bound(grid.values());
        var middle = new Pos(box.x().max / 2, box.y().max / 2);
        return inverse(grid).get(middle);
    }

    private static String solve2(Map<Integer, Pos> grid) {
        var diff = grid.get(2).minus(grid.get(1)); // current diff vector from node 1 to node 2, should be (-18,29)
        UnaryOperator<Pos> flip = abs(diff.x) == 29 ? p -> new Pos(p.y, p.x) : p -> p;
        UnaryOperator<Pos> mirror =
                p -> new Pos(flip.apply(diff).x > 0 ? -p.x : p.x, flip.apply(diff).y < 0 ? -p.y : p.y);
        var p1 = mirror.apply(flip.apply(grid.get(1))); // new position of node 1, should be (47,30)
        UnaryOperator<Pos> translate = p -> p.minus(p1).plus(47, 30);

        var pos = translate.apply(mirror.apply(flip.apply(grid.get(2026))));
        return pos.x + "," + pos.y;
    }

}
