package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import io.github.meridian.guild.bridge.BridgeText.header
import io.github.meridian.guild.bridge.BridgeText.hover
import net.minecraft.network.chat.Component

// Fairy soul count.
//   Guild > [VIP] 2BridgeD: ChillyPine: 285 fairy souls
//     -> Guild » ✦ ChillyPine ┃ ✧ 285 Fairy Souls
// No max is shown: Hypixel keeps adding souls, so any number here would go stale.
object FairySoulsFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix(\w+): ([\d,]+) fairy souls?""", RegexOption.IGNORE_CASE)

    override fun format(plain: String): Component? {
        val (ign, souls) = regex.matchEntire(plain)?.destructured ?: return null
        val label = if (souls == "1") "Fairy Soul" else "Fairy Souls"

        return header(ign, plain)
            .append(" §8┃ ")
            .append(hover("§d✧ §f$souls §d$label", "§dFairy Souls §7collected: §f$souls"))
    }
}
