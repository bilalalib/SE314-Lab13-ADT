package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 * Vertices are distinct, immutable labels. Edges are directed and have a
 * positive integer weight; at most one edge exists from a source to a target.
 * Two vertices that are not connected have no edge between them.
 *
 * @param <L> type of vertex labels; must be immutable and implement equals and hashCode
 */
public interface Graph<L> {

    /**
     * Creates an empty graph.
     *
     * @return a graph with no vertices and no edges
     */
    public static Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Adds a vertex to this graph.
     *
     * @param vertex label of the vertex, not null
     * @return true if the vertex was added, false if it was already present
     */
    public boolean add(L vertex);

    /**
     * Adds, updates or removes a directed edge. Missing endpoints are added
     * as vertices when the weight is positive.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight non-negative weight; 0 removes the edge
     * @return the previous weight of the edge, or 0 if there was no edge
     * @throws IllegalArgumentException if weight is negative
     */
    public int set(L source, L target, int weight);

    /**
     * Removes a vertex and every edge that starts or ends at it.
     *
     * @param vertex label of the vertex, not null
     * @return true if the vertex was removed, false if it was not present
     */
    public boolean remove(L vertex);

    /**
     * Returns the vertices of this graph.
     *
     * @return an unmodifiable set of all vertex labels
     */
    public Set<L> vertices();

    /**
     * Returns the edges that end at a vertex.
     *
     * @param target label of the target vertex
     * @return a map from each source vertex that has an edge to target to the
     *         weight of that edge; empty if target is absent
     */
    public Map<L, Integer> sources(L target);

    /**
     * Returns the edges that start at a vertex.
     *
     * @param source label of the source vertex
     * @return a map from each target vertex that has an edge from source to the
     *         weight of that edge; empty if source is absent
     */
    public Map<L, Integer> targets(L source);
}
