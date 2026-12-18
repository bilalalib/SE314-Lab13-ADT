package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeMap;

/**
 * A mutable weighted directed graph that stores a list of {@link Vertex}
 * objects, each of which holds its own outgoing edges.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the graph whose vertices are the labels of the Vertex objects
    //                  in vertices and whose edges are their outgoing edges
    // Representation invariant:
    //   vertices is not null, no two vertices have the same label, and the target
    //   of every outgoing edge is the label of a vertex in vertices
    // Safety from rep exposure:
    //   vertices is private and final, and Vertex is never returned; vertices()
    //   returns an unmodifiable copy of the labels, and sources() and targets()
    //   return new maps

    /** Creates an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            boolean isNew = labels.add(vertex.getLabel());
            assert isNew;
        }
        for (Vertex vertex : vertices) {
            for (String target : vertex.getOutgoing().keySet()) {
                assert labels.contains(target);
            }
        }
    }

    private Vertex find(String label) {
        for (Vertex vertex : vertices) {
            if (vertex.getLabel().equals(label)) {
                return vertex;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative: " + weight);
        }
        int previous = 0;
        if (weight > 0) {
            add(source);
            add(target);
            previous = find(source).setEdge(target, weight);
        } else {
            Vertex from = find(source);
            if (from != null) {
                previous = from.setEdge(target, 0);
            }
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        Vertex found = find(vertex);
        if (found == null) {
            return false;
        }
        vertices.remove(found);
        for (Vertex other : vertices) {
            other.setEdge(vertex, 0);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex vertex : vertices) {
            labels.add(vertex.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex vertex : vertices) {
            int weight = vertex.weightTo(target);
            if (weight > 0) {
                result.put(vertex.getLabel(), weight);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex found = find(source);
        return found == null ? new HashMap<>() : new HashMap<>(found.getOutgoing());
    }

    /**
     * Returns the graph as text, one entry per vertex in the order added, for
     * example {@code Graph{A -> {B=3}, B -> {}}}.
     */
    @Override
    public String toString() {
        StringJoiner joiner = new StringJoiner(", ", "Graph{", "}");
        for (Vertex vertex : vertices) {
            joiner.add(vertex.toString());
        }
        return joiner.toString();
    }
}

/**
 * A mutable vertex that remembers its outgoing weighted edges. Internal to
 * ConcreteVerticesGraph.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> outgoing = new TreeMap<>();

    // Abstraction function:
    //   AF(label, outgoing) = the vertex called label with an edge to each key of
    //                         outgoing, weighted by the value of that key
    // Representation invariant:
    //   label is not null, and every key of outgoing is not null and has a
    //   positive weight
    // Safety from rep exposure:
    //   label is a private final String; outgoing is private and final, and
    //   getOutgoing() returns a copy

    /**
     * Creates a vertex with no edges.
     *
     * @param label the label, not null
     * @throws IllegalArgumentException if label is null
     */
    Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> entry : outgoing.entrySet()) {
            assert entry.getKey() != null;
            assert entry.getValue() > 0;
        }
    }

    /** @return the label of this vertex */
    String getLabel() {
        return label;
    }

    /** @return a copy of the outgoing edges, mapping each target to its weight */
    Map<String, Integer> getOutgoing() {
        return new TreeMap<>(outgoing);
    }

    /**
     * @param target a vertex label
     * @return the weight of the edge from this vertex to target, or 0 if none
     */
    int weightTo(String target) {
        return outgoing.getOrDefault(target, 0);
    }

    /**
     * Adds, updates or removes the edge to a target.
     *
     * @param target the label of the target, not null
     * @param weight non-negative weight; 0 removes the edge
     * @return the previous weight, or 0 if there was no edge
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    int setEdge(String target, int weight) {
        if (target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge: " + target + " (" + weight + ")");
        }
        int previous = weightTo(target);
        if (weight == 0) {
            outgoing.remove(target);
        } else {
            outgoing.put(target, weight);
        }
        checkRep();
        return previous;
    }

    /** @return the vertex as "label -> {target=weight, ...}" */
    @Override
    public String toString() {
        return label + " -> " + outgoing;
    }
}
