package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Jacob's medals + best bracket per crop.
//   Guild > [VIP] 2BridgeD: ChillyPine: Medals Gold 13, Silver 4, Bronze 3 | Best: Wheat D, Carrot D, ..., Moonflower B, Rose B
//     -> Guild » ✦ ChillyPine ┃ Medals Gold 13 • Silver 4 • Bronze 3
//         ┃ Best Wheat D • Carrot D • Potato D • Melon D • Pumpkin D • Cane D
//         ┃ Cocoa D • Cactus D • Mushroom D • Wart D • Moonflower B • Rose B
// Bracket letters: D Diamond, P Platinum, G Gold, S Silver, B Bronze. Anything else is shown grayed out.
object JacobBestFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): Medals (.+) \| Best: (.+)""")
    private val medalRegex = Regex("""([A-Za-z]+) ([\d,]+)""")
    private val bestRegex = Regex("""([A-Za-z ]+?) (\S+)""")

    private val brackets = mapOf(
        "D" to "Diamond",
        "P" to "Platinum",
        "G" to "Gold",
        "S" to "Silver",
        "B" to "Bronze",
    )

    override fun format(plain: String): Component? {
        val (ign, medalList, bestList) = regex.matchEntire(plain)?.destructured ?: return null
        // Leave the message untouched if any entry doesn't look like we expect.
        val medals = medalList.split(", ").map { medalRegex.matchEntire(it.trim())?.destructured ?: return null }
        val best = bestList.split(", ").map { bestRegex.matchEntire(it.trim())?.destructured ?: return null }

        val out = header(ign, plain).append(" §8┃ §7Medals ")
        medals.forEachIndexed { i, (name, count) ->
            if (i > 0) out.append(" §8• ")
            val color = medalColor(name)
            val countColor = if (count == "0") "§8" else "§f"
            out.append(hover("$color$name $countColor$count", "$color$name §7medals: $countColor$count"))
        }

        // Six per row keeps each line inside the default chat width.
        best.forEachIndexed { i, (crop, letter) ->
            out.append(if (i % 6 == 0) "\n §8┃ ${if (i == 0) "§7Best " else ""}" else " §8• ")
            val medal = brackets[letter.uppercase()]
            if (medal == null) {
                out.append(hover("§7$crop §8$letter", "§7$crop §7best: §8$letter"))
            } else {
                val color = medalColor(medal)
                out.append(hover("§7$crop $color$letter", "§7$crop §7best bracket: $color$medal"))
            }
        }

        return out
    }

    private fun medalColor(name: String): String =
        JacobFormat.medalColors.entries.firstOrNull { it.key.equals(name, true) }?.value ?: "§f"
}
