package io.github.meridian.guild.bridge

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent

/** One kind of 2BridgeD message. Returns the reformatted message, or null if [plain] isn't this kind. */
interface BridgeFormat {
    fun format(plain: String): Component?
}

/** Shared pieces used by every bridge format. */
object BridgeText {
    const val BOT_NAME = "2BridgeD"

    // "Guild > [RANK] 2BridgeD [GUILDRANK]: " — both ranks optional.
    val botPrefix = """Guild > (?:\[[^\]]+] )?${Regex.escape(BOT_NAME)}(?: \[[^\]]+])?: """

    /** "Guild » ✦ ign" — hovering the name shows the original message. */
    fun header(ign: String, original: String): MutableComponent =
        Component.literal("§2Guild §8» ")
            .append(hover("§6✦ §b$ign", "§7Original:\n§f$original"))

    fun hover(text: String, tooltip: String): MutableComponent =
        Component.literal(text).withStyle { it.withHoverEvent(HoverEvent.ShowText(Component.literal(tooltip))) }

    // Hypixel's Skyblock level bracket colors (every 40 levels).
    fun sbLevelColor(level: Int): String {
        val brackets = listOf("§7", "§f", "§e", "§a", "§2", "§b", "§3", "§9", "§d", "§5", "§6", "§c", "§4")
        return brackets[(level / 40).coerceIn(0, brackets.lastIndex)]
    }

    fun skillAvgColor(avg: Double): String = when {
        avg >= 55 -> "§6"
        avg >= 50 -> "§d"
        avg >= 40 -> "§a"
        avg >= 30 -> "§e"
        else -> "§7"
    }

    fun cataColor(level: Int): String = when {
        level >= 50 -> "§6§l"
        level >= 40 -> "§d"
        level >= 30 -> "§a"
        level >= 20 -> "§e"
        else -> "§7"
    }
}
