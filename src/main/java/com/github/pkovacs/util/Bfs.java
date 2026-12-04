package com.github.pkovacs.util;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Implements the BFS (breadth-first search) algorithm for traversing a graph and finding the shortest paths
 * between nodes (in terms of the number of edges).
 * <p>
 * The input is a directed or undirected {@link Graph} and one or more source nodes. For each execution of
 * the algorithm, each node of the graph is expanded at most once.
 * <p>
 * Some methods also take a target predicate as an argument in order to find a path to a target node instead of
 * all reachable nodes. In this case, the algorithm terminates as soon as it has found one of the shortest paths to
 * a target node. This way, paths can also be searched for in a huge or (theoretically) infinite graph provided that
 * the nodes and edges are generated on-the-fly when requested by the algorithm.
 *
 * @see Dijkstra
 * @see BellmanFord
 */
public final class Bfs {

    private Bfs() {
    }

    /**
     * Returns the distance (number of edges) along one of the shortest paths from the given source node to the
     * nearest target node identified by the given predicate. If you are not sure if a target node is actually
     * reachable from the source, use {@link #findPath} instead.
     *
     * @param graph the {@link Graph} that provides the neighbor nodes for each node
     * @param source the source node
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the distance (number of edges) along the shortest path(s) from the source node to the nearest target
     *         node
     * @throws java.util.NoSuchElementException if no target nodes are reachable from the source node
     */
    public static <T> long dist(Graph<T> graph, T source, Predicate<? super T> targetPredicate) {
        return findPath(graph, source, targetPredicate).orElseThrow().dist();
    }

    /**
     * Finds one of the shortest paths (in terms of the number of edges) from the given source node to a target node
     * identified by the given predicate.
     *
     * @param graph the {@link Graph} that provides the neighbor nodes for each node
     * @param source the source node
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the found shortest {@link Path} to the nearest target node or an empty optional if no target nodes are
     *         reachable from the source node
     */
    public static <T> Optional<Path<T>> findPath(Graph<T> graph, T source, Predicate<? super T> targetPredicate) {
        return findPathFromAny(graph, Stream.of(source), targetPredicate);
    }

    /**
     * Finds one of the shortest paths (in terms of the number of edges) from any of the given source nodes to
     * a target node identified by the given predicate.
     *
     * @param graph the {@link Graph} that provides the neighbor nodes for each node
     * @param sources the source nodes
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the found shortest {@link Path} from a source node to the nearest target node or an empty optional
     *         if no target nodes are reachable from the source nodes
     */
    public static <T> Optional<Path<T>> findPathFromAny(Graph<T> graph, Stream<? extends T> sources,
            Predicate<? super T> targetPredicate) {
        var results = new HashMap<T, Path<T>>();
        return run(graph, sources, targetPredicate, results);
    }

    /**
     * Finds shortest paths (in terms of the number of edges) to all nodes reachable from the given source node.
     *
     * @param graph the {@link Graph} that provides the neighbor nodes for each node
     * @param source the source node
     * @return a map that associates a shortest {@link Path} with each node reachable from the source node
     */
    public static <T> Map<T, Path<T>> findPaths(Graph<T> graph, T source) {
        return findPathsFromAny(graph, Stream.of(source));
    }

    /**
     * Finds shortest paths (in terms of the number of edges) to all nodes reachable from any of the given
     * source nodes.
     *
     * @param graph the {@link Graph} that provides the neighbor nodes for each node
     * @param sources the source nodes
     * @return a map that associates a shortest {@link Path} with each node reachable from the source nodes
     */
    public static <T> Map<T, Path<T>> findPathsFromAny(Graph<T> graph, Stream<? extends T> sources) {
        var results = new HashMap<T, Path<T>>();
        run(graph, sources, u -> false, results);
        return results;
    }

    private static <T> Optional<Path<T>> run(Graph<T> graph, Stream<? extends T> sources,
            Predicate<? super T> targetPredicate, HashMap<T, Path<T>> results) {

        var queue = new ArrayDeque<Path<T>>();
        sources.forEach(s -> {
            var path = new Path<T>(s, 0, null);
            results.put(s, path);
            queue.add(path);
        });

        while (!queue.isEmpty()) {
            var prev = queue.poll();
            if (targetPredicate.test(prev.end())) {
                return Optional.of(prev);
            }

            graph.neighbors(prev.end()).filter(node -> !results.containsKey(node)).forEach(node -> {
                var path = new Path<>(node, prev.dist() + 1, prev);
                results.put(node, path);
                queue.add(path);
            });
        }

        return Optional.empty();
    }

}
