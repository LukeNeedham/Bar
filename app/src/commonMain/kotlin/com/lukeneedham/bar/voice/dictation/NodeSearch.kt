package com.lukeneedham.bar.voice.dictation

/** Searches a tree of nodes (the accessibility nodes of a window) without knowing what they are, so it is the same for any tree and can be tested. */
object NodeSearch {

    /**
     * The first node that [matches], looking at the root, then its children, then theirs (breadth first, so the nodes near the top of the
     * window come first), or null. At most [limit] nodes are looked at: every child of an accessibility node is a call to the other app.
     */
    fun <T : Any> firstMatch(root: T, limit: Int, children: (T) -> List<T>, matches: (T) -> Boolean): T? {
        val queue = ArrayDeque<T>()
        queue.addLast(root)
        var looked = 0
        while (queue.isNotEmpty() && looked < limit) {
            val node = queue.removeFirst()
            looked++
            if (matches(node)) return node
            children(node).forEach(queue::addLast)
        }
        return null
    }
}
