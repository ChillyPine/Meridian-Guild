package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Single-skill reply. Two shapes:
//   Guild > [VIP] 2BridgeD: Future77: Farming 60 MAX +172M overflow
//     -> Guild » ✦ Future77 ┃ Farming 60 MAXED ┃ +172M overflow
//   Guild > [VIP] 2BridgeD: ChillyPine: Social 20 17.2k/25k (68% to 21)
//     -> Guild » ✦ ChillyPine ┃ Social 20 ■■■■■■□□□□ 17.2k/25k XP
object SkillProgressFormat : BridgeFormat {
    private val maxedRegex = Regex("""$botPrefix(\w+): ([A-Za-z ]+?) (\d+) MAX \+(\S+) overflow""")
    private val progressRegex = Regex("""$botPrefix(\w+): ([A-Za-z ]+?) (\d+) (\S+)/(\S+) \((\d+)% to (\d+)\)""")

    override fun format(plain: String): Component? = formatMaxed(plain) ?: formatProgress(plain)

    private fun formatMaxed(plain: String): Component? {
        val (ign, skill, level, overflow) = maxedRegex.matchEntire(plain)?.destructured ?: return null

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7$skill §6$level §6§lMAXED", "§7$skill §6$level §6§lMAXED"))
            .append(" §8┃ ")
            .append(hover("§d+$overflow §7overflow", "§7Overflow XP past max: §d$overflow"))
    }

    private fun formatProgress(plain: String): Component? {
        val (ign, skill, levelStr, xp, needed, percentStr, nextStr) =
            progressRegex.matchEntire(plain)?.destructured ?: return null
        val level = levelStr.toInt()
        val percent = percentStr.toInt().coerceIn(0, 100)
        val color = when {
            level >= 50 -> "§d"
            level >= 40 -> "§a"
            level >= 30 -> "§e"
            else -> "§7"
        }

        val segments = 10
        val filled = (percent * segments / 100).coerceIn(0, segments)
        val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7$skill $color$level", "§7$skill $color$level"))
            .append(" ")
            .append(hover(bar, "§7Progress to $color$nextStr§7: §f$xp§7/§f$needed XP §8($percent%)"))
            .append(" §f$xp§7/§f$needed §7XP")
    }
}
