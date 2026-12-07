package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import io.github.meridian.guild.bridge.BridgeText.skillAvgColor
import net.minecraft.network.chat.Component

// Guild > [VIP] 2BridgeD: Future77: avg 55.0 | Farming 60 | Mining 60 | ... | Hunting 50
//   -> Guild » ✦ Future77 ┃ Skill Avg 55.0
//       ┃ Farming 60 • Mining 60 • Combat 60 • Foraging 50
//       ┃ Fishing 50 • Enchanting 60 • Alchemy 50 • Taming 60
//       ┃ Carpentry 50 • Hunting 50
object SkillsFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): avg ([\d.]+) \| (.+)""")
    // "Farming 60", or "Foraging 48 (88%)" with progress toward the next level.
    private val entryRegex = Regex("""([A-Za-z ]+?) (\d+)(?: \((\d+)%\))?""")

    // Max levels used to highlight maxed skills; anything not listed defaults to 50.
    private val skillMax = mapOf(
        "Farming" to 60, "Mining" to 60, "Combat" to 60, "Enchanting" to 60, "Taming" to 60,
        "Fishing" to 50, "Alchemy" to 50, "Carpentry" to 50,
    )

    override fun format(plain: String): Component? {
        val (ign, avgStr, rest) = regex.matchEntire(plain)?.destructured ?: return null
        // Leave the message untouched if any entry doesn't look like "Name 50" or "Name 48 (88%)".
        val skills = rest.split(" | ").map { entry ->
            val m = entryRegex.matchEntire(entry.trim()) ?: return null
            Triple(m.groupValues[1], m.groupValues[2].toInt(), m.groupValues[3])
        }
        val avg = avgStr.toDouble()

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7Skill Avg ${skillAvgColor(avg)}$avgStr", "§7Skill Average ${skillAvgColor(avg)}$avgStr"))

        // Four per row keeps each line inside the default chat width.
        skills.forEachIndexed { i, (name, level, progress) ->
            out.append(if (i % 4 == 0) "\n §8┃ " else " §8• ")
            val max = skillMax[name] ?: 50
            val color = when {
                level >= max -> "§6"
                level >= 50 -> "§d"
                level >= 40 -> "§a"
                level >= 30 -> "§e"
                else -> "§7"
            }
            val status = if (level >= max) " §6§lMAXED" else ""
            val progressText = if (progress.isNotEmpty()) " §8($progress%)" else ""
            val progressLine = if (progress.isNotEmpty()) "\n§7Progress to $color${level + 1}§7: §f$progress%" else ""
            out.append(hover("§7$name $color$level$progressText", "§7$name $color$level§7/§6$max$status$progressLine"))
        }

        return out
    }
}
