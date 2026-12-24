package com.lukeneedham.bar.voice.dictation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NodeSearchTest {

    private class Node(val name: String, vararg val children: Node)

    private val tree = Node(
        "root",
        Node("a", Node("a1", Node("a1x")), Node("a2")),
        Node("b", Node("b1")),
    )

    private fun search(limit: Int = 100, name: String) = NodeSearch.firstMatch(tree, limit, { it.children.toList() }) { it.name == name }?.name

    @Test
    fun findsANodeDeepInTheTree() = assertEquals("a1x", search(name = "a1x"))

    @Test
    fun findsTheRootItself() = assertEquals("root", search(name = "root"))

    @Test
    fun nothingMatchingIsNull() = assertNull(search(name = "zzz"))

    @Test
    fun theNodesNearTheTopComeFirst() {
        val twoMatches = NodeSearch.firstMatch(tree, 100, { it.children.toList() }) { it.name == "b1" || it.name == "a1x" }
        assertEquals("b1", twoMatches?.name)
    }

    @Test
    fun itStopsAfterTheLimit() {
        // root, a, b, a1, a2, b1 are six nodes: a1x is the seventh
        assertNull(search(limit = 6, name = "a1x"))
        assertEquals("a1x", search(limit = 7, name = "a1x"))
    }
}
