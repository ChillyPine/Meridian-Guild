package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Active pet. Two shapes:
//   Guild > [VIP] 2BridgeD: ChillyPine: [Lvl 200] Legendary Golden Dragon MAX | Hephaestus Remedies
//     -> Guild » ✦ ChillyPine ┃ [Lvl 200] Golden Dragon MAXED ┃ Hephaestus Remedies
//   Guild > [VIP] 2BridgeD: Khai_NoPro: [Lvl 93] Epic Lion 633k/861k (73% to 94) | Dwarf Turtle Shelmet
//     -> Guild » ✦ Khai_NoPro ┃ [Lvl 93] Lion ■■■■■■■□□□ 633k/861k XP ┃ Dwarf Turtle Shelmet
// The pet name is colored by rarity like in game. The held item is optional, for pets without one.
object PetFormat : BridgeFormat {
    private val rarityColors = mapOf(
        "Common" to "§f",
        "Uncommon" to "§a",
        "Rare" to "§9",
        "Epic" to "§5",
        "Legendary" to "§6",
        "Mythic" to "§d",
        "Divine" to "§b",
        "Special" to "§c",
    )
    private val rarities = rarityColors.keys.joinToString("|")

    private val regex = Regex(
        """$botPrefix(\w+): \[Lvl (\d+)] ($rarities) (.+?) (?:MAX|(\S+)/(\S+) \((\d+)% to (\d+)\))(?: \| (.+))?""",
        RegexOption.IGNORE_CASE,
    )

    override fun format(plain: String): Component? {
        val match = regex.matchEntire(plain) ?: return null
        val g = match.groupValues
        val ign = g[1]
        val level = g[2]
        val rarity = g[3].lowercase().replaceFirstChar { it.uppercase() }
        val pet = g[4]
        val xp = g[5]
        val needed = g[6]
        val percentStr = g[7]
        val next = g[8]
        val item = g[9]
        val color = rarityColors[rarity] ?: "§f"

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7[Lvl $level] $color$pet", "$color$rarity $pet\n§7Level §f$level"))

        if (xp.isEmpty()) {
            out.append(hover(" §6§lMAXED", "§7Max level pet"))
        } else {
            val percent = percentStr.toInt().coerceIn(0, 100)
            val segments = 10
            val filled = (percent * segments / 100).coerceIn(0, segments)
            val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"
            out.append(" ")
                .append(hover(bar, "§7Progress to §f$next§7: §f$xp§7/§f$needed XP §8($percent%)"))
                .append(" §f$xp§7/§f$needed §7XP")
        }

        if (item.isNotEmpty()) {
            out.append(" §8┃ ")
                .append(hover("§e$item", "§7Held item: §e$item"))
        }
        return out
    }
}
