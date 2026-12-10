package com.github.pkovacs.aoc.y2026;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.github.pkovacs.util.Bfs;
import com.github.pkovacs.util.CharTable;
import com.github.pkovacs.util.Dijkstra;
import com.github.pkovacs.util.Dir;
import com.github.pkovacs.util.Path;
import com.github.pkovacs.util.Pos;
import com.github.pkovacs.util.WeightedGraph;

public class Day10 extends AbstractDay {

    public static void main(String[] args) {
        String input = readString(getInputPath());
        List<CharTable> tables = collectSections(input).stream().map(CharTable::new).toList();

        System.out.println("Part 1: " + tables.stream().mapToLong(Day10::solve1).reduce(1L, (a, b) -> a * b));
        System.out.println("Part 2: " + tables.stream().mapToLong(Day10::solve2).reduce(1L, (a, b) -> a * b));
    }

    private static long solve1(CharTable table) {
        Set<Pos> shelters = table.findAll('S').collect(Collectors.toSet());
        return table.findAll('@')
                .mapToLong(robot -> Bfs.dist(table.graph(ch -> ch != '#'), robot, shelters::contains)).sum();
    }

    private static long solve2(CharTable table) {
        // Calculate the distance of each tile from the corresponding target tile (shelter) to be used to calculate
        // the heuristic function for the A* search algorithm
        Set<Pos> shelters = table.findAll('S').collect(Collectors.toCollection(LinkedHashSet::new));
        List<Pos> robots = new ArrayList<>();
        List<Map<Pos, Long>> distances = new ArrayList<>();
        for (var target : shelters) {
            var paths = Bfs.findPaths(table.graph(ch -> ch != '#'), target);
            robots.add(paths.keySet().stream().filter(p -> table.get(p) == '@').findFirst().orElseThrow());
            distances.add(paths.values().stream().collect(Collectors.toMap(Path::end, Path::dist)));
        }

        // Find the shortest path using A* algorithm. The heuristic is the maximum of the shortest-path distance of
        // each robot from its shelter. It is consistent (monotone), so we can actually implement A* as Dijkstra's
        // algorithm using the reduced cost function: d'(u,v) = d(u,v) + h(v) - h(u).
        var path = Dijkstra.findPath(
                WeightedGraph.of(u -> neighbors(table, u), (u, v) -> getReducedCost(distances, u, v)),
                robots, shelters::containsAll).orElseThrow();

        return path.nodes().size() - 1;
    }

    private static Stream<List<Pos>> neighbors(CharTable table, List<Pos> u) {
        return Arrays.stream(Dir.values())
                .map(dir -> u.stream().map(p -> (table.get(p.neighbor(dir)) != '#') ? p.neighbor(dir) : p).toList())
                .filter(v -> !v.equals(u));
    }

    private static long getReducedCost(List<Map<Pos, Long>> distances, List<Pos> u, List<Pos> v) {
        long hu = indices(u).mapToLong(i -> distances.get(i).get(u.get(i))).max().orElseThrow();
        long hv = indices(v).mapToLong(i -> distances.get(i).get(v.get(i))).max().orElseThrow();
        return 1 + hv - hu;
    }

}
