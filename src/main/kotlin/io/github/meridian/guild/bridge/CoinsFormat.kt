package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Purse + bank balances.
//   Guild > [VIP] 2BridgeD: ChillyPine: Purse 95.9M | Bank 1B | Personal 208.3
//     -> Guild » ✦ ChillyPine ┃ Purse 95.9M • Bank 1B • Personal 208.3 ┃ Total 1.1B
// Personal bank is optional, in case the bot leaves it out for profiles without one.
object CoinsFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): Purse (\S+) \| Bank (\S+)(?: \| Personal (\S+))?""")

    override fun format(plain: String): Component? {
        val (ign, purse, bank, personal) = regex.matchEntire(plain)?.destructured ?: return null
        val parts = listOfNotNull(
            Triple("Purse", "Purse", purse),
            Triple("Bank", "Co-op Bank", bank),
            personal.takeIf { it.isNotEmpty() }?.let { Triple("Personal", "Personal Bank", it) },
        )
        // Bail out on anything that isn't a coin amount, so odd replies stay untouched.
        val amounts = parts.map { parseAmount(it.third) ?: return null }
        val total = amounts.sum()

        val out = header(ign, plain).append(" §8┃ ")
        parts.forEachIndexed { i, (label, fullName, raw) ->
            if (i > 0) out.append(" §8• ")
            val color = coinColor(amounts[i])
            out.append(hover("§7$label $color$raw", "§7$fullName: $color${"%,.0f".format(amounts[i])} §7coins"))
        }

        val totalColor = coinColor(total)
        return out
            .append(" §8┃ ")
            .append(hover("§7Total $totalColor${shortAmount(total)}", "§7Total coins: $totalColor${"%,.0f".format(total)}"))
    }

    private fun coinColor(coins: Double): String = when {
        coins >= 1e9 -> "§6§l"
        coins >= 1e8 -> "§6"
        coins >= 1e7 -> "§e"
        coins >= 1e6 -> "§f"
        else -> "§7"
    }

    // 1_304_200_000.0 -> "1.3B"
    private fun shortAmount(coins: Double): String {
        val (value, suffix) = when {
            coins >= 1e12 -> coins / 1e12 to "T"
            coins >= 1e9 -> coins / 1e9 to "B"
            coins >= 1e6 -> coins / 1e6 to "M"
            coins >= 1e3 -> coins / 1e3 to "k"
            else -> return "%.0f".format(coins)
        }
        return "%.1f".format(value).removeSuffix(".0") + suffix
    }

    // "95.9M" -> 9.59e7, "1B" -> 1e9, "208.3" -> 208.3. Null if it doesn't parse.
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
