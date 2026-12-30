package com.crochetdroid.app.engine

/**
 * Bounded immutable snapshot stack for Undo / Redo operations.
 */
class HistoryManager<T>(
    initialState: T,
    private val maxEntries: Int = 100
) {
    private val stack = ArrayDeque<T>()
    private var cursor = 0

    init {
        stack.addLast(initialState)
    }

    val current: T
        get() = stack[cursor]

    val canUndo: Boolean
        get() = cursor > 0

    val canRedo: Boolean
        get() = cursor < stack.lastIndex

    fun push(newState: T) {
        if (newState == current) return
        while (stack.lastIndex > cursor) {
            stack.removeLast()
        }
        stack.addLast(newState)
        if (stack.size > maxEntries) {
            stack.removeFirst()
        }
        cursor = stack.lastIndex
    }

    fun undo(): T? {
        if (!canUndo) return null
        cursor--
        return current
    }

    fun redo(): T? {
        if (!canRedo) return null
        cursor++
        return current
    }

    fun reset(state: T) {
        stack.clear()
        stack.addLast(state)
        cursor = 0
    }
}
