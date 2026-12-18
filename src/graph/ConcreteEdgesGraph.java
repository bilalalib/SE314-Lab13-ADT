package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * A mutable weighted directed graph that stores its vertices in a set and its
 * edges in a list of {@link Edge} objects.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the graph whose vertices are the labels in vertices
    //                         and whose directed edges are the edges in edges
    // Representation invariant:
    //   vertices and edges are not null, no vertex is null, the source and
    //   target of every edge are in vertices, every edge weight is positive,
    //   and no two edges have the same source and target
    // Safety from rep exposure:
    //   both fields are private and final; Edge is immutable; vertices() returns
    //   an unmodifiable copy, and sources() and targets() return new maps

    /** Creates an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null && edges != null;
        assert !vertices.contains(null);
        Set<List<String>> pairs = new HashSet<>();
        for (Edge edge : edges) {
            assert vertices.contains(edge.getSource());
            assert vertices.contains(edge.getTarget());
            assert edge.getWeight() > 0;
            boolean isNew = pairs.add(Arrays.asList(edge.getSource(), edge.getTarget()));
            assert isNew;
        }
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative: " + weight);
        }
        int previous = 0;
        for (Iterator<Edge> it = edges.iterator(); it.hasNext();) {
            Edge edge = it.next();
            if (edge.getSource().equals(source) && edge.getTarget().equals(target)) {
                previous = edge.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        boolean removed = vertices.remove(vertex);
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return removed;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getTarget().equals(target)) {
                result.put(edge.getSource(), edge.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge edge : edges) {
            if (edge.getSource().equals(source)) {
                result.put(edge.getTarget(), edge.getWeight());
            }
        }
        return result;
    }

    /**
     * Returns the graph as text: the vertices in sorted order, then the edges
     * in the order they were added, for example
     * {@code Graph{vertices=[A, B], edges=[A -> B (3)]}}.
     */
    @Override
    public String toString() {
        return "Graph{vertices=" + new TreeSet<>(vertices) + ", edges=" + edges + "}";
    }
}

/**
 * An immutable directed edge with a weight. Internal to ConcreteEdgesGraph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the edge from source to target with that weight
    // Representation invariant:
    //   source and target are not null, and weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final, and String and int are immutable

    /**
     * Creates an edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight non-negative weight
     * @throws IllegalArgumentException if source or target is null or weight is negative
     */
    Edge(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge: " + source + " -> " + target + " (" + weight + ")");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null && target != null;
        assert weight >= 0;
    }

    /** @return the source vertex of this edge */
    String getSource() {
        return source;
    }

    /** @return the target vertex of this edge */
    String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    int getWeight() {
        return weight;
    }

    /** @return the edge as "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
