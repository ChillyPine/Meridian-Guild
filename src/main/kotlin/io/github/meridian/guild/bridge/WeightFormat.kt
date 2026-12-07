package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Senither + Lily weight.
//   Guild > [VIP] 2BridgeD: ChillyPine: Senither 31,823 (24,619 + 7,204 overflow) | Lily 36,991
//     -> Guild » ✦ ChillyPine ┃ Weight ┃ Senither 31,823 • Lily 36,991
// The base/overflow split is optional and only shown in the Senither hover.
object WeightFormat : BridgeFormat {
    private val regex = Regex(
        """$botPrefix(\w+): Senither ([\d,.]+)(?: \(([\d,.]+) \+ ([\d,.]+) overflow\))? \| Lily ([\d,.]+)""",
    )

    override fun format(plain: String): Component? {
        val (ign, senither, base, overflow, lily) = regex.matchEntire(plain)?.destructured ?: return null

        val senitherTooltip = StringBuilder("§7Senither Weight: ${weightColor(senither)}$senither")
        if (base.isNotEmpty()) {
            senitherTooltip.append("\n§7Base: §f$base\n§7Overflow: §d$overflow")
        }

        return header(ign, plain)
            .append(" §8┃ §7Weight §8┃ ")
            .append(hover("§7Senither ${weightColor(senither)}$senither", senitherTooltip.toString()))
            .append(" §8• ")
            .append(hover("§7Lily ${weightColor(lily)}$lily", "§7Lily Weight: ${weightColor(lily)}$lily"))
    }

    private fun weightColor(text: String): String {
        val weight = text.replace(",", "").toDoubleOrNull() ?: 0.0
        return when {
            weight >= 30_000 -> "§6§l"
            weight >= 20_000 -> "§6"
            weight >= 10_000 -> "§d"
            weight >= 5_000 -> "§a"
            weight >= 1_000 -> "§e"
            else -> "§7"
        }
    }
}
