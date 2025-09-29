package org.example

import java.io.File

/**
 * Loads a numeric matrix from a text file into a list of lists of integers.
 *
 * @param path the path to the text file containing the matrix
 * @return a two-dimensional list of integers parsed from the file
 */
fun loadMatrix(path: String): List<List<Int>> {
    return File(path).readLines()
        .map { line ->
            line.split(",")
                .map { it.trim().toInt() }
        }
}

/**
 * Builds a graph from a 2D grid where movement is restricted to right and down.
 * Each cell `(r, c)` is a vertex, and edges to neighbors have weights equal
 * to the neighbor’s cell cost.
 *
 * @param grid a 2D list of integers representing the matrix costs
 * @return a directed weighted graph whose vertices are grid coordinates
 */
fun buildGridGraph(grid: List<List<Int>>): Graph<Pair<Int, Int>> {
    val rows = grid.size
    val cols = grid[0].size
    val graph = DirectedWeightedGraph<Pair<Int, Int>>()

    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val current = Pair(r, c)
            // Right neighbor
            if (c + 1 < cols) {
                val right = Pair(r, c + 1)
                graph.addEdge(current, right, grid[r][c + 1].toDouble())
            }
            // Down neighbor
            if (r + 1 < rows) {
                val down = Pair(r + 1, c)
                graph.addEdge(current, down, grid[r + 1][c].toDouble())
            }
        }
    }
    return graph
}

/**
 * Finds the minimal path sum in a grid using Dijkstra’s algorithm.
 *
 * @param grid a 2D list of integers representing the matrix costs
 * @return the minimal path sum from (0,0) to (rows-1, cols-1), or `null` if no path exists
 */
fun minimalPathSum(grid: List<List<Int>>): Int? {
    val rows = grid.size
    val cols = grid[0].size
    val start = Pair(0, 0)
    val goal = Pair(rows - 1, cols - 1)

    val graph = buildGridGraph(grid) // Limit movement to right and down
    val path = dijkstrasAlgorithm(graph, start, goal) ?: return null

    // Sum the costs along the path
    return path.sumOf { (r, c) -> grid[r][c] }
}

fun main() {
    val grid = loadMatrix("src/main/resources/matrix.txt")
    val result = minimalPathSum(grid)
    println("Minimal path sum = $result")
}