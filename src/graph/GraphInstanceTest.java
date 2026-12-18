package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for the instance methods of Graph<String>. Subclasses supply the
 * implementation under test through emptyInstance().
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //   add(vertex)
    //     vertex: new, already present
    //     graph: empty, non-empty
    //   set(source, target, weight)
    //     edge: new, existing
    //     weight: 0, positive, negative
    //     endpoints: both present, one or both missing, source equals target
    //     result: previous weight, 0 if no edge
    //   remove(vertex)
    //     vertex: present, absent
    //     incident edges: none, as source, as target, both
    //   vertices()
    //     graph: empty, one vertex, several vertices
    //     result must be unmodifiable
    //   sources(target) and targets(source)
    //     vertex: absent, present with no edges, with one edge, with several edges
    //     direction of the edge matters
    //     result is empty for absent vertices

    public abstract Graph<String> emptyInstance();

    private static Set<String> setOf(String... labels) {
        Set<String> set = new HashSet<>();
        Collections.addAll(set, labels);
        return set;
    }

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    @Test
    public void testNewGraphHasNoEdges() {
        Graph<String> graph = emptyInstance();
        assertEquals(Collections.emptyMap(), graph.sources("A"));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
    }

    @Test
    public void testAddNewVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertEquals(setOf("A"), graph.vertices());
    }

    @Test
    public void testAddSeveralVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));
        assertEquals(setOf("A", "B", "C"), graph.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse(graph.add("A"));
        assertEquals(setOf("A"), graph.vertices());
    }

    @Test
    public void testAddedVertexHasNoEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals(Collections.emptyMap(), graph.sources("A"));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
    }

    @Test
    public void testSetNewEdgeBetweenExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 3));
        assertEquals(Map.of("B", 3), graph.targets("A"));
        assertEquals(Map.of("A", 3), graph.sources("B"));
    }

    @Test
    public void testSetAddsMissingVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 5));
        assertEquals(setOf("A", "B"), graph.vertices());
    }

    @Test
    public void testSetAddsOneMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.set("A", "B", 2);
        assertEquals(setOf("A", "B"), graph.vertices());
    }

    @Test
    public void testSetUpdatesWeightAndReturnsPrevious() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(3, graph.set("A", "B", 7));
        assertEquals(Map.of("B", 7), graph.targets("A"));
        assertEquals(Map.of("A", 7), graph.sources("B"));
        assertEquals(setOf("A", "B"), graph.vertices());
    }

    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        assertEquals(4, graph.set("A", "B", 0));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("B"));
        assertEquals(setOf("A", "B"), graph.vertices());
    }

    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(setOf("A"), graph.vertices());
    }

    @Test
    public void testSetZeroOnEmptyGraphAddsNothing() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetNegativeWeight() {
        emptyInstance().set("A", "B", -1);
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 2));
        assertEquals(Map.of("A", 2), graph.targets("A"));
        assertEquals(Map.of("A", 2), graph.sources("A"));
    }

    @Test
    public void testEdgesAreDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(Collections.emptyMap(), graph.targets("B"));
        assertEquals(Collections.emptyMap(), graph.sources("A"));
        assertEquals(0, graph.set("B", "A", 9));
        assertEquals(Map.of("B", 3), graph.targets("A"));
        assertEquals(Map.of("A", 9), graph.targets("B"));
    }

    @Test
    public void testRemoveExistingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertTrue(graph.remove("A"));
        assertEquals(setOf("B"), graph.vertices());
    }

    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse(graph.remove("Z"));
        assertEquals(setOf("A"), graph.vertices());
    }

    @Test
    public void testRemoveFromEmptyGraph() {
        assertFalse(emptyInstance().remove("A"));
    }

    @Test
    public void testRemoveVertexRemovesOutgoingEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        graph.remove("A");
        assertEquals(Collections.emptyMap(), graph.sources("B"));
        assertEquals(Collections.emptyMap(), graph.sources("C"));
        assertEquals(setOf("B", "C"), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesIncomingEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "C", 1);
        graph.set("B", "C", 2);
        graph.remove("C");
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.targets("B"));
    }

    @Test
    public void testRemoveVertexKeepsOtherEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("B", "C", 2);
        graph.set("C", "A", 3);
        graph.remove("B");
        assertEquals(Map.of("C", 3), graph.sources("A"));
        assertEquals(Map.of("A", 3), graph.targets("C"));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
    }

    @Test
    public void testRemovedVertexCanBeAddedAgainWithoutEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.remove("A");
        assertTrue(graph.add("A"));
        assertEquals(Collections.emptyMap(), graph.targets("A"));
        assertEquals(Collections.emptyMap(), graph.sources("B"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testVerticesIsUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.vertices().add("B");
    }

    @Test
    public void testVerticesDoesNotChangeGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        try {
            graph.vertices().remove("A");
        } catch (UnsupportedOperationException expected) {
            // an unmodifiable set may refuse the change
        }
        assertEquals(setOf("A"), graph.vertices());
    }

    @Test
    public void testSourcesWithSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "D", 1);
        graph.set("B", "D", 2);
        graph.set("C", "D", 3);
        graph.set("D", "A", 4);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        expected.put("C", 3);
        assertEquals(expected, graph.sources("D"));
    }

    @Test
    public void testTargetsWithSeveralEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        graph.set("A", "D", 3);
        graph.set("B", "A", 4);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 1);
        expected.put("C", 2);
        expected.put("D", 3);
        assertEquals(expected, graph.targets("A"));
    }

    @Test
    public void testSourcesAndTargetsOfAbsentVertex() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        assertEquals(Collections.emptyMap(), graph.sources("Z"));
        assertEquals(Collections.emptyMap(), graph.targets("Z"));
    }

    @Test
    public void testReturnedMapsDoNotChangeGraph() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.targets("A").put("C", 5);
        graph.sources("B").clear();
        assertEquals(Map.of("B", 1), graph.targets("A"));
        assertEquals(Map.of("A", 1), graph.sources("B"));
    }
}
