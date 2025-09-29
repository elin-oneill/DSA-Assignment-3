package org.example

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Unit tests for DirectedWeightedGraph, PriorityQueue, and dijkstrasAlgorithm.
 */
class GraphAndDijkstraTest {
    /**
     * Verify that adding edges correctly registers both source and target vertices.
     */
    @Test
    fun `test addEdge and getVertices`() {
        val graph = DirectedWeightedGraph<String>()
        graph.addEdge("A", "B", 5.0)
        graph.addEdge("A", "C", 2.0)

        val vertices = graph.getVertices()
        assertTrue(vertices.contains("A"))
        assertTrue(vertices.contains("B"))
        assertTrue(vertices.contains("C"))
        assertEquals(3, vertices.size)
    }

    /**
     * Ensure getEdges returns the correct neighbors and associated weights.
     */
    @Test
    fun `test getEdges returns correct weights`() {
        val graph = DirectedWeightedGraph<String>()
        graph.addEdge("A", "B", 1.0)
        graph.addEdge("A", "C", 2.5)

        val edges = graph.getEdges("A")
        assertEquals(2, edges.size)
        assertEquals(1.0, edges["B"])
        assertEquals(2.5, edges["C"])
    }

    /**
     * Confirm that clear removes all vertices and edges from the graph.
     */
    @Test
    fun `test clear empties graph`() {
        val graph = DirectedWeightedGraph<String>()
        graph.addEdge("A", "B", 1.0)
        graph.addEdge("B", "C", 2.0)

        graph.clear()
        assertTrue(graph.getVertices().isEmpty())
        assertTrue(graph.getEdges("A").isEmpty())
    }

    /**
     * Test that the priority queue dequeues elements in ascending order of priority.
     */
    @Test
    fun `test priority queue ordering`() {
        val pq = PriorityQueue<String>()
        pq.addWithPriority("low", 5.0)
        pq.addWithPriority("medium", 3.0)
        pq.addWithPriority("high", 1.0)

        assertEquals("high", pq.next())   // priority 1
        assertEquals("medium", pq.next()) // priority 3
        assertEquals("low", pq.next())    // priority 5
        assertTrue(pq.isEmpty())
    }

    /**
     * Test that adjustPriority correctly moves an element up in the queue when its priority is lowered.
     */
    @Test
    fun `test adjustPriority moves element up`() {
        val pq = PriorityQueue<String>()
        pq.addWithPriority("A", 10.0)
        pq.addWithPriority("B", 5.0)

        pq.adjustPriority("A", 1.0)

        assertEquals("A", pq.next()) // A should now come before B
    }

    /**
     * Check that the Dijkstra’s algorithm function finds the optimal path in a
     * weighted graph.
     *
     * Graph structure:
     * A --1--> B --2--> C
     * A --5--> C
     *
     * Expected shortest path: A -> B -> C
     */
    @Test
    fun `test dijkstrasAlgorithm finds shortest path`() {
        val graph = DirectedWeightedGraph<String>()
        graph.addEdge("A", "B", 1.0)
        graph.addEdge("B", "C", 2.0)
        graph.addEdge("A", "C", 5.0)

        val path = dijkstrasAlgorithm(graph, "A", "C")
        assertEquals(listOf("A", "B", "C"), path)
    }

    /**
     * Check that Dijkstra’s algorithm returns null if no path exists between start and goal.
     */
    @Test
    fun `test dijkstrasAlgorithm returns null if no path`() {
        val graph = DirectedWeightedGraph<String>()
        graph.addEdge("A", "B", 1.0)
        graph.addEdge("C", "D", 2.0)

        val path = dijkstrasAlgorithm(graph, "A", "D")
        assertNull(path)
    }
}
