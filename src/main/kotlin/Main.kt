package org.example

/**
 * ``Graph`` represents a directed graph.
 *
 * @param VertexType the type that represents a vertex in the graph
 */
interface Graph<VertexType> {
    /**
     * @return the vertices in the graph
     */
    fun getVertices(): Set<VertexType>

    /**
     * Add an edge between [from] and [to] with edge weight [cost]
     */
    fun addEdge(from: VertexType, to: VertexType, cost: Double)

    /**
     * Get all the edges that begin at [from]
     * @return a map where each key represents a vertex connected to [from] and the value represents the edge weight.
     */
    fun getEdges(from: VertexType): Map<VertexType, Double>

    /**
     * Remove all edges and vertices from the graph
     */
    fun clear()
}

/**
 * ``DirectedWeightedGraph`` represents a directed weighted graph.
 *
 * @param VertexType the type that represents a vertex in the graph
 */
class DirectedWeightedGraph<VertexType>: Graph<VertexType> {
    // Adjacency map: each vertex maps to a map of neighbors and their edge weights
    private val adjacency: MutableMap<VertexType, MutableMap<VertexType, Double>> = mutableMapOf()

    /**
     * Return all vertices in the graph
     */
    override fun getVertices(): Set<VertexType> {
        return adjacency.keys
    }

    /**
     * Add an edge from [from] to [to] with the given [cost].
     * If [from] or [to] are not yet in the graph, they will be added.
     */
    override fun addEdge(from: VertexType, to: VertexType, cost: Double) {
        // Ensure both vertices exist in the adjacency map
        adjacency.putIfAbsent(from, mutableMapOf())
        adjacency.putIfAbsent(to, mutableMapOf()) // so 'to' shows up as a vertex

        // Add or update the edge weight
        adjacency[from]!![to] = cost
    }

    /**
     * Get all outgoing edges from [from].
     * Returns an empty map if the vertex is not found.
     */
    override fun getEdges(from: VertexType): Map<VertexType, Double> {
        return adjacency[from]?.toMap() ?: emptyMap()
    }

    /**
     * Clear the graph of all vertices and edges
     */
    override fun clear() {
        adjacency.clear()
    }
}

/**
 * ``MinPriorityQueue`` maintains a priority queue where the lower
 *  the priority value, the sooner the element will be removed from
 *  the queue.
 *
 *  @param T the representation of the items in the queue
 */
interface MinPriorityQueue<T> {
    /**
     * @return true if the queue is empty, false otherwise
     */
    fun isEmpty(): Boolean

    /**
     * Add [elem] with at level [priority]
     */
    fun addWithPriority(elem: T, priority: Double)

    /**
     * Get the next (highest priority) element and remove this element from the queue.
     * @return the next element in terms of priority.  If empty, return null.
     */
    fun next(): T?

    /**
     * Adjust the priority of the given element
     * @param elem whose priority should change
     * @param newPriority the priority to use for the element
     *   the lower the priority the earlier the element int
     *   the order.
     */
    fun adjustPriority(elem: T, newPriority: Double)
}

/**
 * A min-priority queue backed by a binary heap.
 *
 * This data structure ensures that elements with the lowest priority value are removed first.
 * Priorities can be adjusted efficiently using [adjustPriority].
 *
 * @param T the type of elements stored in the queue
 */
class PriorityQueue<T> : MinPriorityQueue<T> {
    /**
     * A Node inside the heap.
     *
     * @property elem the stored element
     * @property priority the priority associated with that element
     */
    private data class Node<T>(val elem: T, var priority: Double)

    // Binary heap
    private val minHeap = mutableListOf<Node<T>>()

    // A map from an element to its index in the heap
    private val indexMap = mutableMapOf<T, Int>()

    /**
     * @return true if the queue is empty, false otherwise
     */
    override fun isEmpty(): Boolean = minHeap.isEmpty()

    /**
     * Insert an element with the given priority into the queue.
     *
     * @param elem the element to insert
     * @param priority the priority value; lower number = earlier removal
     */
    override fun addWithPriority(elem: T, priority: Double) {
        val node = Node(elem, priority)
        minHeap.add(node)
        indexMap[elem] = minHeap.lastIndex
        bubbleUp(minHeap.lastIndex)
    }

    /**
     * Remove and return the element with the lowest priority value.
     *
     * @return the element with the smallest priority or `null` if the queue is empty.
     */
    override fun next(): T? {
        if (minHeap.isEmpty()) return null

        val minElem = minHeap[0].elem
        swap(0, minHeap.lastIndex) // swap positions of min element and max element in heap

        indexMap.remove(minElem) // remove min element from index map
        minHeap.removeAt(minHeap.lastIndex) // remove min element from heap

        if (minHeap.isNotEmpty()) bubbleDown(0) // bubble down to fix the order of the heap
        return minElem
    }

