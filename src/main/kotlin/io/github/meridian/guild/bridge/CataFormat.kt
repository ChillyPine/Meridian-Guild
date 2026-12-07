package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.cataColor
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Catacombs overview.
//   Guild > [VIP] 2BridgeD: ChillyPine: Cata 50 | Healer 47 Mage 45 Berserk 48 Archer 48 Tank 48 | 57.2k secrets
//     -> Guild » ✦ ChillyPine ┃ Cata 50 ┃ 57.2k secrets
//         ┃ Healer 47 • Mage 45 • Berserk 48 • Archer 48 • Tank 48
object CataFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): Cata (\d+) \| ((?:[A-Za-z]+ \d+ ?)+) \| (\S+) secrets""")
    private val classRegex = Regex("""([A-Za-z]+) (\d+)""")

    override fun format(plain: String): Component? {
        val (ign, cataStr, classList, secretsStr) = regex.matchEntire(plain)?.destructured ?: return null
        val cata = cataStr.toInt()
        val classes = classRegex.findAll(classList).map { it.groupValues[1] to it.groupValues[2].toInt() }.toList()
        if (classes.isEmpty()) return null
        val classAvg = classes.sumOf { it.second } / classes.size.toDouble()
        val classAvgStr = "%.1f".format(classAvg)

        val secrets = parseAmount(secretsStr) ?: 0.0
        val secretsColor = when {
            secrets >= 100_000 -> "§6§l"
            secrets >= 50_000 -> "§d"
            secrets >= 20_000 -> "§a"
            secrets >= 5_000 -> "§e"
            else -> "§7"
        }

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7Cata ${cataColor(cata)}$cataStr", "§7Catacombs ${cataColor(cata)}$cataStr\n§7Class Avg ${cataColor(classAvg.toInt())}$classAvgStr"))
            .append(" §8┃ ")
            .append(hover("$secretsColor$secretsStr §7secrets", "§7Secrets found: $secretsColor$secretsStr"))
            .append("\n §8┃ ")

        classes.forEachIndexed { i, (name, level) ->
            if (i > 0) out.append(" §8• ")
            val status = if (level >= 50) " §6§lMAXED" else ""
            out.append(hover("§7$name ${cataColor(level)}$level", "§7$name ${cataColor(level)}$level§7/§650$status"))
        }

        return out
    }

    // "57.2k" -> 57200.0. Null if it doesn't parse.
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
