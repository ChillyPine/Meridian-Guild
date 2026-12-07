package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Networth.
//   Guild > [VIP] 2BridgeD: ChillyPine: Networth 34.1B | Unsoulbound 27.2B | Top: Wardrobe 8.7B, Ender Chest 5.59B, Accessories 4.95B
//     -> Guild » ✦ ChillyPine ┃ Networth 34.1B • Unsoulbound 27.2B
//         ┃ Top #1 Wardrobe 8.7B • #2 Ender Chest 5.59B • #3 Accessories 4.95B
// The "Top" part is optional, in case the bot leaves it out.
object NetworthFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): Networth (\S+) \| Unsoulbound (\S+)(?: \| Top: (.+))?""")
    private val entryRegex = Regex("""([A-Za-z' ]+?) (\S+)""")

    // Top three get gold/silver/bronze, like a podium.
    private val placeColors = listOf("§6", "§f", "§c")

    override fun format(plain: String): Component? {
        val (ign, networth, unsoulbound, topList) = regex.matchEntire(plain)?.destructured ?: return null
        val networthCoins = parseAmount(networth) ?: return null
        val unsoulboundCoins = parseAmount(unsoulbound) ?: return null
        // Leave the message untouched if any entry doesn't look like "Name 1.2B".
        val top = if (topList.isEmpty()) emptyList()
        else topList.split(", ").map { entryRegex.matchEntire(it.trim())?.destructured ?: return null }

        val soulbound = networthCoins - unsoulboundCoins
        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7Networth ${coinColor(networthCoins)}$networth", "§7Networth: ${coinColor(networthCoins)}${"%,.0f".format(networthCoins)} §7coins"))
            .append(" §8• ")
            .append(
                hover(
                    "§7Unsoulbound ${coinColor(unsoulboundCoins)}$unsoulbound",
                    "§7Unsoulbound: ${coinColor(unsoulboundCoins)}${"%,.0f".format(unsoulboundCoins)} §7coins" +
                        "\n§7Soulbound: §f${"%,.0f".format(soulbound.coerceAtLeast(0.0))} §7coins",
                ),
            )

        if (top.isEmpty()) return out

        out.append("\n §8┃ §7Top ")
        top.forEachIndexed { i, (name, value) ->
            if (i > 0) out.append(" §8• ")
            val place = placeColors.getOrElse(i) { "§7" }
            val coins = parseAmount(value)
            val color = coins?.let { coinColor(it) } ?: "§f"
            val share = coins?.let { "\n§8${"%.1f".format(it * 100 / networthCoins.coerceAtLeast(1.0))}% of networth" } ?: ""
            out.append(hover("$place#${i + 1} §7$name $color$value", "§7$name: $color$value$share"))
        }
        return out
    }

    private fun coinColor(coins: Double): String = when {
        coins >= 1e10 -> "§6§l"
        coins >= 1e9 -> "§6"
        coins >= 1e8 -> "§d"
        coins >= 1e7 -> "§a"
        coins >= 1e6 -> "§e"
        else -> "§7"
    }

    // "34.1B" -> 3.41e10. Null if it doesn't parse.
    private fun parseAmount(text: String): Double? {
        val mult = when (text.lastOrNull()?.uppercaseChar()) {
            'K' -> 1e3
            'M' -> 1e6
            'B' -> 1e9
            'T' -> 1e12
            else -> return text.replace(",", "").toDoubleOrNull()
        }
        return text.dropLast(1).replace(",", "").toDoubleOrNull()?.times(mult)
    }
}
