package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import io.github.meridian.guild.bridge.BridgeText.sbLevelColor
import net.minecraft.network.chat.Component

// Guild > [VIP] 2BridgeD: Future77: SkyBlock level 533 (64/100 xp)
//   -> Guild » ✦ Future77 ┃ SB 533 ■■■■■■□□□□ 64/100 XP
object LevelFormat : BridgeFormat {
    private val regex = Regex(
        """$botPrefix(\w+): SkyBlock level (\d+) \((\d+)/(\d+) xp\)""",
        RegexOption.IGNORE_CASE,
    )

    override fun format(plain: String): Component? {
        val (ign, levelStr, xpStr, maxStr) = regex.matchEntire(plain)?.destructured ?: return null
        val level = levelStr.toInt()
        val xp = xpStr.toInt()
        val max = maxStr.toInt().coerceAtLeast(1)
        val color = sbLevelColor(level)

        val segments = 10
        val filled = (xp * segments / max).coerceIn(0, segments)
        val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"
        val percent = xp * 100 / max

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§7SB $color$level", "§7Skyblock Level $color$level"))
            .append(" ")
            .append(hover(bar, "§7Progress to $color${level + 1}§7: §f$xp§7/§f$max XP §8($percent%)"))
            .append(" §f$xp§7/§f$max §7XP")
    }
}
