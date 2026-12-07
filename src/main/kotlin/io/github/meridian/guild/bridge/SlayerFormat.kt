package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Single slayer reply. Two shapes:
//   Guild > [VIP] 2BridgeD: ChillyPine: Zombie 9 MAX +256k overflow | 988 boss kills
//     -> Guild » ✦ ChillyPine ┃ Zombie 9 MAXED ┃ +256k overflow ┃ 988 kills
//   Guild > [VIP] 2BridgeD: ChillyPine: Blaze 7 110k/300k (36% to 8) | 482 boss kills
//     -> Guild » ✦ ChillyPine ┃ Blaze 7 ■■■□□□□□□□ 110k/300k XP ┃ 482 kills
object SlayerFormat : BridgeFormat {
    private data class Slayer(val boss: String, val color: String, val max: Int)

    // Every name the bot might use for a slayer, short or full, mapped to the boss.
    private val slayers: Map<String, Slayer> = run {
        val revenant = Slayer("Revenant Horror", "§2", 9)
        val tarantula = Slayer("Tarantula Broodfather", "§8", 9)
        val sven = Slayer("Sven Packmaster", "§f", 9)
        val voidgloom = Slayer("Voidgloom Seraph", "§5", 9)
        val inferno = Slayer("Inferno Demonlord", "§6", 9)
        val riftstalker = Slayer("Riftstalker Bloodfiend", "§4", 5)
        mapOf(
            "zombie" to revenant, "revenant" to revenant, "rev" to revenant,
            "spider" to tarantula, "tarantula" to tarantula, "tara" to tarantula,
            "wolf" to sven, "sven" to sven,
            "enderman" to voidgloom, "voidgloom" to voidgloom, "eman" to voidgloom, "ender" to voidgloom,
            "blaze" to inferno, "inferno" to inferno,
            "vampire" to riftstalker, "riftstalker" to riftstalker, "vamp" to riftstalker,
        )
    }

    private val names = slayers.keys.joinToString("|")
    private val maxedRegex = Regex(
        """$botPrefix(\w+): ($names) (\d+) MAX \+(\S+) overflow \| ([\d,]+) boss kills""",
        RegexOption.IGNORE_CASE,
    )
    private val progressRegex = Regex(
        """$botPrefix(\w+): ($names) (\d+) (\S+)/(\S+) \((\d+)% to (\d+)\) \| ([\d,]+) boss kills""",
        RegexOption.IGNORE_CASE,
    )

    override fun format(plain: String): Component? = formatMaxed(plain) ?: formatProgress(plain)

    private fun formatMaxed(plain: String): Component? {
        val (ign, name, level, overflow, kills) = maxedRegex.matchEntire(plain)?.destructured ?: return null
        val slayer = slayers[name.lowercase()] ?: return null

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("${slayer.color}$name §6$level §6§lMAXED", "${slayer.color}${slayer.boss}\n§7Level §6$level§7/§6${slayer.max} §6§lMAXED"))
            .append(" §8┃ ")
            .append(hover("§d+$overflow §7overflow", "§7Overflow XP past max: §d$overflow"))
            .append(" §8┃ ")
            .append(killsText(kills, slayer))
    }

    private fun formatProgress(plain: String): Component? {
        val (ign, name, levelStr, xp, needed, percentStr, nextStr, kills) =
            progressRegex.matchEntire(plain)?.destructured ?: return null
        val slayer = slayers[name.lowercase()] ?: return null
        val level = levelStr.toInt()
        val percent = percentStr.toInt().coerceIn(0, 100)
        val color = when {
            level >= slayer.max - 2 -> "§d"
            level > 0 -> "§e"
            else -> "§8"
        }

        val segments = 10
        val filled = (percent * segments / 100).coerceIn(0, segments)
        val bar = "$color${"■".repeat(filled)}§8${"■".repeat(segments - filled)}"

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("${slayer.color}$name $color$level", "${slayer.color}${slayer.boss}\n§7Level $color$level§7/§6${slayer.max}"))
            .append(" ")
            .append(hover(bar, "§7Progress to $color$nextStr§7: §f$xp§7/§f$needed XP §8($percent%)"))
            .append(" §f$xp§7/§f$needed §7XP")
            .append(" §8┃ ")
            .append(killsText(kills, slayer))
    }

    private fun killsText(kills: String, slayer: Slayer): Component {
        val count = kills.replace(",", "").toIntOrNull() ?: 0
        val color = when {
            count >= 5000 -> "§6§l"
            count >= 1000 -> "§d"
            count >= 250 -> "§a"
            count >= 50 -> "§e"
            else -> "§7"
        }
        return hover("$color$kills §7kills", "§7${slayer.color}${slayer.boss} §7kills: $color$kills")
    }
}
