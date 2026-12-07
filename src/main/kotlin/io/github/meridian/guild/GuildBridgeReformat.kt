package io.github.meridian.guild

import io.github.meridian.features.types.SwitchFeature
import io.github.meridian.utils.simulateGameMessage
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent

object GuildBridgeReformat : SwitchFeature(
    name = "Reformat Guild Bridge Messages",
    description = "Reformats 2_B_Determined's guild bridge messages for readability.",
    category = "General",
    configKey = "guild_bridge_reformat",
    subcategory = "Miscellaneous",
) {
    private const val BOT_NAME = "2BridgeD"

    private val formattingRegex = Regex("§.")

    // "Guild > [RANK] 2BridgeD [GUILDRANK]: " — both ranks optional.
    private val botPrefix = """Guild > (?:\[[^\]]+] )?${Regex.escape(BOT_NAME)}(?: \[[^\]]+])?: """

    private val discordRegex = Regex("""$botPrefix\[D] (.+?): (.*)""")

    private val statsRegex = Regex(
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

    init {
        blockChatRaw { message ->
            val plain = message.string.replace(formattingRegex, "").trim()

            discordRegex.matchEntire(plain)?.let { match ->
                val (ign, text) = match.destructured
                simulateGameMessage("§9Discord §f> §b${ign.trim()}§f: $text")
                return@blockChatRaw true
            }

            statsRegex.matchEntire(plain)?.let { match ->
                simulateGameMessage(formatStats(match.destructured, plain))
                return@blockChatRaw true
            }

            false
        }
    }

    private fun formatStats(fields: MatchResult.Destructured, original: String): Component {
        val (ign, profile, sbLevel, skillAvg, cata, slayerList) = fields
        val sb = sbLevel.toInt()
        val avg = skillAvg.toDouble()
        val cataLevel = cata.toInt()

        val bar = "\n §8┃ "
        val dot = " §8• "

        val out = Component.literal("§2Guild §8» ")
            .append(hover("§6✦ §b$ign", "§7Original:\n§f$original"))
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

    private fun hover(text: String, tooltip: String): MutableComponent =
        Component.literal(text).withStyle { it.withHoverEvent(HoverEvent.ShowText(Component.literal(tooltip))) }

    // Hypixel's Skyblock level bracket colors (every 40 levels).
    private fun sbLevelColor(level: Int): String {
        val brackets = listOf("§7", "§f", "§e", "§a", "§2", "§b", "§3", "§9", "§d", "§5", "§6", "§c", "§4")
        return brackets[(level / 40).coerceIn(0, brackets.lastIndex)]
    }

    private fun skillAvgColor(avg: Double): String = when {
        avg >= 55 -> "§6"
        avg >= 50 -> "§d"
        avg >= 40 -> "§a"
        avg >= 30 -> "§e"
        else -> "§7"
    }

    private fun cataColor(level: Int): String = when {
        level >= 50 -> "§6§l"
        level >= 40 -> "§d"
        level >= 30 -> "§a"
        level >= 20 -> "§e"
        else -> "§7"
    }
}
