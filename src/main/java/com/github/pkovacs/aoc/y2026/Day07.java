package com.github.pkovacs.aoc.y2026;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.stream.Stream;

import com.github.pkovacs.util.Pos;

public class Day07 extends AbstractDay {

    private static final double EPS = 1E-6;

    public static void main(String[] args) {
        var lines = readLines(getInputPath());

        List<Instruction> instructions = lines.stream().map(Instruction::parse).toList();
        Map<String, Integer> indices = initNodeIndices(instructions);
        OptionalDouble[] xResults = solve(instructions, indices, Pos::x);
        OptionalDouble[] yResults = solve(instructions, indices, Pos::y);

        System.out.println("Part 1: " + getPos(xResults, yResults, indices.get("SHOVEL")));
        System.out.println("Part 2: " + getPos(xResults, yResults, indices.get("X")));
    }

    private record Instruction(String node, Pos pos, String from1, String from2, boolean external) {

        static Instruction parse(String line) {
            var s = line.split(" ");
            if (s[2].equals("at")) {
                return new Instruction(s[0], Pos.parse(s[3]), null, null, false);
            } else if (s[3].equals("from")) {
                return new Instruction(s[0], Pos.parse(s[2]), s[4], null, false);
            } else {
                return new Instruction(s[0], null, s[3], s[5], false);
            }
        }

    }

    private static Map<String, Integer> initNodeIndices(List<Instruction> instructions) {
        List<String> nodes = instructions.stream()
                .flatMap(in -> Stream.of(in.node, in.from1, in.from2))
                .filter(Objects::nonNull)
                .sorted().distinct().toList();
        Map<String, Integer> indices = HashMap.newHashMap(nodes.size());
        indices(nodes).forEach(i -> indices.put(nodes.get(i), i));
        return indices;
    }

    /**
     * Calculates the coordinates of the nodes in the specified dimension by solving a system of linear equations.
     */
    private static OptionalDouble[] solve(List<Instruction> instructions, Map<String, Integer> indices,
            Function<Pos, Long> projection) {
        int colCount = indices.size() + 1;
        double[][] matrix = new double[instructions.size()][colCount];
        for (int i = 0; i < instructions.size(); i++) {
            var inst = instructions.get(i);
            int j = indices.get(inst.node);
            if (inst.from1 == null && inst.from2 == null) {
                matrix[i][j] = 1;
                matrix[i][colCount - 1] = projection.apply(inst.pos);
            } else if (inst.from1 != null && inst.from2 == null) {
                matrix[i][j] = 1;
                matrix[i][indices.get(inst.from1)] = -1;
                matrix[i][colCount - 1] = projection.apply(inst.pos);
            } else {
                matrix[i][j] = 1;
                matrix[i][indices.get(inst.from1)] = -0.5;
                matrix[i][indices.get(inst.from2)] = -0.5;
            }
        }

        return gaussianElimination(matrix);
    }

    public static String getPos(OptionalDouble[] xResults, OptionalDouble[] yResults, int i) {
        return (long) xResults[i].orElseThrow() + "," + (long) yResults[i].orElseThrow();
    }

    /**
     * Performs <a href="https://en.wikipedia.org/wiki/Gaussian_elimination">Gaussian elimination</a>
     * (aka. Gauss-Jordan elimination) to solve a system of linear equations. It operates on the so-called
     * "augmented matrix", which contains the coefficients of the variables and the right-hand-side values.
     *
     * @return the value of each variable that could be determined, empty optional for undetermined variables
     */
    private static OptionalDouble[] gaussianElimination(double[][] matrix) {
        int rowCount = matrix.length;
        int colCount = matrix[0].length;
        for (int row = 0, col = 0; row < rowCount && col < colCount - 1; col++) {
            // Select the pivot element: the one with maximum absolute value in the current column, starting from
            // the current row. This selection rule attempts to avoid zero elements and also improves numerical
            // stability in general. If the pivot element is zero, then the variable of the current column cannot
            // be determined, so we continue with the next column.
            double pivotValue = matrix[row][col];
            int pivotRow = row;
            for (int i = row + 1; i < rowCount; i++) {
                if (Math.abs(matrix[i][col]) > Math.abs(pivotValue)) {
                    pivotValue = matrix[i][col];
                    pivotRow = i;
                }
            }
            if (isZero(pivotValue)) {
                continue;
            }

            // If the pivot element is non-zero, transform the matrix and go to the next row
            swapRows(matrix, pivotRow, row);
            transformRows(matrix, row, col);
            row++;
        }

        return collectResults(matrix);
    }

    private static void swapRows(double[][] matrix, int row1, int row2) {
        double[] swap = matrix[row1];
        matrix[row1] = matrix[row2];
        matrix[row2] = swap;
    }

    private static void transformRows(double[][] matrix, int row, int col) {
        double pivotValue = matrix[row][col];
        int colCount = matrix[row].length;

        // Normalize the current row
        if (!isZero(pivotValue - 1)) {
            for (int j = 0; j < colCount; j++) {
                matrix[row][j] /= pivotValue;
            }
        }

        // Transform all rows except for the current one
        for (int i = 0; i < matrix.length; i++) {
            if (i != row) {
                var coefficient = matrix[i][col];
                if (!isZero(coefficient)) {
                    for (int j = 0; j < colCount; j++) {
                        matrix[i][j] -= coefficient * matrix[row][j];
                    }
                }
            }
        }
    }

    private static OptionalDouble[] collectResults(double[][] matrix) {
        int colCount = matrix[0].length;
        var result = new OptionalDouble[colCount - 1];
        Arrays.fill(result, OptionalDouble.empty());
        for (int i = 0; i < matrix.length; i++) {
            int col = indexOfUniqueNonZeroValue(matrix, i);
            if (col >= 0) {
                result[col] = OptionalDouble.of(matrix[i][colCount - 1] / matrix[i][col]);
            }
        }
        return result;
    }

    private static int indexOfUniqueNonZeroValue(double[][] matrix, int row) {
        int col = -1;
        int count = 0;
        for (int j = 0, end = matrix[row].length - 1; j < end; j++) {
            if (!isZero(matrix[row][j])) {
                col = j;
                count++;
            }
        }
        return count == 1 ? col : -1;
    }

    /**
     * Returns if the given value is (most likely) zero, in spite of potentially inaccurate calculations.
     */
    private static boolean isZero(double value) {
        return Math.abs(value) < EPS;
    }

}
