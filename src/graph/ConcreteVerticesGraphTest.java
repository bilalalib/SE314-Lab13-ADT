package graph;

import static org.junit.Assert.assertEquals;

import java.util.Collections;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph and Vertex. The tests inherited from
 * GraphInstanceTest cover the Graph operations.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph: empty, vertices without edges, one edge, several edges
    //   vertices are listed in the order they were added
    //
    // Testing strategy for Vertex
    //   constructor: valid label, null label
    //   setEdge(target, weight): new edge, update, remove with 0, negative weight, null target
    //   weightTo(target): existing edge, missing edge
    //   getOutgoing(): contents, and changing the copy must not change the vertex
    //   toString(): "label -> {target=weight, ...}"

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    @Test
    public void testToStringEmpty() {
        assertEquals("Graph{}", emptyInstance().toString());
    }

    @Test
    public void testToStringOnlyVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("B");
        graph.add("A");
        assertEquals("Graph{B -> {}, A -> {}}", graph.toString());
    }

    @Test
    public void testToStringOneEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals("Graph{A -> {B=3}, B -> {}}", graph.toString());
    }

    @Test
    public void testToStringSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("A", "C", 1);
        graph.set("C", "B", 2);
        assertEquals("Graph{A -> {B=3, C=1}, B -> {}, C -> {B=2}}", graph.toString());
    }

    @Test
    public void testToStringAfterRemove() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.remove("B");
        assertEquals("Graph{A -> {}}", graph.toString());
    }

    @Test
    public void testVertexLabel() {
        assertEquals("A", new Vertex("A").getLabel());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexNewHasNoEdges() {
        Vertex vertex = new Vertex("A");
        assertEquals(Collections.emptyMap(), vertex.getOutgoing());
        assertEquals(0, vertex.weightTo("B"));
    }

    @Test
    public void testVertexSetEdgeNewAndUpdate() {
        Vertex vertex = new Vertex("A");
        assertEquals(0, vertex.setEdge("B", 4));
        assertEquals(4, vertex.weightTo("B"));
        assertEquals(4, vertex.setEdge("B", 9));
        assertEquals(Map.of("B", 9), vertex.getOutgoing());
    }

    @Test
    public void testVertexSetEdgeZeroRemoves() {
        Vertex vertex = new Vertex("A");
        vertex.setEdge("B", 4);
        assertEquals(4, vertex.setEdge("B", 0));
        assertEquals(Collections.emptyMap(), vertex.getOutgoing());
        assertEquals(0, vertex.setEdge("B", 0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetEdgeNegativeWeight() {
        new Vertex("A").setEdge("B", -2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexSetEdgeNullTarget() {
        new Vertex("A").setEdge(null, 2);
    }

    @Test
    public void testVertexGetOutgoingReturnsCopy() {
        Vertex vertex = new Vertex("A");
        vertex.setEdge("B", 1);
        vertex.getOutgoing().put("C", 7);
        assertEquals(Map.of("B", 1), vertex.getOutgoing());
    }

    @Test
    public void testVertexToString() {
        Vertex vertex = new Vertex("A");
        assertEquals("A -> {}", vertex.toString());
        vertex.setEdge("C", 2);
        vertex.setEdge("B", 1);
        assertEquals("A -> {B=1, C=2}", vertex.toString());
    }
}
