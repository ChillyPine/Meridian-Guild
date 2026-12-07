package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.cataColor
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Dungeon class reply. Two shapes:
//   Guild > [VIP] 2BridgeD: ChillyPine: Archer 48 77.4M/93M (83% to 49)
//     -> Guild » ✦ ChillyPine ┃ Archer 48 ■■■■■■■■□□ 77.4M/93M XP
//   Guild > [VIP] 2BridgeD: DwnInFraggleRock: Archer 50 MAX +1.67B overflow
//     -> Guild » ✦ DwnInFraggleRock ┃ Archer 50 MAXED ┃ +1.67B overflow ┃ go touch grass
object ClassFormat : BridgeFormat {
    private const val CLASSES = "Archer|Berserk|Mage|Healer|Tank"
    private val maxedRegex = Regex("""$botPrefix(\w+): ($CLASSES) (\d+) MAX \+(\S+) overflow""")
    private val progressRegex = Regex("""$botPrefix(\w+): ($CLASSES) (\d+) (\S+)/(\S+) \((\d+)% to (\d+)\)""")

    override fun format(plain: String): Component? = formatMaxed(plain) ?: formatProgress(plain)

    private fun formatMaxed(plain: String): Component? {
        val (ign, cls, level, overflow) = maxedRegex.matchEntire(plain)?.destructured ?: return null
        val unhinged = (parseAmount(overflow) ?: 0.0) >= 1_000_000_000

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7$cls §6$level §6§lMAXED", "§7$cls §6$level §6§lMAXED"))
            .append(" §8┃ ")

        if (!unhinged) {
            return out.append(hover("§d+$overflow §7overflow", "§7Overflow XP past max: §d$overflow"))
        }
        return out
            .append(hover("§c§l+$overflow overflow", "§7Overflow XP past max: §c§l$overflow\n§7Over §c1B§7. Seek help."))
            .append(" §8┃ ")
            .append(hover("§c§lgo touch grass", "§a§lGrass§7: green stuff outside. Highly recommended."))
    }

    private fun formatProgress(plain: String): Component? {
        val (ign, cls, levelStr, xp, needed, percentStr, nextStr) =
            progressRegex.matchEntire(plain)?.destructured ?: return null
        val level = levelStr.toInt()
        val percent = percentStr.toInt().coerceIn(0, 100)
        val color = cataColor(level)

        val segments = 10
        val filled = (percent * segments / 100).coerceIn(0, segments)
        val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7$cls $color$level", "§7$cls $color$level"))
            .append(" ")
            .append(hover(bar, "§7Progress to $color$nextStr§7: §f$xp§7/§f$needed XP §8($percent%)"))
            .append(" §f$xp§7/§f$needed §7XP")
    }

    // "172M" -> 1.72e8, "1.67B" -> 1.67e9. Null if it doesn't parse.
    private fun parseAmount(text: String): Double? {
        val mult = when (text.lastOrNull()?.uppercaseChar()) {
            'K' -> 1e3
            'M' -> 1e6
            'B' -> 1e9
            'T' -> 1e12
            else -> return text.replace(",", "").toDoubleOrNull()
        }
        return text.dropLast(1).replace(",", "").toDoubleOrNull()?.times(mult)
    }
}
