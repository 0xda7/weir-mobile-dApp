package com.example

import com.example.data.local.entity.PostEntity
import com.example.util.WeirCrypto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    @Test
    fun crypto_contentDigestComputation() {
        val digest = WeirCrypto.computeContentDigest("preview text", "full body text")
        assertNotNull(digest)
        assertEquals(64, digest.length) // SHA-256 hex string is 64 chars
    }

    @Test
    fun crypto_suiConversion() {
        val mist = 2_500_000_000L
        val sui = WeirCrypto.mistToSui(mist)
        assertEquals(2.5, sui, 0.0001)
        assertEquals("2.500 SUI", WeirCrypto.formatSui(mist))
    }
}
