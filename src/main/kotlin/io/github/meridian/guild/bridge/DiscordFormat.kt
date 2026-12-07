package io.github.meridian.guild.bridge

import io.github.meridian.guild.bridge.BridgeText.botPrefix
import net.minecraft.network.chat.Component

// Guild > [VIP] 2BridgeD: [D] DwnInFraggleRock: GET MESSAGE FORMAT TRUE
//   -> Discord > DwnInFraggleRock: GET MESSAGE FORMAT TRUE
object DiscordFormat : BridgeFormat {
    private val regex = Regex("""$botPrefix\[D] (.+?): (.*)""")

    override fun format(plain: String): Component? {
        val (ign, text) = regex.matchEntire(plain)?.destructured ?: return null
        return Component.literal("§9Discord §f> §b${ign.trim()}§f: $text")
    }
}
