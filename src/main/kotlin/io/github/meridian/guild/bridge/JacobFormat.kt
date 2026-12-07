package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Jacob's Farming Contests.
//   Guild > [VIP] 2BridgeD: ChillyPine: 584 contests | Perks: Double Drops 15/15, Farming Cap +10/10 | Medals Gold 13, Silver 4, Bronze 3
//     -> Guild » ✦ ChillyPine ┃ Jacob's Contests ┃ 584 contests
//         ┃ Double Drops 15/15 • Farming Cap +10/10
//         ┃ Medals Gold 13 • Silver 4 • Bronze 3
// Perk and medal names aren't fixed, so new ones (Platinum, Diamond, ...) still show up.
object JacobFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): ([\d,]+) contests? \| Perks: (.+) \| Medals (.+)""")
    private val perkRegex = Regex("""([A-Za-z ]+?) (\+?)(\d+)/(\d+)""")
    private val medalRegex = Regex("""([A-Za-z]+) ([\d,]+)""")

    // Shared with JacobBestFormat.
    internal val medalColors = mapOf(
        "Diamond" to "§b",
        "Platinum" to "§3",
        "Gold" to "§6",
        "Silver" to "§f",
        "Bronze" to "§c",
    )

    override fun format(plain: String): Component? {
        val (ign, contests, perkList, medalList) = regex.matchEntire(plain)?.destructured ?: return null
        // Leave the message untouched if any entry doesn't look like we expect.
        val perks = perkList.split(", ").map { perkRegex.matchEntire(it.trim())?.destructured ?: return null }
        val medals = medalList.split(", ").map { medalRegex.matchEntire(it.trim())?.destructured ?: return null }

        val out = header(ign, plain)
            .append(" §8┃ §eJacob's Contests")
            .append(" §8┃ ")
            .append(hover("§f$contests §7contests", "§7Farming contests entered: §f$contests"))
            .append("\n §8┃ ")

        perks.forEachIndexed { i, (name, plus, levelStr, maxStr) ->
            if (i > 0) out.append(" §8• ")
            val maxed = levelStr.toInt() >= maxStr.toInt()
            val color = if (maxed) "§6" else "§e"
            val status = if (maxed) " §6§lMAXED" else ""
            out.append(hover("§7$name $color$plus$levelStr§7/§6$maxStr", "§7$name perk $color$plus$levelStr§7/§6$maxStr$status"))
        }

        out.append("\n §8┃ §7Medals ")
        medals.forEachIndexed { i, (name, count) ->
            if (i > 0) out.append(" §8• ")
            val color = medalColors.entries.firstOrNull { it.key.equals(name, true) }?.value ?: "§f"
            val countColor = if (count == "0") "§8" else "§f"
            out.append(hover("$color$name $countColor$count", "$color$name §7medals: $countColor$count"))
        }

        return out
    }
}
