package com.crochetdroid.app

import com.crochetdroid.app.engine.HistoryManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryManagerTest {

    @Test
    fun undoRedoAndBranchTruncationWorkCorrectly() {
        val history = HistoryManager("v0")
        assertFalse(history.canUndo)
        assertFalse(history.canRedo)

        history.push("v1")
        history.push("v2")
        assertTrue(history.canUndo)
        assertEquals("v2", history.current)

        assertEquals("v1", history.undo())
        assertTrue(history.canRedo)
        assertEquals("v2", history.redo())
        assertFalse(history.canRedo)

        assertEquals("v1", history.undo())
        history.push("v3")
        assertFalse(history.canRedo)
        assertNull(history.redo())
        assertEquals("v3", history.current)
    }

    @Test
    fun boundedCapacityDropsOldestEntries() {
        val history = HistoryManager(0, maxEntries = 3)
        history.push(1)
        history.push(2)
        history.push(3)
        assertEquals(3, history.current)
        assertEquals(2, history.undo())
        assertEquals(1, history.undo())
        assertFalse(history.canUndo)
    }
}
