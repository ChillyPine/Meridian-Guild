package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Dungeon floor runs + personal bests.
//   Guild > [VIP] 2BridgeD: DwnInFraggleRock: M7 5,773 runs | PB S 4:17 | S+ 3:48
//     -> Guild » ✦ DwnInFraggleRock ┃ M7 ┃ 5,773 runs ┃ PB S 4:17 • S+ 3:48
// The PB pieces are optional, in case the bot leaves them out for floors without an S / S+ run.
object FloorFormat : BridgeFormat {
    private val regex = Regex(
        """$botPrefix(\w+): (Entrance|[FM][0-7]) ([\d,]+) runs?(?: \| PB S (\S+))?(?: \| S\+ (\S+))?""",
        RegexOption.IGNORE_CASE,
    )

    override fun format(plain: String): Component? {
        val (ign, floorRaw, runsStr, sTime, sPlusTime) = regex.matchEntire(plain)?.destructured ?: return null
        val floor = floorRaw.uppercase().let { if (it == "ENTRANCE") "Entrance" else it }
        val master = floor.startsWith("M")
        val floorColor = if (master) "§c" else "§a"
        val floorName = if (master) "Master Mode Floor ${floor.drop(1)}" else if (floor == "Entrance") "The Entrance" else "Floor ${floor.drop(1)}"

        val runs = runsStr.replace(",", "").toIntOrNull() ?: 0
        val runsColor = when {
            runs >= 5000 -> "§6§l"
            runs >= 1000 -> "§d"
            runs >= 250 -> "§a"
            runs >= 50 -> "§e"
            else -> "§7"
        }

        val out = header(ign, plain)
            .append(" §8┃ ")
            .append(hover("$floorColor§l$floor", "$floorColor$floorName"))
            .append(" §8┃ ")
            .append(hover("$runsColor$runsStr §7runs", "§7Completions on $floorColor$floor§7: $runsColor$runsStr"))

        if (sTime.isEmpty() && sPlusTime.isEmpty()) return out

        out.append(" §8┃ §7PB ")
        if (sTime.isNotEmpty()) {
            out.append(hover("§eS §f$sTime", "§7Fastest §eS §7run on $floorColor$floor§7: §f$sTime"))
        }
        if (sPlusTime.isNotEmpty()) {
            if (sTime.isNotEmpty()) out.append(" §8• ")
            out.append(hover("§6S+ §f$sPlusTime", "§7Fastest §6S+ §7run on $floorColor$floor§7: §f$sPlusTime"))
        }
        return out
    }
}
