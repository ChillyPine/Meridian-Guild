package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.cataColor
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import io.github.meridian.guild.bridge.BridgeText.sbLevelColor
import io.github.meridian.guild.bridge.BridgeText.skillAvgColor
import net.minecraft.network.chat.Component

// Guild > [VIP] 2BridgeD: ChillyPine (Strawberry): SB 519 | Skill avg 55.0 | Cata 50 | Slayers 9/9/9/8/7/5
//   -> Guild » ✦ ChillyPine (Strawberry)
//       ┃ SB 519 • Skill Avg 55.0 • Cata 50
//       ┃ Slayers 9/9/9/8/7/5
object StatsFormat : BridgeFormat {
    private val regex = Regex(
        """$botPrefix(\w+) \(([^)]+)\): SB (\d+) \| Skill avg ([\d.]+) \| Cata (\d+) \| Slayers (\d+(?:/\d+)*)"""
    )

    // Zombie, Spider, Wolf, Enderman, Blaze, Vampire — in the order the bot reports them.
    private val slayers = listOf(
        "Revenant Horror" to 9,
        "Tarantula Broodfather" to 9,
        "Sven Packmaster" to 9,
        "Voidgloom Seraph" to 9,
        "Inferno Demonlord" to 9,
        "Riftstalker Bloodfiend" to 5,
    )

    override fun format(plain: String): Component? {
        val (ign, profile, sbLevel, skillAvg, cata, slayerList) = regex.matchEntire(plain)?.destructured ?: return null
        val sb = sbLevel.toInt()
        val avg = skillAvg.toDouble()
        val cataLevel = cata.toInt()

        val bar = "\n §8┃ "
        val dot = " §8• "

        val out = header(ign, plain)
            .append(" §8(§a$profile§8)")
            .append(bar)
            .append(hover("§7SB ${sbLevelColor(sb)}$sb", "§7Skyblock Level ${sbLevelColor(sb)}$sb"))
            .append(dot)
            .append(hover("§7Skill Avg ${skillAvgColor(avg)}$skillAvg", "§7Skill Average ${skillAvgColor(avg)}$skillAvg"))
            .append(dot)
            .append(hover("§7Cata ${cataColor(cataLevel)}$cata", "§7Catacombs ${cataColor(cataLevel)}$cata"))
            .append(bar)
            .append("§7Slayers ")

        slayerList.split("/").forEachIndexed { i, raw ->
            if (i > 0) out.append("§8/")
            val level = raw.toInt()
            val (bossName, max) = slayers.getOrNull(i) ?: ("Slayer ${i + 1}" to 9)
            val color = when {
                level >= max -> "§6§l"
                level >= max - 2 -> "§d"
                level > 0 -> "§e"
                else -> "§8"
            }
            out.append(hover("$color$level", "§c$bossName\n§7Level $color$level§7/§6$max"))
        }

        return out
    }
}
