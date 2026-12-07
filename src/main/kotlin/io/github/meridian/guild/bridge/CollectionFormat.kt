package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Single collection. Two shapes:
//   Guild > [VIP] 2BridgeD: ChillyPine: Cobblestone collection X 17.4M MAX
//     -> Guild » ✦ ChillyPine ┃ Cobblestone X MAXED ┃ 17.4M collected
//   Guild > [VIP] 2BridgeD: ChillyPine: Chili Pepper collection I 17 (68% to II at 25)
//     -> Guild » ✦ ChillyPine ┃ Chili Pepper I ■■■■■■□□□□ 17/25
// Tiers are Roman numerals; "0" is accepted too, for collections that haven't reached tier I.
object CollectionFormat : BridgeFormat {
    private const val TIER = """[IVXLC]+|0"""
    private val maxedRegex = Regex("""$botPrefix(\w+): ([A-Za-z' ]+?) collection ($TIER) (\S+) MAX""")
    private val progressRegex = Regex(
        """$botPrefix(\w+): ([A-Za-z' ]+?) collection ($TIER) (\S+) \((\d+)% to ($TIER) at (\S+)\)""",
    )

    override fun format(plain: String): Component? = formatMaxed(plain) ?: formatProgress(plain)

    private fun formatMaxed(plain: String): Component? {
        val (ign, item, tier, amount) = maxedRegex.matchEntire(plain)?.destructured ?: return null

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§e$item §6$tier §6§lMAXED", "§e$item §7Collection §6$tier §8(${romanToInt(tier)}) §6§lMAXED"))
            .append(" §8┃ ")
            .append(hover("§f$amount §7collected", "§7Total §e$item §7collected: §f$amount"))
    }

    private fun formatProgress(plain: String): Component? {
        val (ign, item, tier, amount, percentStr, nextTier, target) =
            progressRegex.matchEntire(plain)?.destructured ?: return null
        val percent = percentStr.toInt().coerceIn(0, 100)

        val segments = 10
        val filled = (percent * segments / 100).coerceIn(0, segments)
        val bar = "§e${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§e$item §f$tier", "§e$item §7Collection §f$tier §8(${romanToInt(tier)})"))
            .append(" ")
            .append(hover(bar, "§7Progress to §f$nextTier §8(${romanToInt(nextTier)})§7: §f$amount§7/§f$target §8($percent%)"))
            .append(" §f$amount§7/§f$target")
    }

    // "XIV" -> 14, "0" -> 0.
    private fun romanToInt(roman: String): Int {
        val values = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100)
        var total = 0
        roman.forEachIndexed { i, c ->
            val v = values[c] ?: return 0
            val next = roman.getOrNull(i + 1)?.let { values[it] } ?: 0
            total += if (v < next) -v else v
        }
        return total
    }
}
