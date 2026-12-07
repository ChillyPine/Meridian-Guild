package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Heart of the Mountain + powders. Two shapes for the HOTM part:
//   Guild > [VIP] 2BridgeD: ChillyPine: HOTM 10 MAX | Mithril 1.33M (669k unspent) | Gemstone 9.62M (4.89M unspent) | Glacite 1.53M (817k unspent)
//     -> Guild » ✦ ChillyPine ┃ HOTM 10 MAXED
//         ┃ Mithril 1.33M (669k) • Gemstone 9.62M (4.89M) • Glacite 1.53M (817k)
//   Guild > [VIP] 2BridgeD: Hammyfam00000: HOTM 7 91.6k/210k (43% to 8) | Mithril 7.9M (3.95M unspent) | ...
//     -> Guild » ✦ Hammyfam00000 ┃ HOTM 7 ■■■■□□□□□□ 91.6k/210k XP
//         ┃ Mithril 7.9M (3.95M) • Gemstone 766k (383k) • Glacite 430k (430k)
// Powder numbers are total (unspent in brackets); hovering shows the spent amount too.
object HotmFormat : BridgeFormat {
    private const val HOTM_MAX = 10

    private val regex = Regex("""$botPrefix(\w+): HOTM (\d+) (?:MAX|(\S+)/(\S+) \((\d+)% to (\d+)\)) \| (.+)""")
    private val powderRegex = Regex("""([A-Za-z]+) (\S+) \((\S+) unspent\)""")

    private val powderColors = mapOf("Mithril" to "§2", "Gemstone" to "§d", "Glacite" to "§b")

    override fun format(plain: String): Component? {
        val match = regex.matchEntire(plain) ?: return null
        val (ign, levelStr, xp, needed, percentStr, nextStr, powderList) = match.destructured
        // Leave the message untouched if any powder entry doesn't look like "Name 1.2M (300k unspent)".
        val powders = powderList.split(" | ").map { powderRegex.matchEntire(it.trim())?.destructured ?: return null }
        val level = levelStr.toInt()
        val maxed = xp.isEmpty()

        val out = header(ign, plain).append(" §8┃ ")

        if (maxed) {
            out.append(hover("§7HOTM §6$level §6§lMAXED", "§7Heart of the Mountain §6$level§7/§6$HOTM_MAX §6§lMAXED"))
        } else {
            val percent = percentStr.toInt().coerceIn(0, 100)
            val color = when {
                level >= 8 -> "§d"
                level >= 6 -> "§a"
                level >= 4 -> "§e"
                else -> "§7"
            }
            val segments = 10
            val filled = (percent * segments / 100).coerceIn(0, segments)
            val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"
            out.append(hover("§7HOTM $color$level", "§7Heart of the Mountain $color$level§7/§6$HOTM_MAX"))
                .append(" ")
                .append(hover(bar, "§7Progress to $color$nextStr§7: §f$xp§7/§f$needed XP §8($percent%)"))
                .append(" §f$xp§7/§f$needed §7XP")
        }

        out.append("\n §8┃ ")
        powders.forEachIndexed { i, (name, total, unspent) ->
            if (i > 0) out.append(" §8• ")
            val color = powderColors[name] ?: "§f"
            val totalCoins = parseAmount(total)
            val unspentCoins = parseAmount(unspent)
            val spentLine = if (totalCoins != null && unspentCoins != null) {
                "\n§7Spent: §f${shortAmount(totalCoins - unspentCoins)}"
            } else ""
            out.append(
                hover(
                    "$color$name §f$total §8(§7$unspent§8)",
                    "$color$name Powder\n§7Total: §f$total$spentLine\n§7Unspent: §f$unspent",
                ),
            )
        }

        return out
    }

    // 1_234_000.0 -> "1.23M"
    private fun shortAmount(value: Double): String {
        val (scaled, suffix) = when {
            value >= 1e9 -> value / 1e9 to "B"
            value >= 1e6 -> value / 1e6 to "M"
            value >= 1e3 -> value / 1e3 to "k"
            else -> return "%.0f".format(value)
        }
        return "%.2f".format(scaled).trimEnd('0').trimEnd('.') + suffix
    }

    // "1.33M" -> 1.33e6, "669k" -> 669000.0. Null if it doesn't parse.
    private fun parseAmount(text: String): Double? {
        val mult = when (text.lastOrNull()?.uppercaseChar()) {
            'K' -> 1e3
            'M' -> 1e6
            'B' -> 1e9
            else -> return text.replace(",", "").toDoubleOrNull()
        }
        return text.dropLast(1).replace(",", "").toDoubleOrNull()?.times(mult)
    }
}
