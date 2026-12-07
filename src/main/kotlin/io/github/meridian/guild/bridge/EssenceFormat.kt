package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Essence counts.
//   Guild > [VIP] 2BridgeD: ChillyPine: Wither 12.6k | Dragon 229 | Undead 109k | Diamond 244 | Gold 208 | Ice 125 | Spider 182 | Crimson 0
//     -> Guild » ✦ ChillyPine ┃ Essence
//         ┃ Wither 12.6k • Dragon 229 • Undead 109k • Diamond 244
//         ┃ Gold 208 • Ice 125 • Spider 182 • Crimson 0
// Every entry has to be a known essence type, so other "Name number | ..." replies aren't caught here.
object EssenceFormat : BridgeFormat {
    private val essenceColors = mapOf(
        "Wither" to "§8",
        "Dragon" to "§5",
        "Undead" to "§2",
        "Diamond" to "§b",
        "Gold" to "§6",
        "Ice" to "§3",
        "Spider" to "§c",
        "Crimson" to "§4",
    )
    private val types = essenceColors.keys.joinToString("|")
    private val entry = """(?:$types) \S+"""
    private val regex = Regex("""$botPrefix(\w+): ($entry(?: \| $entry)*)""")
    private val entryRegex = Regex("""($types) (\S+)""")

    override fun format(plain: String): Component? {
        val (ign, list) = regex.matchEntire(plain)?.destructured ?: return null
        val essences = list.split(" | ").map { entryRegex.matchEntire(it)?.destructured ?: return null }

        val out = header(ign, plain).append(" §8┃ §7Essence")

        // Four per row keeps each line inside the default chat width.
        essences.forEachIndexed { i, (type, amount) ->
            out.append(if (i % 4 == 0) "\n §8┃ " else " §8• ")
            val color = essenceColors[type] ?: "§f"
            val amountColor = if (amount == "0") "§8" else "§f"
            out.append(hover("$color$type $amountColor$amount", "$color$type Essence§7: $amountColor$amount"))
        }

        return out
    }
}
