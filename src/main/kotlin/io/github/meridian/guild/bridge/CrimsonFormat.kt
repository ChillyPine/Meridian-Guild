package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Crimson Isle reputation + Kuudra completions.
//   Guild > [VIP] 2BridgeD: ChillyPine: Mage 14.6k rep | Barbarian 3.87k rep (main) | Kuudra Basic 84, Hot 50, Burning 26, Fiery 2, Infernal 1
//     -> Guild » ✦ ChillyPine ┃ Crimson Isle
//         ┃ Mage 14.6k rep • ★ Barbarian 3.87k rep
//         ┃ Kuudra Basic 84 • Hot 50 • Burning 26 • Fiery 2 • Infernal 1 ┃ 163 total
// "(main)" can be on either faction, or missing for players who haven't picked one.
object CrimsonFormat : BridgeFormat {
    private val tierColors = mapOf(
        "Basic" to "§a",
        "Hot" to "§e",
        "Burning" to "§6",
        "Fiery" to "§c",
        "Infernal" to "§4",
    )
    private val tiers = tierColors.keys.joinToString("|")
    private val tierEntry = """(?:$tiers) [\d,]+"""

    private val regex = Regex(
        """$botPrefix(\w+): Mage (\S+) rep( \(main\))? \| Barbarian (\S+) rep( \(main\))? \| Kuudra ($tierEntry(?:, $tierEntry)*)""",
    )
    private val tierRegex = Regex("""($tiers) ([\d,]+)""")

    override fun format(plain: String): Component? {
        val (ign, mageRep, mageMain, barbRep, barbMain, kuudraList) = regex.matchEntire(plain)?.destructured ?: return null
        val runs = tierRegex.findAll(kuudraList).map { it.groupValues[1] to it.groupValues[2] }.toList()
        val total = runs.sumOf { it.second.replace(",", "").toIntOrNull() ?: 0 }

        val out = header(ign, plain)
            .append(" §8┃ §cCrimson Isle")
            .append("\n §8┃ ")
            .append(faction("Mage", "§5", mageRep, mageMain.isNotEmpty()))
            .append(" §8• ")
            .append(faction("Barbarian", "§c", barbRep, barbMain.isNotEmpty()))
            .append("\n §8┃ §7Kuudra ")

        runs.forEachIndexed { i, (tier, count) ->
            if (i > 0) out.append(" §8• ")
            val color = tierColors[tier] ?: "§f"
            val countColor = if (count == "0") "§8" else "§f"
            out.append(hover("$color$tier $countColor$count", "$color$tier Tier§7 completions: $countColor$count"))
        }

        return out
            .append(" §8┃ ")
            .append(hover("§f$total §7total", "§7Total Kuudra completions: §f$total"))
    }

    private fun faction(name: String, color: String, rep: String, main: Boolean): Component {
        val text = if (main) "§e★ $color§l$name §f$rep §7rep" else "$color$name §f$rep §7rep"
        val tooltip = "$color$name §7reputation: §f$rep" + if (main) "\n§e★ Main faction" else ""
        return hover(text, tooltip)
    }
}