    /**
     * Update the priority of a given element already in the queue.
     *
     * If element is not present, function does nothing.
     *
     * @param elem the element whose priority should be adjusted
     * @param newPriority the new priority value
     */
    override fun adjustPriority(elem: T, newPriority: Double) {
        val index = indexMap[elem] ?: return // if element not found, return
        val prevPriority = minHeap[index].priority
        minHeap[index].priority = newPriority

        if (newPriority < prevPriority) {
            bubbleUp(index) // bubble up if new priority is smaller
        } else {
            bubbleDown(index) // or bubble down if larger
        }
    }

    /**
     * Restore the order of the heap by bubbling the node at [index] up
     * until its priority is greater than or equal to its parent’s.
     *
     * @param index the index of the node to bubble up
     */
    private fun bubbleUp(index: Int) {
        var i = index
        while (i > 0) {
            // find the parent of the node at `i`
            val parent = (i - 1) / 2 // for int div, `/` in Kotlin always rounds down when decimals occur

            // if the node at i's priority is lower than the parent's, swap the nodes
            if (minHeap[i].priority < minHeap[parent].priority) {
                swap(i, parent)
                i = parent
            } else break // stop when the node ends up in the correct spot
        }
    }

    /**
     * Restore the order of the heap by bubbling the node at [index] down
     * until its priority is less than or equal to its children’s.
     *
     * @param index the index of the node to bubble down
     */
    private fun bubbleDown(index: Int) {
        var i = index
        val size = minHeap.size
        while (true) {
            val left = 2 * i + 1 // left child of i's priority in heap
            val right = 2 * i + 2 // right child of i's priority in heap
            var smallest = i // default smallest priority is the node at i

            // Determine which node of the three has the smallest priority
            if (left < size && minHeap[left].priority < minHeap[smallest].priority) {
                smallest = left
            }
            if (right < size && minHeap[right].priority < minHeap[smallest].priority) {
                smallest = right
            }

            if (smallest != i) { // if i isn't the smallest node, swap places with the smallest node of the three
                swap(i, smallest)
                i = smallest
            } else break // if i is the smallest of the three, stop; the node is in the correct spot!
        }
    }

    /**
     * Swap two nodes in the heap and update their positions in the [indexMap].
     *
     * @param i index of the first node
     * @param j index of the second node
     */
    private fun swap(i: Int, j: Int) {
        val temp = minHeap[i]
        minHeap[i] = minHeap[j]
        minHeap[j] = temp
        indexMap[minHeap[i].elem] = i
        indexMap[minHeap[j].elem] = j
    }
}

/**
 * Runs Dijkstra’s algorithm to find the shortest path in a directed, weighted graph.
 *
 * @param graph the directed, weighted graph to search
 * @param start the starting vertex
 * @param goal the destination vertex
 * @return the shortest path from [start] to [goal] as a list of vertices,
 *         or `null` if no path exists
 */
fun <T> dijkstrasAlgorithm(graph: Graph<T>, start: T, goal: T): List<T>? {
    // Distance from start to each vertex (default = ∞)
    val distances = mutableMapOf<T, Double>().withDefault { Double.POSITIVE_INFINITY } // default dist is infinity
    distances[start] = 0.0

    // Store best prev node for each node in a map. For path reconstruction
    val previous = mutableMapOf<T, T?>()
    previous[start] = null

    // Min-priority queue of vertices to explore
    val pq = PriorityQueue<T>()
    pq.addWithPriority(start, 0.0)

    while (!pq.isEmpty()) {
        val current = pq.next()!!

        // If we've reached the goal, reconstruct path
        if (current == goal) {
            return buildPath(previous, goal)
        }

        // Explore neighbors
        for ((neighbor, weight) in graph.getEdges(current)) {
            val newDist = distances.getValue(current) + weight
            if (newDist < distances.getValue(neighbor)) { // if better route to node found, update
                distances[neighbor] = newDist
                previous[neighbor] = current
                if (neighbor in graph.getVertices()) {
                    pq.addWithPriority(neighbor, newDist) // add neighbor to priority list
                }
            }
        }
    }

    // if no path found, return null
    return null
}

/**
 * Reconstructs the shortest path from the start vertex to the given [goal] vertex.
 *
 * This function follows the chain of previous nodes stored in the [previous] map,
 * starting from [goal] and working backwards until it reaches the start vertex.
 * The resulting path is then reversed so that it lists vertices in order from start to goal.
 *
 * @param previous a map that associates each vertex with the previous node on the
 *        shortest path from the start vertex. The start vertex itself should map to `null`.
 * @param goal the destination vertex for which the shortest path should be reconstructed.
 * @return a list of vertices representing the path from the start vertex to [goal],
 *         in the correct order.
 */
private fun <T> buildPath(previous: Map<T, T?>, goal: T): List<T> {
    val path = mutableListOf<T>()
    var current: T? = goal
    while (current != null) {
        path.add(current)
        current = previous[current]
    }
    path.reverse()
    return path
}

