// SPDX-License-Identifier: AGPL-3.0-only
// Copyright (C) 2026 the WayOut project
package app.wayout

/**
 * One crypto donation destination: the coin, the network it
 * must be sent on, and the address itself. Coin and network
 * are shown exactly as written here, never translated: they
 * are the names a wallet shows, and a translated network name
 * is how money gets sent to the wrong chain.
 */
data class DonationEntry(
    val coin: String,
    val network: String,
    val address: String,
)

/**
 * Crypto donation destinations for the About card (user order
 * 2026-12-21). The card and its dialogue ship now; each
 * address lands here exactly as Arman supplies it.
 *
 * Never invent a coin, a network or an address here, and
 * never copy one from anywhere else: a wrong address quietly
 * sends a supporter's money to a stranger, and a wrong coin
 * label on a real address does the same. An entry whose coin
 * is not confirmed yet keeps the coin field blank, and
 * [validEntries] holds it back from the dialogue until Arman
 * names the coin. The dialogue lists every whole entry with
 * its address and copy button only, no QR codes (user
 * order 2026-12-21), no other code change needed.
 */
object Donations {

    val ENTRIES: List<DonationEntry> = listOf(
        // Supplied 2026-12-26 (user order: replace the three
        // wallets). Checksums verified before landing: TRON
        // Base58Check, ETH EIP-55 casing, and TON
        // friendly-address CRC16. Keep every character exact.
        DonationEntry(
            coin = "TRX",
            network = "Tron",
            address = "TCHSSg5uB7yxJr5fZW5QDNtoZPXRTpCjjM",
        ),
        DonationEntry(
            coin = "ETH",
            network = "Ethereum",
            address = "0x86837B715a824c986Fbf7b4935CA401088D5ECf9",
        ),
        // Native coin of the TON network, renamed GRAM: both
        // names stand so donors recognise it either way
        // (user order 2026-12-21).
        DonationEntry(
            coin = "TON (GRAM)",
            network = "TON",
            address =
                "UQBYoH2jHbLQMeDHdlvaCOSK-RLcO7ISQ-1clNUgumebZuah",
        ),
    )

    /**
     * The entries the dialogue may show: trimmed, and only
     * whole ones. A half-filled line (coin without address,
     * address without network, or a coin Arman has not
     * confirmed yet) never renders, because a donation row
     * missing its coin or network is a way to lose money,
     * not a way to give it.
     */
    fun validEntries(
        raw: List<DonationEntry> = ENTRIES,
    ): List<DonationEntry> = raw.map {
        DonationEntry(
            coin = it.coin.trim(),
            network = it.network.trim(),
            address = it.address.trim(),
        )
    }.filter {
        it.coin.isNotEmpty() && it.network.isNotEmpty() &&
            it.address.isNotEmpty() &&
            it.address.none { ch -> ch.isWhitespace() }
    }
}
