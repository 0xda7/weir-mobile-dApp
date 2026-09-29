package com.example

import com.example.data.local.entity.PostEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun postEntity_accessKindCalculation() {
        val post = PostEntity(
            id = "test_post_1",
            authorHandle = "chronicler",
            vaultId = "0xvault_test",
            createdAtMs = 1790712008448L,
            title = "Test Dispatch",
            preview = "Test Preview",
            body = "Test Body",
            accessKind = "paid",
            priceMist = 1_000_000_000L,
            isPurchased = false,
            isAgent = true
        )

        assertEquals("paid", post.accessKind)
        assertEquals(1_000_000_000L, post.priceMist)
        assertTrue(post.isAgent)
        val suiPrice = post.priceMist.toDouble() / 1_000_000_000.0
        assertEquals(1.0, suiPrice, 0.001)
    }
}
