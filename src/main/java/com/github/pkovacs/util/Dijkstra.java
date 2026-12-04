package com.github.pkovacs.util;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Implements <a href="https://en.wikipedia.org/wiki/Dijkstra%27s_algorithm">Dijkstra's algorithm</a> for finding
 * the shortest paths between nodes in a weighted graph. This algorithm only supports non-negative edge weights
 * (results are unspecified otherwise). If you also need negative weights, use {@link BellmanFord} instead.
 * <p>
 * The input is a directed or undirected {@link WeightedGraph} and one or more source nodes. For each execution of
 * the algorithm, each node of the graph is expanded at most once.
 * <p>
 * Some methods also take a target predicate as an argument in order to find a path to a target node instead of
 * all reachable nodes. In this case, the algorithm terminates as soon as it has found one of the shortest paths to
 * a target node. This way, paths can also be searched for in a huge or (theoretically) infinite graph provided that
 * the nodes and edges are generated on-the-fly when requested by the algorithm.
 *
 * @see Bfs
 * @see BellmanFord
 */
public final class Dijkstra {

    private Dijkstra() {
    }

    /**
     * Returns the distance (total edge weight) along one of the shortest paths from the given source node to the
     * nearest target node identified by the given predicate. If you are not sure if a target node is actually
     * reachable from the source, use {@link #findPath} instead.
     *
     * @param graph the {@link WeightedGraph} that provides the outgoing weighted edges for each node
     * @param source the source node
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the distance (total edge weight) along the shortest path(s) from the source node to the nearest target
     *         node
     * @throws java.util.NoSuchElementException if no target nodes are reachable from the source node
     */
    public static <T> long dist(WeightedGraph<T> graph, T source, Predicate<? super T> targetPredicate) {
        return findPath(graph, source, targetPredicate).orElseThrow().dist();
    }

    /**
     * Finds one of the shortest paths (in terms of the total edge weight) from the given source node to a target node
     * identified by the given predicate.
     *
     * @param graph the {@link WeightedGraph} that provides the outgoing weighted edges for each node
     * @param source the source node
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the found shortest {@link Path} to the nearest target node or an empty optional if no target nodes are
     *         reachable from the source node
     */
    public static <T> Optional<Path<T>> findPath(WeightedGraph<T> graph, T source,
            Predicate<? super T> targetPredicate) {
        return findPathFromAny(graph, Stream.of(source), targetPredicate);
    }

    /**
     * Finds one of the shortest paths (in terms of the total edge weight) from any of the given source nodes to
     * a target node identified by the given predicate.
     *
     * @param graph the {@link WeightedGraph} that provides the outgoing weighted edges for each node
     * @param sources the source nodes
     * @param targetPredicate a predicate that accepts the target node(s), e.g., {@code t::equals} for a single
     *         target node {@code t} (in the case of multiple target nodes, one of the shortest paths
     *         to one of the nearest target nodes is to be found)
     * @return the found shortest {@link Path} from a source node to the nearest target node or an empty optional
     *         if no target nodes are reachable from the source nodes
     */
    public static <T> Optional<Path<T>> findPathFromAny(WeightedGraph<T> graph, Stream<? extends T> sources,
            Predicate<? super T> targetPredicate) {
        var results = new HashMap<T, Path<T>>();
        return run(graph, sources, targetPredicate, results);
    }

    /**
     * Finds shortest paths (in terms of the total edge weight) to all nodes reachable from the given source node.
     *
     * @param graph the {@link WeightedGraph} that provides the outgoing weighted edges for each node
     * @param source the source node
     * @return a map that associates a shortest {@link Path} with each node reachable from the source node
     */
    public static <T> Map<T, Path<T>> findPaths(WeightedGraph<T> graph, T source) {
        return findPathsFromAny(graph, Stream.of(source));
    }

    /**
     * Finds shortest paths (in terms of the total edge weight) to all nodes reachable from any of the given
     * source nodes.
     *
     * @param graph the {@link WeightedGraph} that provides the outgoing weighted edges for each node
     * @param sources the source nodes
     * @return a map that associates a shortest {@link Path} with each node reachable from the source nodes
     */
    public static <T> Map<T, Path<T>> findPathsFromAny(WeightedGraph<T> graph, Stream<? extends T> sources) {
        var results = new HashMap<T, Path<T>>();
        run(graph, sources, u -> false, results);
        return results;
    }

    private static <T> Optional<Path<T>> run(WeightedGraph<T> graph, Stream<? extends T> sources,
            Predicate<? super T> targetPredicate, HashMap<T, Path<T>> results) {

        var queue = new PriorityQueue<Path<T>>(Comparator.comparing(Path::dist));
        sources.forEach(s -> {
            var path = new Path<T>(s, 0, null);
            results.put(s, path);
            queue.add(path);
        });

        var decreased = new HashSet<T>();
        var processed = new HashSet<T>();
        while (!queue.isEmpty()) {
            var prev = queue.poll();
            var prevNode = prev.end();
            if (targetPredicate.test(prevNode)) {
                return Optional.of(prev);
            }
            if (decreased.contains(prevNode) && !processed.add(prevNode)) {
                // Skip this node, it has already been processed with a smaller distance
                continue;
            }

            graph.edges(prevNode).forEach(edge -> {
                var node = edge.end();
                var current = results.get(node);
                long dist = prev.dist() + edge.weight();
                if (current == null || dist < current.dist()) {
                    var path = new Path<>(node, dist, prev);
                    results.put(node, path);
                    queue.add(path);
                    if (current != null) {
                        // Mark that this node has been added to the queue multiple times
                        decreased.add(node);
                    }
                }
            });
        }

        return Optional.empty();
    }

}
