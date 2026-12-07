package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Profile list.
//   Guild > [VIP] 2BridgeD: thirtyvirus: Kiwi, Blueberry (coop x2), Strawberry (active, Ironman), Cucumber, Peach (Stranded, coop x2)
//     -> Guild » ✦ thirtyvirus ┃ 5 profiles
//         ┃ Kiwi • Blueberry 2 players • ★ Strawberry ♲ • Cucumber • Peach ☀ 2 players
// Only Skyblock's fruit names are accepted, so ordinary replies are never mistaken for a profile list.
object ProfilesFormat : BridgeFormat {
    private val fruits = listOf(
        "Apple", "Banana", "Blueberry", "Coconut", "Cucumber", "Grapes", "Kiwi", "Lemon", "Lime",
        "Mango", "Orange", "Papaya", "Peach", "Pear", "Pineapple", "Pomegranate", "Raspberry",
        "Strawberry", "Tomato", "Watermelon", "Zucchini",
    )
    private val fruitNames = fruits.joinToString("|")
    private val entry = """(?:$fruitNames)(?: \([^)]*\))?"""
    private val regex = Regex("""$botPrefix(\w+): ($entry(?:, $entry)*)""")
    private val entryRegex = Regex("""($fruitNames)(?: \(([^)]*)\))?""")
    private val coopRegex = Regex("""coop x(\d+)""", RegexOption.IGNORE_CASE)

    override fun format(plain: String): Component? {
        val (ign, list) = regex.matchEntire(plain)?.destructured ?: return null
        val profiles = entryRegex.findAll(list).toList()
        if (profiles.isEmpty()) return null

        val count = profiles.size
        val out = header(ign, plain)
            .append(" §8┃ ")
            .append("§7$count profile${if (count == 1) "" else "s"}")
            .append("\n §8┃ ")

        profiles.forEachIndexed { i, match ->
            if (i > 0) out.append(" §8• ")
            val name = match.groupValues[1]
            val tags = match.groupValues[2].split(",").map { it.trim() }.filter { it.isNotEmpty() }

            val active = tags.any { it.equals("active", true) }
            val ironman = tags.any { it.equals("ironman", true) }
            val stranded = tags.any { it.equals("stranded", true) }
            val bingo = tags.any { it.equals("bingo", true) }
            val coop = tags.firstNotNullOfOrNull { coopRegex.matchEntire(it)?.groupValues?.get(1) }

            val text = StringBuilder()
            if (active) text.append("§a★ ")
            text.append(if (active) "§a§l$name" else "§f$name")
            if (ironman) text.append(" §7♲")
            if (stranded) text.append(" §b☀")
            if (bingo) text.append(" §6Ⓑ")
            if (coop != null) text.append(" §d$coop §7players")

            val tooltip = StringBuilder("§f$name")
            if (active) tooltip.append("\n§a★ Selected profile")
            if (ironman) tooltip.append("\n§7♲ Ironman")
            if (stranded) tooltip.append("\n§b☀ Stranded")
            if (bingo) tooltip.append("\n§6Ⓑ Bingo")
            tooltip.append(if (coop != null) "\n§dCo-op §7with §d$coop §7members" else "\n§7Solo profile")
            // Show any tag we don't recognise as-is rather than dropping it.
            tags.filterNot {
                it.equals("active", true) || it.equals("ironman", true) || it.equals("stranded", true) ||
                    it.equals("bingo", true) || coopRegex.matches(it)
            }.forEach { tooltip.append("\n§7$it") }

            out.append(hover(text.toString(), tooltip.toString()))
        }

        return out
    }
}
