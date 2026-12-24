package com.jomenglish.app.ui

import com.jomenglish.app.data.Content
import com.jomenglish.app.ui.story.Scenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every Read along page has a moving picture made for exactly its words. */
class StoryScenesTest {
    private val lessons = Content.lessons

    @Test
    fun everyPageHasAScene() {
        val missing = lessons.flatMap { l ->
            l.story.pages.filter { Scenes.find(l.id, it.text) == null }.map { "${l.id}: ${it.text}" }
        }
        assertTrue(
            "These pages would show their emoji only. Change the scene in ui/story to fit the new words, " +
                "then copy the words into it:\n" + missing.joinToString("\n"),
            missing.isEmpty(),
        )
    }

    @Test
    fun noSceneIsLeftOver() {
        val pages = lessons.associate { l -> l.id to l.story.pages.map { it.text } }
        val extra = Scenes.all.keys.flatMap { id -> Scenes.of(id).map { it.text }.filter { it !in pages[id].orEmpty() }.map { "$id: $it" } }
        assertEquals(emptyList<String>(), extra)
    }
}
