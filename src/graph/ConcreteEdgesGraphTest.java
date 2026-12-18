package graph;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph and Edge. The tests inherited from
 * GraphInstanceTest cover the Graph operations.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph: empty, only vertices, one edge, several edges
    //   vertices are listed sorted, edges in the order they were added
    //
    // Testing strategy for Edge
    //   constructor: valid, weight 0, null source, null target, negative weight
    //   getSource(), getTarget(), getWeight(): returned values
    //   toString(): "source -> target (weight)"

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    @Test
    public void testToStringEmpty() {
        assertEquals("Graph{vertices=[], edges=[]}", emptyInstance().toString());
    }

    @Test
    public void testToStringOnlyVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("B");
        graph.add("A");
        assertEquals("Graph{vertices=[A, B], edges=[]}", graph.toString());
    }

    @Test
    public void testToStringOneEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals("Graph{vertices=[A, B], edges=[A -> B (3)]}", graph.toString());
    }

    @Test
    public void testToStringSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 2);
        assertEquals("Graph{vertices=[A, B, C], edges=[A -> B (3), B -> C (2)]}", graph.toString());
    }

    @Test
    public void testToStringAfterUpdateAndRemove() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 2);
        graph.set("A", "B", 0);
        graph.remove("C");
        assertEquals("Graph{vertices=[A, B], edges=[]}", graph.toString());
    }

    @Test
    public void testEdgeGetters() {
        Edge edge = new Edge("A", "B", 5);
        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(5, edge.getWeight());
    }

    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (5)", new Edge("A", "B", 5).toString());
    }

    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
}
