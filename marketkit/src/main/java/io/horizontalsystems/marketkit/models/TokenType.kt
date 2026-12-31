package io.horizontalsystems.marketkit.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
sealed class TokenType : Parcelable {

    enum class Derivation {
        Bip44,
        Bip49,
        Bip84,
        Bip86,
    }

    enum class AddressType {
        Type0,
        Type145,
    }

    @Parcelize @Serializable
    object Native : TokenType()

    @Parcelize @Serializable
    data class Derived(val derivation: Derivation) : TokenType()

    @Parcelize @Serializable
    data class AddressTyped(val type: AddressType) : TokenType()

    @Parcelize @Serializable
    data class Eip20(val address: String) : TokenType()

    @Parcelize @Serializable
    data class Spl(val address: String) : TokenType()

    @Parcelize @Serializable
    data class Jetton(val address: String) : TokenType()

    @Parcelize @Serializable
    data class Asset(val code: String, val issuer: String) : TokenType()

    @Parcelize @Serializable
    data class ZanoAsset(val reference: String): TokenType()

    @Parcelize @Serializable
    data class ThorchainAsset(val denom: String): TokenType()

    /**
     * XRP Ledger issued currency (trust-line token). [currency] is the ledger form: a 3-character
     * code or 40 hex characters; [issuer] is the issuing account's classic r-address.
     */
    @Parcelize @Serializable
    data class XrpAsset(val currency: String, val issuer: String) : TokenType()

    /** NEAR NEP-141 fungible token; [contractId] is the token contract's account id, e.g. `usdt.tether-token.near`. */
    @Parcelize @Serializable
    data class Nep141(val contractId: String) : TokenType()

    /**
     * Bitcoin Cash CashToken; [category] is the token category id, 64 hex characters.
     * The type is not named `bitcoin-cash`: the coin list uses that name for SLP tokens, and an SLP token id looks
     * like a category.
     */
    @Parcelize @Serializable
    data class CashToken(val category: String) : TokenType()

    @Parcelize @Serializable
    data class Unsupported(val type: String, val reference: String) : TokenType()

    val id: String
        get() {
            val parts = when (this) {
                Native -> listOf("native")
                is Eip20 -> listOf("eip20", address)
                is Spl -> listOf("spl", address)
                is Jetton -> listOf("the-open-network", address)
                is Asset -> listOf("stellar", "$code-$issuer")
                is AddressTyped -> listOf("address_type", type.name.lowercase())
                is Derived -> listOf("derived", derivation.name.lowercase())
                is ZanoAsset -> listOf("zano", reference)
                is ThorchainAsset -> listOf("thorchain", denom)
                is XrpAsset -> listOf("xrp", "$currency-$issuer")
                is Nep141 -> listOf("near-protocol", contractId)
                is CashToken -> listOf("cashtoken", category)
                is Unsupported -> if (reference.isNotBlank()) {
                    listOf("unsupported", type, reference)
                } else {
                    listOf("unsupported", type)
                }
            }
            return parts.joinToString(":")
        }

    val values: Value
        get() = when (this) {
            is Native -> Value("native", "")
            is Eip20 -> Value("eip20", address)
            is Spl -> Value("spl", address)
            is Jetton -> Value("the-open-network", address)
            is Asset -> Value("stellar", "$code-$issuer")
            is AddressTyped -> Value("address_type", type.name)
            is Derived -> Value("derived", derivation.name)
            is ZanoAsset -> Value("zano", reference)
            is ThorchainAsset -> Value("thorchain", denom)
            is XrpAsset -> Value("xrp", "$currency-$issuer")
            is Nep141 -> Value("near-protocol", contractId)
            is CashToken -> Value("cashtoken", category)
            is Unsupported -> Value(type, reference)
        }

    data class Value(
        val type: String,
        val reference: String
    )

    companion object {

        fun fromType(type: String, reference: String = ""): TokenType {
            when (type) {
                "native" -> return Native

                "eip20" -> {
                    if (reference.isNotBlank()) {
                        return Eip20(reference)
                    }
                }

                "spl" -> {
                    if (reference.isNotBlank()) {
                        return Spl(reference)
                    }
                }

                "the-open-network" -> {
                    if (reference.isNotBlank()) {
                        return Jetton(reference)
                    }
                }

                "stellar" -> {
                    val parts = reference.split("-")
                    if (parts.size == 2) {
                        return Asset(parts[0], parts[1])
                    }
                }

                "address_type" -> {
                    if (reference.isNotBlank()) {
                        try {
                            return AddressTyped(AddressType.valueOf(reference.lowercase().replaceFirstChar(Char::uppercase)))
                        } catch (e: IllegalArgumentException) {
                        }
                    }
                }

                "derived" -> {
                    if (reference.isNotBlank()) {
                        try {
                            return Derived(Derivation.valueOf(reference.lowercase().replaceFirstChar(Char::uppercase)))
                        } catch (e: IllegalArgumentException) {
                        }
                    }
                }

                "zano" -> {
                    if (reference.isNotBlank()) {
                        return ZanoAsset(reference)
                    }
                }

                "thorchain" -> {
                    if (reference.isNotBlank()) {
                        return ThorchainAsset(reference)
                    }
                }

                "xrp" -> {
                    val parts = reference.split("-")
                    if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                        return XrpAsset(parts[0], parts[1])
                    }
                }

                "near-protocol" -> {
                    if (reference.isNotBlank()) {
                        return Nep141(reference)
                    }
                }

                "cashtoken" -> {
                    if (reference.isNotBlank()) {
                        return CashToken(reference)
                    }
                }
            }

            return Unsupported(type, reference)
        }

        fun fromId(id: String): TokenType? {
            val chunks = id.split(":")
            val type = chunks[0]
            val reference = chunks.getOrNull(1) ?: ""

            return fromType(type, reference)
        }
    }

}
