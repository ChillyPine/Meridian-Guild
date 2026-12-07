package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Garden pest kills.
//   Guild > [VIP] 2BridgeD: ChillyPine: 2,781 pests killed | Most: Beetle 647, Slug 360, Mosquito 350
//     -> Guild » ✦ ChillyPine ┃ 2,781 pests killed ┃ Most #1 Beetle 647 • #2 Slug 360 • #3 Mosquito 350
// The "Most" part is optional, in case the bot leaves it out for players with no kills.
object PestsFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): ([\d,]+) pests? killed(?: \| Most: (.+))?""")
    private val pestRegex = Regex("""([A-Za-z ]+?) ([\d,]+)""")

    // Top three get gold/silver/bronze, like a podium.
    private val placeColors = listOf("§6", "§f", "§c")

    override fun format(plain: String): Component? {
        val (ign, total, mostList) = regex.matchEntire(plain)?.destructured ?: return null
        // Leave the message untouched if any entry doesn't look like "Name 123".
        val pests = if (mostList.isEmpty()) emptyList()
        else mostList.split(", ").map { pestRegex.matchEntire(it.trim())?.destructured ?: return null }

        val totalCount = total.replace(",", "").toIntOrNull() ?: 0
        val totalColor = when {
            totalCount >= 10_000 -> "§6§l"
            totalCount >= 2_500 -> "§d"
            totalCount >= 1_000 -> "§a"
            totalCount >= 100 -> "§e"
            else -> "§7"
        }

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("$totalColor$total §7pests killed", "§7Garden pests killed: $totalColor$total"))

        if (pests.isEmpty()) return out

        out.append(" §8┃ §7Most ")
        pests.forEachIndexed { i, (name, kills) ->
            if (i > 0) out.append(" §8• ")
            val color = placeColors.getOrElse(i) { "§7" }
            val share = (kills.replace(",", "").toIntOrNull() ?: 0) * 100.0 / totalCount.coerceAtLeast(1)
            out.append(
                hover(
                    "$color#${i + 1} §2$name §f$kills",
                    "§2$name §7kills: §f$kills\n§8${"%.1f".format(share)}% of all pests",
                ),
            )
        }
        return out
    }
}
