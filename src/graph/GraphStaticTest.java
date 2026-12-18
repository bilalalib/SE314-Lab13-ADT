package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for the static method Graph.empty().
 */
public class GraphStaticTest {

    // Testing strategy
    //   empty()
    //     no inputs; the output is a Graph<String>
    //     observe with vertices(): the result must be empty
    //     two calls must give independent graphs

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false;
    }

    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals("expected empty() graph to have no vertices",
                Collections.emptySet(), Graph.empty().vertices());
    }

    @Test
    public void testEmptyGraphsAreIndependent() {
        Graph<String> first = Graph.empty();
        Graph<String> second = Graph.empty();
        first.add("A");
        assertNotSame(first, second);
        assertEquals(Collections.emptySet(), second.vertices());
    }
}
