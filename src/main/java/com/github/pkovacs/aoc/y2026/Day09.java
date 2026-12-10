package com.github.pkovacs.aoc.y2026;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.github.pkovacs.util.CharTable;
import com.github.pkovacs.util.Dir;
import com.github.pkovacs.util.Pos;

public class Day09 extends AbstractDay {

    private static final Map<Character, Integer> PRINT_TIMES =
            Map.of('.', 0, '#', 0, '|', 2, '-', 3, 'F', 5, '7', 7, 'L', 11, 'J', 13);

    private static final int V = 0B000001;
    private static final int H = 0B000010;
    private static final int F = 0B000100;
    private static final int S = 0B001000;
    private static final int L = 0B010000;
    private static final int J = 0B100000;
    private static final int ANY = 0B111111;

    private static final Map<Integer, Character> CHARS = Map.of(V, '|', H, '-', F, 'F', S, '7', L, 'L', J, 'J');

    public static void main(String[] args) {
        var lines = readLines(getInputPath());

        var table = new CharTable(lines);
        deduce(table);
        long ans1 = calculatePrintTime(table);

        table = findCircuit(table).orElseThrow();
        long ans2 = calculatePrintTime(table);

        System.out.println("Part 1: " + ans1);
        System.out.println("Part 2: " + ans2);
    }

    private static Optional<CharTable> findCircuit(CharTable table) {
        // Check if all tiles are already settled
        var unsettled = table.findAll('.').toList();
        if (unsettled.isEmpty()) {
            return Optional.of(table);
        }

        // Select an unsettled tile and check the possible options
        var pos = unsettled.getFirst();
        for (var ch : getPossibleTraceCharacters(table, pos)) {
            var candidate = new CharTable(table);
            candidate.set(pos, ch);
            if (incrementalDeduce(candidate, pos)) {
                var result = findCircuit(candidate);
                if (result.isPresent()) {
                    return result;
                }
            }
        }

        return Optional.empty();
    }

    private static boolean incrementalDeduce(CharTable table, Pos pos) {
        // Incrementally settle additional tiles starting from the given position
        var queue = new ArrayDeque<>(getUnknownNeighbors(table, pos));
        var settled = new ArrayList<>(List.of(pos));
        while (!queue.isEmpty()) {
            var p = queue.remove();
            int traces = getPossibleTraces(table, p);
            if (traces == 0) {
                return false;
            } else if (Integer.bitCount(traces) == 1) {
                table.set(p, CHARS.get(traces));
                settled.add(p);
                queue.addAll(getUnknownNeighbors(table, p));
            }
        }

        // Check if the newly settled tiles introduced circuits shorter than the expected whole circuit
        var reached = new HashSet<>();
        for (var p : settled) {
            if (reached.contains(p)) {
                continue;
            }

            var prev = p;
            var current = switch (table.get(prev)) {
                case '-' -> prev.neighbor(Dir.W);
                case 'F', '7', '|' -> prev.neighbor(Dir.S);
                case 'L', 'J' -> prev.neighbor(Dir.N);
                default -> throw new IllegalStateException("Unexpected value: " + table.get(prev));
            };
            var path = new HashSet<Pos>();
            path.add(prev);
            while (table.get(current) != '.' && !path.contains(current)) {
                Dir dir = switch (table.get(current)) {
                    case '|', '-' -> prev.dirTo(current);
                    case 'F' -> prev.dirTo(current) == Dir.N ? Dir.E : Dir.S;
                    case '7' -> prev.dirTo(current) == Dir.N ? Dir.W : Dir.S;
                    case 'L' -> prev.dirTo(current) == Dir.S ? Dir.E : Dir.N;
                    case 'J' -> prev.dirTo(current) == Dir.S ? Dir.W : Dir.N;
                    default -> throw new IllegalStateException("Unexpected value: " + table.get(current));
                };
                path.add(current);
                prev = current;
                current = current.neighbor(dir);
            }

            if (path.contains(current) && path.size() < table.size() - table.count('#')) {
                return false; // a small circuit has been found
            }
            reached.addAll(path);
        }

        return true;
    }

    private static List<Pos> getUnknownNeighbors(CharTable table, Pos pos) {
        return table.neighbors(pos).filter(p -> table.get(p) == '.').toList();
    }

    private static void deduce(CharTable table) {
        while (true) {
            var unknowns = table.findAll('.').toList();
            unknowns.forEach(p -> table.set(p, deduce(table, p)));
            if (table.count('.') == unknowns.size()) {
                break;
            }
        }
    }

    private static char deduce(CharTable table, Pos pos) {
        int traces = getPossibleTraces(table, pos);
        return (Integer.bitCount(traces) == 1) ? CHARS.get(traces) : '.';
    }

    private static List<Character> getPossibleTraceCharacters(CharTable table, Pos pos) {
        int traces = getPossibleTraces(table, pos);
        return CHARS.keySet().stream().filter(i -> (traces & i) != 0).sorted().map(CHARS::get).toList();
    }

    private static int getPossibleTraces(CharTable table, Pos pos) {
        char n = getChar(table, pos, Dir.N);
        char s = getChar(table, pos, Dir.S);
        char e = getChar(table, pos, Dir.E);
        char w = getChar(table, pos, Dir.W);

        int result = ANY;
        if ("|F7".indexOf(n) >= 0) {
            result &= ~(H | F | S);
        }
        if ("|LJ".indexOf(s) >= 0) {
            result &= ~(H | L | J);
        }
        if ("-7J".indexOf(e) >= 0) {
            result &= ~(V | S | J);
        }
        if ("-FL".indexOf(w) >= 0) {
            result &= ~(V | F | L);
        }
        if ("-LJ#".indexOf(n) >= 0) {
            result &= ~(V | L | J);
        }
        if ("-F7#".indexOf(s) >= 0) {
            result &= ~(V | F | S);
        }
        if ("|FL#".indexOf(e) >= 0) {
            result &= ~(H | L | F);
        }
        if ("|7J#".indexOf(w) >= 0) {
            result &= ~(H | J | S);
        }

        return result;
    }

    private static char getChar(CharTable table, Pos pos, Dir dir) {
        var p = pos.neighbor(dir);
        return table.containsCell(p) ? table.get(p) : '#';
    }

    private static long calculatePrintTime(CharTable table) {
        return table.cells().mapToLong(p -> PRINT_TIMES.get(table.get(p)) * (1 + p.y + 1000 * p.x)).sum();
    }

}
