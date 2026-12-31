package io.horizontalsystems.marketkit

import io.horizontalsystems.marketkit.models.BlockchainType
import io.horizontalsystems.marketkit.models.TokenQuery
import io.horizontalsystems.marketkit.models.TokenType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashTokenTypeTest {

    private val category = "905c7a59452f4d2bad9a5d4938dd1c3e08aa77148b34d42ec5d5b7e419216e70"
    private val musd = TokenType.CashToken(category)

    @Test
    fun idRoundTrip() {
        assertEquals("cashtoken:$category", musd.id)
        assertEquals(musd, TokenType.fromId(musd.id))
        assertEquals("bitcoin-cash|cashtoken:$category", TokenQuery(BlockchainType.BitcoinCash, musd).id)
        assertEquals(TokenQuery(BlockchainType.BitcoinCash, musd), TokenQuery.fromId("bitcoin-cash|cashtoken:$category"))
    }

    @Test
    fun valuesRoundTrip() {
        assertEquals(TokenType.Value("cashtoken", category), musd.values)
        assertEquals(musd, TokenType.fromType("cashtoken", category))
        assertTrue(TokenType.fromType("cashtoken", "") is TokenType.Unsupported)
    }

    @Test
    fun slpTokenOfTheCoinListIsNotACashToken() {
        // backend: {"type":"bitcoin-cash","coin_uid":"eligma","blockchain_uid":"bitcoin-cash","address":"3f83..."}
        val slp = "3f83fa9f168f01d68933ef5fdb77143b2376ba7bf3a78175258861982d90d500"
        assertEquals(TokenType.Unsupported("bitcoin-cash", slp), TokenType.fromType("bitcoin-cash", slp))
    }
}
